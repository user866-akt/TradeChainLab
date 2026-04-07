package com.tradechainlab.models;

import com.tradechainlab.models.enums.TransactionType;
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
@Table(name = "transactions", indexes = {
        @Index(name = "idx_transactions_user_time", columnList = "user_id, created_at"),
        @Index(name = "idx_transactions_deal", columnList = "deal_id"),
        @Index(name = "idx_transactions_type", columnList = "type")
})
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deal_id")
    private Deal deal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deposit_request_id")
    private DepositRequest depositRequest;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id", nullable = false)
    private Currency currency;

    @Column(nullable = false, precision = 36, scale = 8)
    private BigDecimal amount;

    @Column(name = "balance_before", nullable = false, precision = 36, scale = 8)
    private BigDecimal balanceBefore;

    @Column(name = "balance_after", nullable = false, precision = 36, scale = 8)
    private BigDecimal balanceAfter;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    public boolean isDeposit() {
        return type == TransactionType.DEPOSIT;
    }

    public boolean isWithdrawal() {
        return type == TransactionType.WITHDRAWAL;
    }

    public boolean isTrade() {
        return type == TransactionType.TRADE_SELL || type == TransactionType.TRADE_BUY;
    }

    public boolean isRefund() {
        return type == TransactionType.REFUND;
    }

    public boolean isIncoming() {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isOutgoing() {
        return amount != null && amount.compareTo(BigDecimal.ZERO) < 0;
    }
}
