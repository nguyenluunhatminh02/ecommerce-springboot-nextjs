package com.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(max = 200)
    private String name;

    private String description;
    private String imageUrl;
    private String iconUrl;
    private String bannerUrl;
    private UUID parentId;
    private Integer sortOrder;
    private Boolean isFeatured;
    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;
}
