package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_attribute_values", indexes = {
    @Index(name = "idx_attr_value_product", columnList = "product_id"),
    @Index(name = "idx_attr_value_attribute", columnList = "attribute_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductAttributeValue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_id", nullable = false)
    private ProductAttribute attribute;

    @Column(name = "value", nullable = false, length = 500)
    private String value;

    @Column(name = "display_value", length = 500)
    private String displayValue;

    @Column(name = "color_code", length = 20)
    private String colorCode;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;
}
