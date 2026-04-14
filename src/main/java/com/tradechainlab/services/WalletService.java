package com.tradechainlab.services;

import com.tradechainlab.dto.WalletDto;
import com.tradechainlab.models.Currency;
import com.tradechainlab.models.User;
import com.tradechainlab.models.Wallet;
import com.tradechainlab.repositories.CurrencyRepository;
import com.tradechainlab.repositories.UserRepository;
import com.tradechainlab.repositories.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WalletService {

    private static final Logger log = LoggerFactory.getLogger(WalletService.class);

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final CurrencyRepository currencyRepository;

    public WalletService(WalletRepository walletRepository,
                         UserRepository userRepository,
                         CurrencyRepository currencyRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.currencyRepository = currencyRepository;
    }

    public List<WalletDto> getUserWallets(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return walletRepository.findByUser(user).stream()
                .map(WalletDto::new)
                .collect(Collectors.toList());
    }

    public BigDecimal getTotalBalance(Long userId) {
        return walletRepository.getTotalBalance(userId);
    }

    @Transactional
    public Wallet createWalletForUser(User user, Currency currency) {
        if (walletRepository.findByUserAndCurrency(user, currency).isPresent()) {
            return null;
        }

        Wallet wallet = Wallet.builder()
                .user(user)
                .currency(currency)
                .balance(BigDecimal.ZERO)
                .reservedBalance(BigDecimal.ZERO)
                .updatedAt(LocalDateTime.now())
                .build();

        return walletRepository.save(wallet);
    }

    @Transactional
    public void createWalletsForNewUser(User user) {
        List<Currency> currencies = currencyRepository.findAll();
        for (Currency currency : currencies) {
            createWalletForUser(user, currency);
        }
        log.info("Created {} wallets for user {}", currencies.size(), user.getUsername());
    }

    @Transactional
    public void deposit(Long userId, String currencyCode, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Currency currency = currencyRepository.findByCode(currencyCode)
                .orElseThrow(() -> new RuntimeException("Currency not found: " + currencyCode));

        Wallet wallet = walletRepository.findByUserAndCurrency(user, currency)
                .orElseGet(() -> createWalletForUser(user, currency));

        BigDecimal oldBalance = wallet.getBalance();
        wallet.setBalance(oldBalance.add(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);

        log.info("Deposited {} {} to user {}. Balance: {} -> {}",
                amount, currencyCode, user.getUsername(), oldBalance, wallet.getBalance());
    }

    public BigDecimal getBalance(Long userId, String currencyCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Currency currency = currencyRepository.findByCode(currencyCode)
                .orElseThrow(() -> new RuntimeException("Currency not found"));

        return walletRepository.findByUserAndCurrency(user, currency)
                .map(Wallet::getBalance)
                .orElse(BigDecimal.ZERO);
    }
}