package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseOrderResponse {
    private Long id;
    private String orderNumber;
    private Long supplierId;
    private String supplierName;
    private Long warehouseId;
    private String warehouseName;
    private String status; // DRAFT, SUBMITTED, CONFIRMED, SHIPPED, PARTIALLY_RECEIVED, RECEIVED, CANCELLED
    private LocalDate expectedDeliveryDate;
    private LocalDate actualDeliveryDate;
    private String notes;
    private String shippingMethod;
    private BigDecimal subtotal;
    private BigDecimal shippingCost;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String paymentTerms;
    private String paymentStatus;
    private String currency;
    private Integer totalItems;
    private Integer receivedItems;
    private List<PurchaseOrderItemResponse> items;
    private List<GoodsReceiptResponse> goodsReceipts;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PurchaseOrderItemResponse {
        private Long id;
        private UUID productId;
        private String productName;
        private String productSku;
        private Long variantId;
        private String variantName;
        private Integer quantity;
        private Integer receivedQuantity;
        private BigDecimal unitCost;
        private BigDecimal taxRate;
        private BigDecimal discountPercent;
        private BigDecimal lineTotal;
        private String notes;
        private String status;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GoodsReceiptResponse {
        private Long id;
        private String receiptNumber;
        private LocalDateTime receivedAt;
        private String receivedBy;
        private String notes;
        private String status;
        private Integer totalItemsReceived;
    }
}
