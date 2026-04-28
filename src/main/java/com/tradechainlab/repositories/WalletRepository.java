package com.tradechainlab.repositories;

import com.tradechainlab.models.Wallet;
import com.tradechainlab.models.User;
import com.tradechainlab.models.Currency;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByUserAndCurrency(User user, Currency currency);

    List<Wallet> findByUser(User user);

    List<Wallet> findByBalanceGreaterThan(BigDecimal minBalance);

    @Query("SELECT w FROM Wallet w WHERE w.reservedBalance > 0")
    List<Wallet> findWalletsWithActiveReservations();

    @Query("SELECT COALESCE(SUM(w.balance), 0) FROM Wallet w WHERE w.user.id = :userId")
    BigDecimal getTotalBalance(@Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.user = :user AND w.currency = :currency")
    Optional<Wallet> findByUserAndCurrencyWithLock(@Param("user") User user, @Param("currency") Currency currency);
}