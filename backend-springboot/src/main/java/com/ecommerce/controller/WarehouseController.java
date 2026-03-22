package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateWarehouseRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.WarehouseResponse;
import com.ecommerce.entity.WarehouseStock;
import com.ecommerce.service.WarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
@Tag(name = "Warehouse Management", description = "APIs for warehouse and inventory management")
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new warehouse")
    public ResponseEntity<ApiResponse<WarehouseResponse>> createWarehouse(
            @Valid @RequestBody CreateWarehouseRequest request) {
        WarehouseResponse warehouse = warehouseService.createWarehouse(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<WarehouseResponse>builder()
                        .success(true)
                        .message("Warehouse created successfully")
                        .data(warehouse)
                        .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a warehouse")
    public ResponseEntity<ApiResponse<WarehouseResponse>> updateWarehouse(
            @PathVariable Long id,
            @Valid @RequestBody CreateWarehouseRequest request) {
        WarehouseResponse warehouse = warehouseService.updateWarehouse(id, request);
        return ResponseEntity.ok(ApiResponse.<WarehouseResponse>builder()
                .success(true)
                .message("Warehouse updated successfully")
                .data(warehouse)
                .build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get warehouse by ID")
    public ResponseEntity<ApiResponse<WarehouseResponse>> getWarehouse(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<WarehouseResponse>builder()
                .success(true)
                .data(warehouseService.getWarehouse(id))
                .build());
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get warehouse by code")
    public ResponseEntity<ApiResponse<WarehouseResponse>> getWarehouseByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.<WarehouseResponse>builder()
                .success(true)
                .data(warehouseService.getWarehouseByCode(code))
                .build());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all warehouses with pagination")
    public ResponseEntity<PageResponse<WarehouseResponse>> getAllWarehouses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(warehouseService.getAllWarehouses(page, size, sortBy, direction));
    }

    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all active warehouses")
    public ResponseEntity<ApiResponse<List<WarehouseResponse>>> getActiveWarehouses() {
        return ResponseEntity.ok(ApiResponse.<List<WarehouseResponse>>builder()
                .success(true)
                .data(warehouseService.getActiveWarehouses())
                .build());
    }

    @GetMapping("/nearby")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get nearby warehouses")
    public ResponseEntity<ApiResponse<List<WarehouseResponse>>> getNearbyWarehouses(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "50") Double radiusKm) {
        return ResponseEntity.ok(ApiResponse.<List<WarehouseResponse>>builder()
                .success(true)
                .data(warehouseService.getNearbyWarehouses(latitude, longitude, radiusKm))
                .build());
    }

    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle warehouse active status")
    public ResponseEntity<ApiResponse<Void>> toggleWarehouseStatus(@PathVariable Long id) {
        warehouseService.toggleWarehouseStatus(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Warehouse status updated")
                .build());
    }

    @PatchMapping("/{id}/set-primary")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Set warehouse as primary")
    public ResponseEntity<ApiResponse<Void>> setPrimaryWarehouse(@PathVariable Long id) {
        warehouseService.setPrimaryWarehouse(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Primary warehouse updated")
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a warehouse")
    public ResponseEntity<ApiResponse<Void>> deleteWarehouse(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Warehouse deleted successfully")
                .build());
    }

    // Stock Management Endpoints
    @PostMapping("/{warehouseId}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update stock in warehouse")
    public ResponseEntity<ApiResponse<Void>> updateStock(
            @PathVariable Long warehouseId,
            @RequestParam UUID productId,
            @RequestParam(required = false) UUID variantId,
            @RequestParam Integer quantity) {
        warehouseService.updateStock(warehouseId, productId, variantId, quantity);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Stock updated successfully")
                .build());
    }

    @GetMapping("/stock/total")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get total stock for a product across all warehouses")
    public ResponseEntity<ApiResponse<Integer>> getTotalStock(@RequestParam UUID productId) {
        return ResponseEntity.ok(ApiResponse.<Integer>builder()
                .success(true)
                .data(warehouseService.getTotalStock(productId))
                .build());
    }

    @GetMapping("/{warehouseId}/stock/low")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get low stock items in a warehouse")
    public ResponseEntity<ApiResponse<List<WarehouseStock>>> getLowStockItems(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(ApiResponse.<List<WarehouseStock>>builder()
                .success(true)
                .data(warehouseService.getLowStockItems(warehouseId))
                .build());
    }

    @GetMapping("/stock/reorder")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get items needing reorder")
    public ResponseEntity<ApiResponse<List<WarehouseStock>>> getItemsNeedingReorder() {
        return ResponseEntity.ok(ApiResponse.<List<WarehouseStock>>builder()
                .success(true)
                .data(warehouseService.getItemsNeedingReorder())
                .build());
    }
}
