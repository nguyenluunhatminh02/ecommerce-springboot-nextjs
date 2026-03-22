package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePromotionRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 200)
    private String name;

    @Size(max = 5000)
    private String description;

    private String termsAndConditions;

    @NotNull(message = "Promotion type is required")
    private String type; // PERCENTAGE_OFF, FIXED_AMOUNT_OFF, BUY_X_GET_Y, etc.

    private String discountApplyType = "ORDER"; // ORDER, PRODUCT, CATEGORY, BRAND

    @NotNull(message = "Discount value is required")
    @Positive
    private BigDecimal discountValue;

    @NotNull
    private Boolean isPercentage = true;

    private BigDecimal maximumDiscountAmount;

    private BigDecimal minimumOrderAmount;

    private Integer minimumItemQuantity;

    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;

    @NotNull(message = "End date is required")
    private LocalDateTime endDate;

    private Boolean isStackable = false;

    private Integer priority = 0;

    private Integer usageLimit = 0;

    private Integer usageLimitPerCustomer = 0;

    private String bannerImage;

    private List<Long> applicableProductIds;

    private List<Long> applicableCategoryIds;

    private List<Long> applicableBrandIds;
}
