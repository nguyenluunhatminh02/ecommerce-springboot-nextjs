package com.ecommerce.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class ProductStockChangedEvent extends ApplicationEvent {
    private final Long productId;
    private final String productName;
    private final int oldStock;
    private final int newStock;
    private final String reason;

    public ProductStockChangedEvent(Object source, Long productId, String productName,
                                     int oldStock, int newStock, String reason) {
        super(source);
        this.productId = productId;
        this.productName = productName;
        this.oldStock = oldStock;
        this.newStock = newStock;
        this.reason = reason;
    }
}
