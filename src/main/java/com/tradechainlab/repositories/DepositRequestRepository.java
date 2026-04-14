package com.tradechainlab.repositories;

import com.tradechainlab.models.DepositRequest;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.DepositStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DepositRequestRepository extends JpaRepository<DepositRequest, Long> {

    Optional<DepositRequest> findByConfirmToken(String token);

    List<DepositRequest> findByUserOrderByCreatedAtDesc(User user);

    List<DepositRequest> findByUserAndStatusOrderByCreatedAtDesc(User user, DepositStatus status);

    List<DepositRequest> findByUserAndCurrencyIdAndStatus(User user, Long currencyId, DepositStatus status);

    @Query("SELECT d FROM DepositRequest d WHERE d.status = 'PENDING' AND d.createdAt < :expiryTime")
    List<DepositRequest> findExpiredPendingRequests(@Param("expiryTime") LocalDateTime expiryTime);

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM DepositRequest d WHERE d.user = :user AND d.currency.code = :currencyCode AND d.status = 'CONFIRMED'")
    java.math.BigDecimal getTotalConfirmedDepositsByCurrency(@Param("user") User user, @Param("currencyCode") String currencyCode);

    @Query(value = "SELECT COUNT(*) FROM deposit_requests d WHERE d.user_id = :userId " +
            "AND d.created_at > NOW() - INTERVAL ':days days' " +
            "AND d.status = 'CONFIRMED' " +
            "AND d.amount > (SELECT AVG(amount) FROM deposit_requests WHERE status = 'CONFIRMED')",
            nativeQuery = true)
    int countLargeDepositsLastDays(@Param("userId") Long userId, @Param("days") int days);
}
