package com.ecommerce.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSupplierRequest {

    @NotBlank(message = "Company name is required")
    @Size(min = 2, max = 200)
    private String companyName;

    @NotBlank(message = "Contact name is required")
    @Size(min = 2, max = 100)
    private String contactName;

    @NotBlank(message = "Email is required")
    @Email
    private String email;

    @NotBlank(message = "Phone is required")
    private String phone;

    private String website;

    @NotBlank(message = "Address is required")
    private String addressLine1;

    private String addressLine2;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Postal code is required")
    private String postalCode;

    @NotBlank(message = "Country is required")
    private String country;

    private String taxId;

    private String bankName;

    private String bankAccountNumber;

    private String bankRoutingNumber;

    private String paymentTerms; // NET_30, NET_60, PREPAID, COD

    @NotBlank(message = "Currency is required")
    private String currency;

    @Min(0)
    @Max(5)
    private Integer rating;

    private String notes;

    private String category; // MANUFACTURER, DISTRIBUTOR, WHOLESALER, etc.

    @Min(1)
    @Max(365)
    private Integer leadTimeDays;

    @PositiveOrZero
    private BigDecimal minimumOrderAmount;

    private Boolean isActive = true;

    @Valid
    private List<SupplierProductRequest> products;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SupplierProductRequest {

        @NotNull(message = "Product ID is required")
        private UUID productId;

        @NotNull(message = "Unit cost is required")
        @Positive
        private BigDecimal unitCost;

        @NotNull(message = "Minimum order quantity is required")
        @Positive
        private Integer minimumOrderQuantity;

        @Positive
        private Integer leadTimeDays;

        private String supplierSku;

        private Boolean isPrimary = false;
    }
}
