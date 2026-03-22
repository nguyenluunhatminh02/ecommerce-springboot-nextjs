package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionResponse {
    private Long id;
    private String name;
    private String description;
    private String promotionType; // PERCENTAGE, FIXED, BUY_X_GET_Y, FREE_SHIPPING, BUNDLE
    private BigDecimal discountValue;
    private BigDecimal minimumOrderAmount;
    private BigDecimal maximumDiscountAmount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status; // ACTIVE, SCHEDULED, EXPIRED, DISABLED
    private Boolean isActive;
    private Boolean isStackable;
    private Integer usageLimit;
    private Integer usageCount;
    private Integer usageLimitPerCustomer;
    private List<Long> applicableProductIds;
    private List<String> applicableProductNames;
    private List<Long> applicableCategoryIds;
    private List<String> applicableCategoryNames;
    private List<Long> applicableBrandIds;
    private List<String> applicableBrandNames;
    private String customerEligibility; // ALL, SPECIFIC, FIRST_ORDER, VIP
    private BigDecimal totalDiscountGiven;
    private Integer totalOrdersUsed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
