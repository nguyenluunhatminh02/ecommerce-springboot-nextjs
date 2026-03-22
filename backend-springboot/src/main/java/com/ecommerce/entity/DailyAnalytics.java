package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_analytics", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"shop_id", "analytics_date"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    @Column(nullable = false)
    private LocalDate analyticsDate;

    // Traffic metrics
    @Column(nullable = false)
    @Builder.Default
    private Long totalVisitors = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long uniqueVisitors = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long pageViews = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Double averageSessionDuration = 0.0; // seconds

    @Column(nullable = false)
    @Builder.Default
    private Double bounceRate = 0.0;

    // Sales metrics
    @Column(nullable = false)
    @Builder.Default
    private Long totalOrders = 0L;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalProfit = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal averageOrderValue = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private Long totalItemsSold = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Double conversionRate = 0.0;

    // Customer metrics
    @Column(nullable = false)
    @Builder.Default
    private Long newCustomers = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long returningCustomers = 0L;

    // Cart metrics
    @Column(nullable = false)
    @Builder.Default
    private Long cartsCreated = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long cartsAbandoned = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Double cartAbandonmentRate = 0.0;

    // Product metrics
    @Column(nullable = false)
    @Builder.Default
    private Long productViews = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long addToCarts = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long wishlistAdds = 0L;

    // Engagement
    @Column(nullable = false)
    @Builder.Default
    private Long reviewsSubmitted = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long searchQueries = 0L;

    // Refund metrics
    @Column(nullable = false)
    @Builder.Default
    private Long refundCount = 0L;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal refundAmount = BigDecimal.ZERO;

    // Traffic sources
    @Column(nullable = false)
    @Builder.Default
    private Long directTraffic = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long searchTraffic = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long socialTraffic = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long emailTraffic = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long affiliateTraffic = 0L;

    // Device breakdown
    @Column(nullable = false)
    @Builder.Default
    private Long desktopVisitors = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long mobileVisitors = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long tabletVisitors = 0L;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
