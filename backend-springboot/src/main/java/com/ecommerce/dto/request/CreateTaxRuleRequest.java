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
public class CreateTaxRuleRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 200)
    private String name;

    private String description;

    @NotNull(message = "Tax rate is required")
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    private BigDecimal rate;

    @NotBlank(message = "Tax type is required")
    private String taxType; // VAT, GST, SALES_TAX, EXCISE, CUSTOMS

    @NotBlank(message = "Country is required")
    private String country;

    private String state;

    private String city;

    private String postalCode;

    private String postalCodeRange; // e.g., "10000-20000"

    private Boolean isCompound = false;

    private Integer priority = 0;

    private Boolean isActive = true;

    private LocalDateTime validFrom;

    private LocalDateTime validTo;

    // Tax applies to these categories/products
    private List<Long> categoryIds;

    private List<Long> productIds;

    private Boolean appliesToShipping = false;

    private Boolean appliesToDigital = true;

    private Boolean taxInclusive = false;

    private String taxRegistrationNumber;

    private String taxClass; // STANDARD, REDUCED, ZERO, EXEMPT
}
