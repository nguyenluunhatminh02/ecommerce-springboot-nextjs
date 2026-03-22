package com.ecommerce.service.factory;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.Payment;
import com.ecommerce.enums.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory Pattern: Creates standardized outbox event payloads.
 * Ensures consistent event structure across the codebase.
 */
@Component
public class OutboxEventFactory {

    public Map<String, Object> createOrderCreatedEvent(Order order) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("orderId", order.getId().toString());
        event.put("orderNumber", order.getOrderNumber());
        event.put("userId", order.getUser().getId().toString());
        event.put("shopId", order.getShop() != null ? order.getShop().getId().toString() : null);
        event.put("totalAmount", order.getTotalAmount());
        event.put("currency", order.getCurrency());
        event.put("paymentMethod", order.getPaymentMethod() != null ? order.getPaymentMethod().name() : null);
        event.put("itemCount", order.getItems() != null ? order.getItems().size() : 0);
        event.put("eventType", "ORDER_CREATED");
        return event;
    }

    public Map<String, Object> createOrderStatusChangedEvent(Order order, OrderStatus oldStatus, OrderStatus newStatus, String note) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("orderId", order.getId().toString());
        event.put("orderNumber", order.getOrderNumber());
        event.put("userId", order.getUser().getId().toString());
        event.put("oldStatus", oldStatus.name());
        event.put("newStatus", newStatus.name());
        event.put("note", note);
        event.put("eventType", "ORDER_STATUS_CHANGED");
        return event;
    }

    public Map<String, Object> createOrderCancelledEvent(Order order, String reason, String cancelledBy) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("orderId", order.getId().toString());
        event.put("orderNumber", order.getOrderNumber());
        event.put("userId", order.getUser().getId().toString());
        event.put("reason", reason);
        event.put("cancelledBy", cancelledBy);
        event.put("eventType", "ORDER_CANCELLED");
        return event;
    }

    public Map<String, Object> createPaymentCompletedEvent(Payment payment) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("paymentId", payment.getId().toString());
        event.put("orderId", payment.getOrder().getId().toString());
        event.put("orderNumber", payment.getOrder().getOrderNumber());
        event.put("amount", payment.getAmount());
        event.put("method", payment.getMethod().name());
        event.put("transactionId", payment.getTransactionId());
        event.put("eventType", "PAYMENT_COMPLETED");
        return event;
    }

    public Map<String, Object> createInventoryReservedEvent(Order order) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("orderId", order.getId().toString());
        event.put("orderNumber", order.getOrderNumber());
        event.put("itemCount", order.getItems() != null ? order.getItems().size() : 0);
        event.put("eventType", "INVENTORY_RESERVED");
        return event;
    }

    public Map<String, Object> createInventoryReleasedEvent(Order order, String reason) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("orderId", order.getId().toString());
        event.put("orderNumber", order.getOrderNumber());
        event.put("reason", reason);
        event.put("eventType", "INVENTORY_RELEASED");
        return event;
    }
}
