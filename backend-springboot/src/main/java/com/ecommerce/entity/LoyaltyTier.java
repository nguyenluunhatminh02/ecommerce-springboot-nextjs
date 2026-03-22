package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loyalty_tiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loyalty_program_id", nullable = false)
    private LoyaltyProgram loyaltyProgram;

    @Column(nullable = false)
    private String name; // Bronze, Silver, Gold, Platinum, Diamond

    @Column(nullable = false)
    private Integer minimumPoints;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal pointsMultiplier = BigDecimal.ONE; // e.g. 1.5x for Gold

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private Boolean freeShipping = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean earlyAccess = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean exclusiveDeals = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean prioritySupport = false;

    private String badgeIcon;

    private String badgeColor;

    @Column(columnDefinition = "TEXT")
    private String benefits; // JSON array of benefits

    @Column(nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
