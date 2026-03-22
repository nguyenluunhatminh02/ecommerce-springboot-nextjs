package com.ecommerce.service;

import com.ecommerce.dto.request.CreateFlashSaleRequest;
import com.ecommerce.dto.response.FlashSaleResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.FlashSaleRepository;
import com.ecommerce.repository.FlashSaleItemRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FlashSaleService {

    private final FlashSaleRepository flashSaleRepository;
    private final FlashSaleItemRepository flashSaleItemRepository;
    private final ProductRepository productRepository;

    public FlashSaleResponse createFlashSale(CreateFlashSaleRequest request) {
        log.info("Creating flash sale: {}", request.getName());

        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new BadRequestException("End time must be after start time");
        }

        if (request.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Start time must be in the future");
        }

        // Generate slug from name
        String slug = SlugUtil.toSlug(request.getName());

        FlashSale flashSale = new FlashSale();
        flashSale.setName(request.getName());
        flashSale.setDescription(request.getDescription());
        flashSale.setSlug(slug);
        flashSale.setBannerImage(request.getBannerImage());
        flashSale.setThumbnailImage(request.getThumbnailImage());
        flashSale.setStartTime(request.getStartTime());
        flashSale.setEndTime(request.getEndTime());
        flashSale.setIsActive(true);
        // FlashSaleStatus enum: SCHEDULED, ACTIVE, ENDED, CANCELLED, PAUSED
        flashSale.setStatus(FlashSale.FlashSaleStatus.SCHEDULED);
        flashSale.setMaxParticipants(request.getMaxParticipants() != null ? request.getMaxParticipants() : 0);

        flashSale = flashSaleRepository.save(flashSale);

        // Add items
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            List<FlashSaleItem> items = new ArrayList<>();
            for (CreateFlashSaleRequest.FlashSaleItemRequest itemRequest : request.getItems()) {
                // DTO productId is Long, but Product uses UUID - need to handle
                // For flash sales, products are referenced by Long ID in the DTO
                // We'll convert by finding the product differently
                Product product = productRepository.findById(itemRequest.getProductId())
                        .orElse(null);

                if (product == null) {
                    log.warn("Product not found for flash sale item: {}", itemRequest.getProductId());
                    continue;
                }

                FlashSaleItem item = new FlashSaleItem();
                item.setFlashSale(flashSale);
                item.setProduct(product);
                item.setOriginalPrice(product.getPrice());
                item.setSalePrice(itemRequest.getSalePrice());
                // Entity field is 'totalStock' not 'totalQuantity'
                item.setTotalStock(itemRequest.getTotalStock());
                item.setSoldQuantity(0);
                item.setMaxPerCustomer(itemRequest.getMaxPerCustomer() != null ? itemRequest.getMaxPerCustomer() : 0);
                item.setIsActive(true);

                BigDecimal discount = product.getPrice().subtract(itemRequest.getSalePrice())
                        .divide(product.getPrice(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                item.setDiscountPercent(discount);

                items.add(item);
            }
            flashSaleItemRepository.saveAll(items);
            flashSale.setItems(items);
        }

        log.info("Flash sale created with ID: {}", flashSale.getId());
        return mapToResponse(flashSale);
    }

    public FlashSaleResponse updateFlashSale(Long id, CreateFlashSaleRequest request) {
        log.info("Updating flash sale: {}", id);

        FlashSale flashSale = flashSaleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FlashSale", "id", id));

        if (flashSale.getStatus() == FlashSale.FlashSaleStatus.ACTIVE) {
            throw new BadRequestException("Cannot update an active flash sale");
        }

        flashSale.setName(request.getName());
        flashSale.setDescription(request.getDescription());
        flashSale.setBannerImage(request.getBannerImage());
        flashSale.setThumbnailImage(request.getThumbnailImage());
        flashSale.setStartTime(request.getStartTime());
        flashSale.setEndTime(request.getEndTime());

        // For item updates - clear existing items via entity cascade
        if (request.getItems() != null) {
            flashSale.getItems().clear();

            for (CreateFlashSaleRequest.FlashSaleItemRequest itemRequest : request.getItems()) {
                Product product = productRepository.findById(itemRequest.getProductId())
                        .orElse(null);

                if (product == null) continue;

                FlashSaleItem item = new FlashSaleItem();
                item.setFlashSale(flashSale);
                item.setProduct(product);
                item.setOriginalPrice(product.getPrice());
                item.setSalePrice(itemRequest.getSalePrice());
                item.setTotalStock(itemRequest.getTotalStock());
                item.setSoldQuantity(0);
                item.setMaxPerCustomer(itemRequest.getMaxPerCustomer() != null ? itemRequest.getMaxPerCustomer() : 0);
                item.setIsActive(true);

                BigDecimal discount = product.getPrice().subtract(itemRequest.getSalePrice())
                        .divide(product.getPrice(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                item.setDiscountPercent(discount);

                flashSale.getItems().add(item);
            }
        }

        flashSale = flashSaleRepository.save(flashSale);
        return mapToResponse(flashSale);
    }

    @Transactional(readOnly = true)
    public FlashSaleResponse getFlashSale(Long id) {
        FlashSale flashSale = flashSaleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FlashSale", "id", id));
        return mapToResponse(flashSale);
    }

    @Transactional(readOnly = true)
    public FlashSaleResponse getFlashSaleBySlug(String slug) {
        FlashSale flashSale = flashSaleRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("FlashSale", "slug", slug));
        return mapToResponse(flashSale);
    }

    @Transactional(readOnly = true)
    public PageResponse<FlashSaleResponse> getAllFlashSales(int page, int size, String status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startTime").descending());
        Page<FlashSale> flashSales;

        if (status != null && !status.isEmpty()) {
            try {
                FlashSale.FlashSaleStatus flashSaleStatus = FlashSale.FlashSaleStatus.valueOf(status.toUpperCase());
                flashSales = flashSaleRepository.findByStatus(flashSaleStatus, pageable);
            } catch (IllegalArgumentException e) {
                flashSales = flashSaleRepository.findAll(pageable);
            }
        } else {
            flashSales = flashSaleRepository.findAll(pageable);
        }

        List<FlashSaleResponse> content = flashSales.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.<FlashSaleResponse>builder()
                .content(content)
                .page(flashSales.getNumber())
                .size(flashSales.getSize())
                .totalElements(flashSales.getTotalElements())
                .totalPages(flashSales.getTotalPages())
                .last(flashSales.isLast())
                .first(flashSales.isFirst())
                .hasNext(flashSales.hasNext())
                .hasPrevious(flashSales.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public List<FlashSaleResponse> getActiveFlashSales() {
        LocalDateTime now = LocalDateTime.now();
        return flashSaleRepository.findActiveFlashSales(now).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FlashSaleResponse> getUpcomingFlashSales() {
        return flashSaleRepository.findUpcomingFlashSales(LocalDateTime.now()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void cancelFlashSale(Long id) {
        FlashSale flashSale = flashSaleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FlashSale", "id", id));

        flashSale.setStatus(FlashSale.FlashSaleStatus.CANCELLED);
        flashSale.setIsActive(false);
        flashSaleRepository.save(flashSale);
        log.info("Flash sale cancelled: {}", id);
    }

    // Purchase a flash sale item
    public boolean purchaseFlashSaleItem(Long flashSaleId, UUID productId, UUID userId, Integer quantity) {
        log.info("Flash sale purchase - saleId:{}, productId:{}, userId:{}, qty:{}",
                flashSaleId, productId, userId, quantity);

        FlashSale flashSale = flashSaleRepository.findById(flashSaleId)
                .orElseThrow(() -> new ResourceNotFoundException("FlashSale", "id", flashSaleId));

        if (flashSale.getStatus() != FlashSale.FlashSaleStatus.ACTIVE) {
            throw new BadRequestException("Flash sale is not active");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(flashSale.getStartTime()) || now.isAfter(flashSale.getEndTime())) {
            throw new BadRequestException("Flash sale is not in progress");
        }

        FlashSaleItem item = flashSale.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in flash sale"));

        int remaining = item.getRemainingStock();
        if (remaining < quantity) {
            throw new BadRequestException("Only " + remaining + " items remaining");
        }

        if (item.getMaxPerCustomer() != null && item.getMaxPerCustomer() > 0 && quantity > item.getMaxPerCustomer()) {
            throw new BadRequestException("Maximum " + item.getMaxPerCustomer() + " items per customer");
        }

        item.setSoldQuantity(item.getSoldQuantity() + quantity);
        flashSaleItemRepository.save(item);

        log.info("Flash sale purchase successful");
        return true;
    }

    // Scheduled task to update flash sale statuses
    @Scheduled(fixedRate = 60000)
    public void updateFlashSaleStatuses() {
        LocalDateTime now = LocalDateTime.now();

        // Activate scheduled sales whose start time has passed
        List<FlashSale> allSales = flashSaleRepository.findAll();
        for (FlashSale sale : allSales) {
            if (sale.getStatus() == FlashSale.FlashSaleStatus.SCHEDULED
                    && now.isAfter(sale.getStartTime()) && now.isBefore(sale.getEndTime())) {
                sale.setStatus(FlashSale.FlashSaleStatus.ACTIVE);
                flashSaleRepository.save(sale);
                log.info("Flash sale activated: {}", sale.getId());
            } else if (sale.getStatus() == FlashSale.FlashSaleStatus.ACTIVE
                    && now.isAfter(sale.getEndTime())) {
                sale.setStatus(FlashSale.FlashSaleStatus.ENDED);
                flashSaleRepository.save(sale);
                log.info("Flash sale ended: {}", sale.getId());
            }
        }
    }

    private FlashSaleResponse mapToResponse(FlashSale flashSale) {
        LocalDateTime now = LocalDateTime.now();
        Long remainingSeconds = null;

        if (flashSale.getStatus() == FlashSale.FlashSaleStatus.ACTIVE
                && flashSale.getEndTime().isAfter(now)) {
            remainingSeconds = Duration.between(now, flashSale.getEndTime()).getSeconds();
        } else if (flashSale.getStatus() == FlashSale.FlashSaleStatus.SCHEDULED
                && flashSale.getStartTime().isAfter(now)) {
            remainingSeconds = Duration.between(now, flashSale.getStartTime()).getSeconds();
        }

        List<FlashSaleResponse.FlashSaleItemResponse> itemResponses = new ArrayList<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalSold = 0;

        if (flashSale.getItems() != null) {
            for (FlashSaleItem item : flashSale.getItems()) {
                int remaining = item.getRemainingStock();
                double soldPercentage = item.getSoldPercentage();

                FlashSaleResponse.FlashSaleItemResponse itemResponse = FlashSaleResponse.FlashSaleItemResponse.builder()
                        .id(item.getId())
                        .productName(item.getProduct().getName())
                        .productSlug(item.getProduct().getSlug())
                        .originalPrice(item.getOriginalPrice())
                        .salePrice(item.getSalePrice())
                        .discountPercent(item.getDiscountPercent())
                        .totalQuantity(item.getTotalStock())
                        .soldQuantity(item.getSoldQuantity())
                        .remainingQuantity(remaining)
                        .maxPerCustomer(item.getMaxPerCustomer())
                        .soldPercentage(soldPercentage)
                        .isAvailable(item.isAvailable() && flashSale.getStatus() == FlashSale.FlashSaleStatus.ACTIVE)
                        .build();

                itemResponses.add(itemResponse);
                totalSold += item.getSoldQuantity();
                totalRevenue = totalRevenue.add(item.getSalePrice().multiply(BigDecimal.valueOf(item.getSoldQuantity())));
            }
        }

        return FlashSaleResponse.builder()
                .id(flashSale.getId())
                .name(flashSale.getName())
                .description(flashSale.getDescription())
                .slug(flashSale.getSlug())
                .bannerUrl(flashSale.getBannerImage())
                .startTime(flashSale.getStartTime())
                .endTime(flashSale.getEndTime())
                .status(flashSale.getStatus().name())
                .isActive(flashSale.getIsActive())
                .totalProducts(itemResponses.size())
                .totalSold(totalSold)
                .totalRevenue(totalRevenue)
                .remainingTimeSeconds(remainingSeconds)
                .items(itemResponses)
                .createdAt(flashSale.getCreatedAt())
                .updatedAt(flashSale.getUpdatedAt())
                .build();
    }

    /**
     * Helper to convert Long to UUID (for DTO compatibility).
     * Since Product uses UUID ids, we create a deterministic UUID from the Long value.
     * In practice, the DTO should be updated to use UUID directly.
     */
    private UUID convertLongToUUID(Long id) {
        if (id == null) return null;
        return new UUID(0L, id);
    }
}
