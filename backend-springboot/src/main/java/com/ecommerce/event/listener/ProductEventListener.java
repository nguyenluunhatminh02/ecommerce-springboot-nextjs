package com.ecommerce.event.listener;

import com.ecommerce.event.ProductStockChangedEvent;
import com.ecommerce.event.ReviewCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductEventListener {

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleProductStockChanged(ProductStockChangedEvent event) {
        log.info("Product stock changed: {} ({}), Old: {}, New: {}, Reason: {}",
                event.getProductName(), event.getProductId(),
                event.getOldStock(), event.getNewStock(), event.getReason());

        if (event.getNewStock() > 0 && event.getNewStock() <= 10) {
            log.warn("Low stock alert: Product '{}' has only {} items left", event.getProductName(), event.getNewStock());
        }

        if (event.getNewStock() == 0) {
            log.warn("Out of stock: Product '{}' is now out of stock!", event.getProductName());
        }

        if (event.getOldStock() == 0 && event.getNewStock() > 0) {
            log.info("Back in stock: Product '{}' is back in stock!", event.getProductName());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleReviewCreated(ReviewCreatedEvent event) {
        log.info("New review created for product: {} by user: {}, rating: {}",
                event.getProductId(), event.getUserId(), event.getRating());

        if (event.getRating() <= 2) {
            log.warn("Low rating review ({} stars) on product #{}", event.getRating(), event.getProductId());
        }
    }
}
