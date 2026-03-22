package com.ecommerce.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {
    private UUID id;
    private List<CartItemResponse> items;
    private String couponCode;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal shippingFee;
    private BigDecimal total;
    private Integer totalItems;
    private String note;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CartItemResponse {
        private UUID id;
        private UUID productId;
        private String productName;
        private String productSlug;
        private String productImage;
        private UUID variantId;
        private String variantName;
        private UUID shopId;
        private String shopName;
        private String shopSlug;
        private BigDecimal price;
        private BigDecimal compareAtPrice;
        private Integer quantity;
        private Integer maxQuantity;
        private BigDecimal subtotal;
        private Boolean selected;
        private Boolean inStock;
        private String note;
    }
}
