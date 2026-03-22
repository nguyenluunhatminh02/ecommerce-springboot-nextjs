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
public class ProductResponse {
    private UUID id;
    private String name;
    private String slug;
    private String sku;
    private String shortDescription;
    private String description;
    private BigDecimal price;
    private BigDecimal compareAtPrice;
    private String currency;
    private Integer quantity;
    private Integer lowStockThreshold;
    private Double weight;
    private String weightUnit;
    private String status;
    private Boolean isFeatured;
    private Boolean isDigital;
    private Boolean requiresShipping;
    private BigDecimal averageRating;
    private Integer totalReviews;
    private Integer totalSold;
    private Long viewCount;
    private BigDecimal discountPercentage;
    private String metaTitle;
    private String metaDescription;
    private CategoryResponse category;
    private ShopSummaryResponse shop;
    private BrandResponse brand;
    private List<ProductImageResponse> images;
    private List<ProductVariantResponse> variants;
    private List<ProductAttributeValueResponse> attributeValues;
    private List<TagResponse> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductImageResponse {
        private UUID id;
        private String url;
        private String thumbnailUrl;
        private String altText;
        private Integer sortOrder;
        private Boolean isPrimary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductVariantResponse {
        private UUID id;
        private String name;
        private String sku;
        private BigDecimal price;
        private BigDecimal compareAtPrice;
        private Integer quantity;
        private String imageUrl;
        private Boolean isActive;
        private List<VariantOptionResponse> options;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VariantOptionResponse {
        private String optionName;
        private String optionValue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductAttributeValueResponse {
        private UUID attributeId;
        private String attributeName;
        private String value;
        private String displayValue;
        private String colorCode;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShopSummaryResponse {
        private UUID id;
        private String name;
        private String slug;
        private String logoUrl;
        private BigDecimal averageRating;
        private Integer totalProducts;
        private Boolean isVerified;
    }
}
