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

@Entity
@Table(name = "affiliate_programs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AffiliateProgram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String termsAndConditions;

    @Column(nullable = false)
    private BigDecimal defaultCommissionRate; // percentage

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CommissionType commissionType = CommissionType.PERCENTAGE;

    @Column(nullable = false)
    @Builder.Default
    private Integer cookieDurationDays = 30;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal minimumPayoutAmount = new BigDecimal("50.00");

    @Column(nullable = false)
    @Builder.Default
    private String payoutFrequency = "MONTHLY"; // WEEKLY, BIWEEKLY, MONTHLY

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean autoApprove = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean requiresApproval = true;

    @JsonIgnore
    @OneToMany(mappedBy = "affiliateProgram", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Affiliate> affiliates = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "affiliateProgram", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AffiliateTier> tiers = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum CommissionType {
        PERCENTAGE, FIXED_AMOUNT, TIERED
    }
}
