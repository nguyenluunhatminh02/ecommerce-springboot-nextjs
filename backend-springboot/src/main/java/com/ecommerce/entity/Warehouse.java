package com.ecommerce.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "warehouses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String addressLine1;

    private String addressLine2;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String postalCode;

    @Column(nullable = false)
    private String country;

    private String phone;

    private String email;

    private String managerName;

    private String managerPhone;

    private String managerEmail;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(nullable = false)
    private Double totalCapacity;

    @Column(nullable = false)
    private Double usedCapacity;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isPrimary = false;

    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 0;

    private String operatingHours;

    @Column(nullable = false)
    private String warehouseType; // OWNED, RENTED, PARTNER

    @JsonIgnore
    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<WarehouseStock> stocks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "sourceWarehouse", cascade = CascadeType.ALL)
    @Builder.Default
    private List<StockTransfer> outgoingTransfers = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "destinationWarehouse", cascade = CascadeType.ALL)
    @Builder.Default
    private List<StockTransfer> incomingTransfers = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL)
    @Builder.Default
    private List<WarehouseZone> zones = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Double getAvailableCapacity() {
        return totalCapacity - usedCapacity;
    }

    public Double getCapacityUtilization() {
        if (totalCapacity == 0) return 0.0;
        return (usedCapacity / totalCapacity) * 100;
    }

    public boolean hasAvailableCapacity(Double requiredCapacity) {
        return getAvailableCapacity() >= requiredCapacity;
    }
}
