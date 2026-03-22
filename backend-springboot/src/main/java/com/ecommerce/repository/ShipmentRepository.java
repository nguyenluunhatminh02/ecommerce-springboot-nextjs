package com.ecommerce.repository;

import com.ecommerce.entity.Shipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecommerce.enums.ShippingStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {
    Optional<Shipment> findByOrderId(UUID orderId);
    Optional<Shipment> findByTrackingNumber(String trackingNumber);
    Page<Shipment> findByStatus(ShippingStatus status, Pageable pageable);
    List<Shipment> findByStatus(ShippingStatus status);

    @Query("SELECT s FROM Shipment s WHERE s.order.shop.id = :shopId")
    Page<Shipment> findByShopId(@Param("shopId") UUID shopId, Pageable pageable);
}
