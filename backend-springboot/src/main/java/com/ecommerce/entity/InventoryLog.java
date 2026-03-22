package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventory_logs", indexes = {
    @Index(name = "idx_inventory_log_product", columnList = "product_id"),
    @Index(name = "idx_inventory_log_type", columnList = "type")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;

    @Column(name = "type", nullable = false, length = 30)
    private String type; // IN, OUT, ADJUSTMENT, RETURN

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "previous_quantity", nullable = false)
    private Integer previousQuantity;

    @Column(name = "new_quantity", nullable = false)
    private Integer newQuantity;

    @Column(name = "reference_type", length = 50)
    private String referenceType; // ORDER, MANUAL, IMPORT, RETURN

    @Column(name = "reference_id", length = 100)
    private String referenceId;

    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "performed_by", length = 255)
    private String performedBy;
}
