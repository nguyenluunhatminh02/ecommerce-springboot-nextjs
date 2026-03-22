package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import java.util.UUID;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePriceAlertRequest {

    @NotNull(message = "Product ID is required")
    private UUID productId;

    private Long variantId;

    @NotNull(message = "Target price is required")
    @Positive
    private BigDecimal targetPrice;

    private String alertType = "PRICE_DROP"; // PRICE_DROP, BACK_IN_STOCK, PRICE_MATCH

    private Boolean emailNotification = true;

    private Boolean pushNotification = false;

    private Boolean smsNotification = false;
}
