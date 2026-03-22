package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "stock_transfer_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockTransferItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_transfer_id", nullable = false)
    private StockTransfer stockTransfer;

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
    private Integer receivedQuantity = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer damagedQuantity = 0;

    private String notes;

    @Column(nullable = false)
    @Builder.Default
    private Double weight = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Double volume = 0.0;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public Integer getPendingQuantity() {
        return quantity - receivedQuantity - damagedQuantity;
    }

    public boolean isFullyReceived() {
        return receivedQuantity >= quantity;
    }
}
