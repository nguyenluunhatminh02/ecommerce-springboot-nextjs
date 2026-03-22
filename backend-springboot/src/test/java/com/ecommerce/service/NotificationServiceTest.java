package com.ecommerce.service;

import com.ecommerce.entity.Notification;
import com.ecommerce.entity.User;
import com.ecommerce.enums.NotificationType;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.NotificationRepository;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private SimpMessageSendingOperations messagingTemplate;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    // ==================== createAndSend ====================

    @Test
    void createAndSend_savesNotificationAndPublishesWebSocket() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);

        Notification saved = Notification.builder()
                .user(user)
                .title("Test")
                .message("Hello")
                .type(NotificationType.SYSTEM_MESSAGE)
                .isRead(false)
                .build();
        ReflectionTestUtils.setField(saved, "id", UUID.randomUUID());

        when(userRepository.getReferenceById(userId)).thenReturn(user);
        when(notificationRepository.save(any(Notification.class))).thenReturn(saved);

        notificationService.createAndSend(userId, "Test", "Hello", NotificationType.SYSTEM_MESSAGE, null, null);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification created = captor.getValue();
        assertThat(created.getTitle()).isEqualTo("Test");
        assertThat(created.getMessage()).isEqualTo("Hello");
        assertThat(created.getType()).isEqualTo(NotificationType.SYSTEM_MESSAGE);
        assertThat(created.getIsRead()).isFalse();

        verify(messagingTemplate).convertAndSendToUser(eq(userId.toString()), eq("/queue/notifications"), any());
    }

    @Test
    void createAndSend_doesNotThrowWhenWebSocketFails() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);

        Notification saved = Notification.builder()
                .user(user).title("X").message("Y").type(NotificationType.SYSTEM_MESSAGE).isRead(false).build();
        ReflectionTestUtils.setField(saved, "id", UUID.randomUUID());

        when(userRepository.getReferenceById(userId)).thenReturn(user);
        when(notificationRepository.save(any())).thenReturn(saved);
        lenient().doThrow(new RuntimeException("WebSocket unavailable"))
                .when(messagingTemplate).convertAndSendToUser(anyString(), anyString(), any());

        // Should not throw
        notificationService.createAndSend(userId, "X", "Y", NotificationType.SYSTEM_MESSAGE, null, null);

        verify(notificationRepository).save(any());
    }

    // ==================== markAsRead ====================

    @Test
    void markAsRead_updatesIsReadFlag() {
        UUID userId = UUID.randomUUID();
        UUID notifId = UUID.randomUUID();

        User user = new User();
        user.setId(userId);

        Notification notification = Notification.builder()
                .user(user).title("N").message("M").type(NotificationType.ORDER_PLACED).isRead(false).build();

        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(notification));

        notificationService.markAsRead(notifId, userId);

        assertThat(notification.getIsRead()).isTrue();
        verify(notificationRepository).save(notification);
    }

    @Test
    void markAsRead_throwsWhenNotificationNotFound() {
        UUID userId = UUID.randomUUID();
        UUID notifId = UUID.randomUUID();

        when(notificationRepository.findById(notifId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                notificationService.markAsRead(notifId, userId));
    }

    @Test
    void markAsRead_throwsWhenNotificationBelongsToDifferentUser() {
        UUID userId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        UUID notifId = UUID.randomUUID();

        User otherUser = new User();
        otherUser.setId(otherUserId);

        Notification notification = Notification.builder()
                .user(otherUser).title("N").message("M").type(NotificationType.SYSTEM_MESSAGE).isRead(false).build();

        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(notification));

        assertThrows(ResourceNotFoundException.class, () ->
                notificationService.markAsRead(notifId, userId));
    }

    // ==================== markAllAsRead ====================

    @Test
    void markAllAsRead_callsRepositoryMarkAll() {
        UUID userId = UUID.randomUUID();

        notificationService.markAllAsRead(userId);

        verify(notificationRepository).markAllAsRead(userId);
    }

    // ==================== getUnreadCount ====================

    @Test
    void getUnreadCount_returnsCount() {
        UUID userId = UUID.randomUUID();
        when(notificationRepository.countByUserIdAndIsReadFalse(userId)).thenReturn(5L);

        long count = notificationService.getUnreadCount(userId);

        assertThat(count).isEqualTo(5L);
    }

    // ==================== deleteNotification ====================

    @Test
    void deleteNotification_removesWhenOwner() {
        UUID userId = UUID.randomUUID();
        UUID notifId = UUID.randomUUID();

        User user = new User();
        user.setId(userId);

        Notification notification = Notification.builder()
                .user(user).title("N").message("M").type(NotificationType.SYSTEM_MESSAGE).isRead(false).build();

        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(notification));

        notificationService.deleteNotification(notifId, userId);

        verify(notificationRepository).delete(notification);
    }

    @Test
    void deleteNotification_throwsWhenNotOwner() {
        UUID userId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        UUID notifId = UUID.randomUUID();

        User other = new User();
        other.setId(otherUserId);

        Notification notification = Notification.builder()
                .user(other).title("N").message("M").type(NotificationType.SYSTEM_MESSAGE).isRead(false).build();

        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(notification));

        assertThrows(ResourceNotFoundException.class, () ->
                notificationService.deleteNotification(notifId, userId));
        verify(notificationRepository, never()).delete(any());
    }
}
