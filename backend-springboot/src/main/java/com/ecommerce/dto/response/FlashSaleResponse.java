package com.ecommerce.dto.response;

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
public class FlashSaleResponse {
    private Long id;
    private String name;
    private String description;
    private String slug;
    private String bannerUrl;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status; // UPCOMING, ACTIVE, ENDED, CANCELLED
    private Boolean isActive;
    private Integer totalProducts;
    private Integer totalSold;
    private BigDecimal totalRevenue;
    private Long remainingTimeSeconds;
    private List<FlashSaleItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FlashSaleItemResponse {
        private Long id;
        private UUID productId;
        private String productName;
        private String productSlug;
        private String productImageUrl;
        private BigDecimal originalPrice;
        private BigDecimal salePrice;
        private BigDecimal discountPercent;
        private Integer totalQuantity;
        private Integer soldQuantity;
        private Integer remainingQuantity;
        private Integer maxPerCustomer;
        private Double soldPercentage;
        private Boolean isAvailable;
    }
}
