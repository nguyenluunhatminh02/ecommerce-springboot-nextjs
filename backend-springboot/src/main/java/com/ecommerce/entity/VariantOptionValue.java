package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "variant_option_values")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VariantOptionValue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @Column(name = "option_name", nullable = false, length = 100)
    private String optionName; // Color, Size, Material

    @Column(name = "option_value", nullable = false, length = 200)
    private String optionValue; // Red, XL, Cotton
}
