package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateWarehouseRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 200)
    private String name;

    @NotBlank(message = "Code is required")
    @Size(min = 2, max = 50)
    private String code;

    private String description;

    @NotBlank(message = "Address is required")
    private String addressLine1;

    private String addressLine2;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Postal code is required")
    private String postalCode;

    @NotBlank(message = "Country is required")
    private String country;

    private String phone;

    private String email;

    private String managerName;

    private String managerPhone;

    private String managerEmail;

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    @NotNull(message = "Total capacity is required")
    @Positive
    private Double totalCapacity;

    private Boolean isPrimary = false;

    private Integer priority = 0;

    private String operatingHours;

    @NotBlank(message = "Warehouse type is required")
    private String warehouseType; // OWNED, RENTED, PARTNER
}
