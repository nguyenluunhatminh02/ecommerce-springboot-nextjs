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
public class ReturnRequestResponse {
    private Long id;
    private String returnNumber;
    private UUID orderId;
    private String orderNumber;
    private UUID userId;
    private String userName;
    private String status; // PENDING, APPROVED, REJECTED, SHIPPED, RECEIVED, REFUNDED, EXCHANGED, CLOSED
    private String reason;
    private String reasonCategory;
    private String description;
    private List<String> imageUrls;
    private String resolutionType; // REFUND, EXCHANGE, STORE_CREDIT
    private BigDecimal refundAmount;
    private String refundMethod;
    private String refundStatus;
    private Long exchangeProductId;
    private String exchangeProductName;
    private String adminNotes;
    private String trackingNumber;
    private String returnShippingLabel;
    private List<ReturnItemResponse> items;
    private LocalDateTime approvedAt;
    private LocalDateTime shippedAt;
    private LocalDateTime receivedAt;
    private LocalDateTime refundedAt;
    private LocalDateTime closedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReturnItemResponse {
        private Long id;
        private Long orderItemId;
        private String productName;
        private String productImageUrl;
        private String variantName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;
        private String reason;
        private String condition;
        private String status;
    }
}
