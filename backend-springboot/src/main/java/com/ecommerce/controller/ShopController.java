package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateShopRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ShopResponse;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.ShopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shops")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    @PostMapping
    public ResponseEntity<ApiResponse<ShopResponse>> createShop(
            @CurrentUser UserPrincipal principal,
            @Valid @RequestBody CreateShopRequest request) {
        ShopResponse shop = shopService.createShop(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Shop created", shop));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ShopResponse>> updateShop(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal,
            @Valid @RequestBody CreateShopRequest request) {
        return ResponseEntity.ok(ApiResponse.success(shopService.updateShop(id, principal.getId(), request)));
    }

    @GetMapping("/my-shop")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<ShopResponse>> getMyShop(@CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(shopService.getMyShop(principal.getId())));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<ShopResponse>> getShopBySlug(
            @PathVariable String slug,
            @CurrentUser UserPrincipal principal) {
        UUID currentUserId = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(shopService.getShopBySlug(slug, currentUserId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ShopResponse>> getShopById(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal) {
        UUID currentUserId = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(shopService.getShopById(id, currentUserId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ShopResponse>>> getAllShops(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(shopService.getAllShops(PageRequest.of(page, size))));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ShopResponse>>> searchShops(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(shopService.searchShops(keyword, PageRequest.of(page, size))));
    }

    @GetMapping("/top")
    public ResponseEntity<ApiResponse<List<ShopResponse>>> getTopShops(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(shopService.getTopShops(limit)));
    }

    @PostMapping("/{id}/follow")
    public ResponseEntity<ApiResponse<Void>> followShop(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal) {
        shopService.followShop(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Shop followed", null));
    }

    @DeleteMapping("/{id}/follow")
    public ResponseEntity<ApiResponse<Void>> unfollowShop(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal) {
        shopService.unfollowShop(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Shop unfollowed", null));
    }

    @GetMapping("/following")
    public ResponseEntity<ApiResponse<PageResponse<ShopResponse>>> getFollowedShops(
            @CurrentUser UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            shopService.getFollowedShops(principal.getId(), PageRequest.of(page, size))));
    }

    // Admin
    @PutMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> verifyShop(@PathVariable UUID id) {
        shopService.verifyShop(id);
        return ResponseEntity.ok(ApiResponse.success("Shop verified", null));
    }

    @PutMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> toggleShopStatus(@PathVariable UUID id) {
        shopService.toggleShopStatus(id);
        return ResponseEntity.ok(ApiResponse.success("Shop status toggled", null));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteShop(@PathVariable UUID id) {
        shopService.deleteShop(id);
        return ResponseEntity.ok(ApiResponse.success("Shop deleted", null));
    }
}
