package com.ecommerce.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class PaymentCompletedEvent extends ApplicationEvent {
    private final Long paymentId;
    private final Long orderId;
    private final Long userId;
    private final java.math.BigDecimal amount;
    private final String paymentMethod;
    private final String transactionId;

    public PaymentCompletedEvent(Object source, Long paymentId, Long orderId, Long userId,
                                  java.math.BigDecimal amount, String paymentMethod, String transactionId) {
        super(source);
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
    }
}
