package com.ecommerce.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OrderCreatedEvent extends ApplicationEvent {
    private final Long orderId;
    private final Long userId;
    private final String orderNumber;
    private final java.math.BigDecimal totalAmount;

    public OrderCreatedEvent(Object source, Long orderId, Long userId, String orderNumber, java.math.BigDecimal totalAmount) {
        super(source);
        this.orderId = orderId;
        this.userId = userId;
        this.orderNumber = orderNumber;
        this.totalAmount = totalAmount;
    }
}
