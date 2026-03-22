package com.ecommerce.service.chain;

import com.ecommerce.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Chain of Responsibility Pattern: Builds and executes the validation pipeline.
 * Validators are chained: Basic → Stock → Price → Fraud Detection
 */
@Slf4j
@Component
public class OrderValidationPipeline {

    public void validate(Order order) {
        log.info("Starting order validation pipeline for order: {}", order.getOrderNumber());

        // Build the chain
        OrderValidationHandler basicHandler = new OrderBasicValidationHandler();
        OrderValidationHandler stockHandler = new StockValidationHandler();
        OrderValidationHandler priceHandler = new PriceValidationHandler();
        OrderValidationHandler fraudHandler = new FraudDetectionHandler();

        basicHandler.setNext(stockHandler);
        stockHandler.setNext(priceHandler);
        priceHandler.setNext(fraudHandler);

        // Execute chain
        basicHandler.validate(order);

        log.info("Order validation pipeline completed for order: {}", order.getOrderNumber());
    }
}
