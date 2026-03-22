package com.ecommerce.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePurchaseOrderRequest {

    @NotNull(message = "Supplier ID is required")
    private Long supplierId;

    @NotNull(message = "Warehouse ID is required")
    private Long warehouseId;

    @NotNull(message = "Expected delivery date is required")
    @Future
    private LocalDate expectedDeliveryDate;

    private String notes;

    private String shippingMethod;

    @PositiveOrZero
    private BigDecimal shippingCost;

    @PositiveOrZero
    private BigDecimal taxAmount;

    @PositiveOrZero
    private BigDecimal discountAmount;

    private String paymentTerms;

    private String currency = "USD";

    @NotEmpty(message = "At least one item is required")
    @Valid
    private List<PurchaseOrderItemRequest> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PurchaseOrderItemRequest {

        @NotNull(message = "Product ID is required")
        private UUID productId;

        private Long variantId;

        @NotNull(message = "Quantity is required")
        @Positive
        private Integer quantity;

        @NotNull(message = "Unit cost is required")
        @Positive
        private BigDecimal unitCost;

        @PositiveOrZero
        private BigDecimal taxRate;

        @PositiveOrZero
        private BigDecimal discountPercent;

        private String notes;
    }
}
