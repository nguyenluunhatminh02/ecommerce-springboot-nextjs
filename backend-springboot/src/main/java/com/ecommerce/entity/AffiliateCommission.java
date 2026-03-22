package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_commissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AffiliateCommission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "affiliate_id", nullable = false)
    private Affiliate affiliate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referral_id")
    private AffiliateReferral referral;

    @Column(nullable = false)
    private BigDecimal orderAmount;

    @Column(nullable = false)
    private BigDecimal commissionRate;

    @Column(nullable = false)
    private BigDecimal commissionAmount;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CommissionStatus status = CommissionStatus.PENDING;

    private LocalDateTime approvedAt;

    private LocalDateTime paidAt;

    private LocalDateTime cancelledAt;

    private String cancellationReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payout_id")
    private AffiliatePayout payout;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum CommissionStatus {
        PENDING, APPROVED, PAID, CANCELLED, REFUNDED
    }
}
