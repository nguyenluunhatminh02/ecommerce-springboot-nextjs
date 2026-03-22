package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsDashboardResponse {
    // Overview
    private BigDecimal totalRevenue;
    private BigDecimal revenueGrowth;
    private Integer totalOrders;
    private Double orderGrowth;
    private Integer totalCustomers;
    private Double customerGrowth;
    private BigDecimal averageOrderValue;
    private Double aovGrowth;
    private BigDecimal conversionRate;
    private Integer totalPageViews;
    private Integer uniqueVisitors;
    private Double bounceRate;

    // Revenue over time
    private List<RevenueDataPoint> revenueChart;

    // Orders over time
    private List<OrderDataPoint> ordersChart;

    // Top products
    private List<TopProductResponse> topProducts;

    // Top categories
    private List<TopCategoryResponse> topCategories;

    // Top brands
    private List<TopBrandResponse> topBrands;

    // Traffic sources
    private List<TrafficSourceResponse> trafficSources;

    // Geographic data
    private List<GeoDataResponse> geoData;

    // Recent activity
    private List<RecentActivityResponse> recentActivities;

    // Sales funnel
    private SalesFunnelResponse salesFunnel;

    // Customer segments
    private List<CustomerSegmentResponse> customerSegments;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RevenueDataPoint {
        private String date;
        private BigDecimal revenue;
        private Integer orders;
        private BigDecimal averageOrderValue;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderDataPoint {
        private String date;
        private Integer total;
        private Integer completed;
        private Integer cancelled;
        private Integer returned;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TopProductResponse {
        private UUID productId;
        private String productName;
        private String productImage;
        private Integer quantitySold;
        private BigDecimal revenue;
        private Double growthPercentage;
        private Integer viewCount;
        private Double conversionRate;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TopCategoryResponse {
        private UUID categoryId;
        private String categoryName;
        private Integer productCount;
        private Integer orderCount;
        private BigDecimal revenue;
        private Double revenuePercentage;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TopBrandResponse {
        private Long brandId;
        private String brandName;
        private Integer productCount;
        private BigDecimal revenue;
        private Double marketShare;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TrafficSourceResponse {
        private String source;
        private Integer visits;
        private Double percentage;
        private BigDecimal revenue;
        private Double conversionRate;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class GeoDataResponse {
        private String country;
        private String countryCode;
        private Integer orders;
        private BigDecimal revenue;
        private Integer customers;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RecentActivityResponse {
        private String type;
        private String description;
        private String userName;
        private String metadata;
        private LocalDateTime timestamp;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SalesFunnelResponse {
        private Integer totalVisitors;
        private Integer productViews;
        private Integer addedToCart;
        private Integer checkoutStarted;
        private Integer orderCompleted;
        private Double viewToCartRate;
        private Double cartToCheckoutRate;
        private Double checkoutToOrderRate;
        private Double overallConversionRate;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CustomerSegmentResponse {
        private String segment;
        private Integer customerCount;
        private BigDecimal averageOrderValue;
        private BigDecimal totalRevenue;
        private Double retentionRate;
    }
}
