package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateGiftCardRequest {

    @NotNull(message = "Initial balance is required")
    @Positive(message = "Balance must be positive")
    @DecimalMax(value = "10000", message = "Maximum gift card value is 10000")
    private BigDecimal initialBalance;

    private String currency = "USD";

    private String type = "STANDARD"; // STANDARD, PREMIUM, CORPORATE, PROMOTIONAL

    private String recipientEmail;

    private String recipientName;

    private String senderName;

    @Size(max = 500)
    private String personalMessage;

    private String templateDesign;

    private Boolean isDigital = true;

    private Integer validityDays = 365;
}
