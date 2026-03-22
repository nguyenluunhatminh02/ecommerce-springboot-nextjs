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
public class WarehouseResponse {
    private Long id;
    private String name;
    private String code;
    private String description;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String phone;
    private String email;
    private String managerName;
    private String managerPhone;
    private String managerEmail;
    private Double latitude;
    private Double longitude;
    private Double totalCapacity;
    private Double usedCapacity;
    private Double availableCapacity;
    private Boolean isPrimary;
    private Integer priority;
    private String operatingHours;
    private String warehouseType;
    private Boolean isActive;
    private Integer totalProducts;
    private Integer totalStock;
    private List<WarehouseZoneResponse> zones;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WarehouseZoneResponse {
        private Long id;
        private String name;
        private String code;
        private String zoneType;
        private Double capacity;
        private Double usedCapacity;
        private String temperatureRange;
        private Boolean isActive;
    }
}
