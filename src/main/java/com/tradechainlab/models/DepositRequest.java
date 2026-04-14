package com.tradechainlab.models;

import com.tradechainlab.models.enums.DepositStatus;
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
@Table(name = "deposit_requests", indexes = {
        @Index(name = "idx_deposit_token", columnList = "confirm_token"),
        @Index(name = "idx_deposit_user_status", columnList = "user_id, status")
})
public class DepositRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id", nullable = false)
    private Currency currency;

    @Column(nullable = false, precision = 36, scale = 8)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private DepositStatus status = DepositStatus.PENDING;

    @Column(name = "confirm_token", nullable = false, unique = true, length = 255)
    private String confirmToken;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    public boolean isPending() {
        return status == DepositStatus.PENDING;
    }

    public boolean isConfirmed() {
        return status == DepositStatus.CONFIRMED;
    }

    public boolean isRejected() {
        return status == DepositStatus.REJECTED;
    }

    public void confirm() {
        this.status = DepositStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();
    }

    public void reject() {
        this.status = DepositStatus.REJECTED;
    }
}
