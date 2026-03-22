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
public class AffiliateProgramResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal defaultCommissionRate;
    private String commissionType;
    private Integer cookieDurationDays;
    private BigDecimal minimumPayoutAmount;
    private String paymentFrequency;
    private Boolean autoApprove;
    private Boolean requireApproval;
    private String termsAndConditions;
    private Boolean isActive;
    private Integer totalAffiliates;
    private BigDecimal totalCommissionsPaid;
    private Integer totalReferrals;
    private BigDecimal totalRevenue;
    private List<AffiliateTierResponse> tiers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AffiliateTierResponse {
        private Long id;
        private String name;
        private BigDecimal commissionRate;
        private BigDecimal minimumSalesAmount;
        private Integer minimumReferrals;
        private BigDecimal bonusRate;
        private String benefits;
        private Integer affiliateCount;
    }
}
