package com.ecommerce.dto.response;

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
public class SupplierResponse {
    private Long id;
    private String companyName;
    private String contactName;
    private String email;
    private String phone;
    private String website;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String fullAddress;
    private String taxId;
    private String paymentTerms;
    private String currency;
    private Integer rating;
    private String notes;
    private String category;
    private Integer leadTimeDays;
    private BigDecimal minimumOrderAmount;
    private Boolean isActive;
    private Integer totalProducts;
    private Integer totalOrders;
    private BigDecimal totalOrderValue;
    private List<SupplierProductResponse> products;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SupplierProductResponse {
        private Long id;
        private UUID productId;
        private String productName;
        private String productSku;
        private BigDecimal unitCost;
        private Integer minimumOrderQuantity;
        private Integer leadTimeDays;
        private String supplierSku;
        private Boolean isPrimary;
    }
}
