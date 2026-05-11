package com.tradechainlab.services.impl;

import com.tradechainlab.models.*;
import com.tradechainlab.models.enums.DealStatus;
import com.tradechainlab.models.enums.OrderStatus;
import com.tradechainlab.repositories.ExchangeOrderRepository;
import com.tradechainlab.repositories.DealRepository;
import com.tradechainlab.repositories.UserRepository;
import com.tradechainlab.services.DealService;
import com.tradechainlab.services.NotificationService;
import com.tradechainlab.services.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DealServiceImpl implements DealService {

    private static final Logger log = LoggerFactory.getLogger(DealServiceImpl.class);

    private final DealRepository dealRepository;
    private final ExchangeOrderRepository orderRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;
    private final NotificationService notificationService;

    public DealServiceImpl(DealRepository dealRepository,
                           ExchangeOrderRepository orderRepository,
                           UserRepository userRepository,
                           WalletService walletService,
                           NotificationService notificationService) {
        this.dealRepository = dealRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.walletService = walletService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Deal respondToOrder(Long orderId, Long buyerId) {
        ExchangeOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.isActive()) {
            throw new IllegalStateException("Order is no longer active");
        }

        if (order.getSeller().getId().equals(buyerId)) {
            throw new IllegalArgumentException("You cannot respond to your own order");
        }

        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        walletService.reserveFunds(buyerId, order.getBuyCurrency().getCode(), order.getBuyAmount());

        order.setStatus(OrderStatus.IN_DEAL);
        orderRepository.save(order);

        Deal deal = Deal.builder()
                .order(order)
                .buyer(buyer)
                .seller(order.getSeller())
                .sellCurrency(order.getSellCurrency())
                .buyCurrency(order.getBuyCurrency())
                .sellAmount(order.getSellAmount())
                .buyAmount(order.getBuyAmount())
                .status(DealStatus.AWAITING_PARTIES)
                .sellerFundsBlocked(true)
                .buyerFundsBlocked(true)
                .createdAt(LocalDateTime.now())
                .build();

        deal = dealRepository.save(deal);
        notificationService.onDealCreated(deal);

        log.info("Deal #{} created from order #{}: buyer={}, seller={}",
                deal.getId(), orderId, buyer.getUsername(), order.getSeller().getUsername());

        return deal;
    }

    @Transactional
    public void confirmDeal(Long dealId, Long userId) {
        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() -> new RuntimeException("Deal not found"));

        if (deal.isCompleted() || deal.isCancelled() || deal.isDisputed()) {
            throw new IllegalStateException("Deal is already " + deal.getStatus());
        }

        if (deal.getBuyer().getId().equals(userId)) {
            deal.setBuyerConfirmed(true);
            deal.setStatus(DealStatus.AWAITING_SELLER);
            log.info("Buyer confirmed deal #{}", dealId);
        } else if (deal.getSeller().getId().equals(userId)) {
            deal.setSellerConfirmed(true);
            deal.setStatus(DealStatus.AWAITING_BUYER);
            log.info("Seller confirmed deal #{}", dealId);
        } else {
            throw new SecurityException("You are not a participant of this deal");
        }

        if (deal.bothConfirmed()) {
            executeExchange(deal);
        }

        dealRepository.save(deal);
        notificationService.onDealConfirmed(deal, userId);
    }

    @Transactional
    public void executeExchange(Deal deal) {
        if (!deal.bothFundsBlocked() || !deal.bothConfirmed()) {
            throw new IllegalStateException("Deal is not ready for exchange");
        }

        deal.setStatus(DealStatus.READY_FOR_EXCHANGE);
        dealRepository.save(deal);

        walletService.performExchange(
                deal.getSeller().getId(),
                deal.getSellCurrency().getCode(),
                deal.getSellAmount(),
                deal.getBuyer().getId(),
                deal.getBuyCurrency().getCode(),
                deal.getBuyAmount()
        );

        deal.setStatus(DealStatus.COMPLETED);
        deal.setExchangedAt(LocalDateTime.now());
        deal.setClosedAt(LocalDateTime.now());
        dealRepository.save(deal);
        notificationService.onDealCompleted(deal);

        ExchangeOrder order = deal.getOrder();
        order.setStatus(OrderStatus.FILLED);
        order.setClosedAt(LocalDateTime.now());
        orderRepository.save(order);

        log.info("Deal #{} completed: exchange executed successfully", deal.getId());
    }

    public List<Deal> getUserDeals(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return dealRepository.findAllUserDeals(user);
    }

    public Deal getDeal(Long dealId) {
        return dealRepository.findById(dealId)
                .orElseThrow(() -> new RuntimeException("Deal not found"));
    }
}