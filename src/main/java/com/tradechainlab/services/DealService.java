package com.tradechainlab.services;

import com.tradechainlab.models.*;
import java.util.List;

public interface DealService {

    Deal respondToOrder(Long orderId, Long buyerId);

    void confirmDeal(Long dealId, Long userId);

    void executeExchange(Deal deal);

    List<Deal> getUserDeals(Long userId);

    Deal getDeal(Long dealId);
}