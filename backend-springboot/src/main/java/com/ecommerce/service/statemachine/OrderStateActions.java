package com.ecommerce.service.statemachine;

import com.ecommerce.enums.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;

/**
 * State Machine Pattern: Handles side effects when entering each state.
 * Maps each order status to the actions that should be executed on entry.
 */
@Slf4j
@Component
public class OrderStateActions {

    /**
     * Returns a map of field setters for when an order transitions to a given status.
     * Used by OrderService to apply timestamp updates based on state machine transitions.
     */
    public Map<String, Object> getStateEntryActions(OrderStatus newStatus) {
        Map<String, Object> actions = new LinkedHashMap<>();

        switch (newStatus) {
            case CONFIRMED -> actions.put("confirmedAt", LocalDateTime.now());
            case SHIPPED -> actions.put("shippedAt", LocalDateTime.now());
            case DELIVERED -> {
                actions.put("deliveredAt", LocalDateTime.now());
                actions.put("markPaymentCompleted", true);
            }
            case CANCELLED -> actions.put("cancelledAt", LocalDateTime.now());
            case REFUNDED -> {
                actions.put("refundedAt", LocalDateTime.now());
                actions.put("markPaymentRefunded", true);
            }
            default -> { /* no special actions */ }
        }

        return actions;
    }

    /**
     * Returns a human-readable description of a status transition.
     */
    public String getTransitionDescription(OrderStatus from, OrderStatus to) {
        return String.format("Order status changed from %s to %s at %s", from, to, LocalDateTime.now());
    }
}
