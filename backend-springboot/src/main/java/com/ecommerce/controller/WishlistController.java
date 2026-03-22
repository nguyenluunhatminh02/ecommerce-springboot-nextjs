package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.WishlistResponse;
import com.ecommerce.entity.Wishlist;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> addToWishlist(
            @CurrentUser UserPrincipal principal,
            @PathVariable UUID productId) {
        wishlistService.addToWishlist(principal.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Added to wishlist", null));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFromWishlist(
            @CurrentUser UserPrincipal principal,
            @PathVariable UUID productId) {
        wishlistService.removeFromWishlist(principal.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Removed from wishlist", null));
    }

    @PostMapping("/{productId}/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleWishlist(
            @CurrentUser UserPrincipal principal,
            @PathVariable UUID productId) {
        wishlistService.toggleWishlist(principal.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Wishlist toggled", null));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<WishlistResponse>>> getWishlist(
            @CurrentUser UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Wishlist> wishlists = wishlistService.getUserWishlist(principal.getId(), PageRequest.of(page, size));
        Page<WishlistResponse> response = wishlists.map(w -> {
            String imageUrl = null;
            try {
                var images = w.getProduct().getImages();
                if (images != null && !images.isEmpty()) {
                    imageUrl = images.stream()
                            .filter(img -> Boolean.TRUE.equals(img.getIsPrimary()))
                            .findFirst()
                            .map(img -> img.getUrl())
                            .orElse(images.iterator().next().getUrl());
                }
            } catch (Exception e) {
                // Lazy loading issue - ignore
            }
            return WishlistResponse.builder()
                .id(w.getId())
                .productId(w.getProduct().getId())
                .productName(w.getProduct().getName())
                .productSlug(w.getProduct().getSlug())
                .productImage(imageUrl)
                .price(w.getProduct().getPrice())
                .compareAtPrice(w.getProduct().getCompareAtPrice())
                .averageRating(w.getProduct().getAverageRating())
                .totalReviews(w.getProduct().getTotalReviews())
                .status(w.getProduct().getStatus() != null ? w.getProduct().getStatus().name() : null)
                .addedAt(w.getCreatedAt())
                .build();
        });
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<ApiResponse<Boolean>> isInWishlist(
            @CurrentUser UserPrincipal principal,
            @PathVariable UUID productId) {
        return ResponseEntity.ok(ApiResponse.success(
            wishlistService.isInWishlist(principal.getId(), productId)));
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> getWishlistCount(@CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(wishlistService.getWishlistCount(principal.getId())));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearWishlist(@CurrentUser UserPrincipal principal) {
        wishlistService.clearWishlist(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Wishlist cleared", null));
    }
}
