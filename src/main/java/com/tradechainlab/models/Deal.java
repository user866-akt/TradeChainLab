package com.tradechainlab.models;

import com.tradechainlab.models.enums.DealStatus;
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
@Table(name = "deals", indexes = {
        @Index(name = "idx_deals_status", columnList = "status"),
        @Index(name = "idx_deals_buyer_status", columnList = "buyer_id, status"),
        @Index(name = "idx_deals_seller_status", columnList = "seller_id, status"),
        @Index(name = "idx_deals_order", columnList = "order_id"),
        @Index(name = "idx_deals_ready", columnList = "status, buyer_confirmed, seller_confirmed")
})
public class Deal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private ExchangeOrder order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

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
    @Column(nullable = false, length = 30)
    @Builder.Default
    private DealStatus status = DealStatus.AWAITING_PARTIES;

    @Column(name = "seller_funds_blocked")
    @Builder.Default
    private Boolean sellerFundsBlocked = false;

    @Column(name = "buyer_funds_blocked")
    @Builder.Default
    private Boolean buyerFundsBlocked = false;

    @Column(name = "buyer_confirmed")
    @Builder.Default
    private Boolean buyerConfirmed = false;

    @Column(name = "seller_confirmed")
    @Builder.Default
    private Boolean sellerConfirmed = false;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "exchanged_at")
    private LocalDateTime exchangedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    public boolean isAwaitingParties() {
        return status == DealStatus.AWAITING_PARTIES;
    }

    public boolean isAwaitingBuyer() {
        return status == DealStatus.AWAITING_BUYER;
    }

    public boolean isAwaitingSeller() {
        return status == DealStatus.AWAITING_SELLER;
    }

    public boolean isReadyForExchange() {
        return status == DealStatus.READY_FOR_EXCHANGE;
    }

    public boolean isCompleted() {
        return status == DealStatus.COMPLETED;
    }

    public boolean isDisputed() {
        return status == DealStatus.DISPUTED;
    }

    public boolean isCancelled() {
        return status == DealStatus.CANCELLED;
    }

    public boolean bothFundsBlocked() {
        return sellerFundsBlocked && buyerFundsBlocked;
    }

    public boolean bothConfirmed() {
        return buyerConfirmed && sellerConfirmed;
    }

}
