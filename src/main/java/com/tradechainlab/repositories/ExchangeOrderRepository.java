package com.tradechainlab.repositories;

import com.tradechainlab.models.ExchangeOrder;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExchangeOrderRepository extends JpaRepository<ExchangeOrder, Long> {

    List<ExchangeOrder> findBySeller(User seller);

    List<ExchangeOrder> findBySellerAndStatus(User seller, OrderStatus status);

    List<ExchangeOrder> findByStatus(OrderStatus status);

    List<ExchangeOrder> findByStatusAndSellCurrency_IdAndBuyCurrency_Id(
            OrderStatus status, Long sellCurrencyId, Long buyCurrencyId);

    @Query("SELECT o FROM ExchangeOrder o WHERE o.status = 'ACTIVE' AND o.seller.id <> :userId")
    List<ExchangeOrder> findActiveOrdersExcludingUser(@Param("userId") Long userId);

    @Query("SELECT o FROM ExchangeOrder o WHERE o.status = 'ACTIVE' " +
            "AND o.seller.id <> :userId " +
            "AND o.sellCurrency.id = :sellCurrencyId " +
            "AND o.buyCurrency.id = :buyCurrencyId")
    List<ExchangeOrder> findActiveOrdersExcludingUser(
            @Param("userId") Long userId,
            @Param("sellCurrencyId") Long sellCurrencyId,
            @Param("buyCurrencyId") Long buyCurrencyId);
}