package com.ecommerce.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    private UUID id;
    private String fullName;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String ward;
    private String district;
    private String city;
    private String province;
    private String country;
    private String postalCode;
    private Double latitude;
    private Double longitude;
    private Boolean isDefault;
    private String addressType;
    private String label;
}
