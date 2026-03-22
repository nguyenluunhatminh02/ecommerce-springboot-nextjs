package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final AuditLogRepository auditLogRepository;
    private final BannerRepository bannerRepository;
    private final TagRepository tagRepository;
    private final InventoryLogRepository inventoryLogRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;

    // ==================== Audit Logs ====================

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogs(String action, UUID userId, Pageable pageable) {
        if (userId != null) {
            return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        }
        return auditLogRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getUserAuditLogs(UUID userId, Pageable pageable) {
        return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    // ==================== Banners ====================

    @Transactional
    public Banner createBanner(String title, String imageUrl, String linkUrl, String description, Integer position, String startDate, String endDate) {
        Banner banner = Banner.builder()
                .title(title)
                .imageUrl(imageUrl)
                .link(linkUrl)
                .subtitle(description)
                .position(position != null ? position.toString() : "HOME_HERO")
                .sortOrder(position != null ? position : 0)
                .isActive(true)
                .startsAt(startDate != null ? LocalDateTime.parse(startDate) : null)
                .expiresAt(endDate != null ? LocalDateTime.parse(endDate) : null)
                .build();
        banner = bannerRepository.save(banner);
        log.info("Banner '{}' created", title);
        return banner;
    }

    @Transactional
    public Banner updateBanner(UUID id, String title, String imageUrl, String linkUrl, String description, Integer position) {
        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banner", "id", id));

        if (title != null) banner.setTitle(title);
        if (imageUrl != null) banner.setImageUrl(imageUrl);
        if (linkUrl != null) banner.setLink(linkUrl);
        if (description != null) banner.setSubtitle(description);
        if (position != null) banner.setSortOrder(position);

        return bannerRepository.save(banner);
    }

    @Transactional(readOnly = true)
    public List<Banner> getAllBanners() {
        return bannerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Banner> getActiveBanners() {
        return bannerRepository.findActiveBanners("HOME_HERO", LocalDateTime.now());
    }

    @Transactional
    public void toggleBanner(UUID id) {
        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banner", "id", id));
        banner.setIsActive(!banner.getIsActive());
        bannerRepository.save(banner);
    }

    @Transactional
    public void deleteBanner(UUID id) {
        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banner", "id", id));
        bannerRepository.delete(banner);
        log.info("Banner {} deleted", id);
    }

    // ==================== Tags ====================

    @Transactional
    public Tag createTag(String name) {
        String slug = name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        Tag tag = Tag.builder()
                .name(name)
                .slug(slug)
                .isActive(true)
                .build();
        return tagRepository.save(tag);
    }

    @Transactional(readOnly = true)
    public List<Tag> getAllTags() {
        return tagRepository.findByIsActiveTrueAndIsDeletedFalse();
    }

    @Transactional(readOnly = true)
    public List<Tag> searchTags(String keyword) {
        return tagRepository.findByNameContainingIgnoreCase(keyword);
    }

    @Transactional
    public void deleteTag(UUID id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));
        tagRepository.delete(tag);
    }

    // ==================== Inventory Logs ====================

    @Transactional(readOnly = true)
    public Page<InventoryLog> getInventoryLogs(UUID productId, Pageable pageable) {
        if (productId != null) {
            return inventoryLogRepository.findByProductIdOrderByCreatedAtDesc(productId, pageable);
        }
        return inventoryLogRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<InventoryLog> getProductInventoryLogs(UUID productId, Pageable pageable) {
        return inventoryLogRepository.findByProductIdOrderByCreatedAtDesc(productId, pageable);
    }

    // ==================== System Stats ====================

    @Transactional(readOnly = true)
    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalProducts", productRepository.count());
        stats.put("totalOrders", orderRepository.count());
        stats.put("totalShops", shopRepository.count());
        stats.put("totalRevenue", orderRepository.getTotalRevenue());
        stats.put("pendingOrders", orderRepository.countByStatus(com.ecommerce.enums.OrderStatus.PENDING));
        stats.put("processingOrders", orderRepository.countByStatus(com.ecommerce.enums.OrderStatus.PROCESSING));
        stats.put("recentOrdersToday", orderRepository.countOrdersAfter(LocalDateTime.now().toLocalDate().atStartOfDay()));
        return stats;
    }
}
