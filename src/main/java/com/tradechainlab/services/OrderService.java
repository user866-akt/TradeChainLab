package com.tradechainlab.services;

import com.tradechainlab.dto.OrderDto;
import com.tradechainlab.models.ExchangeOrder;
import com.tradechainlab.models.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    ExchangeOrder createOrder(Long sellerId, OrderDto dto);

    void cancelOrder(Long orderId, Long userId);

    List<ExchangeOrder> getActiveOrdersExcludingUser(Long userId);

    List<ExchangeOrder> getActiveOrders();

    List<ExchangeOrder> getUserOrders(Long userId);

    List<ExchangeOrder> findFilteredOrders(
            Long sellCurrencyId,
            Long buyCurrencyId,
            OrderStatus status,
            Long excludeUserId
    );
}