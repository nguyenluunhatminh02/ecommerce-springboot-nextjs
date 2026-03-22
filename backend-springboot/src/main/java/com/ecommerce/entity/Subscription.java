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
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String subscriptionNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_plan_id", nullable = false)
    private SubscriptionPlan subscriptionPlan;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    @Builder.Default
    private String currency = "USD";

    @Column(nullable = false)
    private LocalDateTime startDate;

    @Column(nullable = false)
    private LocalDateTime currentPeriodStart;

    @Column(nullable = false)
    private LocalDateTime currentPeriodEnd;

    private LocalDateTime trialEndDate;

    private LocalDateTime cancelledAt;

    private LocalDateTime pausedAt;

    private LocalDateTime resumedAt;

    private String cancellationReason;

    @Column(nullable = false)
    @Builder.Default
    private Boolean autoRenew = true;

    @Column(nullable = false)
    @Builder.Default
    private Integer renewalCount = 0;

    private String paymentMethodId;

    private String externalSubscriptionId; // Stripe subscription ID

    @JsonIgnore
    @OneToMany(mappedBy = "subscription", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SubscriptionInvoice> invoices = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public boolean isInTrial() {
        return trialEndDate != null && LocalDateTime.now().isBefore(trialEndDate);
    }

    public boolean isExpired() {
        return currentPeriodEnd.isBefore(LocalDateTime.now()) && !autoRenew;
    }

    public boolean needsRenewal() {
        return currentPeriodEnd.isBefore(LocalDateTime.now()) && autoRenew;
    }

    public void renew() {
        this.currentPeriodStart = this.currentPeriodEnd;
        switch (subscriptionPlan.getBillingCycle()) {
            case MONTHLY -> this.currentPeriodEnd = this.currentPeriodStart.plusMonths(1);
            case QUARTERLY -> this.currentPeriodEnd = this.currentPeriodStart.plusMonths(3);
            case SEMI_ANNUAL -> this.currentPeriodEnd = this.currentPeriodStart.plusMonths(6);
            case ANNUAL -> this.currentPeriodEnd = this.currentPeriodStart.plusYears(1);
        }
        this.renewalCount++;
    }

    public enum SubscriptionStatus {
        ACTIVE, PAUSED, CANCELLED, EXPIRED, PAST_DUE, TRIALING, PENDING
    }
}
