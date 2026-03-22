package com.ecommerce.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScrapedReviewDTO {

    private String source;

    @JsonProperty("source_product_id")
    private String sourceProductId;

    private Integer rating;

    private String comment;

    @JsonProperty("reviewer_name")
    private String reviewerName;

    @JsonProperty("review_date")
    private String reviewDate;

    @Builder.Default
    private List<String> images = new ArrayList<>();

    @JsonProperty("is_verified")
    @Builder.Default
    private Boolean isVerified = false;
}
