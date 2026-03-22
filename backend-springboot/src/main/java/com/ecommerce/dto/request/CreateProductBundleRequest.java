package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import java.util.UUID;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateProductBundleRequest {

    @NotBlank(message = "Bundle name is required")
    @Size(min = 2, max = 300)
    private String name;

    private String description;

    @NotBlank(message = "Slug is required")
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Slug must be URL-friendly")
    private String slug;

    @NotNull(message = "Bundle price is required")
    @Positive
    private BigDecimal bundlePrice;

    @Positive
    private BigDecimal compareAtPrice;

    private String imageUrl;

    @NotBlank(message = "Bundle type is required")
    private String bundleType; // FIXED, MIX_AND_MATCH, BUY_X_GET_Y

    private Boolean isActive = true;

    @Positive
    private Integer maxQuantity;

    @PositiveOrZero
    private BigDecimal discountPercent;

    private UUID shopId;

    private java.util.List<BundleItemRequest> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BundleItemRequest {

        @NotNull(message = "Product ID is required")
        private UUID productId;

        private Long variantId;

        @NotNull(message = "Quantity is required")
        @Positive
        private Integer quantity;

        @PositiveOrZero
        private BigDecimal discountPercent;

        private Boolean isOptional = false;

        private Integer sortOrder;
    }
}
