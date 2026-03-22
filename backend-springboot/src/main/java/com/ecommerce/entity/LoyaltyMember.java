package com.ecommerce.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "loyalty_members")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loyalty_program_id", nullable = false)
    private LoyaltyProgram loyaltyProgram;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_tier_id")
    private LoyaltyTier currentTier;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalPointsEarned = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalPointsRedeemed = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal availablePoints = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal lifetimeSpend = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalOrders = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    private LocalDateTime lastActivityAt;

    private LocalDateTime nextTierEvaluationAt;

    @JsonIgnore
    @OneToMany(mappedBy = "loyaltyMember", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LoyaltyTransaction> transactions = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public void addPoints(BigDecimal points, String description, String referenceType, Object referenceId) {
        this.availablePoints = this.availablePoints.add(points);
        this.totalPointsEarned = this.totalPointsEarned.add(points);
        this.lastActivityAt = LocalDateTime.now();

        LoyaltyTransaction transaction = LoyaltyTransaction.builder()
            .loyaltyMember(this)
            .points(points)
            .type(LoyaltyTransaction.TransactionType.EARN)
            .description(description)
            .referenceType(referenceType)
            .referenceId(referenceId != null ? referenceId.toString() : null)
            .balanceAfter(this.availablePoints)
            .build();
        this.transactions.add(transaction);
    }

    public void redeemPoints(BigDecimal points, String description, String referenceType, Object referenceId) {
        if (this.availablePoints.compareTo(points) < 0) {
            throw new IllegalArgumentException("Insufficient loyalty points");
        }
        this.availablePoints = this.availablePoints.subtract(points);
        this.totalPointsRedeemed = this.totalPointsRedeemed.add(points);
        this.lastActivityAt = LocalDateTime.now();

        LoyaltyTransaction transaction = LoyaltyTransaction.builder()
            .loyaltyMember(this)
            .points(points.negate())
            .type(LoyaltyTransaction.TransactionType.REDEEM)
            .description(description)
            .referenceType(referenceType)
            .referenceId(referenceId != null ? referenceId.toString() : null)
            .balanceAfter(this.availablePoints)
            .build();
        this.transactions.add(transaction);
    }
}
