package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.entity.Shipment;
import com.ecommerce.enums.ShippingStatus;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Shipment>> createShipment(
            @RequestParam UUID orderId,
            @RequestParam String carrier,
            @RequestParam String trackingNumber,
            @RequestParam(required = false) String estimatedDelivery) {
        Shipment shipment = shipmentService.createShipment(orderId, carrier, trackingNumber, estimatedDelivery);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Shipment created", shipment));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Shipment>> updateShipmentStatus(
            @PathVariable UUID id,
            @RequestParam ShippingStatus status,
            @RequestParam(required = false) String note) {
        return ResponseEntity.ok(ApiResponse.success(shipmentService.updateShipmentStatus(id, status, note)));
    }

    @GetMapping("/order/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Shipment>> getShipmentByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ApiResponse.success(shipmentService.getShipmentByOrder(orderId)));
    }

    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<ApiResponse<Shipment>> getShipmentByTracking(
            @PathVariable String trackingNumber) {
        return ResponseEntity.ok(ApiResponse.success(shipmentService.getShipmentByTracking(trackingNumber)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Shipment>> getShipmentById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(shipmentService.getShipmentById(id)));
    }
}
