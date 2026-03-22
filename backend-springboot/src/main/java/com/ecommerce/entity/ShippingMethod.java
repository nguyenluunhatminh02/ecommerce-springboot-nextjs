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
@Table(name = "shipping_methods")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String carrier; // FEDEX, UPS, USPS, DHL, etc.

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ShippingType type = ShippingType.STANDARD;

    @Column(nullable = false)
    private BigDecimal baseRate;

    private BigDecimal perItemRate;

    private BigDecimal perWeightRate;

    private BigDecimal freeShippingThreshold;

    @Column(nullable = false)
    private Integer minDeliveryDays;

    @Column(nullable = false)
    private Integer maxDeliveryDays;

    @Column(nullable = false)
    @Builder.Default
    private Double maxWeight = 0.0; // 0 = unlimited

    @Column(nullable = false)
    @Builder.Default
    private Double maxLength = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Double maxWidth = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Double maxHeight = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean trackingAvailable = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean signatureRequired = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean insuranceAvailable = false;

    @Column(nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @JsonIgnore
    @OneToMany(mappedBy = "shippingMethod", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ShippingZoneRate> zoneRates = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public BigDecimal calculateShippingCost(Double weight, Integer itemCount, BigDecimal orderAmount) {
        if (freeShippingThreshold != null && orderAmount.compareTo(freeShippingThreshold) >= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = baseRate;
        if (perItemRate != null) {
            total = total.add(perItemRate.multiply(BigDecimal.valueOf(itemCount)));
        }
        if (perWeightRate != null && weight != null) {
            total = total.add(perWeightRate.multiply(BigDecimal.valueOf(weight)));
        }
        return total;
    }

    public String getEstimatedDelivery() {
        if (minDeliveryDays.equals(maxDeliveryDays)) {
            return minDeliveryDays + " days";
        }
        return minDeliveryDays + "-" + maxDeliveryDays + " days";
    }

    public enum ShippingType {
        STANDARD, EXPRESS, OVERNIGHT, SAME_DAY, ECONOMY, FREIGHT, PICKUP
    }
}
