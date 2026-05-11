package com.tradechainlab.services.impl;

import com.tradechainlab.models.*;
import com.tradechainlab.models.enums.NotificationType;
import com.tradechainlab.models.enums.Role;
import com.tradechainlab.repositories.NotificationRepository;
import com.tradechainlab.repositories.UserRepository;
import com.tradechainlab.services.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Notification notify(User user, NotificationType type,
                               String title, String message,
                               String actionUrl, Map<String, Object> metadata) {
        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .message(message)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();

        notification = notificationRepository.save(notification);
        log.debug("Notification #{} [{}] -> {}: {}",
                notification.getId(), type, user.getUsername(), title);
        return notification;
    }

    @Transactional
    public void notifyAdmins(NotificationType type, String title, String message) {
        List<User> admins = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ROLE_ADMIN)
                .toList();

        for (User admin : admins) {
            notify(admin, type, title, message, "/admin", null);
        }
        log.info("Sent admin notification: {}", title);
    }

    @Transactional
    public void notifyAll(NotificationType type, String title, String message) {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            notify(user, type, title, message, null, null);
        }
        log.info("Sent broadcast notification: {}", title);
    }

    @Transactional
    public void onDealCreated(Deal deal) {
        String buyerMsg = String.format("You are buying %.8f %s from %s",
                deal.getSellAmount(), deal.getSellCurrency().getCode(),
                deal.getSeller().getUsername());
        notify(deal.getBuyer(), NotificationType.DEAL_CREATED,
                "Deal #" + deal.getId() + " created",
                buyerMsg,
                "/deals/" + deal.getId(), null);

        String sellerMsg = String.format("%s wants to buy %.8f %s for %.8f %s",
                deal.getBuyer().getUsername(),
                deal.getSellAmount(), deal.getSellCurrency().getCode(),
                deal.getBuyAmount(), deal.getBuyCurrency().getCode());
        notify(deal.getSeller(), NotificationType.ORDER_RESPONDED,
                "New response to order #" + deal.getOrder().getId(),
                sellerMsg,
                "/deals/" + deal.getId(), null);
    }

    @Transactional
    public void onDealConfirmed(Deal deal, Long confirmedByUserId) {
        boolean isBuyer = deal.getBuyer().getId().equals(confirmedByUserId);
        User otherParty = isBuyer ? deal.getSeller() : deal.getBuyer();
        String who = isBuyer ? "Buyer" : "Seller";
        NotificationType type = isBuyer ?
                NotificationType.PAYMENT_CONFIRMED : NotificationType.RECEIPT_CONFIRMED;

        String message = String.format("%s has confirmed deal #%d. %s",
                who, deal.getId(),
                deal.bothConfirmed() ? "Exchange will be executed!" : "Waiting for your confirmation.");

        notify(otherParty, type,
                who + " confirmed deal #" + deal.getId(),
                message,
                "/deals/" + deal.getId(), null);

        if (deal.bothConfirmed()) {
            String readyMsg = "Both parties confirmed. Exchange is being processed...";
            notify(deal.getBuyer(), NotificationType.DEAL_CREATED,
                    "Deal #" + deal.getId() + " ready for exchange",
                    readyMsg, "/deals/" + deal.getId(), null);
            notify(deal.getSeller(), NotificationType.DEAL_CREATED,
                    "Deal #" + deal.getId() + " ready for exchange",
                    readyMsg, "/deals/" + deal.getId(), null);
        }
    }

    @Transactional
    public void onDealCompleted(Deal deal) {
        String sellerMsg = String.format("Exchange completed! You received %.8f %s",
                deal.getBuyAmount(), deal.getBuyCurrency().getCode());
        notify(deal.getSeller(), NotificationType.DEAL_COMPLETED,
                "Deal #" + deal.getId() + " completed! 🎉",
                sellerMsg, "/deals/" + deal.getId(), null);

        String buyerMsg = String.format("Exchange completed! You received %.8f %s",
                deal.getSellAmount(), deal.getSellCurrency().getCode());
        notify(deal.getBuyer(), NotificationType.DEAL_COMPLETED,
                "Deal #" + deal.getId() + " completed! 🎉",
                buyerMsg, "/deals/" + deal.getId(), null);
    }

    @Transactional
    public void onDealCancelled(Deal deal, String reason) {
        String message = String.format("Deal #%d has been cancelled. Reason: %s",
                deal.getId(), reason);
        notify(deal.getBuyer(), NotificationType.DEAL_CANCELLED,
                "Deal #" + deal.getId() + " cancelled",
                message, "/deals/" + deal.getId(), null);
        notify(deal.getSeller(), NotificationType.DEAL_CANCELLED,
                "Deal #" + deal.getId() + " cancelled",
                message, "/deals/" + deal.getId(), null);
    }

    @Transactional
    public void onDealDisputed(Dispute dispute) {
        Deal deal = dispute.getDeal();
        String message = String.format("Dispute opened for deal #%d by %s. Reason: %s",
                deal.getId(), dispute.getOpenedBy().getUsername(), dispute.getReason());

        User buyer = deal.getBuyer();
        User seller = deal.getSeller();
        User disputer = dispute.getOpenedBy();

        if (!buyer.equals(disputer)) {
            notify(buyer, NotificationType.DISPUTE_OPENED,
                    "Dispute opened for deal #" + deal.getId(),
                    message, "/deals/" + deal.getId(), null);
        }
        if (!seller.equals(disputer)) {
            notify(seller, NotificationType.DISPUTE_OPENED,
                    "Dispute opened for deal #" + deal.getId(),
                    message, "/deals/" + deal.getId(), null);
        }

        notifyAdmins(NotificationType.DISPUTE_OPENED,
                "New dispute #" + dispute.getId(),
                message + "\nAction required.");
    }

    @Transactional
    public void onOrderCancelled(ExchangeOrder order) {
        String message = String.format("Your order #%d (%s %.8f -> %s) has been cancelled",
                order.getId(), order.getSellCurrency().getCode(),
                order.getSellAmount(), order.getBuyCurrency().getCode());
        notify(order.getSeller(), NotificationType.DEAL_CANCELLED,
                "Order #" + order.getId() + " cancelled",
                message, "/orders", null);
    }

    @Transactional
    public void onOrderFilled(ExchangeOrder order) {
        String message = String.format("Your order #%d has been filled! %.8f %s exchanged for %s",
                order.getId(), order.getSellAmount(),
                order.getSellCurrency().getCode(), order.getBuyCurrency().getCode());
        notify(order.getSeller(), NotificationType.DEAL_COMPLETED,
                "Order #" + order.getId() + " filled! 🎉",
                message, "/orders", null);
    }

    @Transactional
    public void onDepositRequested(DepositRequest request) {
        String message = String.format("Deposit request for %.8f %s created. Check your email to confirm.",
                request.getAmount(), request.getCurrency().getCode());
        notify(request.getUser(), NotificationType.DEPOSIT_CONFIRMED,
                "Deposit request created",
                message, "/deposit/new", null);
    }

    @Transactional
    public void onDepositConfirmed(DepositRequest request) {
        String message = String.format("✅ %.8f %s has been added to your wallet.",
                request.getAmount(), request.getCurrency().getCode());
        notify(request.getUser(), NotificationType.DEPOSIT_CONFIRMED,
                "Deposit confirmed! 💰",
                message, "/wallets", null);
    }

    @Transactional
    public void onDepositRejected(DepositRequest request) {
        String message = String.format("Deposit request for %.8f %s was rejected.",
                request.getAmount(), request.getCurrency().getCode());
        notify(request.getUser(), NotificationType.DEPOSIT_CONFIRMED,
                "Deposit rejected",
                message, "/deposit/new", null);
    }

    @Transactional
    public void onDepositExpired(DepositRequest request) {
        String message = String.format("Deposit request for %.8f %s has expired. Please create a new one if needed.",
                request.getAmount(), request.getCurrency().getCode());
        notify(request.getUser(), NotificationType.SYSTEM_ALERT,
                "Deposit request expired",
                message, "/deposit/new", null);
    }

    @Transactional
    public void onProfileUpdated(User user) {
        notify(user, NotificationType.SYSTEM_ALERT,
                "Profile updated",
                "Your profile information has been updated successfully.",
                "/profile", null);
    }

    @Transactional
    public void onEmailChanged(User user) {
        notify(user, NotificationType.SYSTEM_ALERT,
                "Email changed",
                "Your email has been changed. Please check your new email to confirm.",
                "/profile", null);
    }

    @Transactional
    public void onPasswordChanged(User user) {
        notify(user, NotificationType.SYSTEM_ALERT,
                "Password changed",
                "Your password has been changed successfully.",
                "/profile", null);
    }

    @Transactional
    public void onRegistrationComplete(User user) {
        notify(user, NotificationType.SYSTEM_ALERT,
                "Welcome to TradeChainLab! 🚀",
                "Thank you for registering! Start by making a deposit or browsing exchange offers.",
                "/dashboard", null);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Notification> getLatestNotifications(Long userId, int count) {
        return notificationRepository.findLatestByUserId(userId, PageRequest.of(0, count));
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        notification.markAsRead();
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUserId(userId);
        log.debug("All notifications marked as read for user {}", userId);
    }

    @Transactional
    public void deleteNotification(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        notificationRepository.delete(notification);
    }
}