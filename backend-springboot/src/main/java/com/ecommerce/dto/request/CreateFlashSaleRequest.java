package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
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
public class CreateFlashSaleRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 200)
    private String name;

    @Size(max = 2000)
    private String description;

    private String bannerImage;

    private String thumbnailImage;

    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    private LocalDateTime endTime;

    @Min(0)
    private Integer maxParticipants = 0;

    private List<FlashSaleItemRequest> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FlashSaleItemRequest {
        @NotNull(message = "Product ID is required")
        private UUID productId;

        private Long productVariantId;

        @NotNull(message = "Sale price is required")
        @Positive
        private BigDecimal salePrice;

        @NotNull(message = "Total stock is required")
        @Positive
        private Integer totalStock;

        @Min(0)
        private Integer maxPerCustomer = 0;
    }
}
