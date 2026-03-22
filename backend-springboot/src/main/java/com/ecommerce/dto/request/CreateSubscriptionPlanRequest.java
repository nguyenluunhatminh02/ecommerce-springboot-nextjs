package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSubscriptionPlanRequest {

    @NotBlank(message = "Plan name is required")
    @Size(min = 2, max = 200)
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @Positive
    private BigDecimal price;

    @NotBlank(message = "Billing interval is required")
    private String billingInterval; // MONTHLY, QUARTERLY, YEARLY

    @Positive
    private Integer trialDays;

    private String features; // JSON array of feature strings

    @NotNull(message = "Product ID is required")
    private UUID productId;

    @Positive
    private Integer quantity;

    @PositiveOrZero
    private BigDecimal discountPercent;

    private Boolean isActive = true;

    @Min(1)
    private Integer maxSubscribers;

    private Boolean autoRenew = true;

    private String cancellationPolicy; // ANYTIME, END_OF_PERIOD, NO_CANCEL

    @PositiveOrZero
    private BigDecimal setupFee;

    private List<Long> includedProductIds;

    private String currency = "USD";

    private Integer sortOrder;
}
