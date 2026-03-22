package com.ecommerce.controller;

import com.ecommerce.entity.Notification;
import com.ecommerce.entity.User;
import com.ecommerce.enums.NotificationType;
import com.ecommerce.enums.Role;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class NotificationControllerTest {

    private MockMvc mockMvc;
    private NotificationService notificationService;
    private UserPrincipal principal;
    private UUID userId;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        userId = UUID.randomUUID();
        principal = UserPrincipal.builder()
                .id(userId)
                .email("user@example.com")
                .role(Role.ROLE_CUSTOMER)
                .isActive(true)
                .isLocked(false)
                .authorities(List.of())
                .build();

        NotificationController controller = new NotificationController(notificationService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new MockCurrentUserArgumentResolver(principal))
                .build();
    }

    @Test
    void getUnreadCount_returns200WithCount() throws Exception {
        when(notificationService.getUnreadCount(userId)).thenReturn(3L);

        mockMvc.perform(get("/api/v1/notifications/unread/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    void markAsRead_returns200OnSuccess() throws Exception {
        UUID notifId = UUID.randomUUID();
        doNothing().when(notificationService).markAsRead(eq(notifId), eq(userId));

        mockMvc.perform(put("/api/v1/notifications/{id}/read", notifId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(notificationService).markAsRead(notifId, userId);
    }

    @Test
    void markAllAsRead_returns200OnSuccess() throws Exception {
        doNothing().when(notificationService).markAllAsRead(userId);

        mockMvc.perform(put("/api/v1/notifications/read-all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(notificationService).markAllAsRead(userId);
    }

    @Test
    void getNotifications_returns200WithPage() throws Exception {
        User user = new User();
        user.setId(userId);

        Notification notif = Notification.builder()
                .user(user).title("T").message("M").type(NotificationType.SYSTEM_MESSAGE).isRead(false).build();

        when(notificationService.getUserNotifications(eq(userId), any()))
                .thenReturn(new PageImpl<>(List.of(notif), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/api/v1/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void deleteAllNotifications_returns200() throws Exception {
        doNothing().when(notificationService).deleteAllNotifications(userId);

        mockMvc.perform(delete("/api/v1/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(notificationService).deleteAllNotifications(userId);
    }

    // Helper resolver to inject @CurrentUser
    static class MockCurrentUserArgumentResolver implements org.springframework.web.method.support.HandlerMethodArgumentResolver {
        private final UserPrincipal principal;

        MockCurrentUserArgumentResolver(UserPrincipal principal) {
            this.principal = principal;
        }

        @Override
        public boolean supportsParameter(org.springframework.core.MethodParameter parameter) {
            return parameter.hasParameterAnnotation(com.ecommerce.security.CurrentUser.class);
        }

        @Override
        public Object resolveArgument(org.springframework.core.MethodParameter parameter,
                                       org.springframework.web.method.support.ModelAndViewContainer mavContainer,
                                       org.springframework.web.context.request.NativeWebRequest webRequest,
                                       org.springframework.web.bind.support.WebDataBinderFactory binderFactory) {
            return principal;
        }
    }
}
