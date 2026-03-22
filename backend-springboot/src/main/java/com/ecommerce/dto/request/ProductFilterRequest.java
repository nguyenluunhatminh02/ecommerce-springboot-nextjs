package com.ecommerce.dto.request;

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
public class ProductFilterRequest {
    private String keyword;
    private UUID categoryId;
    private UUID brandId;
    private UUID shopId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minRating;
    private Boolean isFeatured;
    private Boolean inStock;
    private List<String> tags;
    private List<AttributeFilter> attributes;
    private String sortBy = "createdAt"; // price, name, rating, sold, views
    private String sortDirection = "DESC";
    private Integer page = 0;
    private Integer size = 20;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttributeFilter {
        private UUID attributeId;
        private List<String> values;
    }
}
