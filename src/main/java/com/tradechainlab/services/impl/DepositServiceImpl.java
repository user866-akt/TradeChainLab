package com.tradechainlab.services.impl;

import com.tradechainlab.dto.DepositRequestDto;
import com.tradechainlab.models.Currency;
import com.tradechainlab.models.DepositRequest;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.DepositStatus;
import com.tradechainlab.repositories.CurrencyRepository;
import com.tradechainlab.repositories.DepositRequestRepository;
import com.tradechainlab.repositories.UserRepository;
import com.tradechainlab.services.DepositService;
import com.tradechainlab.services.EmailService;
import com.tradechainlab.services.NotificationService;
import com.tradechainlab.services.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DepositServiceImpl implements DepositService {

    private static final Logger log = LoggerFactory.getLogger(DepositServiceImpl.class);

    private final DepositRequestRepository depositRequestRepository;
    private final UserRepository userRepository;
    private final CurrencyRepository currencyRepository;
    private final WalletService walletService;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public DepositServiceImpl(DepositRequestRepository depositRequestRepository,
                              UserRepository userRepository,
                              CurrencyRepository currencyRepository,
                              WalletService walletService,
                              EmailService emailService,
                              NotificationService notificationService) {
        this.depositRequestRepository = depositRequestRepository;
        this.userRepository = userRepository;
        this.currencyRepository = currencyRepository;
        this.walletService = walletService;
        this.emailService = emailService;
        this.notificationService = notificationService;
    }

    @Transactional
    public DepositRequest createDepositRequest(Long userId, DepositRequestDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        Currency currency = currencyRepository.findByCode(dto.getCurrencyCode())
                .orElseThrow(() -> new RuntimeException("Currency not found: " + dto.getCurrencyCode()));

        if (dto.getAmount().compareTo(currency.getMinAmount()) < 0) {
            throw new IllegalArgumentException(
                    String.format("Minimum deposit amount for %s is %s",
                            currency.getCode(), currency.getMinAmount())
            );
        }

        String token = UUID.randomUUID().toString();

        DepositRequest request = DepositRequest.builder()
                .user(user)
                .currency(currency)
                .amount(dto.getAmount())
                .status(DepositStatus.PENDING)
                .confirmToken(token)
                .build();

        depositRequestRepository.save(request);
        notificationService.onDepositRequested(request);
        log.info("Created deposit request #{} for user {}: {} {}",
                request.getId(), user.getUsername(), dto.getAmount(), currency.getCode());

        emailService.sendDepositConfirmationEmail(
                user.getEmail(),
                user.getUsername(),
                token,
                dto.getAmount(),
                currency.getCode()
        );

        return request;
    }

    @Transactional
    public boolean confirmDeposit(String token) {
        DepositRequest request = depositRequestRepository.findByConfirmToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid confirmation token"));

        if (request.getStatus() != DepositStatus.PENDING) {
            log.warn("Deposit request #{} already processed. Current status: {}",
                    request.getId(), request.getStatus());
            return false;
        }

        if (request.getCreatedAt().isBefore(LocalDateTime.now().minusHours(24))) {
            request.reject();
            depositRequestRepository.save(request);
            log.warn("Deposit request #{} expired (created at: {})",
                    request.getId(), request.getCreatedAt());
            return false;
        }

        walletService.deposit(
                request.getUser().getId(),
                request.getCurrency().getCode(),
                request.getAmount(),
                "Deposit confirmed: Request #" + request.getId()
        );

        request.confirm();
        notificationService.onDepositConfirmed(request);
        depositRequestRepository.save(request);

        log.info("Deposit request #{} confirmed. Added {} {} to user {}",
                request.getId(), request.getAmount(), request.getCurrency().getCode(),
                request.getUser().getUsername());

        return true;
    }

    public List<DepositRequest> getUserDeposits(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return depositRequestRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<DepositRequest> getPendingDeposits(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return depositRequestRepository.findByUserAndStatusOrderByCreatedAtDesc(user, DepositStatus.PENDING);
    }

    public List<DepositRequest> getConfirmedDepositsByCurrency(Long userId, Long currencyId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return depositRequestRepository.findByUserAndCurrencyIdAndStatus(user, currencyId, DepositStatus.CONFIRMED);
    }

    @Transactional
    public void cancelDepositRequest(Long requestId, Long userId) {
        DepositRequest request = depositRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Deposit request not found"));

        if (!request.getUser().getId().equals(userId)) {
            throw new SecurityException("You can only cancel your own deposit requests");
        }

        if (request.getStatus() != DepositStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be cancelled");
        }

        request.reject();
        notificationService.onDepositRejected(request);
        depositRequestRepository.save(request);
        log.info("Deposit request #{} cancelled by user {}", requestId, userId);
    }

    @Transactional
    public int expireOldPendingRequests(int hours) {
        LocalDateTime expiryTime = LocalDateTime.now().minusHours(hours);
        List<DepositRequest> expiredRequests = depositRequestRepository.findExpiredPendingRequests(expiryTime);

        for (DepositRequest request : expiredRequests) {
            request.reject();
            notificationService.onDepositExpired(request);
            depositRequestRepository.save(request);
        }

        if (!expiredRequests.isEmpty()) {
            log.info("Expired {} pending deposit requests (older than {} hours)",
                    expiredRequests.size(), hours);
        }

        return expiredRequests.size();
    }
}