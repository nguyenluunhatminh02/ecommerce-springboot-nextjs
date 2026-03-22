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
@Table(name = "affiliates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Affiliate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "affiliate_program_id", nullable = false)
    private AffiliateProgram affiliateProgram;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "affiliate_tier_id")
    private AffiliateTier currentTier;

    @Column(nullable = false, unique = true)
    private String affiliateCode;

    @Column(nullable = false, unique = true)
    private String referralLink;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AffiliateStatus status = AffiliateStatus.PENDING;

    @Column(nullable = false)
    private BigDecimal commissionRate;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalEarnings = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal pendingEarnings = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal paidEarnings = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalClicks = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalConversions = 0;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalSalesAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal conversionRate = BigDecimal.ZERO;

    private String paypalEmail;

    private String bankAccountNumber;

    private String bankRoutingNumber;

    private String bankName;

    @Column(nullable = false)
    @Builder.Default
    private String preferredPaymentMethod = "PAYPAL"; // PAYPAL, BANK_TRANSFER, CHECK

    private String website;

    private String socialMediaLinks; // JSON

    @Column(columnDefinition = "TEXT")
    private String promotionMethods;

    private LocalDateTime approvedAt;

    private LocalDateTime lastPayoutAt;

    @JsonIgnore
    @OneToMany(mappedBy = "affiliate", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AffiliateReferral> referrals = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "affiliate", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AffiliateCommission> commissions = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "affiliate", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AffiliatePayout> payouts = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public void recordClick() {
        this.totalClicks++;
        updateConversionRate();
    }

    public void recordConversion(BigDecimal saleAmount, BigDecimal commission) {
        this.totalConversions++;
        this.totalSalesAmount = this.totalSalesAmount.add(saleAmount);
        this.pendingEarnings = this.pendingEarnings.add(commission);
        this.totalEarnings = this.totalEarnings.add(commission);
        updateConversionRate();
    }

    private void updateConversionRate() {
        if (totalClicks > 0) {
            this.conversionRate = BigDecimal.valueOf((double) totalConversions / totalClicks * 100);
        }
    }

    public enum AffiliateStatus {
        PENDING, APPROVED, REJECTED, SUSPENDED, TERMINATED
    }
}
