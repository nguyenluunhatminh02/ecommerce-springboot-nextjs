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
@Table(name = "subscription_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    @Builder.Default
    private String currency = "USD";

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private BillingCycle billingCycle = BillingCycle.MONTHLY;

    @Column(nullable = false)
    @Builder.Default
    private Integer trialDays = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(columnDefinition = "TEXT")
    private String features; // JSON array of features

    @Column(nullable = false)
    @Builder.Default
    private Integer maxProducts = 0; // 0 = unlimited

    @Column(nullable = false)
    @Builder.Default
    private Integer maxOrders = 0;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal commissionRate = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private Boolean hasPrioritySupport = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean hasAnalytics = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean hasCustomDomain = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean hasApiAccess = false;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal storageLimit = BigDecimal.ZERO; // GB

    @JsonIgnore
    @OneToMany(mappedBy = "subscriptionPlan", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Subscription> subscriptions = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum BillingCycle {
        MONTHLY, QUARTERLY, SEMI_ANNUAL, ANNUAL
    }
}
