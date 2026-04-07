package com.tradechainlab.models;

import com.tradechainlab.models.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "exchange_orders", indexes = {
        @Index(name = "idx_orders_status", columnList = "status"),
        @Index(name = "idx_orders_seller_status", columnList = "seller_id, status"),
        @Index(name = "idx_orders_currencies", columnList = "sell_currency_id, buy_currency_id"),
        @Index(name = "idx_orders_created", columnList = "created_at")
})
public class ExchangeOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sell_currency_id", nullable = false)
    private Currency sellCurrency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buy_currency_id", nullable = false)
    private Currency buyCurrency;

    @Column(name = "sell_amount", nullable = false, precision = 36, scale = 8)
    private BigDecimal sellAmount;

    @Column(name = "buy_amount", nullable = false, precision = 36, scale = 8)
    private BigDecimal buyAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.ACTIVE;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    public boolean isActive() {
        return status == OrderStatus.ACTIVE;
    }

    public boolean isInDeal() {
        return status == OrderStatus.IN_DEAL;
    }

    public boolean isFilled() {
        return status == OrderStatus.FILLED;
    }

    public boolean isCancelled() {
        return status == OrderStatus.CANCELLED;
    }

    public boolean isExpired() {
        return status == OrderStatus.EXPIRED;
    }

    public boolean isClosed() {
        return status == OrderStatus.FILLED || status == OrderStatus.CANCELLED || status == OrderStatus.EXPIRED;
    }
}
