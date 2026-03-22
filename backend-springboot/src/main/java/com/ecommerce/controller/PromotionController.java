package com.ecommerce.controller;

import com.ecommerce.dto.request.CreatePromotionRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.PromotionResponse;
import com.ecommerce.service.PromotionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
@Tag(name = "Promotions", description = "APIs for promotion management")
public class PromotionController {

    private final PromotionService promotionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Create a promotion")
    public ResponseEntity<ApiResponse<PromotionResponse>> createPromotion(
            @Valid @RequestBody CreatePromotionRequest request) {
        PromotionResponse promotion = promotionService.createPromotion(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<PromotionResponse>builder()
                        .success(true)
                        .message("Promotion created")
                        .data(promotion)
                        .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Update a promotion")
    public ResponseEntity<ApiResponse<PromotionResponse>> updatePromotion(
            @PathVariable Long id,
            @Valid @RequestBody CreatePromotionRequest request) {
        return ResponseEntity.ok(ApiResponse.<PromotionResponse>builder()
                .success(true)
                .data(promotionService.updatePromotion(id, request))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get promotion by ID")
    public ResponseEntity<ApiResponse<PromotionResponse>> getPromotion(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<PromotionResponse>builder()
                .success(true)
                .data(promotionService.getPromotion(id))
                .build());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all promotions with pagination")
    public ResponseEntity<PageResponse<PromotionResponse>> getAllPromotions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(promotionService.getAllPromotions(page, size));
    }

    @GetMapping("/active")
    @Operation(summary = "Get active promotions")
    public ResponseEntity<ApiResponse<List<PromotionResponse>>> getActivePromotions() {
        return ResponseEntity.ok(ApiResponse.<List<PromotionResponse>>builder()
                .success(true)
                .data(promotionService.getActivePromotions())
                .build());
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get promotions applicable to a product")
    public ResponseEntity<ApiResponse<List<PromotionResponse>>> getPromotionsForProduct(
            @PathVariable UUID productId) {
        return ResponseEntity.ok(ApiResponse.<List<PromotionResponse>>builder()
                .success(true)
                .data(promotionService.getPromotionsForProduct(productId))
                .build());
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get promotions applicable to a category")
    public ResponseEntity<ApiResponse<List<PromotionResponse>>> getPromotionsForCategory(
            @PathVariable UUID categoryId) {
        return ResponseEntity.ok(ApiResponse.<List<PromotionResponse>>builder()
                .success(true)
                .data(promotionService.getPromotionsForCategory(categoryId))
                .build());
    }

    @PostMapping("/{id}/calculate")
    @Operation(summary = "Calculate discount for a promotion")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateDiscount(
            @PathVariable Long id,
            @RequestParam BigDecimal originalPrice) {
        BigDecimal discount = promotionService.calculateDiscount(id, originalPrice);
        return ResponseEntity.ok(ApiResponse.<BigDecimal>builder()
                .success(true)
                .data(discount)
                .build());
    }

    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle promotion active status")
    public ResponseEntity<ApiResponse<Void>> togglePromotion(@PathVariable Long id) {
        promotionService.togglePromotion(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Promotion status toggled")
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a promotion")
    public ResponseEntity<ApiResponse<Void>> deletePromotion(@PathVariable Long id) {
        promotionService.deletePromotion(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Promotion deleted")
                .build());
    }

    @PostMapping("/{id}/use")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Record promotion usage")
    public ResponseEntity<ApiResponse<Void>> usePromotion(@PathVariable Long id) {
        promotionService.usePromotion(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Promotion applied")
                .build());
    }

    @GetMapping("/{id}/validate")
    @Operation(summary = "Validate if promotion is applicable")
    public ResponseEntity<ApiResponse<Boolean>> validatePromotion(
            @PathVariable Long id,
            @RequestParam BigDecimal cartTotal) {
        boolean valid = promotionService.validatePromotion(id, cartTotal);
        return ResponseEntity.ok(ApiResponse.<Boolean>builder()
                .success(true)
                .data(valid)
                .build());
    }
}
