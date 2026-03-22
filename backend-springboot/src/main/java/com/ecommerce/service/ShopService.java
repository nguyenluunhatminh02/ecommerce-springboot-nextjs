package com.ecommerce.service;

import com.ecommerce.dto.request.CreateShopRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ShopResponse;
import com.ecommerce.entity.Shop;
import com.ecommerce.entity.ShopFollower;
import com.ecommerce.entity.User;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.ShopFollowerRepository;
import com.ecommerce.repository.ShopRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShopService {

    private final ShopRepository shopRepository;
    private final ShopFollowerRepository shopFollowerRepository;
    private final UserRepository userRepository;

    @Transactional
    public ShopResponse createShop(UUID userId, CreateShopRequest request) {
        if (shopRepository.existsByUserId(userId)) {
            throw new BadRequestException("User already has a shop");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String slug = generateSlug(request.getName());

        Shop shop = Shop.builder()
                .user(user)
                .name(request.getName())
                .slug(slug)
                .description(request.getDescription())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .city(request.getCity())
                .country(request.getCountry())
                .taxId(request.getTaxId())
                .websiteUrl(request.getWebsiteUrl())
                .facebookUrl(request.getFacebookUrl())
                .instagramUrl(request.getInstagramUrl())
                .returnPolicy(request.getReturnPolicy())
                .shippingPolicy(request.getShippingPolicy())
                .isActive(true)
                .isVerified(false)
                .build();

        shop = shopRepository.save(shop);
        log.info("Shop '{}' created for user {}", shop.getName(), userId);
        return mapToResponse(shop, null);
    }

    @Transactional
    public ShopResponse updateShop(UUID shopId, UUID userId, CreateShopRequest request) {
        Shop shop = shopRepository.findByIdAndIsDeletedFalse(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "id", shopId));

        if (!shop.getUser().getId().equals(userId)) {
            throw new BadRequestException("Not authorized to update this shop");
        }

        shop.setName(request.getName());
        shop.setDescription(request.getDescription());
        shop.setEmail(request.getEmail());
        shop.setPhone(request.getPhone());
        shop.setAddress(request.getAddress());
        shop.setCity(request.getCity());
        shop.setCountry(request.getCountry());
        shop.setTaxId(request.getTaxId());
        shop.setWebsiteUrl(request.getWebsiteUrl());
        shop.setFacebookUrl(request.getFacebookUrl());
        shop.setInstagramUrl(request.getInstagramUrl());
        shop.setReturnPolicy(request.getReturnPolicy());
        shop.setShippingPolicy(request.getShippingPolicy());

        shop = shopRepository.save(shop);
        return mapToResponse(shop, userId);
    }

    @Transactional(readOnly = true)
    public ShopResponse getMyShop(UUID userId) {
        Shop shop = shopRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found for current user"));
        return mapToResponse(shop, userId);
    }

    @Transactional(readOnly = true)
    public ShopResponse getShopBySlug(String slug, UUID currentUserId) {
        Shop shop = shopRepository.findBySlugAndIsDeletedFalse(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "slug", slug));
        return mapToResponse(shop, currentUserId);
    }

    @Transactional(readOnly = true)
    public ShopResponse getShopById(UUID shopId, UUID currentUserId) {
        Shop shop = shopRepository.findByIdAndIsDeletedFalse(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "id", shopId));
        return mapToResponse(shop, currentUserId);
    }

    @Transactional(readOnly = true)
    public PageResponse<ShopResponse> getAllShops(Pageable pageable) {
        Page<Shop> page = shopRepository.findByIsActiveTrueAndIsDeletedFalse(pageable);
        return toPageResponse(page, null);
    }

    @Transactional(readOnly = true)
    public PageResponse<ShopResponse> searchShops(String keyword, Pageable pageable) {
        Page<Shop> page = shopRepository.searchByKeyword(keyword, pageable);
        return toPageResponse(page, null);
    }

    @Transactional(readOnly = true)
    public List<ShopResponse> getTopShops(int limit) {
        List<Shop> shops = shopRepository.findTopShops(PageRequest.of(0, limit));
        return shops.stream().map(s -> mapToResponse(s, null)).collect(Collectors.toList());
    }

    @Transactional
    public void followShop(UUID shopId, UUID userId) {
        Shop shop = shopRepository.findByIdAndIsDeletedFalse(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "id", shopId));

        if (shopFollowerRepository.existsByUserIdAndShopId(userId, shopId)) {
            throw new BadRequestException("Already following this shop");
        }

        User user = userRepository.getReferenceById(userId);

        ShopFollower follower = ShopFollower.builder()
                .user(user)
                .shop(shop)
                .build();
        shopFollowerRepository.save(follower);

        shop.setTotalFollowers(shop.getTotalFollowers() + 1);
        shopRepository.save(shop);
        log.info("User {} followed shop {}", userId, shopId);
    }

    @Transactional
    public void unfollowShop(UUID shopId, UUID userId) {
        ShopFollower follower = shopFollowerRepository.findByUserIdAndShopId(userId, shopId)
                .orElseThrow(() -> new BadRequestException("Not following this shop"));

        shopFollowerRepository.delete(follower);

        Shop shop = shopRepository.findById(shopId).orElse(null);
        if (shop != null && shop.getTotalFollowers() > 0) {
            shop.setTotalFollowers(shop.getTotalFollowers() - 1);
            shopRepository.save(shop);
        }
        log.info("User {} unfollowed shop {}", userId, shopId);
    }

    @Transactional(readOnly = true)
    public PageResponse<ShopResponse> getFollowedShops(UUID userId, Pageable pageable) {
        Page<Shop> page = shopFollowerRepository.findFollowedShopsByUserId(userId, pageable);
        return toPageResponse(page, userId);
    }

    @Transactional
    public void verifyShop(UUID shopId) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "id", shopId));
        shop.setIsVerified(true);
        shopRepository.save(shop);
        log.info("Shop {} verified", shopId);
    }

    @Transactional
    public void toggleShopStatus(UUID shopId) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "id", shopId));
        shop.setIsActive(!shop.getIsActive());
        shopRepository.save(shop);
        log.info("Shop {} status toggled to {}", shopId, shop.getIsActive());
    }

    @Transactional
    public void deleteShop(UUID shopId) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", "id", shopId));
        shop.setIsDeleted(true);
        shop.setIsActive(false);
        shopRepository.save(shop);
        log.info("Shop {} deleted", shopId);
    }

    // ==================== Helpers ====================

    private ShopResponse mapToResponse(Shop shop, UUID currentUserId) {
        boolean isFollowing = false;
        if (currentUserId != null) {
            isFollowing = shopFollowerRepository.existsByUserIdAndShopId(currentUserId, shop.getId());
        }

        return ShopResponse.builder()
                .id(shop.getId())
                .userId(shop.getUser().getId())
                .name(shop.getName())
                .slug(shop.getSlug())
                .description(shop.getDescription())
                .logoUrl(shop.getLogoUrl())
                .bannerUrl(shop.getBannerUrl())
                .email(shop.getEmail())
                .phone(shop.getPhone())
                .address(shop.getAddress())
                .city(shop.getCity())
                .country(shop.getCountry())
                .averageRating(shop.getAverageRating())
                .totalReviews(shop.getTotalReviews())
                .totalProducts(shop.getTotalProducts())
                .totalFollowers(shop.getTotalFollowers())
                .isVerified(shop.getIsVerified())
                .isFeatured(shop.getIsFeatured())
                .commissionRate(shop.getCommissionRate())
                .websiteUrl(shop.getWebsiteUrl())
                .facebookUrl(shop.getFacebookUrl())
                .instagramUrl(shop.getInstagramUrl())
                .returnPolicy(shop.getReturnPolicy())
                .shippingPolicy(shop.getShippingPolicy())
                .isFollowing(isFollowing)
                .createdAt(shop.getCreatedAt())
                .build();
    }

    private String generateSlug(String name) {
        String slug = name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        if (shopRepository.existsBySlug(slug)) {
            slug = slug + "-" + UUID.randomUUID().toString().substring(0, 6);
        }
        return slug;
    }

    private PageResponse<ShopResponse> toPageResponse(Page<Shop> page, UUID currentUserId) {
        return PageResponse.<ShopResponse>builder()
                .content(page.getContent().stream().map(s -> mapToResponse(s, currentUserId)).toList())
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
