package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "price_alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id")
    private ProductVariant productVariant;

    @Column(nullable = false)
    private BigDecimal targetPrice;

    @Column(nullable = false)
    private BigDecimal currentPrice;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AlertType alertType = AlertType.PRICE_DROP;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AlertStatus status = AlertStatus.ACTIVE;

    @Column(nullable = false)
    @Builder.Default
    private Boolean emailNotification = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean pushNotification = true;

    private LocalDateTime triggeredAt;

    private LocalDateTime notifiedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public boolean shouldTrigger(BigDecimal newPrice) {
        return switch (alertType) {
            case PRICE_DROP -> newPrice.compareTo(targetPrice) <= 0;
            case BACK_IN_STOCK -> true;
            case ANY_CHANGE -> newPrice.compareTo(currentPrice) != 0;
        };
    }

    public enum AlertType {
        PRICE_DROP, BACK_IN_STOCK, ANY_CHANGE
    }

    public enum AlertStatus {
        ACTIVE, TRIGGERED, EXPIRED, CANCELLED
    }
}
