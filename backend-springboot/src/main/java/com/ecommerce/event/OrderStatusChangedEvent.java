package com.ecommerce.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OrderStatusChangedEvent extends ApplicationEvent {
    private final Long orderId;
    private final Long userId;
    private final String orderNumber;
    private final String oldStatus;
    private final String newStatus;

    public OrderStatusChangedEvent(Object source, Long orderId, Long userId, String orderNumber,
                                    String oldStatus, String newStatus) {
        super(source);
        this.orderId = orderId;
        this.userId = userId;
        this.orderNumber = orderNumber;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
    }
}
