package com.ecommerce.service.statemachine;

import com.ecommerce.enums.OrderStatus;
import com.ecommerce.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * State Machine Pattern: Enforces valid order status transitions.
 * Each state defines which transitions are allowed, preventing invalid state changes.
 *
 * State diagram:
 *   PENDING → CONFIRMED, CANCELLED, FAILED
 *   CONFIRMED → PROCESSING, CANCELLED
 *   PROCESSING → SHIPPED, CANCELLED
 *   SHIPPED → IN_TRANSIT
 *   IN_TRANSIT → OUT_FOR_DELIVERY
 *   OUT_FOR_DELIVERY → DELIVERED
 *   DELIVERED → RETURN_REQUESTED, REFUNDED
 *   RETURN_REQUESTED → RETURN_APPROVED, DELIVERED
 *   RETURN_APPROVED → RETURNED
 *   RETURNED → REFUNDED
 *   CANCELLED → (terminal)
 *   REFUNDED → (terminal)
 *   FAILED → PENDING (retry)
 */
@Slf4j
@Component
public class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        TRANSITIONS.put(OrderStatus.PENDING, EnumSet.of(
                OrderStatus.CONFIRMED, OrderStatus.CANCELLED, OrderStatus.FAILED));

        TRANSITIONS.put(OrderStatus.CONFIRMED, EnumSet.of(
                OrderStatus.PROCESSING, OrderStatus.CANCELLED));

        TRANSITIONS.put(OrderStatus.PROCESSING, EnumSet.of(
                OrderStatus.SHIPPED, OrderStatus.CANCELLED));

        TRANSITIONS.put(OrderStatus.SHIPPED, EnumSet.of(
                OrderStatus.IN_TRANSIT));

        TRANSITIONS.put(OrderStatus.IN_TRANSIT, EnumSet.of(
                OrderStatus.OUT_FOR_DELIVERY));

        TRANSITIONS.put(OrderStatus.OUT_FOR_DELIVERY, EnumSet.of(
                OrderStatus.DELIVERED));

        TRANSITIONS.put(OrderStatus.DELIVERED, EnumSet.of(
                OrderStatus.RETURN_REQUESTED, OrderStatus.REFUNDED));

        TRANSITIONS.put(OrderStatus.RETURN_REQUESTED, EnumSet.of(
                OrderStatus.RETURN_APPROVED, OrderStatus.DELIVERED));

        TRANSITIONS.put(OrderStatus.RETURN_APPROVED, EnumSet.of(
                OrderStatus.RETURNED));

        TRANSITIONS.put(OrderStatus.RETURNED, EnumSet.of(
                OrderStatus.REFUNDED));

        TRANSITIONS.put(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class));
        TRANSITIONS.put(OrderStatus.REFUNDED, EnumSet.noneOf(OrderStatus.class));

        TRANSITIONS.put(OrderStatus.FAILED, EnumSet.of(
                OrderStatus.PENDING));
    }

    /**
     * Validates whether a transition from currentStatus → newStatus is allowed.
     * Throws BadRequestException if the transition is invalid.
     */
    public void validateTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        Set<OrderStatus> allowedTransitions = TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(OrderStatus.class));

        if (!allowedTransitions.contains(newStatus)) {
            throw new BadRequestException(
                    String.format("Invalid order status transition: %s → %s. Allowed transitions from %s: %s",
                            currentStatus, newStatus, currentStatus, allowedTransitions));
        }

        log.debug("Valid state transition: {} → {}", currentStatus, newStatus);
    }

    /**
     * Returns allowed next states from the current status.
     */
    public Set<OrderStatus> getAllowedTransitions(OrderStatus currentStatus) {
        return Collections.unmodifiableSet(
                TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(OrderStatus.class)));
    }

    /**
     * Checks if the given status is a terminal state (no further transitions).
     */
    public boolean isTerminalState(OrderStatus status) {
        Set<OrderStatus> transitions = TRANSITIONS.get(status);
        return transitions == null || transitions.isEmpty();
    }

    /**
     * Checks if the order can be cancelled from its current state.
     */
    public boolean isCancellable(OrderStatus currentStatus) {
        Set<OrderStatus> allowed = TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(OrderStatus.class));
        return allowed.contains(OrderStatus.CANCELLED);
    }
}
