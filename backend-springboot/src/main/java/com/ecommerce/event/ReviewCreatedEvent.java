package com.ecommerce.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class ReviewCreatedEvent extends ApplicationEvent {
    private final Long reviewId;
    private final Long productId;
    private final Long userId;
    private final int rating;
    private final String comment;

    public ReviewCreatedEvent(Object source, Long reviewId, Long productId, Long userId,
                               int rating, String comment) {
        super(source);
        this.reviewId = reviewId;
        this.productId = productId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
    }
}
