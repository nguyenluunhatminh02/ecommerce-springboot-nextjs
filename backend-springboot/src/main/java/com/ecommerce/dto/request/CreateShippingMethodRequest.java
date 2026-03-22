package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateShippingMethodRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 200)
    private String name;

    private String description;

    @NotBlank(message = "Carrier is required")
    private String carrier; // FEDEX, UPS, USPS, DHL, LOCAL, CUSTOM

    @NotBlank(message = "Shipping type is required")
    private String shippingType; // FLAT_RATE, FREE, WEIGHT_BASED, PRICE_BASED, CALCULATED, LOCAL_PICKUP

    @PositiveOrZero
    private BigDecimal flatRate;

    @PositiveOrZero
    private BigDecimal freeShippingThreshold;

    @Positive
    private Integer estimatedMinDays;

    @Positive
    private Integer estimatedMaxDays;

    @PositiveOrZero
    private BigDecimal maxWeight;

    @PositiveOrZero
    private BigDecimal maxWidth;

    @PositiveOrZero
    private BigDecimal maxHeight;

    @PositiveOrZero
    private BigDecimal maxLength;

    private Boolean trackingAvailable = true;

    private Boolean signatureRequired = false;

    private Boolean insuranceAvailable = false;

    @PositiveOrZero
    private BigDecimal insuranceFee;

    private Boolean isActive = true;

    private Integer sortOrder;

    private List<ShippingZoneRateRequest> zoneRates;

    private List<WeightRateRequest> weightRates;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ShippingZoneRateRequest {

        @NotNull(message = "Shipping zone ID is required")
        private Long shippingZoneId;

        @NotNull(message = "Rate is required")
        @PositiveOrZero
        private BigDecimal rate;

        @PositiveOrZero
        private BigDecimal additionalItemRate;

        @Positive
        private Integer estimatedMinDays;

        @Positive
        private Integer estimatedMaxDays;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WeightRateRequest {

        @NotNull(message = "Min weight is required")
        @PositiveOrZero
        private BigDecimal minWeight;

        @NotNull(message = "Max weight is required")
        @Positive
        private BigDecimal maxWeight;

        @NotNull(message = "Rate is required")
        @PositiveOrZero
        private BigDecimal rate;
    }
}
