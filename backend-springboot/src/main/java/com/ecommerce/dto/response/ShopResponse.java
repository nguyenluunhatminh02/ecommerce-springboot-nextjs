package com.ecommerce.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopResponse {
    private UUID id;
    private UUID userId;
    private String name;
    private String slug;
    private String description;
    private String logoUrl;
    private String bannerUrl;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String country;
    private BigDecimal averageRating;
    private Integer totalReviews;
    private Integer totalProducts;
    private Integer totalFollowers;
    private Boolean isVerified;
    private Boolean isFeatured;
    private BigDecimal commissionRate;
    private String websiteUrl;
    private String facebookUrl;
    private String instagramUrl;
    private String returnPolicy;
    private String shippingPolicy;
    private Boolean isFollowing;
    private LocalDateTime createdAt;
}
