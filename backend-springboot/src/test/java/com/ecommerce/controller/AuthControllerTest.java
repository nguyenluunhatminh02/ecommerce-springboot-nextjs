package com.ecommerce.controller;

import com.ecommerce.dto.request.ForgotPasswordRequest;
import com.ecommerce.dto.request.LogoutRequest;
import com.ecommerce.dto.request.RefreshTokenRequest;
import com.ecommerce.dto.request.ResetPasswordRequest;
import com.ecommerce.dto.response.AuthResponse;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private AuthService authService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        AuthController controller = new AuthController(authService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new com.ecommerce.exception.GlobalExceptionHandler())
                .build();
    }

    private AuthResponse buildAuthResponse() {
        UserResponse user = UserResponse.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .role(Role.ROLE_CUSTOMER)
                .build();
        return AuthResponse.builder()
                .accessToken("access-token-abc")
                .refreshToken("refresh-token-xyz")
                .tokenType("Bearer")
                .expiresIn(3600L)
                .user(user)
                .build();
    }

    // ======================== REGISTER ========================

    @Test
    void register_returns201WithAuthResponseOnSuccess() throws Exception {
        when(authService.register(any())).thenReturn(buildAuthResponse());

        Map<String, String> body = Map.of(
                "firstName", "John",
                "lastName", "Doe",
                "email", "test@example.com",
                "password", "Password1!",
                "phone", "0123456789"
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("access-token-abc"))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"));
    }

    @Test
    void register_returns409WhenEmailAlreadyExists() throws Exception {
        when(authService.register(any())).thenThrow(new DuplicateResourceException("Email is already registered"));

        Map<String, String> body = Map.of(
                "firstName", "Jane",
                "lastName", "Doe",
                "email", "taken@example.com",
                "password", "Password1!"
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isConflict());
    }

    // ======================== LOGIN ========================

    @Test
    void login_returns200WithAuthResponseOnSuccess() throws Exception {
        when(authService.login(any(), any())).thenReturn(buildAuthResponse());

        Map<String, String> body = Map.of(
                "email", "test@example.com",
                "password", "Password1!"
        );

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.user.email").value("test@example.com"));
    }

    // ======================== REFRESH TOKEN ========================

    @Test
    void refreshToken_returns200OnSuccess() throws Exception {
        when(authService.refreshToken(any())).thenReturn(buildAuthResponse());

        Map<String, String> body = Map.of("refreshToken", "some-refresh-token");

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists());
    }

    @Test
    void refreshToken_returns400WhenTokenInvalid() throws Exception {
        when(authService.refreshToken(any())).thenThrow(new BadRequestException("Invalid refresh token"));

        Map<String, String> body = Map.of("refreshToken", "invalid-token");

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    // ======================== LOGOUT ========================

    @Test
    void logout_returns200OnSuccess() throws Exception {
        doNothing().when(authService).logout(anyString(), anyString());

        Map<String, String> body = Map.of("refreshToken", "refresh-token-xyz");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer access-token-abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Logged out successfully"));
    }

    // ======================== FORGOT PASSWORD ========================

    @Test
    void forgotPassword_returns200Always() throws Exception {
        doNothing().when(authService).forgotPassword(anyString());

        Map<String, String> body = Map.of("email", "test@example.com");

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    // ======================== RESET PASSWORD ========================

    @Test
    void resetPassword_returns200OnSuccess() throws Exception {
        doNothing().when(authService).resetPassword(any());

        Map<String, String> body = Map.of(
                "token", "reset-token-123",
                "newPassword", "NewPass1!",
                "confirmPassword", "NewPass1!"
        );

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void resetPassword_returns400WhenTokenInvalid() throws Exception {
        doThrow(new BadRequestException("Invalid or expired password reset token"))
                .when(authService).resetPassword(any());

        Map<String, String> body = Map.of(
                "token", "expired-token",
                "newPassword", "NewPass1!",
                "confirmPassword", "NewPass1!"
        );

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    // ======================== EMAIL VERIFICATION ========================

    @Test
    void verifyEmail_returns200OnSuccess() throws Exception {
        doNothing().when(authService).verifyEmail(anyString());

        mockMvc.perform(get("/api/v1/auth/verify-email")
                        .param("token", "verify-token-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void verifyEmail_returns400WhenTokenInvalid() throws Exception {
        doThrow(new BadRequestException("Invalid or expired verification token"))
                .when(authService).verifyEmail(anyString());

        mockMvc.perform(get("/api/v1/auth/verify-email")
                        .param("token", "expired-token"))
                .andExpect(status().isBadRequest());
    }

    // ======================== RESEND VERIFICATION ========================

    @Test
    void resendVerification_returns200OnSuccess() throws Exception {
        doNothing().when(authService).resendVerificationEmail(anyString());

        mockMvc.perform(post("/api/v1/auth/resend-verification")
                        .param("email", "test@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
