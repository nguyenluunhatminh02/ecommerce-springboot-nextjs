package com.ecommerce.service.chain;

import com.ecommerce.entity.Order;
import com.ecommerce.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Chain of Responsibility: Validates order has items and positive total.
 */
@Slf4j
public class OrderBasicValidationHandler extends OrderValidationHandler {

    @Override
    protected void doValidate(Order order) {
        log.debug("Chain: Basic validation for order {}", order.getOrderNumber());

        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new BadRequestException("Order must have at least one item");
        }

        if (order.getTotalAmount() == null || order.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Order total must be positive");
        }

        if (order.getShippingName() == null || order.getShippingName().isBlank()) {
            throw new BadRequestException("Shipping address is required");
        }
    }
}
