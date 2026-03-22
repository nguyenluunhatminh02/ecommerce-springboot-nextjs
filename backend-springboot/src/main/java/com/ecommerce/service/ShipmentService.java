package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.enums.ShippingStatus;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    private final EmailService emailService;

    @Transactional
    public Shipment createShipment(UUID orderId, String carrier, String trackingNumber, String estimatedDelivery) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        Shipment shipment = Shipment.builder()
            .order(order)
            .carrier(carrier)
            .trackingNumber(trackingNumber)
            .status(ShippingStatus.PENDING)
            .build();

        if (estimatedDelivery != null && !estimatedDelivery.isBlank()) {
            try {
                shipment.setEstimatedDelivery(LocalDateTime.parse(estimatedDelivery));
            } catch (Exception e) {
                log.warn("Could not parse estimated delivery date: {}", estimatedDelivery);
            }
        }

        shipment = shipmentRepository.save(shipment);
        log.info("Shipment created for order: {} - Tracking: {}", order.getOrderNumber(), trackingNumber);
        return shipment;
    }

    @Transactional
    public Shipment updateShipmentStatus(UUID shipmentId, ShippingStatus status, String note) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", shipmentId));

        shipment.setStatus(status);
        if (note != null) {
            shipment.setNote(note);
        }

        switch (status) {
            case PICKED_UP -> {
                shipment.setShippedAt(LocalDateTime.now());
                Order order = shipment.getOrder();
                order.setStatus(OrderStatus.SHIPPED);
                orderRepository.save(order);

                try {
                    emailService.sendShipmentTrackingEmail(
                        order.getUser().getEmail(),
                        order.getOrderNumber(),
                        shipment.getTrackingNumber(),
                        shipment.getCarrier()
                    );
                } catch (Exception e) {
                    log.warn("Failed to send shipment email: {}", e.getMessage());
                }
            }
            case IN_TRANSIT -> shipment.setEstimatedDelivery(LocalDateTime.now().plusDays(3));
            case DELIVERED -> {
                shipment.setDeliveredAt(LocalDateTime.now());
                Order order = shipment.getOrder();
                order.setStatus(OrderStatus.DELIVERED);
                orderRepository.save(order);
            }
            case RETURNED_TO_SENDER -> {
                Order order = shipment.getOrder();
                order.setStatus(OrderStatus.RETURNED);
                orderRepository.save(order);
            }
            default -> {}
        }

        shipment = shipmentRepository.save(shipment);
        log.info("Shipment {} status updated to: {}", shipmentId, status);
        return shipment;
    }

    @Transactional(readOnly = true)
    public Shipment getShipmentByOrder(UUID orderId) {
        return shipmentRepository.findByOrderId(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Shipment for order", "orderId", orderId));
    }

    @Transactional(readOnly = true)
    public Shipment getShipmentByTracking(String trackingNumber) {
        return shipmentRepository.findByTrackingNumber(trackingNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Shipment", "trackingNumber", trackingNumber));
    }

    @Transactional(readOnly = true)
    public Shipment getShipmentById(UUID id) {
        return shipmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", id));
    }

    @Transactional(readOnly = true)
    public List<Shipment> getShipmentsByStatus(ShippingStatus status) {
        return shipmentRepository.findByStatus(status);
    }
}
