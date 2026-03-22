package com.ecommerce.service.chain;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Chain of Responsibility: Detects potentially fraudulent orders.
 */
@Slf4j
public class FraudDetectionHandler extends OrderValidationHandler {

    private static final BigDecimal FRAUD_THRESHOLD = new BigDecimal("10000.00");
    private static final int MAX_SAME_ITEM_QUANTITY = 100;

    @Override
    protected void doValidate(Order order) {
        log.debug("Chain: Fraud detection for order {}", order.getOrderNumber());

        // Check for unusually high order amounts
        if (order.getTotalAmount().compareTo(FRAUD_THRESHOLD) > 0) {
            log.warn("FRAUD CHECK: High-value order {} totaling {}", order.getOrderNumber(), order.getTotalAmount());
        }

        // Check for excessive quantity of a single item
        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() > MAX_SAME_ITEM_QUANTITY) {
                throw new BadRequestException("Quantity for item '" + item.getProductName()
                        + "' exceeds maximum allowed (" + MAX_SAME_ITEM_QUANTITY + ")");
            }
        }

        // Check for duplicate products
        Set<String> productIds = new HashSet<>();
        for (OrderItem item : order.getItems()) {
            if (item.getProduct() != null) {
                String key = item.getProduct().getId().toString()
                        + (item.getVariant() != null ? "-" + item.getVariant().getId() : "");
                if (!productIds.add(key)) {
                    log.warn("FRAUD CHECK: Duplicate product {} in order {}", item.getProductName(), order.getOrderNumber());
                }
            }
        }
    }
}
