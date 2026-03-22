package com.ecommerce.service.chain;

import com.ecommerce.entity.Order;

/**
 * Chain of Responsibility Pattern: Base handler for order validation pipeline.
 * Each validator checks one aspect and passes to the next handler.
 */
public abstract class OrderValidationHandler {

    private OrderValidationHandler next;

    public OrderValidationHandler setNext(OrderValidationHandler next) {
        this.next = next;
        return next;
    }

    public void validate(Order order) {
        doValidate(order);
        if (next != null) {
            next.validate(order);
        }
    }

    protected abstract void doValidate(Order order);
}
