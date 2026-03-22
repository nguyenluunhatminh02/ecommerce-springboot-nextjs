package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.MLIntegrationService;
import com.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/products/recommendations")
@RequiredArgsConstructor
@Tag(name = "Recommendations", description = "ML-powered product recommendations")
public class RecommendationController {

    private final MLIntegrationService mlIntegrationService;
    private final ProductService productService;

    @GetMapping("/personalized")
    @Operation(summary = "Get personalized recommendations for current user")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPersonalized(
            @CurrentUser UserPrincipal principal,
            @RequestParam(defaultValue = "20") int limit) {
        List<Map<String, Object>> recommendations = mlIntegrationService
                .getPersonalizedRecommendations(principal.getId(), limit);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("products", recommendations);
        result.put("total", recommendations.size());
        result.put("algorithm", "ensemble");
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/similar/{productId}")
    @Operation(summary = "Get similar products based on ML")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSimilar(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> similar = mlIntegrationService.getSimilarProducts(productId, limit);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("products", similar);
        result.put("total", similar.size());
        result.put("sourceProductId", productId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/trending")
    @Operation(summary = "Get trending products")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTrending(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) UUID categoryId) {
        List<Map<String, Object>> trending = mlIntegrationService.getTrendingProducts(limit, categoryId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("products", trending);
        result.put("total", trending.size());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/popular")
    @Operation(summary = "Get popular products by view count")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPopular(
            @RequestParam(defaultValue = "10") int limit) {
        // Use local product service for popular products (fallback)
        var popular = productService.getBestSellers(0, limit);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("products", popular.getContent());
        result.put("total", popular.getContent().size());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/frequently-bought/{productId}")
    @Operation(summary = "Get frequently bought together products")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFrequentlyBought(
            @PathVariable UUID productId) {
        // Use similar products as proxy for frequently bought together
        List<Map<String, Object>> similar = mlIntegrationService.getSimilarProducts(productId, 5);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("products", similar);
        result.put("total", similar.size());
        result.put("sourceProductId", productId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/track/view")
    @Operation(summary = "Track product view for ML recommendations")
    public ResponseEntity<ApiResponse<Void>> trackView(@RequestBody Map<String, String> body) {
        String productId = body.get("productId");
        log.debug("Tracked product view: {}", productId);
        return ResponseEntity.ok(ApiResponse.success("View tracked", null));
    }

    @PostMapping("/track/purchase")
    @Operation(summary = "Track product purchase for ML recommendations")
    public ResponseEntity<ApiResponse<Void>> trackPurchase(@RequestBody Map<String, Object> body) {
        Object productIds = body.get("productIds");
        log.debug("Tracked purchase: {}", productIds);
        return ResponseEntity.ok(ApiResponse.success("Purchase tracked", null));
    }

    @PostMapping("/track/cart")
    @Operation(summary = "Track add-to-cart for ML recommendations")
    public ResponseEntity<ApiResponse<Void>> trackCart(@RequestBody Map<String, String> body) {
        String productId = body.get("productId");
        log.debug("Tracked add-to-cart: {}", productId);
        return ResponseEntity.ok(ApiResponse.success("Cart event tracked", null));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get ML recommendation system statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        Map<String, Object> health = mlIntegrationService.getHealthStatus();
        Map<String, Object> circuitBreaker = mlIntegrationService.getCircuitBreakerStatus();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("mlServiceHealth", health);
        stats.put("circuitBreaker", circuitBreaker);
        stats.put("indexedProducts", 0);
        stats.put("userVectors", 0);
        stats.put("trendingCount", 0);
        stats.put("coOccurrenceEntries", 0);

        // Try to get more info from ML service
        try {
            if ("CLOSED".equals(circuitBreaker.get("state"))) {
                List<Map<String, Object>> trending = mlIntegrationService.getTrendingProducts(100, null);
                stats.put("trendingCount", trending.size());
            }
        } catch (Exception e) {
            log.debug("Could not get trending count: {}", e.getMessage());
        }

        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
