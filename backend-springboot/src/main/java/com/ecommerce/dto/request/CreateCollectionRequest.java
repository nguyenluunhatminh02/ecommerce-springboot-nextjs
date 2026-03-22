package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCollectionRequest {

    @NotBlank(message = "Collection name is required")
    @Size(min = 2, max = 200)
    private String name;

    private String description;

    @NotBlank(message = "Slug is required")
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Slug must be URL-friendly")
    private String slug;

    private String imageUrl;

    private String bannerUrl;

    @NotBlank(message = "Collection type is required")
    private String collectionType; // MANUAL, AUTOMATED

    private Boolean isActive = true;

    private Boolean isFeatured = false;

    private Integer sortOrder;

    // For manual collections
    private List<Long> productIds;

    // For automated collections
    private List<CollectionRuleRequest> rules;

    private String ruleLogic; // ALL, ANY

    // SEO fields
    private String metaTitle;

    private String metaDescription;

    private String metaKeywords;

    private Map<String, Object> metadata;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CollectionRuleRequest {

        @NotBlank(message = "Field is required")
        private String field; // TITLE, PRICE, CATEGORY, BRAND, TAG, STOCK, RATING, VENDOR

        @NotBlank(message = "Operator is required")
        private String operator; // EQUALS, NOT_EQUALS, GREATER_THAN, LESS_THAN, CONTAINS, STARTS_WITH, ENDS_WITH

        @NotBlank(message = "Value is required")
        private String value;
    }
}
