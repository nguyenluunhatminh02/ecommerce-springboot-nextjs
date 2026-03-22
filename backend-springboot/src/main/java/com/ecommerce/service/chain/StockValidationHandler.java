package com.ecommerce.service.chain;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.InsufficientStockException;
import lombok.extern.slf4j.Slf4j;

/**
 * Chain of Responsibility: Validates stock availability for all order items.
 */
@Slf4j
public class StockValidationHandler extends OrderValidationHandler {

    @Override
    protected void doValidate(Order order) {
        log.debug("Chain: Stock validation for order {}", order.getOrderNumber());

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            if (product != null && product.getQuantity() != null) {
                if (product.getQuantity() < item.getQuantity()) {
                    throw new InsufficientStockException(
                            product.getName(), item.getQuantity(), product.getQuantity());
                }
            }
        }
    }
}
