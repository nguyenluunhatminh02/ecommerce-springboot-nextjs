package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.enums.OrderStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAnalyticsController {

    @PersistenceContext
    private final EntityManager em;

    private LocalDateTime getStartDate(String period) {
        return switch (period) {
            case "7d" -> LocalDateTime.now().minusDays(7);
            case "90d" -> LocalDateTime.now().minusDays(90);
            case "1y" -> LocalDateTime.now().minusYears(1);
            default -> LocalDateTime.now().minusDays(30);
        };
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard(
            @RequestParam(defaultValue = "30d") String period) {
        LocalDateTime start = getStartDate(period);
        Map<String, Object> result = new LinkedHashMap<>();

        BigDecimal totalRevenue = getSingleResult("SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE o.createdAt >= :start", start, BigDecimal.class);
        Long totalOrders = getSingleResult("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :start", start, Long.class);
        result.put("totalRevenue", totalRevenue);
        result.put("totalOrders", totalOrders);
        result.put("totalVisits", 0);
        result.put("uniqueVisitors", 0);
        result.put("bounceRate", 0);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<Map<String, Object>>> revenue(
            @RequestParam(defaultValue = "30d") String period) {
        LocalDateTime start = getStartDate(period);
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay();
        Map<String, Object> result = new LinkedHashMap<>();

        BigDecimal totalRevenue = getSingleResult("SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE o.createdAt >= :start", start, BigDecimal.class);
        BigDecimal dailyRevenue = getSingleResult("SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE o.createdAt >= :start", today, BigDecimal.class);
        BigDecimal monthlyRevenue = getSingleResult("SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE o.createdAt >= :start", monthStart, BigDecimal.class);

        result.put("totalRevenue", totalRevenue);
        result.put("dailyRevenue", dailyRevenue);
        result.put("monthlyRevenue", monthlyRevenue);
        result.put("growth", 0);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<Map<String, Object>>> orders(
            @RequestParam(defaultValue = "30d") String period) {
        LocalDateTime start = getStartDate(period);
        Map<String, Object> result = new LinkedHashMap<>();

        Long total = getSingleResult("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :start", start, Long.class);
        Long pending = countByStatus(OrderStatus.PENDING, start);
        Long processing = countByStatus(OrderStatus.PROCESSING, start);
        Long delivered = countByStatus(OrderStatus.DELIVERED, start);
        Long cancelled = countByStatus(OrderStatus.CANCELLED, start);

        result.put("totalOrders", total);
        result.put("pending", pending);
        result.put("processing", processing);
        result.put("delivered", delivered);
        result.put("cancelled", cancelled);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<Map<String, Object>>> products(
            @RequestParam(defaultValue = "30d") String period) {
        Map<String, Object> result = new LinkedHashMap<>();

        Long total = em.createQuery("SELECT COUNT(p) FROM Product p WHERE p.isDeleted = false", Long.class).getSingleResult();

        @SuppressWarnings("unchecked")
        List<Object[]> topSelling = em.createQuery(
                "SELECT p.name, p.totalSold FROM Product p WHERE p.isDeleted = false ORDER BY p.totalSold DESC")
                .setMaxResults(10).getResultList();
        List<Map<String, Object>> topSellingList = new ArrayList<>();
        for (Object[] row : topSelling) {
            topSellingList.add(Map.of("name", row[0], "sold", row[1]));
        }

        @SuppressWarnings("unchecked")
        List<Object[]> topViewed = em.createQuery(
                "SELECT p.name, p.viewCount FROM Product p WHERE p.isDeleted = false ORDER BY p.viewCount DESC")
                .setMaxResults(10).getResultList();
        List<Map<String, Object>> topViewedList = new ArrayList<>();
        for (Object[] row : topViewed) {
            topViewedList.add(Map.of("name", row[0], "views", row[1]));
        }

        result.put("totalProducts", total);
        result.put("topSelling", topSellingList);
        result.put("topViewed", topViewedList);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Map<String, Object>>> users(
            @RequestParam(defaultValue = "30d") String period) {
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay();
        Map<String, Object> result = new LinkedHashMap<>();

        Long total = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.isDeleted = false", Long.class).getSingleResult();
        Long newToday = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :start", Long.class)
                .setParameter("start", today).getSingleResult();
        Long activeMonth = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.lastLoginAt >= :start", Long.class)
                .setParameter("start", monthStart).getSingleResult();

        result.put("totalUsers", total);
        result.put("newToday", newToday);
        result.put("activeMonth", activeMonth);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    private <T> T getSingleResult(String jpql, LocalDateTime start, Class<T> type) {
        return em.createQuery(jpql, type).setParameter("start", start).getSingleResult();
    }

    private Long countByStatus(OrderStatus status, LocalDateTime start) {
        return em.createQuery("SELECT COUNT(o) FROM Order o WHERE o.status = :status AND o.createdAt >= :start", Long.class)
                .setParameter("status", status).setParameter("start", start).getSingleResult();
    }
}
