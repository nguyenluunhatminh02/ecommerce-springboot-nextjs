package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.entity.AuditLog;
import com.ecommerce.entity.Banner;
import com.ecommerce.entity.InventoryLog;
import com.ecommerce.entity.Tag;
import com.ecommerce.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ==================== Audit Logs ====================

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAuditLogs(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            adminService.getAuditLogs(action, userId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/audit-logs/user/{userId}")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getUserAuditLogs(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            adminService.getUserAuditLogs(userId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    // ==================== Banners ====================

    @PostMapping("/banners")
    public ResponseEntity<ApiResponse<Banner>> createBanner(
            @RequestParam String title,
            @RequestParam String imageUrl,
            @RequestParam(required = false) String linkUrl,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer position,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Banner banner = adminService.createBanner(title, imageUrl, linkUrl, description, position, startDate, endDate);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Banner created", banner));
    }

    @PutMapping("/banners/{id}")
    public ResponseEntity<ApiResponse<Banner>> updateBanner(
            @PathVariable UUID id,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(required = false) String linkUrl,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer position) {
        return ResponseEntity.ok(ApiResponse.success(
            adminService.updateBanner(id, title, imageUrl, linkUrl, description, position)));
    }

    @GetMapping("/banners")
    public ResponseEntity<ApiResponse<List<Banner>>> getAllBanners() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllBanners()));
    }

    @GetMapping("/banners/active")
    public ResponseEntity<ApiResponse<List<Banner>>> getActiveBanners() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getActiveBanners()));
    }

    @PutMapping("/banners/{id}/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleBanner(@PathVariable UUID id) {
        adminService.toggleBanner(id);
        return ResponseEntity.ok(ApiResponse.success("Banner toggled", null));
    }

    @DeleteMapping("/banners/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBanner(@PathVariable UUID id) {
        adminService.deleteBanner(id);
        return ResponseEntity.ok(ApiResponse.success("Banner deleted", null));
    }

    // ==================== Tags ====================

    @PostMapping("/tags")
    public ResponseEntity<ApiResponse<Tag>> createTag(@RequestParam String name) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(adminService.createTag(name)));
    }

    @GetMapping("/tags")
    public ResponseEntity<ApiResponse<List<Tag>>> getAllTags() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllTags()));
    }

    @GetMapping("/tags/search")
    public ResponseEntity<ApiResponse<List<Tag>>> searchTags(@RequestParam(defaultValue = "") String keyword) {
        return ResponseEntity.ok(ApiResponse.success(adminService.searchTags(keyword)));
    }

    @DeleteMapping("/tags/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTag(@PathVariable UUID id) {
        adminService.deleteTag(id);
        return ResponseEntity.ok(ApiResponse.success("Tag deleted", null));
    }

    // ==================== Inventory Logs ====================

    @GetMapping("/inventory-logs")
    public ResponseEntity<ApiResponse<Page<InventoryLog>>> getInventoryLogs(
            @RequestParam(required = false) UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            adminService.getInventoryLogs(productId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/inventory-logs/product/{productId}")
    public ResponseEntity<ApiResponse<Page<InventoryLog>>> getProductInventoryLogs(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            adminService.getProductInventoryLogs(productId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    // ==================== System ====================

    @GetMapping("/system/stats")
    public ResponseEntity<ApiResponse<Object>> getSystemStats() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getSystemStats()));
    }
}
