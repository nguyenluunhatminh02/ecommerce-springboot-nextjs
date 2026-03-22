package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxRuleResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal rate;
    private String taxType;
    private String country;
    private String state;
    private String city;
    private String postalCode;
    private String postalCodeRange;
    private Boolean isCompound;
    private Integer priority;
    private Boolean isActive;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private List<Long> categoryIds;
    private List<String> categoryNames;
    private List<Long> productIds;
    private Boolean appliesToShipping;
    private Boolean appliesToDigital;
    private Boolean taxInclusive;
    private String taxRegistrationNumber;
    private String taxClass;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
