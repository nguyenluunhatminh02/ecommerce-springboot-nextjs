package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateFlashSaleRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.FlashSaleResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.service.FlashSaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import java.util.List;

@RestController
@RequestMapping("/api/v1/flash-sales")
@RequiredArgsConstructor
@Tag(name = "Flash Sales", description = "APIs for flash sale management")
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Create a new flash sale")
    public ResponseEntity<ApiResponse<FlashSaleResponse>> createFlashSale(
            @Valid @RequestBody CreateFlashSaleRequest request) {
        FlashSaleResponse flashSale = flashSaleService.createFlashSale(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<FlashSaleResponse>builder()
                        .success(true)
                        .message("Flash sale created successfully")
                        .data(flashSale)
                        .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Update a flash sale")
    public ResponseEntity<ApiResponse<FlashSaleResponse>> updateFlashSale(
            @PathVariable Long id,
            @Valid @RequestBody CreateFlashSaleRequest request) {
        return ResponseEntity.ok(ApiResponse.<FlashSaleResponse>builder()
                .success(true)
                .message("Flash sale updated")
                .data(flashSaleService.updateFlashSale(id, request))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get flash sale by ID")
    public ResponseEntity<ApiResponse<FlashSaleResponse>> getFlashSale(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<FlashSaleResponse>builder()
                .success(true)
                .data(flashSaleService.getFlashSale(id))
                .build());
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get flash sale by slug")
    public ResponseEntity<ApiResponse<FlashSaleResponse>> getFlashSaleBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.<FlashSaleResponse>builder()
                .success(true)
                .data(flashSaleService.getFlashSaleBySlug(slug))
                .build());
    }

    @GetMapping
    @Operation(summary = "Get all flash sales with pagination")
    public ResponseEntity<PageResponse<FlashSaleResponse>> getAllFlashSales(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(flashSaleService.getAllFlashSales(page, size, status));
    }

    @GetMapping("/active")
    @Operation(summary = "Get currently active flash sales")
    public ResponseEntity<ApiResponse<List<FlashSaleResponse>>> getActiveFlashSales() {
        return ResponseEntity.ok(ApiResponse.<List<FlashSaleResponse>>builder()
                .success(true)
                .data(flashSaleService.getActiveFlashSales())
                .build());
    }

    @GetMapping("/upcoming")
    @Operation(summary = "Get upcoming flash sales")
    public ResponseEntity<ApiResponse<List<FlashSaleResponse>>> getUpcomingFlashSales() {
        return ResponseEntity.ok(ApiResponse.<List<FlashSaleResponse>>builder()
                .success(true)
                .data(flashSaleService.getUpcomingFlashSales())
                .build());
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cancel a flash sale")
    public ResponseEntity<ApiResponse<Void>> cancelFlashSale(@PathVariable Long id) {
        flashSaleService.cancelFlashSale(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Flash sale cancelled")
                .build());
    }

    @PostMapping("/{flashSaleId}/purchase")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Purchase a flash sale item")
    public ResponseEntity<ApiResponse<Boolean>> purchaseFlashSaleItem(
            @PathVariable Long flashSaleId,
            @RequestParam UUID productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam UUID userId) {
        boolean result = flashSaleService.purchaseFlashSaleItem(flashSaleId, productId, userId, quantity);
        return ResponseEntity.ok(ApiResponse.<Boolean>builder()
                .success(true)
                .message("Flash sale item purchased")
                .data(result)
                .build());
    }
}
