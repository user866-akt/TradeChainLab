package com.tradechainlab.models;

import com.tradechainlab.models.enums.DisputeStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "disputes", indexes = {
        @Index(name = "idx_disputes_status", columnList = "status"),
        @Index(name = "idx_disputes_deal", columnList = "deal_id"),
        @Index(name = "idx_disputes_user", columnList = "opened_by_user_id")
})
public class Dispute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deal_id", nullable = false, unique = true)
    private Deal deal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opened_by_user_id", nullable = false)
    private User openedBy;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private DisputeStatus status = DisputeStatus.OPEN;

    @Column(name = "admin_comment", columnDefinition = "TEXT")
    private String adminComment;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    public boolean isOpen() {
        return status == DisputeStatus.OPEN;
    }

    public boolean isResolvedInFavorBuyer() {
        return status == DisputeStatus.RESOLVED_IN_FAVOR_BUYER;
    }

    public boolean isResolvedInFavorSeller() {
        return status == DisputeStatus.RESOLVED_IN_FAVOR_SELLER;
    }

    public boolean isClosed() {
        return status == DisputeStatus.CLOSED;
    }

    public boolean isResolved() {
        return status == DisputeStatus.RESOLVED_IN_FAVOR_BUYER ||
                status == DisputeStatus.RESOLVED_IN_FAVOR_SELLER ||
                status == DisputeStatus.CLOSED;
    }

    public void resolveInFavorOfBuyer(String adminComment) {
        this.status = DisputeStatus.RESOLVED_IN_FAVOR_BUYER;
        this.adminComment = adminComment;
        this.resolvedAt = LocalDateTime.now();
    }

    public void resolveInFavorOfSeller(String adminComment) {
        this.status = DisputeStatus.RESOLVED_IN_FAVOR_SELLER;
        this.adminComment = adminComment;
        this.resolvedAt = LocalDateTime.now();
    }

    public void close(String adminComment) {
        this.status = DisputeStatus.CLOSED;
        this.adminComment = adminComment;
        this.resolvedAt = LocalDateTime.now();
    }
}
