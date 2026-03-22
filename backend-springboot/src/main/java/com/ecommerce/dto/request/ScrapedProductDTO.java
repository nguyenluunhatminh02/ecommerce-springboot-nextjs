package com.ecommerce.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScrapedProductDTO {

    private String source;

    @JsonProperty("source_id")
    private String sourceId;

    private String name;

    private String slug;

    private String description;

    @JsonProperty("short_description")
    private String shortDescription;

    private Double price;

    @JsonProperty("original_price")
    private Double originalPrice;

    private String currency;

    @JsonProperty("category_name")
    private String categoryName;

    @JsonProperty("category_path")
    private String categoryPath;

    @JsonProperty("brand_name")
    private String brandName;

    @JsonProperty("shop_name")
    private String shopName;

    @JsonProperty("shop_location")
    private String shopLocation;

    @Builder.Default
    private List<String> images = new ArrayList<>();

    private Double rating;

    @JsonProperty("total_reviews")
    @Builder.Default
    private Integer totalReviews = 0;

    @JsonProperty("total_sold")
    @Builder.Default
    private Integer totalSold = 0;

    @Builder.Default
    private Integer quantity = 100;

    private Map<String, Object> specifications;

    @JsonProperty("scraped_at")
    private String scrapedAt;
}
