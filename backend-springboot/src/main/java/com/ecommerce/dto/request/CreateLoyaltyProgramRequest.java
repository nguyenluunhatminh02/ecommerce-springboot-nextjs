package com.ecommerce.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateLoyaltyProgramRequest {

    @NotBlank(message = "Program name is required")
    @Size(min = 2, max = 200)
    private String name;

    private String description;

    @NotNull(message = "Points per currency unit is required")
    @Positive
    private Integer pointsPerCurrencyUnit;

    @NotNull(message = "Currency per point is required")
    @Positive
    private BigDecimal currencyPerPoint;

    @NotNull(message = "Minimum redemption points is required")
    @Positive
    private Integer minimumRedemptionPoints;

    @Positive
    private Integer pointsExpiryDays;

    @Positive
    private Integer referralBonusPoints;

    @Positive
    private Integer signupBonusPoints;

    @Positive
    private Integer birthdayBonusPoints;

    @Positive
    private Integer reviewBonusPoints;

    private Boolean isActive = true;

    @NotBlank(message = "Program type is required")
    private String programType; // POINTS, CASHBACK, HYBRID

    private Map<String, Object> additionalRules;

    @Valid
    private List<LoyaltyTierRequest> tiers;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoyaltyTierRequest {

        @NotBlank(message = "Tier name is required")
        @Size(min = 2, max = 100)
        private String name;

        @NotNull(message = "Minimum points is required")
        @PositiveOrZero
        private Integer minimumPoints;

        @NotNull(message = "Points multiplier is required")
        @Positive
        private BigDecimal pointsMultiplier;

        @PositiveOrZero
        private BigDecimal discountPercent;

        private Boolean freeShipping = false;

        private Boolean prioritySupport = false;

        private Boolean earlyAccess = false;

        private Boolean exclusiveOffers = false;

        @PositiveOrZero
        private Integer birthdayMultiplier;

        private String badgeColor;

        private String badgeIcon;

        private Integer sortOrder;

        private String benefits; // JSON or semicolon-separated
    }
}
