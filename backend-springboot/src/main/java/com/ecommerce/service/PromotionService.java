package com.ecommerce.service;

import com.ecommerce.dto.request.CreatePromotionRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.PromotionResponse;
import com.ecommerce.entity.Promotion;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PromotionService {

    private final EntityManager entityManager;

    public PromotionResponse createPromotion(CreatePromotionRequest request) {
        log.info("Creating promotion: {}", request.getName());

        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date must be after start date");
        }

        Promotion promotion = new Promotion();
        promotion.setName(request.getName());
        promotion.setSlug(generateSlug(request.getName()));
        promotion.setDescription(request.getDescription());
        promotion.setTermsAndConditions(request.getTermsAndConditions());

        // type is PromotionType enum
        if (request.getType() != null) {
            try {
                promotion.setType(Promotion.PromotionType.valueOf(request.getType().toUpperCase()));
            } catch (IllegalArgumentException e) {
                promotion.setType(Promotion.PromotionType.PERCENTAGE_OFF);
            }
        }

        // discountApplyType is DiscountApplyType enum
        if (request.getDiscountApplyType() != null) {
            try {
                promotion.setDiscountApplyType(Promotion.DiscountApplyType.valueOf(request.getDiscountApplyType().toUpperCase()));
            } catch (IllegalArgumentException e) {
                promotion.setDiscountApplyType(Promotion.DiscountApplyType.ORDER);
            }
        }

        promotion.setDiscountValue(request.getDiscountValue());
        promotion.setIsPercentage(request.getIsPercentage() != null ? request.getIsPercentage() : true);
        promotion.setMaximumDiscountAmount(request.getMaximumDiscountAmount());
        promotion.setMinimumOrderAmount(request.getMinimumOrderAmount());
        promotion.setMinimumItemQuantity(request.getMinimumItemQuantity());
        promotion.setStartDate(request.getStartDate());
        promotion.setEndDate(request.getEndDate());
        promotion.setIsActive(true);
        promotion.setIsStackable(request.getIsStackable() != null ? request.getIsStackable() : false);
        promotion.setPriority(request.getPriority() != null ? request.getPriority() : 0);
        promotion.setUsageLimit(request.getUsageLimit() != null ? request.getUsageLimit() : 0);
        promotion.setUsageCount(0);
        promotion.setUsageLimitPerCustomer(request.getUsageLimitPerCustomer() != null ? request.getUsageLimitPerCustomer() : 0);
        promotion.setBannerImage(request.getBannerImage());

        entityManager.persist(promotion);
        log.info("Promotion created with ID: {}", promotion.getId());
        return mapToResponse(promotion);
    }

    public PromotionResponse updatePromotion(Long id, CreatePromotionRequest request) {
        Promotion promotion = entityManager.find(Promotion.class, id);
        if (promotion == null) {
            throw new ResourceNotFoundException("Promotion not found: " + id);
        }

        promotion.setName(request.getName());
        promotion.setDescription(request.getDescription());
        promotion.setTermsAndConditions(request.getTermsAndConditions());
        if (request.getType() != null) {
            try {
                promotion.setType(Promotion.PromotionType.valueOf(request.getType().toUpperCase()));
            } catch (IllegalArgumentException e) { /* ignore */ }
        }
        if (request.getDiscountApplyType() != null) {
            try {
                promotion.setDiscountApplyType(Promotion.DiscountApplyType.valueOf(request.getDiscountApplyType().toUpperCase()));
            } catch (IllegalArgumentException e) { /* ignore */ }
        }
        promotion.setDiscountValue(request.getDiscountValue());
        if (request.getIsPercentage() != null) promotion.setIsPercentage(request.getIsPercentage());
        promotion.setMaximumDiscountAmount(request.getMaximumDiscountAmount());
        promotion.setMinimumOrderAmount(request.getMinimumOrderAmount());
        promotion.setMinimumItemQuantity(request.getMinimumItemQuantity());
        promotion.setStartDate(request.getStartDate());
        promotion.setEndDate(request.getEndDate());
        if (request.getIsStackable() != null) promotion.setIsStackable(request.getIsStackable());
        if (request.getPriority() != null) promotion.setPriority(request.getPriority());
        if (request.getUsageLimit() != null) promotion.setUsageLimit(request.getUsageLimit());
        if (request.getUsageLimitPerCustomer() != null) promotion.setUsageLimitPerCustomer(request.getUsageLimitPerCustomer());
        if (request.getBannerImage() != null) promotion.setBannerImage(request.getBannerImage());

        entityManager.merge(promotion);
        return mapToResponse(promotion);
    }

    @Transactional(readOnly = true)
    public PromotionResponse getPromotion(Long id) {
        Promotion promotion = entityManager.find(Promotion.class, id);
        if (promotion == null) {
            throw new ResourceNotFoundException("Promotion not found: " + id);
        }
        return mapToResponse(promotion);
    }

    @Transactional(readOnly = true)
    public List<PromotionResponse> getActivePromotions() {
        LocalDateTime now = LocalDateTime.now();
        TypedQuery<Promotion> query = entityManager.createQuery(
                "SELECT p FROM Promotion p WHERE p.isActive = true AND p.startDate <= :now AND p.endDate >= :now",
                Promotion.class);
        query.setParameter("now", now);
        return query.getResultList().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    public List<PromotionResponse> getPromotionsForProduct(UUID productId) {
        LocalDateTime now = LocalDateTime.now();
        List<Promotion> promotions = entityManager.createQuery(
                "SELECT p FROM Promotion p JOIN p.applicableProducts prod WHERE prod.id = :productId AND p.isActive = true AND p.startDate <= :now AND p.endDate >= :now")
                .setParameter("productId", productId)
                .setParameter("now", now)
                .getResultList();
        return promotions.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    public List<PromotionResponse> getPromotionsForCategory(UUID categoryId) {
        LocalDateTime now = LocalDateTime.now();
        List<Promotion> promotions = entityManager.createQuery(
                "SELECT p FROM Promotion p JOIN p.applicableCategories cat WHERE cat.id = :categoryId AND p.isActive = true AND p.startDate <= :now AND p.endDate >= :now")
                .setParameter("categoryId", categoryId)
                .setParameter("now", now)
                .getResultList();
        return promotions.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PageResponse<PromotionResponse> getAllPromotions(int page, int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Promotion> cq = cb.createQuery(Promotion.class);
        Root<Promotion> root = cq.from(Promotion.class);
        cq.orderBy(cb.desc(root.get("createdAt")));

        TypedQuery<Promotion> query = entityManager.createQuery(cq);
        query.setFirstResult(page * size);
        query.setMaxResults(size);

        List<PromotionResponse> content = query.getResultList().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        countQuery.select(cb.count(countQuery.from(Promotion.class)));
        long total = entityManager.createQuery(countQuery).getSingleResult();

        PageResponse<PromotionResponse> response = new PageResponse<>();
        response.setContent(content);
        response.setPage(page);
        response.setSize(size);
        response.setTotalElements(total);
        response.setTotalPages((int) Math.ceil((double) total / size));
        response.setLast(page >= response.getTotalPages() - 1);
        return response;
    }

    public BigDecimal calculateDiscount(Long promotionId, BigDecimal orderAmount) {
        Promotion promotion = entityManager.find(Promotion.class, promotionId);
        if (promotion == null) {
            throw new ResourceNotFoundException("Promotion not found");
        }

        if (!promotion.getIsActive()) {
            throw new BadRequestException("Promotion is not active");
        }

        return promotion.calculateDiscount(orderAmount);
    }

    public void usePromotion(Long promotionId) {
        Promotion promotion = entityManager.find(Promotion.class, promotionId);
        if (promotion != null) {
            promotion.setUsageCount(promotion.getUsageCount() + 1);
            if (promotion.getUsageLimit() > 0 && promotion.getUsageCount() >= promotion.getUsageLimit()) {
                promotion.setIsActive(false);
            }
            entityManager.merge(promotion);
        }
    }

    public void togglePromotion(Long id) {
        Promotion promotion = entityManager.find(Promotion.class, id);
        if (promotion == null) throw new ResourceNotFoundException("Promotion not found");
        promotion.setIsActive(!promotion.getIsActive());
        entityManager.merge(promotion);
    }

    public void deletePromotion(Long id) {
        Promotion promotion = entityManager.find(Promotion.class, id);
        if (promotion == null) throw new ResourceNotFoundException("Promotion not found");
        promotion.setIsActive(false);
        entityManager.merge(promotion);
    }

    public boolean validatePromotion(Long promotionId, BigDecimal cartTotal) {
        Promotion promotion = entityManager.find(Promotion.class, promotionId);
        if (promotion == null) return false;
        if (!promotion.getIsActive()) return false;
        if (!promotion.isCurrentlyActive()) return false;
        if (promotion.hasReachedUsageLimit()) return false;
        if (promotion.getMinimumOrderAmount() != null && cartTotal.compareTo(promotion.getMinimumOrderAmount()) < 0) return false;
        return true;
    }

    private String generateSlug(String name) {
        if (name == null) return "";
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }

    private String deriveStatus(Promotion promotion) {
        if (!promotion.getIsActive()) return "DISABLED";
        LocalDateTime now = LocalDateTime.now();
        if (promotion.getStartDate().isAfter(now)) return "SCHEDULED";
        if (promotion.getEndDate() != null && promotion.getEndDate().isBefore(now)) return "EXPIRED";
        if (promotion.hasReachedUsageLimit()) return "EXPIRED";
        return "ACTIVE";
    }

    private PromotionResponse mapToResponse(Promotion promotion) {
        PromotionResponse.PromotionResponseBuilder builder = PromotionResponse.builder()
                .id(promotion.getId())
                .name(promotion.getName())
                .description(promotion.getDescription())
                .promotionType(promotion.getType() != null ? promotion.getType().name() : null)
                .discountValue(promotion.getDiscountValue())
                .minimumOrderAmount(promotion.getMinimumOrderAmount())
                .maximumDiscountAmount(promotion.getMaximumDiscountAmount())
                .startDate(promotion.getStartDate())
                .endDate(promotion.getEndDate())
                .status(deriveStatus(promotion))
                .isActive(promotion.getIsActive())
                .isStackable(promotion.getIsStackable())
                .usageLimit(promotion.getUsageLimit())
                .usageCount(promotion.getUsageCount())
                .usageLimitPerCustomer(promotion.getUsageLimitPerCustomer())
                .customerEligibility(promotion.getEligibleCustomerGroups())
                .createdAt(promotion.getCreatedAt())
                .updatedAt(promotion.getUpdatedAt());

        if (promotion.getApplicableProducts() != null) {
            builder.applicableProductIds(promotion.getApplicableProducts().stream()
                    .map(p -> p.getId().getLeastSignificantBits())
                    .collect(Collectors.toList()));
            builder.applicableProductNames(promotion.getApplicableProducts().stream()
                    .map(p -> p.getName())
                    .collect(Collectors.toList()));
        }

        if (promotion.getApplicableCategories() != null) {
            builder.applicableCategoryIds(promotion.getApplicableCategories().stream()
                    .map(c -> c.getId().getLeastSignificantBits())
                    .collect(Collectors.toList()));
            builder.applicableCategoryNames(promotion.getApplicableCategories().stream()
                    .map(c -> c.getName())
                    .collect(Collectors.toList()));
        }

        return builder.build();
    }
}
