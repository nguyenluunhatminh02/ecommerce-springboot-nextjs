package com.ecommerce.service;

import com.ecommerce.dto.response.DashboardResponse;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;

    // ==================== Admin Dashboard ====================

    @Transactional(readOnly = true)
    public DashboardResponse getAdminDashboard() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfToday = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        // Revenue - using actual repo methods
        BigDecimal totalRevenue = Optional.ofNullable(orderRepository.getTotalRevenue()).orElse(BigDecimal.ZERO);
        BigDecimal todayRevenue = Optional.ofNullable(orderRepository.getRevenueAfter(startOfToday)).orElse(BigDecimal.ZERO);
        BigDecimal monthlyRevenue = Optional.ofNullable(orderRepository.getRevenueAfter(startOfMonth)).orElse(BigDecimal.ZERO);

        // Orders
        long totalOrders = orderRepository.count();
        long todayOrders = orderRepository.countOrdersAfter(startOfToday);
        long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);

        // Users
        long totalUsers = userRepository.count();
        long newUsersToday = userRepository.countNewUsersAfter(startOfToday);

        // Products
        long totalProducts = productRepository.count();
        long activeProducts = productRepository.countByStatus(ProductStatus.ACTIVE);
        long lowStockProducts = productRepository.findLowStockProducts().size();

        // Shops
        long totalShops = shopRepository.count();

        // Revenue chart data (last 30 days)
        LocalDateTime thirtyDaysAgo = now.minusDays(30);
        List<Object[]> revenueData = orderRepository.getRevenueChart(thirtyDaysAgo, now);
        List<DashboardResponse.RevenueChart> revenueChart = revenueData.stream()
                .map(row -> DashboardResponse.RevenueChart.builder()
                        .date(row[0].toString())
                        .revenue(row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO)
                        .orders(row[2] != null ? ((Number) row[2]).longValue() : 0L)
                        .build())
                .collect(Collectors.toList());

        // Order status distribution
        Map<String, Long> orderStatusDistribution = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            long count = orderRepository.countByStatus(status);
            if (count > 0) {
                orderStatusDistribution.put(status.name(), count);
            }
        }

        // Top selling products
        List<DashboardResponse.TopProduct> topProducts = productRepository.findBestSellingProducts(
                        PageRequest.of(0, 10))
                .getContent().stream()
                .map(p -> DashboardResponse.TopProduct.builder()
                        .productName(p.getName())
                        .totalSold(p.getTotalSold())
                        .revenue(p.getPrice().multiply(BigDecimal.valueOf(p.getTotalSold())))
                        .productImage(p.getImages().isEmpty() ? null : p.getImages().iterator().next().getUrl())
                        .build())
                .toList();

        return DashboardResponse.builder()
                .totalRevenue(totalRevenue)
                .todayRevenue(todayRevenue)
                .monthlyRevenue(monthlyRevenue)
                .totalOrders(totalOrders)
                .todayOrders(todayOrders)
                .pendingOrders(pendingOrders)
                .totalUsers(totalUsers)
                .newUsersToday(newUsersToday)
                .totalProducts(totalProducts)
                .activeProducts(activeProducts)
                .lowStockProducts(lowStockProducts)
                .totalShops(totalShops)
                .revenueChart(revenueChart)
                .orderStatusDistribution(orderStatusDistribution)
                .topProducts(topProducts)
                .build();
    }

    // ==================== Seller Dashboard ====================

    @Transactional(readOnly = true)
    public DashboardResponse getSellerDashboard(UUID shopId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfToday = now.toLocalDate().atStartOfDay();

        BigDecimal totalRevenue = Optional.ofNullable(orderRepository.getShopTotalRevenue(shopId)).orElse(BigDecimal.ZERO);
        BigDecimal todayRevenue = Optional.ofNullable(orderRepository.getShopRevenueAfter(shopId, startOfToday)).orElse(BigDecimal.ZERO);

        long pendingOrders = orderRepository.countByShopIdAndStatus(shopId, OrderStatus.PENDING);
        long totalProducts = productRepository.countByShopId(shopId);

        // Order status distribution for this shop
        Map<String, Long> orderStatusDistribution = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            long count = orderRepository.countByShopIdAndStatus(shopId, status);
            if (count > 0) {
                orderStatusDistribution.put(status.name(), count);
            }
        }

        return DashboardResponse.builder()
                .totalRevenue(totalRevenue)
                .todayRevenue(todayRevenue)
                .pendingOrders(pendingOrders)
                .totalProducts(totalProducts)
                .orderStatusDistribution(orderStatusDistribution)
                .build();
    }
}
