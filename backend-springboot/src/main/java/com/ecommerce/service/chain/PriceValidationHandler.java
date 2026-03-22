package com.ecommerce.service.chain;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Chain of Responsibility: Validates price integrity and detects tampering.
 */
@Slf4j
public class PriceValidationHandler extends OrderValidationHandler {

    private static final BigDecimal MAX_ORDER_AMOUNT = new BigDecimal("999999.99");

    @Override
    protected void doValidate(Order order) {
        log.debug("Chain: Price validation for order {}", order.getOrderNumber());

        if (order.getTotalAmount().compareTo(MAX_ORDER_AMOUNT) > 0) {
            throw new BadRequestException("Order amount exceeds maximum limit");
        }

        // Verify each item subtotal matches price * quantity
        for (OrderItem item : order.getItems()) {
            BigDecimal expectedSubtotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            if (item.getSubtotal().compareTo(expectedSubtotal) != 0) {
                throw new BadRequestException("Price integrity check failed for item: " + item.getProductName());
            }
        }

        // Verify order total is consistent
        BigDecimal calculatedSubtotal = order.getItems().stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expectedTotal = calculatedSubtotal
                .add(order.getShippingFee() != null ? order.getShippingFee() : BigDecimal.ZERO)
                .add(order.getTaxAmount() != null ? order.getTaxAmount() : BigDecimal.ZERO)
                .subtract(order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO);

        // Allow small rounding difference (1 cent)
        if (order.getTotalAmount().subtract(expectedTotal).abs().compareTo(new BigDecimal("0.02")) > 0) {
            log.warn("Order total mismatch: expected={}, actual={}", expectedTotal, order.getTotalAmount());
        }
    }
}
