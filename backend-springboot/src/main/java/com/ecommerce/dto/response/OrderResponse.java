package com.ecommerce.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private UUID id;
    private String orderNumber;
    private String status;
    private String paymentStatus;
    private String paymentMethod;
    private BigDecimal subtotal;
    private BigDecimal shippingFee;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String currency;
    private String couponCode;
    private String note;
    private ShippingAddressResponse shippingAddress;
    private List<OrderItemResponse> items;
    private ShipmentResponse shipment;
    private LocalDateTime confirmedAt;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;
    private String cancelReason;
    private LocalDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShippingAddressResponse {
        private String fullName;
        private String phone;
        private String addressLine1;
        private String addressLine2;
        private String district;
        private String city;
        private String province;
        private String country;
        private String postalCode;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemResponse {
        private UUID id;
        private UUID productId;
        private String productName;
        private String productSlug;
        private String productSku;
        private String productImage;
        private String variantName;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
        private Boolean isReviewed;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShipmentResponse {
        private String carrier;
        private String trackingNumber;
        private String trackingUrl;
        private String status;
        private LocalDateTime estimatedDelivery;
        private LocalDateTime deliveredAt;
    }
}
