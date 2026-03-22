package com.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
public class CreateProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 500, message = "Product name must not exceed 500 characters")
    private String name;

    @Size(max = 1000)
    private String shortDescription;

    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;

    private BigDecimal compareAtPrice;
    private BigDecimal costPrice;
    private String currency;

    @NotNull(message = "Quantity is required")
    private Integer quantity;

    private Integer lowStockThreshold;
    private Double weight;
    private String weightUnit;
    private Double length;
    private Double width;
    private Double height;
    private String dimensionUnit;

    @NotNull(message = "Category is required")
    private UUID categoryId;

    private UUID brandId;

    private Boolean isFeatured;
    private Boolean isDigital;
    private Boolean requiresShipping;
    private Boolean isTaxable;
    private BigDecimal taxRate;

    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;

    private List<ProductImageRequest> images;
    private List<ProductVariantRequest> variants;
    private List<ProductAttributeValueRequest> attributeValues;
    private List<UUID> tagIds;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductImageRequest {
        private String url;
        private String altText;
        private Integer sortOrder;
        private Boolean isPrimary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductVariantRequest {
        private String name;
        private String sku;
        private BigDecimal price;
        private BigDecimal compareAtPrice;
        private Integer quantity;
        private String imageUrl;
        private Double weight;
        private String barcode;
        private List<VariantOptionRequest> options;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VariantOptionRequest {
        private String optionName;
        private String optionValue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductAttributeValueRequest {
        private UUID attributeId;
        private String value;
        private String displayValue;
        private String colorCode;
    }
}
