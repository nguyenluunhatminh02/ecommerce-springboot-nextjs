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
@Table(name = "tax_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String country;

    private String state;

    private String city;

    private String postalCodeStart;

    private String postalCodeEnd;

    @Column(nullable = false)
    private BigDecimal taxRate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TaxType taxType = TaxType.SALES_TAX;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isCompound = false; // tax on top of tax

    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 0;

    @Builder.Default
    private Boolean appliesToShipping = false;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
        name = "tax_rule_categories",
        joinColumns = @JoinColumn(name = "tax_rule_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    @Builder.Default
    private List<Category> applicableCategories = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public BigDecimal calculateTax(BigDecimal amount) {
        return amount.multiply(taxRate).divide(BigDecimal.valueOf(100));
    }

    public boolean appliesTo(String toCountry, String toState, String toCity, String toPostalCode) {
        if (!country.equalsIgnoreCase(toCountry)) return false;
        if (state != null && !state.isEmpty() && !state.equalsIgnoreCase(toState)) return false;
        if (city != null && !city.isEmpty() && !city.equalsIgnoreCase(toCity)) return false;
        if (postalCodeStart != null && postalCodeEnd != null) {
            return toPostalCode.compareTo(postalCodeStart) >= 0 &&
                   toPostalCode.compareTo(postalCodeEnd) <= 0;
        }
        return true;
    }

    public enum TaxType {
        SALES_TAX, VAT, GST, HST, PST, CUSTOMS_DUTY, EXCISE_TAX
    }
}
