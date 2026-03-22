package com.ecommerce.controller;

import com.ecommerce.dto.response.AnalyticsDashboardResponse;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "APIs for analytics and reporting")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get analytics dashboard data")
    public ResponseEntity<ApiResponse<AnalyticsDashboardResponse>> getDashboard(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        AnalyticsDashboardResponse dashboard = analyticsService.getDashboard(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.<AnalyticsDashboardResponse>builder()
                .success(true)
                .data(dashboard)
                .build());
    }

    @PostMapping("/events/page-view")
    @Operation(summary = "Track page view event")
    public ResponseEntity<ApiResponse<Void>> trackPageView(
            @RequestParam(required = false) UUID userId,
            @RequestParam String page,
            @RequestParam(required = false) String referrer,
            @RequestParam(required = false) String userAgent,
            @RequestParam(required = false) String ipAddress,
            @RequestParam(required = false) String sessionId) {
        analyticsService.trackPageView(userId, page, referrer, userAgent, ipAddress, sessionId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .build());
    }

    @PostMapping("/events/product-view")
    @Operation(summary = "Track product view event")
    public ResponseEntity<ApiResponse<Void>> trackProductView(
            @RequestParam(required = false) UUID userId,
            @RequestParam UUID productId,
            @RequestParam(required = false) String sessionId) {
        analyticsService.trackProductView(userId, productId, sessionId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .build());
    }

    @PostMapping("/events/add-to-cart")
    @Operation(summary = "Track add to cart event")
    public ResponseEntity<ApiResponse<Void>> trackAddToCart(
            @RequestParam(required = false) UUID userId,
            @RequestParam UUID productId,
            @RequestParam(required = false) String sessionId) {
        analyticsService.trackAddToCart(userId, productId, sessionId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .build());
    }

    @PostMapping("/events/checkout")
    @Operation(summary = "Track checkout event")
    public ResponseEntity<ApiResponse<Void>> trackCheckout(
            @RequestParam UUID userId,
            @RequestParam UUID orderId,
            @RequestParam(required = false) String sessionId) {
        analyticsService.trackCheckout(userId, orderId, sessionId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .build());
    }

    @PostMapping("/events/search")
    @Operation(summary = "Track search event")
    public ResponseEntity<ApiResponse<Void>> trackSearch(
            @RequestParam(required = false) UUID userId,
            @RequestParam String query,
            @RequestParam int resultsCount,
            @RequestParam(required = false) String sessionId) {
        analyticsService.trackSearch(userId, query, resultsCount, sessionId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .build());
    }

    @GetMapping("/products/{productId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Get product analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProductAnalytics(
            @PathVariable UUID productId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        Map<String, Object> analytics = analyticsService.getProductAnalytics(productId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(analytics)
                .build());
    }

    @GetMapping("/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get revenue analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRevenueAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "daily") String granularity) {
        Map<String, Object> analytics = analyticsService.getRevenueAnalytics(startDate, endDate, granularity);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(analytics)
                .build());
    }

    @GetMapping("/customers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get customer analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCustomerAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        Map<String, Object> analytics = analyticsService.getCustomerAnalytics(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(analytics)
                .build());
    }

    @GetMapping("/sales-funnel")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get sales funnel analytics")
    public ResponseEntity<ApiResponse<AnalyticsDashboardResponse.SalesFunnelResponse>> getSalesFunnel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(ApiResponse.<AnalyticsDashboardResponse.SalesFunnelResponse>builder()
                .success(true)
                .data(analyticsService.getSalesFunnel(startDate, endDate))
                .build());
    }

    @GetMapping("/top-products")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get top products by revenue or sales")
    public ResponseEntity<ApiResponse<Object>> getTopProducts(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "revenue") String sortBy,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.<Object>builder()
                .success(true)
                .data(analyticsService.getTopProducts(startDate, endDate, sortBy, limit))
                .build());
    }

    @GetMapping("/traffic-sources")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get traffic source analytics")
    public ResponseEntity<ApiResponse<Object>> getTrafficSources(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(ApiResponse.<Object>builder()
                .success(true)
                .data(analyticsService.getTrafficSources(startDate, endDate))
                .build());
    }

    @GetMapping("/geo")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get geographic analytics")
    public ResponseEntity<ApiResponse<Object>> getGeoAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(ApiResponse.<Object>builder()
                .success(true)
                .data(analyticsService.getGeoAnalytics(startDate, endDate))
                .build());
    }

    @PostMapping("/aggregate-daily")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Manually trigger daily analytics aggregation")
    public ResponseEntity<ApiResponse<Void>> aggregateDaily() {
        analyticsService.aggregateDailyAnalytics();
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Daily analytics aggregation triggered")
                .build());
    }

    @GetMapping("/shop/{shopId}")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    @Operation(summary = "Get shop-specific analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getShopAnalytics(
            @PathVariable UUID shopId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        Map<String, Object> analytics = analyticsService.getShopAnalytics(shopId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(analytics)
                .build());
    }

    @GetMapping("/realtime")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get real-time analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRealtimeAnalytics() {
        Map<String, Object> realtime = analyticsService.getRealtimeAnalytics();
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(realtime)
                .build());
    }
}
