package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateReviewRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ReviewResponse;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @CurrentUser UserPrincipal principal,
            @Valid @RequestBody CreateReviewRequest request) {
        ReviewResponse review = reviewService.createReview(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Review submitted", review));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal,
            @Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.updateReview(id, principal.getId(), request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal) {
        reviewService.deleteReview(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Review deleted", null));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getProductReviews(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            reviewService.getProductReviews(productId, PageRequest.of(page, size))));
    }

    @GetMapping("/product/{productId}/rating-distribution")
    public ResponseEntity<ApiResponse<Map<Integer, Long>>> getRatingDistribution(@PathVariable UUID productId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getProductRatingDistribution(productId)));
    }

    @GetMapping("/my-reviews")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getMyReviews(
            @CurrentUser UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            reviewService.getUserReviews(principal.getId(), PageRequest.of(page, size))));
    }

    @PostMapping("/{id}/helpful")
    public ResponseEntity<ApiResponse<Void>> markAsHelpful(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal) {
        reviewService.markReviewHelpful(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Marked as helpful", null));
    }

    @PostMapping("/{id}/reply")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ReviewResponse>> replyToReview(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal,
            @RequestParam String reply) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.replyToReview(id, principal.getId(), reply)));
    }

    // Admin
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getPendingReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            reviewService.getPendingReviews(PageRequest.of(page, size))));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> approveReview(@PathVariable UUID id) {
        reviewService.approveReview(id);
        return ResponseEntity.ok(ApiResponse.success("Review approved", null));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> rejectReview(@PathVariable UUID id) {
        reviewService.rejectReview(id);
        return ResponseEntity.ok(ApiResponse.success("Review rejected", null));
    }
}
