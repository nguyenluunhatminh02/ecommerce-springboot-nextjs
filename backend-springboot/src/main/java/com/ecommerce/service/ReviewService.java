package com.ecommerce.service;

import com.ecommerce.dto.request.CreateReviewRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ReviewResponse;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReviewResponse createReview(UUID userId, CreateReviewRequest request) {
        Product product = productRepository.findByIdAndIsDeletedFalse(request.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));

        // Check if already reviewed
        if (reviewRepository.existsByProductIdAndUserIdAndIsDeletedFalse(request.getProductId(), userId)) {
            throw new BadRequestException("You have already reviewed this product");
        }

        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new BadRequestException("Rating must be between 1 and 5");
        }

        User user = userRepository.getReferenceById(userId);

        Review review = Review.builder()
            .user(user)
            .product(product)
            .rating(request.getRating())
            .title(request.getTitle())
            .comment(request.getComment())
            .isVerifiedPurchase(false)
            .isApproved(true) // Auto-approve for now
            .helpfulCount(0)
            .notHelpfulCount(0)
            .build();

        if (request.getImages() != null && !request.getImages().isEmpty()) {
            review.setImages(request.getImages());
        }

        review = reviewRepository.save(review);

        // Update product average rating
        updateProductRating(product.getId());

        log.info("Review created for product: {} by user: {}", product.getName(), userId);
        return mapToResponse(review);
    }

    @Transactional
    public ReviewResponse updateReview(UUID reviewId, UUID userId, CreateReviewRequest request) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new BadRequestException("You can only update your own reviews");
        }

        if (request.getRating() != null) review.setRating(request.getRating());
        if (request.getTitle() != null) review.setTitle(request.getTitle());
        if (request.getComment() != null) review.setComment(request.getComment());
        if (request.getImages() != null) review.setImages(request.getImages());

        review = reviewRepository.save(review);
        updateProductRating(review.getProduct().getId());

        return mapToResponse(review);
    }

    @Transactional
    public void deleteReview(UUID reviewId, UUID userId) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new BadRequestException("You can only delete your own reviews");
        }

        UUID productId = review.getProduct().getId();
        reviewRepository.delete(review);
        updateProductRating(productId);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getProductReviews(UUID productId, Pageable pageable) {
        Page<Review> page = reviewRepository
            .findByProductIdAndIsApprovedTrueAndIsDeletedFalseOrderByCreatedAtDesc(productId, pageable);
        return mapToPageResponse(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getUserReviews(UUID userId, Pageable pageable) {
        Page<Review> page = reviewRepository
            .findByUserIdAndIsDeletedFalseOrderByCreatedAtDesc(userId, pageable);
        return mapToPageResponse(page);
    }

    @Transactional(readOnly = true)
    public Map<Integer, Long> getProductRatingDistribution(UUID productId) {
        List<Object[]> distribution = reviewRepository.getRatingDistribution(productId);
        Map<Integer, Long> result = new java.util.LinkedHashMap<>();
        for (int i = 5; i >= 1; i--) {
            result.put(i, 0L);
        }
        for (Object[] row : distribution) {
            result.put((Integer) row[0], (Long) row[1]);
        }
        return result;
    }

    @Transactional
    public void markReviewHelpful(UUID reviewId, UUID userId) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
        review.setHelpfulCount(review.getHelpfulCount() + 1);
        reviewRepository.save(review);
    }

    @Transactional
    public ReviewResponse replyToReview(UUID reviewId, UUID shopUserId, String replyText) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        // Verify that the shop owner is replying
        if (!review.getProduct().getShop().getUser().getId().equals(shopUserId)) {
            throw new BadRequestException("Only the shop owner can reply to reviews");
        }

        User shopUser = userRepository.getReferenceById(shopUserId);

        ReviewReply reply = ReviewReply.builder()
            .review(review)
            .user(shopUser)
            .comment(replyText)
            .build();

        review.getReplies().add(reply);
        review = reviewRepository.save(review);

        return mapToResponse(review);
    }

    // Admin
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getPendingReviews(Pageable pageable) {
        Page<Review> page = reviewRepository.findByIsApprovedFalseAndIsDeletedFalse(pageable);
        return mapToPageResponse(page);
    }

    @Transactional
    public void approveReview(UUID reviewId) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
        review.setIsApproved(true);
        reviewRepository.save(review);
        updateProductRating(review.getProduct().getId());
    }

    @Transactional
    public void rejectReview(UUID reviewId) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
        review.setIsApproved(false);
        reviewRepository.save(review);
    }

    private void updateProductRating(UUID productId) {
        BigDecimal avgRating = reviewRepository.getAverageRating(productId);
        int totalReviews = reviewRepository.countApprovedReviews(productId);

        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setAverageRating(avgRating != null ?
                avgRating.setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            product.setTotalReviews(totalReviews);
            productRepository.save(product);
        }
    }

    private ReviewResponse mapToResponse(Review review) {
        List<ReviewResponse.ReplyResponse> replyResponses = review.getReplies() != null ?
            review.getReplies().stream()
                .map(reply -> ReviewResponse.ReplyResponse.builder()
                    .id(reply.getId())
                    .userName(reply.getUser().getFullName())
                    .build())
                .toList()
            : List.of();

        return ReviewResponse.builder()
            .id(review.getId())
            .productId(review.getProduct().getId())
            .userId(review.getUser().getId())
            .userName(review.getUser().getFullName())
            .userAvatar(review.getUser().getAvatarUrl())
            .rating(review.getRating())
            .title(review.getTitle())
            .comment(review.getComment())
            .isVerifiedPurchase(review.getIsVerifiedPurchase())
            .helpfulCount(review.getHelpfulCount())
            .notHelpfulCount(review.getNotHelpfulCount())
            .images(review.getImages())
            .sellerReply(review.getSellerReply())
            .sellerReplyAt(review.getSellerReplyAt())
            .replies(replyResponses)
            .createdAt(review.getCreatedAt())
            .build();
    }

    private PageResponse<ReviewResponse> mapToPageResponse(Page<Review> page) {
        return PageResponse.<ReviewResponse>builder()
            .content(page.getContent().stream().map(this::mapToResponse).toList())
            .page(page.getNumber())
            .size(page.getSize())
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .first(page.isFirst())
            .last(page.isLast())
            .hasNext(page.hasNext())
            .hasPrevious(page.hasPrevious())
            .build();
    }
}
