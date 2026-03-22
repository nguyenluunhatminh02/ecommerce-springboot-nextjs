package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollectionResponse {
    private Long id;
    private String name;
    private String description;
    private String slug;
    private String imageUrl;
    private String bannerUrl;
    private String collectionType;
    private Boolean isActive;
    private Boolean isFeatured;
    private Integer sortOrder;
    private Integer productCount;
    private String ruleLogic;
    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;
    private List<ProductResponse> products;
    private List<CollectionRuleResponse> rules;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CollectionRuleResponse {
        private Long id;
        private String field;
        private String operator;
        private String value;
    }
}
