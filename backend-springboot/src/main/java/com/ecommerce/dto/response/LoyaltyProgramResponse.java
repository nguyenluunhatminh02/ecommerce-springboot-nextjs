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
public class LoyaltyProgramResponse {
    private Long id;
    private String name;
    private String description;
    private String programType;
    private Integer pointsPerCurrencyUnit;
    private BigDecimal currencyPerPoint;
    private Integer minimumRedemptionPoints;
    private Integer pointsExpiryDays;
    private Integer referralBonusPoints;
    private Integer signupBonusPoints;
    private Integer birthdayBonusPoints;
    private Integer reviewBonusPoints;
    private Boolean isActive;
    private Integer totalMembers;
    private Long totalPointsIssued;
    private Long totalPointsRedeemed;
    private List<LoyaltyTierResponse> tiers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoyaltyTierResponse {
        private Long id;
        private String name;
        private Integer minimumPoints;
        private BigDecimal pointsMultiplier;
        private BigDecimal discountPercent;
        private Boolean freeShipping;
        private Boolean prioritySupport;
        private Boolean earlyAccess;
        private Boolean exclusiveOffers;
        private Integer birthdayMultiplier;
        private String badgeColor;
        private String badgeIcon;
        private Integer memberCount;
        private String benefits;
    }
}
