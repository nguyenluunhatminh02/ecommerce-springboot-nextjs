package com.ecommerce.service.factory;

import com.ecommerce.entity.Notification;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.User;
import com.ecommerce.enums.NotificationType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Factory Pattern: Creates different types of Notification objects
 * with appropriate defaults, reducing duplication across the codebase.
 */
@Component
public class NotificationFactory {

    public Notification createOrderPlacedNotification(Order order) {
        return buildNotification(
                order.getUser(),
                "Order Confirmed",
                "Your order #" + order.getOrderNumber() + " has been placed successfully!",
                NotificationType.ORDER_PLACED,
                "/orders/" + order.getId()
        );
    }

    public Notification createOrderShippedNotification(Order order) {
        return buildNotification(
                order.getUser(),
                "Order Shipped",
                "Your order #" + order.getOrderNumber() + " has been shipped!",
                NotificationType.ORDER_SHIPPED,
                "/orders/" + order.getId()
        );
    }

    public Notification createOrderDeliveredNotification(Order order) {
        return buildNotification(
                order.getUser(),
                "Order Delivered",
                "Your order #" + order.getOrderNumber() + " has been delivered!",
                NotificationType.ORDER_DELIVERED,
                "/orders/" + order.getId()
        );
    }

    public Notification createOrderCancelledNotification(Order order) {
        return buildNotification(
                order.getUser(),
                "Order Cancelled",
                "Your order #" + order.getOrderNumber() + " has been cancelled.",
                NotificationType.ORDER_CANCELLED,
                "/orders/" + order.getId()
        );
    }

    public Notification createPaymentSuccessNotification(User user, String orderNumber, BigDecimal amount) {
        return buildNotification(
                user,
                "Payment Received",
                "Payment of $" + amount + " received for order #" + orderNumber,
                NotificationType.PAYMENT_SUCCESS,
                "/orders"
        );
    }

    public Notification createPaymentFailedNotification(User user, String orderNumber) {
        return buildNotification(
                user,
                "Payment Failed",
                "Payment for order #" + orderNumber + " has failed. Please retry.",
                NotificationType.PAYMENT_FAILED,
                "/orders"
        );
    }

    public Notification createNewReviewNotification(User shopOwner, String productName, int rating) {
        return buildNotification(
                shopOwner,
                "New Review",
                "New " + rating + "-star review on " + productName,
                NotificationType.REVIEW_REPLY,
                "/seller/reviews"
        );
    }

    public Notification createNewOrderForSellerNotification(User seller, String orderNumber) {
        return buildNotification(
                seller,
                "New Order",
                "You have a new order #" + orderNumber,
                NotificationType.ORDER_PLACED,
                "/seller/orders"
        );
    }

    public Notification createPromotionNotification(User user, String title, String message) {
        return buildNotification(user, title, message, NotificationType.PROMOTION, "/promotions");
    }

    public Notification createPriceDropNotification(User user, String productName, BigDecimal newPrice) {
        return buildNotification(
                user,
                "Price Drop Alert",
                productName + " is now $" + newPrice + "!",
                NotificationType.PRICE_DROP,
                "/products"
        );
    }

    public Notification createBackInStockNotification(User user, String productName) {
        return buildNotification(
                user,
                "Back in Stock",
                productName + " is back in stock!",
                NotificationType.BACK_IN_STOCK,
                "/products"
        );
    }

    public Notification createSystemNotification(User user, String title, String message) {
        return buildNotification(user, title, message, NotificationType.SYSTEM_MESSAGE, null);
    }

    private Notification buildNotification(User user, String title, String message,
                                            NotificationType type, String link) {
        return Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .link(link)
                .isRead(false)
                .build();
    }
}
