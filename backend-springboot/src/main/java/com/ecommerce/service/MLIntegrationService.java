package com.ecommerce.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.http.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class MLIntegrationService {

    private final RestTemplate restTemplate;

    @Value("${app.ml-service.url:http://localhost:8000}")
    private String mlServiceUrl;

    @Value("${app.ml-service.timeout:5000}")
    private int requestTimeout;

    // Circuit breaker state
    private enum CircuitState { CLOSED, OPEN, HALF_OPEN }
    private volatile CircuitState circuitState = CircuitState.CLOSED;
    private final AtomicInteger failureCount = new AtomicInteger(0);
    private final AtomicInteger halfOpenSuccessCount = new AtomicInteger(0);
    private final AtomicLong lastFailureTime = new AtomicLong(0);
    private static final int FAILURE_THRESHOLD = 5;
    private static final long RECOVERY_TIME_MS = 30_000;
    private static final int HALF_OPEN_SUCCESS_THRESHOLD = 3;

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getPersonalizedRecommendations(UUID userId, int limit) {
        if (!isCircuitClosed()) return Collections.emptyList();
        try {
            String url = mlServiceUrl + "/api/v1/recommendations/users/" + userId + "?limit=" + limit + "&algorithm=ensemble";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            onSuccess();
            if (response.getBody() != null && response.getBody().containsKey("recommendations")) {
                return (List<Map<String, Object>>) response.getBody().get("recommendations");
            }
            return Collections.emptyList();
        } catch (Exception e) {
            onFailure(e);
            return Collections.emptyList();
        }
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getSimilarProducts(UUID productId, int limit) {
        if (!isCircuitClosed()) return Collections.emptyList();
        try {
            String url = mlServiceUrl + "/api/v1/recommendations/products/" + productId + "/similar?limit=" + limit;
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            onSuccess();
            if (response.getBody() != null && response.getBody().containsKey("similar_products")) {
                return (List<Map<String, Object>>) response.getBody().get("similar_products");
            }
            return Collections.emptyList();
        } catch (Exception e) {
            onFailure(e);
            return Collections.emptyList();
        }
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getTrendingProducts(int limit, UUID categoryId) {
        if (!isCircuitClosed()) return Collections.emptyList();
        try {
            String url = mlServiceUrl + "/api/v1/recommendations/trending?limit=" + limit;
            if (categoryId != null) url += "&category_id=" + categoryId;
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            onSuccess();
            if (response.getBody() != null && response.getBody().containsKey("trending_products")) {
                return (List<Map<String, Object>>) response.getBody().get("trending_products");
            }
            return Collections.emptyList();
        } catch (Exception e) {
            onFailure(e);
            return Collections.emptyList();
        }
    }

    public Map<String, Object> getHealthStatus() {
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(mlServiceUrl + "/health", Map.class);
            return response.getBody() != null ? response.getBody() : Map.of("status", "unknown");
        } catch (Exception e) {
            return Map.of("status", "unavailable", "error", e.getMessage());
        }
    }

    public Map<String, Object> getCircuitBreakerStatus() {
        return Map.of(
            "state", circuitState.name(),
            "failureCount", failureCount.get(),
            "halfOpenSuccessCount", halfOpenSuccessCount.get(),
            "lastFailureTime", lastFailureTime.get()
        );
    }

    private boolean isCircuitClosed() {
        if (circuitState == CircuitState.CLOSED) return true;
        if (circuitState == CircuitState.OPEN) {
            if (System.currentTimeMillis() - lastFailureTime.get() > RECOVERY_TIME_MS) {
                circuitState = CircuitState.HALF_OPEN;
                halfOpenSuccessCount.set(0);
                log.info("ML circuit breaker transitioning to HALF_OPEN");
                return true;
            }
            return false;
        }
        return true; // HALF_OPEN allows requests
    }

    private void onSuccess() {
        if (circuitState == CircuitState.HALF_OPEN) {
            if (halfOpenSuccessCount.incrementAndGet() >= HALF_OPEN_SUCCESS_THRESHOLD) {
                circuitState = CircuitState.CLOSED;
                failureCount.set(0);
                log.info("ML circuit breaker CLOSED (recovered)");
            }
        } else {
            failureCount.set(0);
        }
    }

    private void onFailure(Exception e) {
        lastFailureTime.set(System.currentTimeMillis());
        int failures = failureCount.incrementAndGet();
        log.warn("ML service call failed ({}/{}): {}", failures, FAILURE_THRESHOLD, e.getMessage());
        if (failures >= FAILURE_THRESHOLD && circuitState != CircuitState.OPEN) {
            circuitState = CircuitState.OPEN;
            log.error("ML circuit breaker OPEN after {} failures", failures);
        }
    }
}
