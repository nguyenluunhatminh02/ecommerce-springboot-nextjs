package com.ecommerce.service.saga;

import com.ecommerce.config.KafkaConfig;
import com.ecommerce.entity.*;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.repository.*;
import com.ecommerce.service.OutboxService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Order Saga Orchestrator - Manages the distributed transaction for order creation.
 * 
 * Saga Steps:
 * 1. VALIDATE_ORDER - Validate order data and user
 * 2. RESERVE_INVENTORY - Reserve stock for all items
 * 3. PROCESS_PAYMENT - Process payment (mark pending)
 * 4. CONFIRM_ORDER - Confirm the order
 * 
 * Compensation (rollback) on failure:
 * - COMPENSATE_INVENTORY - Release reserved stock
 * - COMPENSATE_PAYMENT - Cancel/refund payment
 * - CANCEL_ORDER - Mark order as failed
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderSagaOrchestrator {

    private final SagaInstanceRepository sagaInstanceRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;

    private static final String SAGA_TYPE = "CREATE_ORDER";

    @Transactional
    public void startSaga(Order order) {
        log.info("Starting order saga for order: {}", order.getOrderNumber());

        SagaInstance saga = SagaInstance.builder()
                .sagaType(SAGA_TYPE)
                .correlationId(order.getId().toString())
                .currentStep("VALIDATE_ORDER")
                .status("STARTED")
                .payload(order.getOrderNumber())
                .build();

        saga = sagaInstanceRepository.save(saga);

        try {
            // Step 1: Validate
            executeStep(saga, "VALIDATE_ORDER", () -> validateOrder(order));

            // Step 2: Reserve Inventory
            executeStep(saga, "RESERVE_INVENTORY", () -> reserveInventory(order));

            // Step 3: Process Payment (mark as processing)
            executeStep(saga, "PROCESS_PAYMENT", () -> processPayment(order));

            // Step 4: Confirm Order
            executeStep(saga, "CONFIRM_ORDER", () -> confirmOrder(order));

            // Saga completed successfully
            saga.setStatus("COMPLETED");
            saga.setCompletedAt(LocalDateTime.now());
            saga.setCurrentStep("DONE");
            sagaInstanceRepository.save(saga);

            // Publish event via outbox
            Map<String, Object> eventData = new LinkedHashMap<>();
            eventData.put("orderId", order.getId().toString());
            eventData.put("orderNumber", order.getOrderNumber());
            eventData.put("userId", order.getUser().getId().toString());
            eventData.put("totalAmount", order.getTotalAmount());
            eventData.put("status", order.getStatus().name());
            outboxService.saveEvent("Order", order.getId().toString(),
                    "ORDER_SAGA_COMPLETED", KafkaConfig.TOPIC_ORDER_CREATED, eventData);

            log.info("Order saga completed successfully for order: {}", order.getOrderNumber());

        } catch (Exception e) {
            log.error("Order saga failed for order {}: {}", order.getOrderNumber(), e.getMessage());
            saga.setStatus("COMPENSATING");
            saga.setErrorMessage(e.getMessage());
            sagaInstanceRepository.save(saga);

            // Execute compensation
            compensate(saga, order);
        }
    }

    private void executeStep(SagaInstance saga, String stepName, Runnable action) {
        SagaStepLog stepLog = SagaStepLog.builder()
                .stepName(stepName)
                .status("EXECUTING")
                .build();
        saga.addStepLog(stepLog);
        saga.setCurrentStep(stepName);
        sagaInstanceRepository.save(saga);

        try {
            action.run();
            stepLog.setStatus("COMPLETED");
            stepLog.setCompletedAt(LocalDateTime.now());
        } catch (Exception e) {
            stepLog.setStatus("FAILED");
            stepLog.setErrorMessage(e.getMessage());
            stepLog.setCompletedAt(LocalDateTime.now());
            throw e;
        }
    }

    private void validateOrder(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new BadRequestException("Order has no items");
        }
        if (order.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Order total must be positive");
        }
        log.debug("Order validated: {}", order.getOrderNumber());
    }

    private void reserveInventory(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new BadRequestException("Product not found: " + item.getProductName()));

            int updatedRows = productRepository.decrementQuantity(product.getId(), item.getQuantity());
            if (updatedRows == 0) {
                throw new InsufficientStockException(product.getName(), item.getQuantity(), product.getQuantity());
            }

            log.debug("Reserved {} units of product {}", item.getQuantity(), product.getName());
        }

        // Publish inventory reserved event via outbox
        Map<String, Object> eventData = new LinkedHashMap<>();
        eventData.put("orderId", order.getId().toString());
        eventData.put("itemCount", order.getItems().size());
        outboxService.saveEvent("Inventory", order.getId().toString(),
                "INVENTORY_RESERVED", KafkaConfig.TOPIC_INVENTORY_RESERVED, eventData);
    }

    private void processPayment(Order order) {
        order.setPaymentStatus(PaymentStatus.PROCESSING);
        orderRepository.save(order);
        log.debug("Payment processing initiated for order: {}", order.getOrderNumber());
    }

    private void confirmOrder(Order order) {
        order.setStatus(OrderStatus.CONFIRMED);
        order.setConfirmedAt(LocalDateTime.now());
        orderRepository.save(order);
        log.debug("Order confirmed: {}", order.getOrderNumber());
    }

    // ==================== COMPENSATION ====================

    @Transactional
    public void compensate(SagaInstance saga, Order order) {
        log.info("Compensating saga for order: {}", order.getOrderNumber());

        List<SagaStepLog> completedSteps = saga.getStepLogs().stream()
                .filter(s -> "COMPLETED".equals(s.getStatus()))
                .toList();

        // Compensate in reverse order
        List<SagaStepLog> reversed = new ArrayList<>(completedSteps);
        Collections.reverse(reversed);

        for (SagaStepLog step : reversed) {
            try {
                switch (step.getStepName()) {
                    case "CONFIRM_ORDER" -> compensateConfirmOrder(saga, order);
                    case "PROCESS_PAYMENT" -> compensatePayment(saga, order);
                    case "RESERVE_INVENTORY" -> compensateInventory(saga, order);
                }
            } catch (Exception e) {
                log.error("Compensation failed for step {}: {}", step.getStepName(), e.getMessage());
            }
        }

        saga.setStatus("COMPENSATED");
        saga.setCompletedAt(LocalDateTime.now());
        sagaInstanceRepository.save(saga);

        // Publish compensation event
        Map<String, Object> eventData = new LinkedHashMap<>();
        eventData.put("orderId", order.getId().toString());
        eventData.put("orderNumber", order.getOrderNumber());
        eventData.put("reason", saga.getErrorMessage());
        outboxService.saveEvent("Order", order.getId().toString(),
                "ORDER_SAGA_COMPENSATED", KafkaConfig.TOPIC_ORDER_STATUS_CHANGED, eventData);

        log.info("Saga compensation completed for order: {}", order.getOrderNumber());
    }

    private void compensateConfirmOrder(SagaInstance saga, Order order) {
        SagaStepLog stepLog = SagaStepLog.builder()
                .stepName("COMPENSATE_CONFIRM_ORDER")
                .status("COMPENSATING")
                .build();
        saga.addStepLog(stepLog);

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelReason("Saga compensation: " + saga.getErrorMessage());
        order.setCancelledAt(LocalDateTime.now());
        orderRepository.save(order);

        stepLog.setStatus("COMPENSATED");
        stepLog.setCompletedAt(LocalDateTime.now());
    }

    private void compensatePayment(SagaInstance saga, Order order) {
        SagaStepLog stepLog = SagaStepLog.builder()
                .stepName("COMPENSATE_PAYMENT")
                .status("COMPENSATING")
                .build();
        saga.addStepLog(stepLog);

        order.setPaymentStatus(PaymentStatus.CANCELLED);
        orderRepository.save(order);

        stepLog.setStatus("COMPENSATED");
        stepLog.setCompletedAt(LocalDateTime.now());
    }

    private void compensateInventory(SagaInstance saga, Order order) {
        SagaStepLog stepLog = SagaStepLog.builder()
                .stepName("COMPENSATE_INVENTORY")
                .status("COMPENSATING")
                .build();
        saga.addStepLog(stepLog);

        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findById(item.getProduct().getId()).orElse(null);
            if (product != null) {
                productRepository.incrementQuantity(product.getId(), item.getQuantity());
                log.debug("Released {} units for product {}", item.getQuantity(), product.getName());
            }
        }

        // Publish inventory released event
        Map<String, Object> eventData = new LinkedHashMap<>();
        eventData.put("orderId", order.getId().toString());
        outboxService.saveEvent("Inventory", order.getId().toString(),
                "INVENTORY_RELEASED", KafkaConfig.TOPIC_INVENTORY_RELEASED, eventData);

        stepLog.setStatus("COMPENSATED");
        stepLog.setCompletedAt(LocalDateTime.now());
    }
}
