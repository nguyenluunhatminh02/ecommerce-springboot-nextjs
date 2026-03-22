package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "warehouse_stocks", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"warehouse_id", "product_variant_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WarehouseStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id")
    private ProductVariant productVariant;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    @Builder.Default
    private Integer reservedQuantity = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer minStockLevel = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer maxStockLevel = 10000;

    @Column(nullable = false)
    @Builder.Default
    private Integer reorderPoint = 10;

    @Column(nullable = false)
    @Builder.Default
    private Integer reorderQuantity = 100;

    private String binLocation;

    private String shelfLocation;

    private String zoneCode;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    private LocalDateTime lastRestockedAt;

    private LocalDateTime lastPickedAt;

    @Column(nullable = false)
    @Builder.Default
    private Double unitWeight = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Double unitVolume = 0.0;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Integer getAvailableQuantity() {
        return quantity - reservedQuantity;
    }

    public boolean isLowStock() {
        return getAvailableQuantity() <= minStockLevel;
    }

    public boolean needsReorder() {
        return getAvailableQuantity() <= reorderPoint;
    }

    public boolean isOutOfStock() {
        return getAvailableQuantity() <= 0;
    }

    public void reserve(Integer qty) {
        if (qty > getAvailableQuantity()) {
            throw new IllegalArgumentException("Insufficient available stock");
        }
        this.reservedQuantity += qty;
    }

    public void releaseReservation(Integer qty) {
        this.reservedQuantity = Math.max(0, this.reservedQuantity - qty);
    }

    public void deductStock(Integer qty) {
        if (qty > this.quantity) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        this.quantity -= qty;
        this.reservedQuantity = Math.max(0, this.reservedQuantity - qty);
        this.lastPickedAt = LocalDateTime.now();
    }

    public void addStock(Integer qty) {
        this.quantity += qty;
        this.lastRestockedAt = LocalDateTime.now();
    }
}
