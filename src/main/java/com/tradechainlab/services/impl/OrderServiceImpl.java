package com.tradechainlab.services.impl;

import com.tradechainlab.dto.OrderDto;
import com.tradechainlab.models.*;
import com.tradechainlab.models.enums.OrderStatus;
import com.tradechainlab.repositories.CurrencyRepository;
import com.tradechainlab.repositories.ExchangeOrderRepository;
import com.tradechainlab.repositories.UserRepository;
import com.tradechainlab.services.ExchangeRateService;
import com.tradechainlab.services.NotificationService;
import com.tradechainlab.services.OrderService;
import com.tradechainlab.services.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final ExchangeOrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CurrencyRepository currencyRepository;
    private final WalletService walletService;
    private final ExchangeRateService exchangeRateService;
    private final NotificationService notificationService;

    public OrderServiceImpl(ExchangeOrderRepository orderRepository,
                            UserRepository userRepository,
                            CurrencyRepository currencyRepository,
                            WalletService walletService,
                            ExchangeRateService exchangeRateService,
                            NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.currencyRepository = currencyRepository;
        this.walletService = walletService;
        this.exchangeRateService = exchangeRateService;
        this.notificationService = notificationService;
    }

    @Transactional
    public ExchangeOrder createOrder(Long sellerId, OrderDto dto) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Currency sellCurrency = currencyRepository.findByCode(dto.getSellCurrencyCode())
                .orElseThrow(() -> new RuntimeException("Sell currency not found: " + dto.getSellCurrencyCode()));

        Currency buyCurrency = currencyRepository.findByCode(dto.getBuyCurrencyCode())
                .orElseThrow(() -> new RuntimeException("Buy currency not found: " + dto.getBuyCurrencyCode()));

        if (sellCurrency.equals(buyCurrency)) {
            throw new IllegalArgumentException("Cannot exchange the same currency");
        }

        BigDecimal recommendedRate = exchangeRateService.getRate(
                dto.getSellCurrencyCode(), dto.getBuyCurrencyCode());

        BigDecimal rate = dto.getRate() != null ? dto.getRate() : recommendedRate;

        BigDecimal buyAmount = dto.getSellAmount().multiply(rate).setScale(8, RoundingMode.HALF_UP);

        walletService.reserveFunds(sellerId, dto.getSellCurrencyCode(), dto.getSellAmount());

        ExchangeOrder order = ExchangeOrder.builder()
                .seller(seller)
                .sellCurrency(sellCurrency)
                .buyCurrency(buyCurrency)
                .sellAmount(dto.getSellAmount())
                .buyAmount(buyAmount)
                .status(OrderStatus.ACTIVE)
                .comment(dto.getComment())
                .createdAt(LocalDateTime.now())
                .build();

        order = orderRepository.save(order);

        log.info("Created order #{} by user {}: sell {} {} -> buy {} {} at rate {}",
                order.getId(), seller.getUsername(),
                dto.getSellAmount(), dto.getSellCurrencyCode(),
                buyAmount, dto.getBuyCurrencyCode(), rate);

        return order;
    }

    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        ExchangeOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getSeller().getId().equals(userId)) {
            throw new SecurityException("You can only cancel your own orders");
        }

        if (!order.isActive()) {
            throw new IllegalStateException("Only active orders can be cancelled");
        }

        Wallet wallet = walletService.getWalletOrThrow(userId, order.getSellCurrency().getCode());
        walletService.releaseReservedFunds(userId, wallet.getId(), order.getSellAmount());

        order.setStatus(OrderStatus.CANCELLED);
        order.setClosedAt(LocalDateTime.now());
        orderRepository.save(order);
        notificationService.onOrderCancelled(order);

        log.info("Cancelled order #{} by user {}", orderId, userId);
    }

    public List<ExchangeOrder> getActiveOrdersExcludingUser(Long userId) {
        return orderRepository.findActiveOrdersExcludingUser(userId);
    }

    public List<ExchangeOrder> getActiveOrders() {
        return orderRepository.findByStatus(OrderStatus.ACTIVE);
    }

    public List<ExchangeOrder> getUserOrders(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return orderRepository.findBySeller(user);
    }

    @Override
    public List<ExchangeOrder> findFilteredOrders(
            Long sellCurrencyId,
            Long buyCurrencyId,
            OrderStatus status,
            Long excludeUserId) {
        return orderRepository.findFilteredOrders(
                sellCurrencyId, buyCurrencyId, status, excludeUserId
        );
    }
}