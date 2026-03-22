package com.ecommerce.dto.request;

import jakarta.validation.Valid;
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
public class CreateAffiliateProgramRequest {

    @NotBlank(message = "Program name is required")
    @Size(min = 2, max = 200)
    private String name;

    private String description;

    @NotNull(message = "Default commission rate is required")
    @DecimalMin("0.01")
    @DecimalMax("100.00")
    private BigDecimal defaultCommissionRate;

    @NotBlank(message = "Commission type is required")
    private String commissionType; // PERCENTAGE, FIXED

    @NotNull(message = "Cookie duration days is required")
    @Positive
    private Integer cookieDurationDays;

    @NotNull(message = "Minimum payout amount is required")
    @Positive
    private BigDecimal minimumPayoutAmount;

    @NotBlank(message = "Payment frequency is required")
    private String paymentFrequency; // WEEKLY, BIWEEKLY, MONTHLY

    private Boolean autoApprove = false;

    private Boolean requireApproval = true;

    private String termsAndConditions;

    private Boolean isActive = true;

    @Valid
    private List<AffiliateTierRequest> tiers;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AffiliateTierRequest {

        @NotBlank(message = "Tier name is required")
        private String name;

        @NotNull(message = "Commission rate is required")
        @DecimalMin("0.01")
        @DecimalMax("100.00")
        private BigDecimal commissionRate;

        @NotNull(message = "Minimum sales required")
        @PositiveOrZero
        private BigDecimal minimumSalesAmount;

        @PositiveOrZero
        private Integer minimumReferrals;

        private BigDecimal bonusRate;

        private String benefits;

        private Integer sortOrder;
    }
}

