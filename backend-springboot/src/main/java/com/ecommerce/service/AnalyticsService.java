package com.ecommerce.service;
import java.util.UUID;

import com.ecommerce.dto.response.AnalyticsDashboardResponse;
import com.ecommerce.entity.AnalyticsEvent;
import com.ecommerce.entity.DailyAnalytics;
import com.ecommerce.repository.AnalyticsEventRepository;
import com.ecommerce.repository.DailyAnalyticsRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final AnalyticsEventRepository analyticsEventRepository;
    private final DailyAnalyticsRepository dailyAnalyticsRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    // ======================== DASHBOARD ========================

    @Transactional(readOnly = true)
    public AnalyticsDashboardResponse getDashboard(LocalDateTime startDate, LocalDateTime endDate) {
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.toLocalDate();

        List<DailyAnalytics> dailyData = dailyAnalyticsRepository.findAllByAnalyticsDateBetween(start, end);

        // Aggregate totals from daily analytics
        BigDecimal totalRevenue = dailyData.stream()
            .map(DailyAnalytics::getTotalRevenue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalOrders = dailyData.stream()
            .mapToLong(DailyAnalytics::getTotalOrders)
            .sum();

        long totalPageViews = dailyData.stream()
            .mapToLong(DailyAnalytics::getPageViews)
            .sum();

        long uniqueVisitors = dailyData.stream()
            .mapToLong(DailyAnalytics::getUniqueVisitors)
            .sum();

        BigDecimal avgOrderValue = totalOrders > 0
            ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        // Revenue chart
        List<AnalyticsDashboardResponse.RevenueDataPoint> revenueChart = dailyData.stream()
            .map(da -> AnalyticsDashboardResponse.RevenueDataPoint.builder()
                .date(da.getAnalyticsDate().toString())
                .revenue(da.getTotalRevenue())
                .orders(da.getTotalOrders().intValue())
                .averageOrderValue(da.getAverageOrderValue())
                .build())
            .collect(Collectors.toList());

        // Traffic sources from events
        List<Object[]> trafficData = analyticsEventRepository.getTrafficSources(start, end);
        List<AnalyticsDashboardResponse.TrafficSourceResponse> trafficSources = trafficData.stream()
            .map(row -> AnalyticsDashboardResponse.TrafficSourceResponse.builder()
                .source(row[0] != null ? row[0].toString() : "Direct")
                .visits(((Number) row[1]).intValue())
                .build())
            .collect(Collectors.toList());

        // Top viewed products
        List<Object[]> topViewed = analyticsEventRepository.getTopViewedProducts(start, end, PageRequest.of(0, 10));
        List<AnalyticsDashboardResponse.TopProductResponse> topProducts = topViewed.stream()
            .map(row -> AnalyticsDashboardResponse.TopProductResponse.builder()
                .productId((UUID) row[0])
                .viewCount(((Number) row[1]).intValue())
                .build())
            .collect(Collectors.toList());

        // Geo data from events
        List<Object[]> geoData = analyticsEventRepository.getTopCountries(start, end, PageRequest.of(0, 10));
        List<AnalyticsDashboardResponse.GeoDataResponse> geoResponses = geoData.stream()
            .map(row -> AnalyticsDashboardResponse.GeoDataResponse.builder()
                .country(row[0] != null ? row[0].toString() : "Unknown")
                .orders(((Number) row[1]).intValue())
                .build())
            .collect(Collectors.toList());

        // Sales funnel
        AnalyticsDashboardResponse.SalesFunnelResponse salesFunnel = buildSalesFunnel(start, end);

        return AnalyticsDashboardResponse.builder()
            .totalRevenue(totalRevenue)
            .totalOrders(totalOrders > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) totalOrders)
            .averageOrderValue(avgOrderValue)
            .totalPageViews((int) totalPageViews)
            .uniqueVisitors((int) uniqueVisitors)
            .revenueChart(revenueChart)
            .topProducts(topProducts)
            .trafficSources(trafficSources)
            .geoData(geoResponses)
            .salesFunnel(salesFunnel)
            .topCategories(Collections.emptyList())
            .topBrands(Collections.emptyList())
            .ordersChart(Collections.emptyList())
            .recentActivities(Collections.emptyList())
            .customerSegments(Collections.emptyList())
            .build();
    }

    // ======================== EVENT TRACKING ========================

    @Async
    @Transactional
    public void trackPageView(UUID userId, String page, String referrer, String userAgent, String ipAddress, String sessionId) {
        AnalyticsEvent event = AnalyticsEvent.builder()
            .eventType(AnalyticsEvent.EventType.PAGE_VIEW)
            .pageUrl(page)
            .referrerUrl(referrer)
            .ipAddress(ipAddress)
            .sessionId(sessionId)
            .eventDate(LocalDate.now())
            .build();

        if (userAgent != null) {
            event.setDeviceType(detectDeviceType(userAgent));
            event.setBrowser(detectBrowser(userAgent));
        }
        if (referrer != null) {
            event.setSource(detectSource(referrer));
        }

        analyticsEventRepository.save(event);
    }

    @Async
    @Transactional
    public void trackProductView(UUID userId, UUID productId, String sessionId) {
        AnalyticsEvent event = AnalyticsEvent.builder()
            .eventType(AnalyticsEvent.EventType.PRODUCT_VIEW)
            .productId(productId)
            .sessionId(sessionId)
            .eventDate(LocalDate.now())
            .build();
        analyticsEventRepository.save(event);
    }

    @Async
    @Transactional
    public void trackAddToCart(UUID userId, UUID productId, String sessionId) {
        AnalyticsEvent event = AnalyticsEvent.builder()
            .eventType(AnalyticsEvent.EventType.ADD_TO_CART)
            .productId(productId)
            .sessionId(sessionId)
            .eventDate(LocalDate.now())
            .build();
        analyticsEventRepository.save(event);
    }

    @Async
    @Transactional
    public void trackCheckout(UUID userId, UUID orderId, String sessionId) {
        AnalyticsEvent event = AnalyticsEvent.builder()
            .eventType(AnalyticsEvent.EventType.PURCHASE)
            .orderId(orderId)
            .sessionId(sessionId)
            .eventDate(LocalDate.now())
            .build();
        analyticsEventRepository.save(event);
    }

    @Async
    @Transactional
    public void trackSearch(UUID userId, String query, int resultsCount, String sessionId) {
        AnalyticsEvent event = AnalyticsEvent.builder()
            .eventType(AnalyticsEvent.EventType.SEARCH)
            .searchQuery(query)
            .quantity(resultsCount)
            .sessionId(sessionId)
            .eventDate(LocalDate.now())
            .build();
        analyticsEventRepository.save(event);
    }

    // ======================== PRODUCT ANALYTICS ========================

    @Transactional(readOnly = true)
    public Map<String, Object> getProductAnalytics(UUID productId, LocalDateTime startDate, LocalDateTime endDate) {
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.toLocalDate();

        Map<String, Object> analytics = new LinkedHashMap<>();

        // Get event trends for this product
        List<Object[]> viewTrend = analyticsEventRepository.getEventTrend(
            AnalyticsEvent.EventType.PRODUCT_VIEW, start, end);

        analytics.put("productId", productId);
        analytics.put("viewTrend", viewTrend.stream()
            .map(row -> Map.of("date", row[0].toString(), "count", ((Number) row[1]).longValue()))
            .collect(Collectors.toList()));

        return analytics;
    }

    // ======================== REVENUE ANALYTICS ========================

    @Transactional(readOnly = true)
    public Map<String, Object> getRevenueAnalytics(LocalDateTime startDate, LocalDateTime endDate, String granularity) {
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.toLocalDate();

        List<DailyAnalytics> dailyData = dailyAnalyticsRepository.findAllByAnalyticsDateBetween(start, end);

        Map<String, Object> analytics = new LinkedHashMap<>();
        analytics.put("granularity", granularity);

        List<Map<String, Object>> revenueData = dailyData.stream()
            .map(da -> {
                Map<String, Object> point = new LinkedHashMap<>();
                point.put("date", da.getAnalyticsDate().toString());
                point.put("revenue", da.getTotalRevenue());
                point.put("orders", da.getTotalOrders());
                point.put("averageOrderValue", da.getAverageOrderValue());
                point.put("profit", da.getTotalProfit());
                return point;
            })
            .collect(Collectors.toList());

        BigDecimal totalRevenue = dailyData.stream()
            .map(DailyAnalytics::getTotalRevenue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        analytics.put("revenueData", revenueData);
        analytics.put("totalRevenue", totalRevenue);
        analytics.put("totalOrders", dailyData.stream().mapToLong(DailyAnalytics::getTotalOrders).sum());

        return analytics;
    }

    // ======================== CUSTOMER ANALYTICS ========================

    @Transactional(readOnly = true)
    public Map<String, Object> getCustomerAnalytics(LocalDateTime startDate, LocalDateTime endDate) {
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.toLocalDate();

        List<DailyAnalytics> dailyData = dailyAnalyticsRepository.findAllByAnalyticsDateBetween(start, end);

        long newCustomers = dailyData.stream().mapToLong(DailyAnalytics::getNewCustomers).sum();
        long returningCustomers = dailyData.stream().mapToLong(DailyAnalytics::getReturningCustomers).sum();
        long totalCustomers = newCustomers + returningCustomers;

        Map<String, Object> analytics = new LinkedHashMap<>();
        analytics.put("totalCustomers", totalCustomers);
        analytics.put("newCustomers", newCustomers);
        analytics.put("returningCustomers", returningCustomers);
        analytics.put("newCustomerPercentage", totalCustomers > 0
            ? (double) newCustomers / totalCustomers * 100 : 0);

        List<Map<String, Object>> trend = dailyData.stream()
            .map(da -> {
                Map<String, Object> point = new LinkedHashMap<>();
                point.put("date", da.getAnalyticsDate().toString());
                point.put("newCustomers", da.getNewCustomers());
                point.put("returningCustomers", da.getReturningCustomers());
                return point;
            })
            .collect(Collectors.toList());

        analytics.put("trend", trend);
        return analytics;
    }

    // ======================== SALES FUNNEL ========================

    @Transactional(readOnly = true)
    public AnalyticsDashboardResponse.SalesFunnelResponse getSalesFunnel(LocalDateTime startDate, LocalDateTime endDate) {
        return buildSalesFunnel(startDate.toLocalDate(), endDate.toLocalDate());
    }

    private AnalyticsDashboardResponse.SalesFunnelResponse buildSalesFunnel(LocalDate start, LocalDate end) {
        List<Object[]> eventCounts = analyticsEventRepository.getEventCountsByType(start, end);
        Map<String, Long> countMap = new HashMap<>();
        for (Object[] row : eventCounts) {
            if (row[0] != null) {
                countMap.put(row[0].toString(), ((Number) row[1]).longValue());
            }
        }

        int visitors = countMap.getOrDefault("PAGE_VIEW", 0L).intValue();
        int productViews = countMap.getOrDefault("PRODUCT_VIEW", 0L).intValue();
        int addedToCart = countMap.getOrDefault("ADD_TO_CART", 0L).intValue();
        int checkoutStarted = countMap.getOrDefault("BEGIN_CHECKOUT", 0L).intValue();
        int orderCompleted = countMap.getOrDefault("PURCHASE", 0L).intValue();

        return AnalyticsDashboardResponse.SalesFunnelResponse.builder()
            .totalVisitors(visitors)
            .productViews(productViews)
            .addedToCart(addedToCart)
            .checkoutStarted(checkoutStarted)
            .orderCompleted(orderCompleted)
            .viewToCartRate(productViews > 0 ? (double) addedToCart / productViews * 100 : 0)
            .cartToCheckoutRate(addedToCart > 0 ? (double) checkoutStarted / addedToCart * 100 : 0)
            .checkoutToOrderRate(checkoutStarted > 0 ? (double) orderCompleted / checkoutStarted * 100 : 0)
            .overallConversionRate(visitors > 0 ? (double) orderCompleted / visitors * 100 : 0)
            .build();
    }

    // ======================== TOP PRODUCTS ========================

    @Transactional(readOnly = true)
    public Object getTopProducts(LocalDateTime startDate, LocalDateTime endDate, String sortBy, int limit) {
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.toLocalDate();

        List<Object[]> topViewed = analyticsEventRepository.getTopViewedProducts(start, end, PageRequest.of(0, limit));

        return topViewed.stream()
            .map(row -> {
                Map<String, Object> product = new LinkedHashMap<>();
                product.put("productId", row[0]);
                product.put("viewCount", ((Number) row[1]).longValue());
                return product;
            })
            .collect(Collectors.toList());
    }

    // ======================== TRAFFIC SOURCES ========================

    @Transactional(readOnly = true)
    public Object getTrafficSources(LocalDateTime startDate, LocalDateTime endDate) {
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.toLocalDate();

        List<Object[]> sources = analyticsEventRepository.getTrafficSources(start, end);
        long totalVisits = sources.stream().mapToLong(row -> ((Number) row[1]).longValue()).sum();

        return sources.stream()
            .map(row -> {
                Map<String, Object> source = new LinkedHashMap<>();
                long visits = ((Number) row[1]).longValue();
                source.put("source", row[0] != null ? row[0].toString() : "Direct");
                source.put("visits", visits);
                source.put("percentage", totalVisits > 0 ? (double) visits / totalVisits * 100 : 0);
                return source;
            })
            .collect(Collectors.toList());
    }

    // ======================== GEO ANALYTICS ========================

    @Transactional(readOnly = true)
    public Object getGeoAnalytics(LocalDateTime startDate, LocalDateTime endDate) {
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.toLocalDate();

        List<Object[]> countries = analyticsEventRepository.getTopCountries(start, end, PageRequest.of(0, 20));

        return countries.stream()
            .map(row -> {
                Map<String, Object> geo = new LinkedHashMap<>();
                geo.put("country", row[0] != null ? row[0].toString() : "Unknown");
                geo.put("events", ((Number) row[1]).longValue());
                return geo;
            })
            .collect(Collectors.toList());
    }

    // ======================== DAILY AGGREGATION ========================

    @Transactional
    public void aggregateDailyAnalytics() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("Aggregating daily analytics for {}", yesterday);

        // Get event counts for yesterday
        List<Object[]> eventCounts = analyticsEventRepository.getEventCountsByType(yesterday, yesterday);
        Map<String, Long> countMap = new HashMap<>();
        for (Object[] row : eventCounts) {
            if (row[0] != null) {
                countMap.put(row[0].toString(), ((Number) row[1]).longValue());
            }
        }

        long uniqueVis = analyticsEventRepository.countUniqueVisitors(yesterday);

        // Get traffic sources
        List<Object[]> trafficSources = analyticsEventRepository.getTrafficSources(yesterday, yesterday);
        Map<String, Long> sourceMap = new HashMap<>();
        for (Object[] row : trafficSources) {
            String src = row[0] != null ? row[0].toString().toUpperCase() : "DIRECT";
            sourceMap.put(src, ((Number) row[1]).longValue());
        }

        // Get device breakdown
        List<Object[]> devices = analyticsEventRepository.getDeviceBreakdown(yesterday, yesterday);
        Map<String, Long> deviceMap = new HashMap<>();
        for (Object[] row : devices) {
            String dev = row[0] != null ? row[0].toString().toUpperCase() : "DESKTOP";
            deviceMap.put(dev, ((Number) row[1]).longValue());
        }

        // Create or update the global daily analytics (null shop = global)
        DailyAnalytics daily = DailyAnalytics.builder()
            .analyticsDate(yesterday)
            .totalVisitors(countMap.getOrDefault("PAGE_VIEW", 0L))
            .uniqueVisitors(uniqueVis)
            .pageViews(countMap.getOrDefault("PAGE_VIEW", 0L))
            .productViews(countMap.getOrDefault("PRODUCT_VIEW", 0L))
            .addToCarts(countMap.getOrDefault("ADD_TO_CART", 0L))
            .searchQueries(countMap.getOrDefault("SEARCH", 0L))
            .wishlistAdds(countMap.getOrDefault("WISHLIST_ADD", 0L))
            .totalOrders(countMap.getOrDefault("PURCHASE", 0L))
            .directTraffic(sourceMap.getOrDefault("DIRECT", 0L))
            .searchTraffic(sourceMap.getOrDefault("SEARCH", 0L))
            .socialTraffic(sourceMap.getOrDefault("SOCIAL", 0L))
            .emailTraffic(sourceMap.getOrDefault("EMAIL", 0L))
            .affiliateTraffic(sourceMap.getOrDefault("AFFILIATE", 0L))
            .desktopVisitors(deviceMap.getOrDefault("DESKTOP", 0L))
            .mobileVisitors(deviceMap.getOrDefault("MOBILE", 0L))
            .tabletVisitors(deviceMap.getOrDefault("TABLET", 0L))
            .totalRevenue(BigDecimal.ZERO)
            .totalCost(BigDecimal.ZERO)
            .totalProfit(BigDecimal.ZERO)
            .averageOrderValue(BigDecimal.ZERO)
            .refundAmount(BigDecimal.ZERO)
            .build();

        dailyAnalyticsRepository.save(daily);
        log.info("Daily analytics aggregated for {}", yesterday);
    }

    // ======================== SHOP ANALYTICS ========================

    @Transactional(readOnly = true)
    public Map<String, Object> getShopAnalytics(UUID shopId, LocalDateTime startDate, LocalDateTime endDate) {
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.toLocalDate();

        List<DailyAnalytics> shopDaily = dailyAnalyticsRepository
            .findByShopIdAndAnalyticsDateBetweenOrderByAnalyticsDateAsc(shopId, start, end);

        BigDecimal totalRevenue = dailyAnalyticsRepository.getTotalRevenueInPeriod(shopId, start, end);
        Long totalOrders = dailyAnalyticsRepository.getTotalOrdersInPeriod(shopId, start, end);
        Long totalVisitors = dailyAnalyticsRepository.getTotalUniqueVisitors(shopId, start, end);
        Double avgConversion = dailyAnalyticsRepository.getAverageConversionRate(shopId, start, end);

        Map<String, Object> analytics = new LinkedHashMap<>();
        analytics.put("shopId", shopId);
        analytics.put("totalRevenue", totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        analytics.put("totalOrders", totalOrders != null ? totalOrders : 0L);
        analytics.put("totalVisitors", totalVisitors != null ? totalVisitors : 0L);
        analytics.put("averageConversionRate", avgConversion != null ? avgConversion : 0.0);

        List<Map<String, Object>> dailyBreakdown = shopDaily.stream()
            .map(da -> {
                Map<String, Object> day = new LinkedHashMap<>();
                day.put("date", da.getAnalyticsDate().toString());
                day.put("revenue", da.getTotalRevenue());
                day.put("orders", da.getTotalOrders());
                day.put("visitors", da.getUniqueVisitors());
                return day;
            })
            .collect(Collectors.toList());

        analytics.put("dailyBreakdown", dailyBreakdown);
        return analytics;
    }

    // ======================== REALTIME ANALYTICS ========================

    @Transactional(readOnly = true)
    public Map<String, Object> getRealtimeAnalytics() {
        LocalDate today = LocalDate.now();

        long todayUniqueVisitors = analyticsEventRepository.countUniqueVisitors(today);

        List<Object[]> todayEvents = analyticsEventRepository.getEventCountsByType(today, today);
        Map<String, Long> countMap = new HashMap<>();
        for (Object[] row : todayEvents) {
            if (row[0] != null) {
                countMap.put(row[0].toString(), ((Number) row[1]).longValue());
            }
        }

        Map<String, Object> realtime = new LinkedHashMap<>();
        realtime.put("activeVisitors", todayUniqueVisitors);
        realtime.put("pageViewsToday", countMap.getOrDefault("PAGE_VIEW", 0L));
        realtime.put("productViewsToday", countMap.getOrDefault("PRODUCT_VIEW", 0L));
        realtime.put("addToCartsToday", countMap.getOrDefault("ADD_TO_CART", 0L));
        realtime.put("ordersToday", countMap.getOrDefault("PURCHASE", 0L));
        realtime.put("searchesToday", countMap.getOrDefault("SEARCH", 0L));

        // Top search queries today
        List<Object[]> topSearches = analyticsEventRepository.getTopSearchQueries(today, today, PageRequest.of(0, 10));
        realtime.put("topSearchQueries", topSearches.stream()
            .map(row -> Map.of("query", row[0].toString(), "count", ((Number) row[1]).longValue()))
            .collect(Collectors.toList()));

        return realtime;
    }

    // ======================== HELPER METHODS ========================

    private String detectDeviceType(String userAgent) {
        if (userAgent == null) return "DESKTOP";
        String ua = userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) return "MOBILE";
        if (ua.contains("tablet") || ua.contains("ipad")) return "TABLET";
        return "DESKTOP";
    }

    private String detectBrowser(String userAgent) {
        if (userAgent == null) return "Unknown";
        String ua = userAgent.toLowerCase();
        if (ua.contains("chrome") && !ua.contains("edg")) return "Chrome";
        if (ua.contains("firefox")) return "Firefox";
        if (ua.contains("safari") && !ua.contains("chrome")) return "Safari";
        if (ua.contains("edg")) return "Edge";
        if (ua.contains("opera") || ua.contains("opr")) return "Opera";
        return "Other";
    }

    private String detectSource(String referrer) {
        if (referrer == null || referrer.isBlank()) return "DIRECT";
        String ref = referrer.toLowerCase();
        if (ref.contains("google") || ref.contains("bing") || ref.contains("yahoo")) return "SEARCH";
        if (ref.contains("facebook") || ref.contains("twitter") || ref.contains("instagram") || ref.contains("tiktok")) return "SOCIAL";
        if (ref.contains("mail") || ref.contains("email")) return "EMAIL";
        return "REFERRAL";
    }
}
