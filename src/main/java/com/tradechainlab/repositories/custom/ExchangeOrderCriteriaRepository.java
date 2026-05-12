package com.tradechainlab.repositories.custom;

import com.tradechainlab.models.ExchangeOrder;
import com.tradechainlab.models.enums.OrderStatus;

import java.util.List;

public interface ExchangeOrderCriteriaRepository {

    List<ExchangeOrder> findFilteredOrders(
            Long sellCurrencyId,
            Long buyCurrencyId,
            OrderStatus status,
            Long excludeUserId
    );
}