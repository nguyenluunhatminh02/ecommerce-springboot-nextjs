package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingMethodResponse {
    private Long id;
    private String name;
    private String description;
    private String carrier;
    private String shippingType;
    private BigDecimal flatRate;
    private BigDecimal freeShippingThreshold;
    private Integer estimatedMinDays;
    private Integer estimatedMaxDays;
    private String estimatedDelivery;
    private BigDecimal maxWeight;
    private BigDecimal maxWidth;
    private BigDecimal maxHeight;
    private BigDecimal maxLength;
    private Boolean trackingAvailable;
    private Boolean signatureRequired;
    private Boolean insuranceAvailable;
    private BigDecimal insuranceFee;
    private Boolean isActive;
    private Integer sortOrder;
    private Integer totalShipments;
    private BigDecimal averageDeliveryDays;
    private Double onTimeDeliveryRate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
