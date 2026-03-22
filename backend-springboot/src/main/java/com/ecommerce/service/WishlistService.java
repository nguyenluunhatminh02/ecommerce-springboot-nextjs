package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public void addToWishlist(UUID userId, UUID productId) {
        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new BadRequestException("Product already in wishlist");
        }

        User user = userRepository.getReferenceById(userId);
        Product product = productRepository.getReferenceById(productId);

        Wishlist wishlist = Wishlist.builder()
            .user(user)
            .product(product)
            .build();

        wishlistRepository.save(wishlist);
        log.info("Product {} added to wishlist for user {}", productId, userId);
    }

    @Transactional
    public void removeFromWishlist(UUID userId, UUID productId) {
        Wishlist wishlist = wishlistRepository.findByUserIdAndProductId(userId, productId)
            .orElseThrow(() -> new ResourceNotFoundException("Wishlist item not found"));
        wishlistRepository.delete(wishlist);
        log.info("Product {} removed from wishlist for user {}", productId, userId);
    }

    @Transactional(readOnly = true)
    public Page<Wishlist> getUserWishlist(UUID userId, Pageable pageable) {
        return wishlistRepository.findByUserIdAndIsDeletedFalse(userId, pageable);
    }

    @Transactional(readOnly = true)
    public boolean isInWishlist(UUID userId, UUID productId) {
        return wishlistRepository.existsByUserIdAndProductId(userId, productId);
    }

    @Transactional(readOnly = true)
    public long getWishlistCount(UUID userId) {
        Page<Wishlist> page = wishlistRepository.findByUserIdAndIsDeletedFalse(userId,
            org.springframework.data.domain.PageRequest.of(0, 1));
        return page.getTotalElements();
    }

    @Transactional
    public void clearWishlist(UUID userId) {
        Page<Wishlist> wishlists = wishlistRepository.findByUserIdAndIsDeletedFalse(userId,
            org.springframework.data.domain.PageRequest.of(0, 1000));
        for (Wishlist w : wishlists.getContent()) {
            wishlistRepository.delete(w);
        }
        log.info("Wishlist cleared for user {}", userId);
    }

    @Transactional
    public void toggleWishlist(UUID userId, UUID productId) {
        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            removeFromWishlist(userId, productId);
        } else {
            addToWishlist(userId, productId);
        }
    }
}
