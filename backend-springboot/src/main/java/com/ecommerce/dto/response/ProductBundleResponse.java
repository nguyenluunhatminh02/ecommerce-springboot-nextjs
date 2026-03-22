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
public class ProductBundleResponse {
    private Long id;
    private String name;
    private String description;
    private String slug;
    private BigDecimal bundlePrice;
    private BigDecimal compareAtPrice;
    private BigDecimal savings;
    private BigDecimal savingsPercentage;
    private String imageUrl;
    private String bundleType;
    private Boolean isActive;
    private Integer maxQuantity;
    private BigDecimal discountPercent;
    private UUID shopId;
    private String shopName;
    private Integer totalItemsSold;
    private BigDecimal totalRevenue;
    private List<BundleItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BundleItemResponse {
        private Long id;
        private UUID productId;
        private String productName;
        private String productSlug;
        private String productImageUrl;
        private BigDecimal productPrice;
        private Long variantId;
        private String variantName;
        private Integer quantity;
        private BigDecimal discountPercent;
        private BigDecimal effectivePrice;
        private Boolean isOptional;
        private Integer sortOrder;
        private Boolean inStock;
    }
}
