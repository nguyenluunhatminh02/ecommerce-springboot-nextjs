package com.ecommerce.service.kafka;

import com.ecommerce.config.KafkaConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Kafka consumers for handling domain events published via the Outbox pattern.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBean(KafkaTemplate.class)
public class OrderEventConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaConfig.TOPIC_ORDER_CREATED, groupId = "order-notification-group")
    public void handleOrderCreated(String message) {
        try {
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            log.info("📦 [Kafka] Order created event received: orderNumber={}, userId={}, total={}",
                    event.get("orderNumber"), event.get("userId"), event.get("totalAmount"));
            // Process: send notification, update analytics, etc.
        } catch (Exception e) {
            log.error("Failed to process order created event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_ORDER_STATUS_CHANGED, groupId = "order-notification-group")
    public void handleOrderStatusChanged(String message) {
        try {
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            log.info("🔄 [Kafka] Order status changed: orderId={}, reason={}",
                    event.get("orderId"), event.get("reason"));
        } catch (Exception e) {
            log.error("Failed to process order status changed event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_PAYMENT_COMPLETED, groupId = "payment-group")
    public void handlePaymentCompleted(String message) {
        try {
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            log.info("💳 [Kafka] Payment completed: orderId={}, amount={}",
                    event.get("orderId"), event.get("amount"));
        } catch (Exception e) {
            log.error("Failed to process payment completed event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_PAYMENT_FAILED, groupId = "payment-group")
    public void handlePaymentFailed(String message) {
        try {
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            log.warn("❌ [Kafka] Payment failed: orderId={}, reason={}",
                    event.get("orderId"), event.get("reason"));
        } catch (Exception e) {
            log.error("Failed to process payment failed event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_INVENTORY_RESERVED, groupId = "inventory-group")
    public void handleInventoryReserved(String message) {
        try {
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            log.info("📦 [Kafka] Inventory reserved for order: {}", event.get("orderId"));
        } catch (Exception e) {
            log.error("Failed to process inventory reserved event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_INVENTORY_RELEASED, groupId = "inventory-group")
    public void handleInventoryReleased(String message) {
        try {
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            log.info("🔓 [Kafka] Inventory released for order: {}", event.get("orderId"));
        } catch (Exception e) {
            log.error("Failed to process inventory released event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_NOTIFICATION_SEND, groupId = "notification-group")
    public void handleNotification(String message) {
        try {
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            log.info("🔔 [Kafka] Notification: type={}, userId={}", event.get("type"), event.get("userId"));
        } catch (Exception e) {
            log.error("Failed to process notification event: {}", e.getMessage());
        }
    }
}
