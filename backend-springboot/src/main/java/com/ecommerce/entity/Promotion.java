package com.ecommerce.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "promotions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String termsAndConditions;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PromotionType type;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DiscountApplyType discountApplyType = DiscountApplyType.ORDER;

    @Column(nullable = false)
    private BigDecimal discountValue;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isPercentage = true;

    private BigDecimal maximumDiscountAmount;

    private BigDecimal minimumOrderAmount;

    private Integer minimumItemQuantity;

    @Column(nullable = false)
    private LocalDateTime startDate;

    @Column(nullable = false)
    private LocalDateTime endDate;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isStackable = false; // can combine with other promos

    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer usageLimit = 0; // 0 = unlimited

    @Column(nullable = false)
    @Builder.Default
    private Integer usageCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer usageLimitPerCustomer = 0;

    private String eligibleCustomerGroups; // JSON array

    private String bannerImage;

    private String thumbnailImage;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
        name = "promotion_products",
        joinColumns = @JoinColumn(name = "promotion_id"),
        inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    @Builder.Default
    private List<Product> applicableProducts = new ArrayList<>();

    @JsonIgnore
    @ManyToMany
    @JoinTable(
        name = "promotion_categories",
        joinColumns = @JoinColumn(name = "promotion_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    @Builder.Default
    private List<Category> applicableCategories = new ArrayList<>();

    @JsonIgnore
    @ManyToMany
    @JoinTable(
        name = "promotion_brands",
        joinColumns = @JoinColumn(name = "promotion_id"),
        inverseJoinColumns = @JoinColumn(name = "brand_id")
    )
    @Builder.Default
    private List<Brand> applicableBrands = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public boolean isCurrentlyActive() {
        LocalDateTime now = LocalDateTime.now();
        return isActive && now.isAfter(startDate) && now.isBefore(endDate);
    }

    public boolean hasReachedUsageLimit() {
        return usageLimit > 0 && usageCount >= usageLimit;
    }

    public BigDecimal calculateDiscount(BigDecimal orderAmount) {
        BigDecimal discount;
        if (isPercentage) {
            discount = orderAmount.multiply(discountValue).divide(BigDecimal.valueOf(100));
            if (maximumDiscountAmount != null && discount.compareTo(maximumDiscountAmount) > 0) {
                discount = maximumDiscountAmount;
            }
        } else {
            discount = discountValue;
        }
        return discount.min(orderAmount);
    }

    public enum PromotionType {
        PERCENTAGE_OFF, FIXED_AMOUNT_OFF, BUY_X_GET_Y, FREE_SHIPPING, BUNDLE_DEAL, BOGO
    }

    public enum DiscountApplyType {
        ORDER, PRODUCT, CATEGORY, BRAND, SHIPPING
    }
}
