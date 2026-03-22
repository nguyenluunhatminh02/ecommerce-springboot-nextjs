package com.ecommerce.event.listener;

import com.ecommerce.event.*;
import com.ecommerce.service.EmailService;
import com.ecommerce.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final NotificationService notificationService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Order created: {} for user: {}", event.getOrderNumber(), event.getUserId());

        try {
            log.info("Order creation event processed for order: {}", event.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to process order created event for order: {}", event.getOrderNumber(), e);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderStatusChanged(OrderStatusChangedEvent event) {
        log.info("Order {} status changed from {} to {}",
            event.getOrderNumber(), event.getOldStatus(), event.getNewStatus());

        try {
            String message = getStatusChangeMessage(event.getOrderNumber(), event.getNewStatus());
            log.info("Order status change processed: {} - {}", event.getOrderNumber(), message);

            switch (event.getNewStatus()) {
                case "DELIVERED" -> log.info("Order {} delivered.", event.getOrderNumber());
                case "CANCELLED" -> log.info("Order {} cancelled.", event.getOrderNumber());
                case "SHIPPED" -> log.info("Order {} shipped.", event.getOrderNumber());
                case "REFUNDED" -> log.info("Order {} refunded.", event.getOrderNumber());
                default -> {}
            }
        } catch (Exception e) {
            log.error("Failed to process order status change for order: {}", event.getOrderNumber(), e);
        }
    }

    private String getStatusChangeMessage(String orderNumber, String newStatus) {
        return switch (newStatus) {
            case "CONFIRMED" -> "Your order " + orderNumber + " has been confirmed.";
            case "PROCESSING" -> "Your order " + orderNumber + " is being processed.";
            case "SHIPPED" -> "Your order " + orderNumber + " has been shipped!";
            case "OUT_FOR_DELIVERY" -> "Your order " + orderNumber + " is out for delivery!";
            case "DELIVERED" -> "Your order " + orderNumber + " has been delivered.";
            case "CANCELLED" -> "Your order " + orderNumber + " has been cancelled.";
            case "REFUNDED" -> "Your order " + orderNumber + " has been refunded.";
            default -> "Your order " + orderNumber + " status updated to: " + newStatus;
        };
    }
}
