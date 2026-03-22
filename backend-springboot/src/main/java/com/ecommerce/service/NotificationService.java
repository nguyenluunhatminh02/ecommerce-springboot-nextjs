package com.ecommerce.service;

import com.ecommerce.entity.Notification;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.User;
import com.ecommerce.enums.NotificationType;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.NotificationRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessageSendingOperations messagingTemplate;
    private final UserRepository userRepository;

    @Async
    public void sendOrderConfirmation(Order order) {
        String title = "Order Confirmed";
        String message = "Your order #" + order.getOrderNumber() + " has been placed successfully!";
        createAndSend(order.getUser().getId(), title, message, NotificationType.ORDER_PLACED,
            "/orders/" + order.getId(), Map.of("orderId", order.getId().toString()));
    }

    @Async
    public void sendOrderStatusUpdate(Order order) {
        String title = "Order Status Updated";
        String message = "Your order #" + order.getOrderNumber() + " status changed to " + order.getStatus().name();
        createAndSend(order.getUser().getId(), title, message, NotificationType.ORDER_CONFIRMED,
            "/orders/" + order.getId(), Map.of("orderId", order.getId().toString(), "status", order.getStatus().name()));
    }

    @Async
    public void sendPaymentConfirmation(UUID userId, String orderNumber, String amount) {
        String title = "Payment Received";
        String message = "Payment of $" + amount + " received for order #" + orderNumber;
        createAndSend(userId, title, message, NotificationType.PAYMENT_SUCCESS, "/orders", null);
    }

    @Async
    public void sendNewReviewNotification(UUID shopOwnerId, String productName, int rating) {
        String title = "New Review";
        String message = "New " + rating + "-star review on " + productName;
        createAndSend(shopOwnerId, title, message, NotificationType.REVIEW_REPLY, "/seller/reviews", null);
    }

    @Async
    public void sendNewOrderToSeller(UUID sellerId, String orderNumber) {
        String title = "New Order";
        String message = "You have a new order #" + orderNumber;
        createAndSend(sellerId, title, message, NotificationType.ORDER_PLACED, "/seller/orders", null);
    }

    @Async
    public void sendPromotionNotification(UUID userId, String title, String message) {
        createAndSend(userId, title, message, NotificationType.PROMOTION, "/promotions", null);
    }

    @Async
    public void sendSystemNotification(UUID userId, String title, String message) {
        createAndSend(userId, title, message, NotificationType.SYSTEM_MESSAGE, null, null);
    }

    @Async
    public void sendBulkNotification(List<UUID> userIds, String title, String message, NotificationType type) {
        for (UUID userId : userIds) {
            createAndSend(userId, title, message, type, null, null);
        }
    }

    @Transactional
    public void createAndSend(UUID userId, String title, String message, NotificationType type,
                               String actionUrl, Map<String, String> data) {
        try {
            User user = userRepository.getReferenceById(userId);

            Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .link(actionUrl)
                .data(data != null ? data.toString() : null)
                .isRead(false)
                .build();

            notification = notificationRepository.save(notification);

            // Send via WebSocket
            try {
                messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/notifications",
                    Map.of(
                        "id", notification.getId(),
                        "title", title,
                        "message", message,
                        "type", type.name(),
                        "actionUrl", actionUrl != null ? actionUrl : "",
                        "createdAt", notification.getCreatedAt() != null ? notification.getCreatedAt().toString() : ""
                    )
                );
            } catch (Exception e) {
                log.debug("WebSocket not available, notification saved to DB only");
            }

            log.debug("Notification sent to user {}: {}", userId, title);
        } catch (Exception e) {
            log.error("Failed to send notification to user {}: {}", userId, e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<Notification> getUserNotifications(UUID userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Notification> getUnreadNotifications(UUID userId, Pageable pageable) {
        return notificationRepository.findByUserIdAndIsReadFalseAndIsDeletedFalseOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Notification", "id", notificationId);
        }
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(UUID userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Transactional
    public void deleteNotification(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Notification", "id", notificationId);
        }
        notificationRepository.delete(notification);
    }

    @Transactional
    public void deleteAllNotifications(UUID userId) {
        notificationRepository.deleteByUserId(userId);
    }
}
