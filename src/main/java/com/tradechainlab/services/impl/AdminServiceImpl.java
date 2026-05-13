package com.tradechainlab.services.impl;

import com.tradechainlab.models.*;
import com.tradechainlab.models.enums.*;
import com.tradechainlab.repositories.*;
import com.tradechainlab.services.AdminService;
import com.tradechainlab.services.NotificationService;
import com.tradechainlab.services.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminServiceImpl.class);

    private final UserRepository userRepository;
    private final DealRepository dealRepository;
    private final DisputeRepository disputeRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;
    private final WalletService walletService;
    private final CurrencyRepository currencyRepository;

    public AdminServiceImpl(UserRepository userRepository,
                            DealRepository dealRepository,
                            DisputeRepository disputeRepository,
                            TransactionRepository transactionRepository,
                            NotificationService notificationService,
                            WalletService walletService,
                            CurrencyRepository currencyRepository) {
        this.userRepository = userRepository;
        this.dealRepository = dealRepository;
        this.disputeRepository = disputeRepository;
        this.transactionRepository = transactionRepository;
        this.notificationService = notificationService;
        this.walletService = walletService;
        this.currencyRepository = currencyRepository;
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("activeDeals", dealRepository.findByStatus(DealStatus.AWAITING_PARTIES).size()
                + dealRepository.findByStatus(DealStatus.AWAITING_BUYER).size()
                + dealRepository.findByStatus(DealStatus.AWAITING_SELLER).size()
                + dealRepository.findByStatus(DealStatus.READY_FOR_EXCHANGE).size());
        stats.put("completedDeals", dealRepository.findByStatus(DealStatus.COMPLETED).size());
        stats.put("openDisputes", disputeRepository.findByStatus(DisputeStatus.OPEN).size());
        stats.put("totalTransactions", transactionRepository.count());
        stats.put("totalCurrencies", currencyRepository.count());
        return stats;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public void toggleUserLock(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.isAdmin()) {
            throw new IllegalArgumentException("Cannot lock admin user");
        }

        user.setLocked(!user.getLocked());
        userRepository.save(user);

        String action = user.getLocked() ? "locked" : "unlocked";
        notificationService.notify(user, NotificationType.SYSTEM_ALERT,
                "Account " + action,
                "Your account has been " + action + " by an administrator.",
                "/profile", null);

        log.info("Admin {} user: {}", action, user.getUsername());
    }

    @Transactional
    public void changeUserRole(Long userId, String newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Role role = Role.valueOf("ROLE_" + newRole.toUpperCase());
        user.setRole(role);
        userRepository.save(user);

        notificationService.notify(user, NotificationType.SYSTEM_ALERT,
                "Role changed",
                "Your role has been changed to: " + newRole,
                "/profile", null);

        log.info("Changed role of user {} to {}", user.getUsername(), newRole);
    }

    public List<Deal> getAllDeals() {
        return dealRepository.findAll();
    }

    public List<Dispute> getAllDisputes() {
        return disputeRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Dispute> getOpenDisputes() {
        return disputeRepository.findByStatus(DisputeStatus.OPEN);
    }

    public Dispute getDisputeById(Long disputeId) {
        return disputeRepository.findById(disputeId)
                .orElseThrow(() -> new RuntimeException("Dispute not found"));
    }

    @Transactional
    public void resolveDispute(Long disputeId, String resolution, String adminComment, Long adminId) {
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new RuntimeException("Dispute not found"));

        if (!dispute.isOpen()) {
            throw new IllegalStateException("Dispute is already resolved");
        }

        Deal deal = dispute.getDeal();

        switch (resolution.toUpperCase()) {
            case "BUYER" -> {
                dispute.resolveInFavorOfBuyer(adminComment);
                walletService.refundDealFunds(deal, deal.getBuyer());
                deal.setStatus(DealStatus.CANCELLED);
                notificationService.notify(deal.getBuyer(), NotificationType.DISPUTE_RESOLVED,
                        "Dispute #" + dispute.getId() + " resolved",
                        "Resolved in your favor. Funds have been returned.",
                        "/deals/" + deal.getId(), null);
                notificationService.notify(deal.getSeller(), NotificationType.DISPUTE_RESOLVED,
                        "Dispute #" + dispute.getId() + " resolved",
                        "Resolved in favor of buyer. Reason: " + adminComment,
                        "/deals/" + deal.getId(), null);
            }
            case "SELLER" -> {
                dispute.resolveInFavorOfSeller(adminComment);
                walletService.completeDisputedDeal(deal);
                deal.setStatus(DealStatus.COMPLETED);
                notificationService.notify(deal.getSeller(), NotificationType.DISPUTE_RESOLVED,
                        "Dispute #" + dispute.getId() + " resolved",
                        "Resolved in your favor. Exchange completed.",
                        "/deals/" + deal.getId(), null);
                notificationService.notify(deal.getBuyer(), NotificationType.DISPUTE_RESOLVED,
                        "Dispute #" + dispute.getId() + " resolved",
                        "Resolved in favor of seller. Reason: " + adminComment,
                        "/deals/" + deal.getId(), null);
            }
            case "CLOSE" -> {
                dispute.close(adminComment);
                if (deal.bothConfirmed()) {
                    deal.setStatus(DealStatus.READY_FOR_EXCHANGE);
                } else if (deal.getBuyerConfirmed()) {
                    deal.setStatus(DealStatus.AWAITING_SELLER);
                } else if (deal.getSellerConfirmed()) {
                    deal.setStatus(DealStatus.AWAITING_BUYER);
                } else {
                    deal.setStatus(DealStatus.AWAITING_PARTIES);
                }
                notificationService.notify(deal.getBuyer(), NotificationType.DISPUTE_RESOLVED,
                        "Dispute #" + dispute.getId() + " closed",
                        "Dispute closed by admin. Deal continues. You can now proceed.",
                        "/deals/" + deal.getId(), null);
                notificationService.notify(deal.getSeller(), NotificationType.DISPUTE_RESOLVED,
                        "Dispute #" + dispute.getId() + " closed",
                        "Dispute closed by admin. Deal continues. You can now proceed.",
                        "/deals/" + deal.getId(), null);
            }
            default -> throw new IllegalArgumentException("Invalid resolution: " + resolution);
        }

        disputeRepository.save(dispute);
        dealRepository.save(deal);

        notificationService.notifyAdmins(NotificationType.DISPUTE_RESOLVED,
                "Dispute #" + dispute.getId() + " resolved",
                "Resolution: " + resolution + ". Comment: " + adminComment);

        log.info("Dispute #{} resolved as {} by admin #{}", disputeId, resolution, adminId);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}