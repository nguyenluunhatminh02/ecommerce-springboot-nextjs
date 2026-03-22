package com.ecommerce.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    // Admin Dashboard
    private BigDecimal totalRevenue;
    private BigDecimal todayRevenue;
    private BigDecimal monthlyRevenue;
    private Long totalOrders;
    private Long todayOrders;
    private Long pendingOrders;
    private Long totalUsers;
    private Long newUsersToday;
    private Long totalProducts;
    private Long activeProducts;
    private Long lowStockProducts;
    private Long totalShops;

    // Charts
    private List<RevenueChart> revenueChart;
    private List<OrderChart> orderChart;
    private List<TopProduct> topProducts;
    private List<TopCategory> topCategories;
    private Map<String, Long> orderStatusDistribution;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RevenueChart {
        private String date;
        private BigDecimal revenue;
        private Long orders;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderChart {
        private String date;
        private Long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopProduct {
        private String productName;
        private String productImage;
        private Integer totalSold;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopCategory {
        private String categoryName;
        private Long productCount;
        private BigDecimal revenue;
    }
}
