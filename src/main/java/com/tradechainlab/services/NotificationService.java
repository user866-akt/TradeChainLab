package com.tradechainlab.services;

import com.tradechainlab.models.*;
import com.tradechainlab.models.enums.NotificationType;
import java.util.List;
import java.util.Map;

public interface NotificationService {

    Notification notify(User user, NotificationType type, String title, String message,
                        String actionUrl, Map<String, Object> metadata);

    void notifyAdmins(NotificationType type, String title, String message);

    void notifyAll(NotificationType type, String title, String message);

    void onDealCreated(Deal deal);

    void onDealConfirmed(Deal deal, Long confirmedByUserId);

    void onDealCompleted(Deal deal);

    void onDealCancelled(Deal deal, String reason);

    void onDealDisputed(Dispute dispute);

    void onOrderCancelled(ExchangeOrder order);

    void onOrderFilled(ExchangeOrder order);

    void onDepositRequested(DepositRequest request);

    void onDepositConfirmed(DepositRequest request);

    void onDepositRejected(DepositRequest request);

    void onDepositExpired(DepositRequest request);

    void onProfileUpdated(User user);

    void onEmailChanged(User user);

    void onPasswordChanged(User user);

    void onRegistrationComplete(User user);

    List<Notification> getUserNotifications(Long userId);

    List<Notification> getUnreadNotifications(Long userId);

    List<Notification> getLatestNotifications(Long userId, int count);

    long getUnreadCount(Long userId);

    void markAsRead(Long notificationId, Long userId);

    void markAllAsRead(Long userId);

    void deleteNotification(Long notificationId, Long userId);
}