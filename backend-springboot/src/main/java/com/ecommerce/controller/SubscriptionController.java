package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateSubscriptionPlanRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.SubscriptionResponse;
import com.ecommerce.entity.SubscriptionPlan;
import com.ecommerce.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscriptions", description = "APIs for subscription plan management")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping("/plans")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a subscription plan")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPlan(
            @Valid @RequestBody CreateSubscriptionPlanRequest request) {
        SubscriptionPlan plan = subscriptionService.createPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("Subscription plan created")
                        .data(mapPlanToMap(plan))
                        .build());
    }

    @PutMapping("/plans/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a subscription plan")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updatePlan(
            @PathVariable Long id,
            @Valid @RequestBody CreateSubscriptionPlanRequest request) {
        SubscriptionPlan plan = subscriptionService.updatePlan(id, request);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(mapPlanToMap(plan))
                .build());
    }

    @GetMapping("/plans")
    @Operation(summary = "Get all active subscription plans")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllPlans() {
        List<Map<String, Object>> plans = subscriptionService.getAllPlans().stream()
                .map(this::mapPlanToMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
                .success(true)
                .data(plans)
                .build());
    }

    @GetMapping("/plans/{id}")
    @Operation(summary = "Get subscription plan by ID")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPlan(@PathVariable Long id) {
        SubscriptionPlan plan = subscriptionService.getPlan(id);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(mapPlanToMap(plan))
                .build());
    }

    @PostMapping("/subscribe")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Subscribe to a plan")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> subscribe(
            @RequestParam UUID userId,
            @RequestParam Long planId) {
        SubscriptionResponse subscription = subscriptionService.subscribe(userId, planId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<SubscriptionResponse>builder()
                        .success(true)
                        .message("Subscription activated")
                        .data(subscription)
                        .build());
    }

    @PatchMapping("/{subscriptionId}/cancel")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cancel a subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancel(
            @PathVariable Long subscriptionId,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(ApiResponse.<SubscriptionResponse>builder()
                .success(true)
                .message("Subscription cancelled")
                .data(subscriptionService.cancelSubscription(subscriptionId, reason))
                .build());
    }

    @PatchMapping("/{subscriptionId}/pause")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Pause a subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> pause(
            @PathVariable Long subscriptionId) {
        return ResponseEntity.ok(ApiResponse.<SubscriptionResponse>builder()
                .success(true)
                .message("Subscription paused")
                .data(subscriptionService.pauseSubscription(subscriptionId))
                .build());
    }

    @PatchMapping("/{subscriptionId}/resume")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Resume a paused subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> resume(
            @PathVariable Long subscriptionId) {
        return ResponseEntity.ok(ApiResponse.<SubscriptionResponse>builder()
                .success(true)
                .message("Subscription resumed")
                .data(subscriptionService.resumeSubscription(subscriptionId))
                .build());
    }

    @PatchMapping("/{subscriptionId}/change-plan")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Change subscription plan")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> changePlan(
            @PathVariable Long subscriptionId,
            @RequestParam Long newPlanId) {
        return ResponseEntity.ok(ApiResponse.<SubscriptionResponse>builder()
                .success(true)
                .message("Plan changed successfully")
                .data(subscriptionService.changePlan(subscriptionId, newPlanId))
                .build());
    }

    @GetMapping("/{subscriptionId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get subscription details")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getSubscription(
            @PathVariable Long subscriptionId) {
        return ResponseEntity.ok(ApiResponse.<SubscriptionResponse>builder()
                .success(true)
                .data(subscriptionService.getSubscription(subscriptionId))
                .build());
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user's subscriptions")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getMySubscriptions(
            @CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.<List<SubscriptionResponse>>builder()
                .success(true)
                .data(subscriptionService.getUserSubscriptions(principal.getId()))
                .build());
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user's subscriptions")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getUserSubscriptions(
            @PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.<List<SubscriptionResponse>>builder()
                .success(true)
                .data(subscriptionService.getUserSubscriptions(userId))
                .build());
    }

    @GetMapping("/user/{userId}/active")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user's active subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getActiveSubscription(
            @PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.<SubscriptionResponse>builder()
                .success(true)
                .data(subscriptionService.getActiveSubscription(userId))
                .build());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all subscriptions with pagination")
    public ResponseEntity<PageResponse<SubscriptionResponse>> getAllSubscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions(page, size, status));
    }

    @PostMapping("/renew")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SYSTEM')")
    @Operation(summary = "Manually trigger subscription renewals")
    public ResponseEntity<ApiResponse<Void>> triggerRenewals() {
        subscriptionService.processRenewals();
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Renewal process triggered")
                .build());
    }

    @GetMapping("/{subscriptionId}/invoices")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get subscription invoices")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getInvoices(
            @PathVariable Long subscriptionId) {
        return ResponseEntity.ok(ApiResponse.<SubscriptionResponse>builder()
                .success(true)
                .data(subscriptionService.getSubscriptionWithInvoices(subscriptionId))
                .build());
    }

    @DeleteMapping("/plans/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a subscription plan")
    public ResponseEntity<ApiResponse<Void>> deletePlan(@PathVariable Long id) {
        subscriptionService.deletePlan(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Plan deleted")
                .build());
    }

    private Map<String, Object> mapPlanToMap(SubscriptionPlan plan) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", plan.getId());
        map.put("name", plan.getName());
        map.put("slug", plan.getSlug());
        map.put("description", plan.getDescription());
        map.put("price", plan.getPrice());
        map.put("currency", plan.getCurrency());
        map.put("billingCycle", plan.getBillingCycle() != null ? plan.getBillingCycle().name() : null);
        map.put("trialDays", plan.getTrialDays());
        map.put("features", plan.getFeatures());
        map.put("isActive", plan.getIsActive());
        map.put("isFeatured", plan.getIsFeatured());
        map.put("sortOrder", plan.getSortOrder());
        map.put("maxProducts", plan.getMaxProducts());
        map.put("maxOrders", plan.getMaxOrders());
        map.put("commissionRate", plan.getCommissionRate());
        map.put("hasPrioritySupport", plan.getHasPrioritySupport());
        map.put("hasAnalytics", plan.getHasAnalytics());
        map.put("hasCustomDomain", plan.getHasCustomDomain());
        map.put("hasApiAccess", plan.getHasApiAccess());
        map.put("storageLimit", plan.getStorageLimit());
        map.put("createdAt", plan.getCreatedAt());
        map.put("updatedAt", plan.getUpdatedAt());
        return map;
    }
}
