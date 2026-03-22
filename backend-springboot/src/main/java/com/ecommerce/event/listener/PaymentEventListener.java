package com.ecommerce.event.listener;

import com.ecommerce.event.PaymentCompletedEvent;
import com.ecommerce.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventListener {

    private final NotificationService notificationService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        log.info("Payment completed: {} for order: {}, amount: {}",
                event.getTransactionId(), event.getOrderId(), event.getAmount());

        try {
            UUID userId = new UUID(0L, event.getUserId());
            notificationService.sendPaymentConfirmation(
                    userId,
                    String.valueOf(event.getOrderId()),
                    event.getAmount().toPlainString()
            );
            log.info("Payment notifications sent for transaction: {}", event.getTransactionId());
        } catch (Exception e) {
            log.error("Failed to process payment completed event: {}", event.getTransactionId(), e);
        }
    }
}
