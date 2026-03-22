package com.ecommerce.service;

import com.ecommerce.dto.request.LoginRequest;
import com.ecommerce.dto.request.RefreshTokenRequest;
import com.ecommerce.dto.request.RegisterRequest;
import com.ecommerce.dto.request.ResetPasswordRequest;
import com.ecommerce.dto.response.AuthResponse;
import com.ecommerce.dto.response.UserResponse;
import com.ecommerce.entity.RefreshToken;
import com.ecommerce.entity.User;
import com.ecommerce.enums.AuthProvider;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtTokenProvider;
import com.ecommerce.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 30;
    private static final String PASSWORD_RESET_PREFIX = "password_reset:";
    private static final String EMAIL_VERIFY_PREFIX = "email_verify:";
    private static final long PASSWORD_RESET_TTL_MINUTES = 60;
    private static final long EMAIL_VERIFY_TTL_HOURS = 24;

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final TokenBlacklistService tokenBlacklistService;
    private final EmailService emailService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    // ======================== REGISTER ========================

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered");
        }

        User user = User.builder()
            .email(request.getEmail().toLowerCase().trim())
            .password(passwordEncoder.encode(request.getPassword()))
            .firstName(request.getFirstName().trim())
            .lastName(request.getLastName().trim())
            .phone(request.getPhone())
            .role(Role.ROLE_CUSTOMER)
            .authProvider(AuthProvider.LOCAL)
            .isEmailVerified(false)
            .isPhoneVerified(false)
            .isActive(true)
            .isLocked(false)
            .failedLoginAttempts(0)
            .twoFactorEnabled(false)
            .build();

        user = userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());

        // Send email verification
        sendVerificationEmail(user);

        String accessToken = tokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken.getToken())
            .tokenType("Bearer")
            .expiresIn(tokenProvider.getAccessTokenExpiration())
            .user(mapToUserResponse(user))
            .build();
    }

    // ======================== LOGIN ========================

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        User existingUser = userRepository.findByEmailAndIsDeletedFalse(request.getEmail()).orElse(null);

        // Check account lock status and auto-unlock if expired
        if (existingUser != null && existingUser.getIsLocked()) {
            if (existingUser.getLockTime() != null
                    && existingUser.getLockTime().plusMinutes(LOCK_DURATION_MINUTES).isBefore(LocalDateTime.now())) {
                userRepository.unlockUser(existingUser.getId());
                log.info("Account auto-unlocked for user: {}", existingUser.getEmail());
            } else {
                throw new LockedException("Account is locked due to too many failed attempts. Try again after " + LOCK_DURATION_MINUTES + " minutes.");
            }
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

            User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            // Reset failed attempts on successful login
            if (user.getFailedLoginAttempts() > 0) {
                userRepository.updateFailedLoginAttempts(user.getId(), 0);
            }

            // Update login info
            String ipAddress = getClientIp(httpRequest);
            userRepository.updateLoginInfo(user.getId(), LocalDateTime.now(), ipAddress);

            String accessToken = tokenProvider.generateAccessToken(authentication);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

            log.info("User logged in: {} from IP: {}", user.getEmail(), ipAddress);

            return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpiration())
                .user(mapToUserResponse(user))
                .build();

        } catch (BadCredentialsException ex) {
            handleFailedLogin(existingUser);
            throw ex;
        }
    }

    private void handleFailedLogin(User user) {
        if (user == null) return;

        int newAttempts = user.getFailedLoginAttempts() + 1;
        if (newAttempts >= MAX_FAILED_ATTEMPTS) {
            userRepository.lockUser(user.getId(), LocalDateTime.now());
            log.warn("Account locked for user {} after {} failed attempts", user.getEmail(), newAttempts);
        } else {
            userRepository.updateFailedLoginAttempts(user.getId(), newAttempts);
            log.warn("Failed login attempt {} of {} for user {}", newAttempts, MAX_FAILED_ATTEMPTS, user.getEmail());
        }
    }

    // ======================== REFRESH TOKEN ========================

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshToken())
            .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();
        String accessToken = tokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken.getToken())
            .tokenType("Bearer")
            .expiresIn(tokenProvider.getAccessTokenExpiration())
            .user(mapToUserResponse(user))
            .build();
    }

    // ======================== LOGOUT ========================

    @Transactional
    public void logout(String accessToken, String refreshToken) {
        // Blacklist the access token in Redis
        long remainingMs = tokenProvider.getRemainingExpiration(accessToken);
        if (remainingMs > 0) {
            tokenBlacklistService.blacklistToken(accessToken, remainingMs);
        }

        // Revoke the refresh token
        refreshTokenService.revokeToken(refreshToken);
        SecurityContextHolder.clearContext();
        log.info("User logged out successfully");
    }

    @Transactional
    public void logoutAll(String accessToken, UUID userId) {
        // Blacklist current access token
        long remainingMs = tokenProvider.getRemainingExpiration(accessToken);
        if (remainingMs > 0) {
            tokenBlacklistService.blacklistToken(accessToken, remainingMs);
        }

        // Revoke all refresh tokens for this user
        refreshTokenService.revokeAllUserTokens(userId);
        SecurityContextHolder.clearContext();
        log.info("User {} logged out from all devices", userId);
    }

    // ======================== FORGOT PASSWORD ========================

    @Transactional(readOnly = true)
    public void forgotPassword(String email) {
        userRepository.findByEmailAndIsDeletedFalse(email).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            String key = PASSWORD_RESET_PREFIX + token;
            redisTemplate.opsForValue().set(key, user.getId().toString(), PASSWORD_RESET_TTL_MINUTES, TimeUnit.MINUTES);

            String resetLink = frontendUrl + "/reset-password?token=" + token;
            emailService.sendEmail(
                user.getEmail(),
                "Password Reset Request",
                "Hello " + user.getFullName() + ",\n\n"
                    + "You requested a password reset. Click the link below to reset your password:\n\n"
                    + resetLink + "\n\n"
                    + "This link expires in " + PASSWORD_RESET_TTL_MINUTES + " minutes.\n\n"
                    + "If you did not request this, please ignore this email.\n\n"
                    + "Best regards,\nE-Commerce Team"
            );
            log.info("Password reset email sent to: {}", user.getEmail());
        });
        // Always return success to avoid email enumeration
    }

    // ======================== RESET PASSWORD ========================

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirm password do not match");
        }

        String key = PASSWORD_RESET_PREFIX + request.getToken();
        Object userIdObj = redisTemplate.opsForValue().get(key);
        if (userIdObj == null) {
            throw new BadRequestException("Invalid or expired password reset token");
        }

        UUID userId = UUID.fromString(userIdObj.toString());
        User user = userRepository.findByIdAndIsDeletedFalse(userId)
            .orElseThrow(() -> new BadRequestException("Invalid password reset token"));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Delete the used token
        redisTemplate.delete(key);

        // Revoke all refresh tokens to force re-login
        refreshTokenService.revokeAllUserTokens(userId);

        log.info("Password reset completed for user: {}", user.getEmail());
    }

    // ======================== EMAIL VERIFICATION ========================

    public void sendVerificationEmail(User user) {
        String token = UUID.randomUUID().toString();
        String key = EMAIL_VERIFY_PREFIX + token;
        redisTemplate.opsForValue().set(key, user.getId().toString(), EMAIL_VERIFY_TTL_HOURS, TimeUnit.HOURS);

        String verifyLink = frontendUrl + "/verify-email?token=" + token;
        emailService.sendEmail(
            user.getEmail(),
            "Verify Your Email",
            "Hello " + user.getFullName() + ",\n\n"
                + "Please verify your email by clicking the link below:\n\n"
                + verifyLink + "\n\n"
                + "This link expires in " + EMAIL_VERIFY_TTL_HOURS + " hours.\n\n"
                + "Best regards,\nE-Commerce Team"
        );
        log.info("Verification email sent to: {}", user.getEmail());
    }

    @Transactional
    public void verifyEmail(String token) {
        String key = EMAIL_VERIFY_PREFIX + token;
        Object userIdObj = redisTemplate.opsForValue().get(key);
        if (userIdObj == null) {
            throw new BadRequestException("Invalid or expired verification token");
        }

        UUID userId = UUID.fromString(userIdObj.toString());
        User user = userRepository.findByIdAndIsDeletedFalse(userId)
            .orElseThrow(() -> new BadRequestException("Invalid verification token"));

        user.setIsEmailVerified(true);
        userRepository.save(user);

        redisTemplate.delete(key);
        log.info("Email verified for user: {}", user.getEmail());
    }

    @Transactional(readOnly = true)
    public void resendVerificationEmail(String email) {
        User user = userRepository.findByEmailAndIsDeletedFalse(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with this email"));

        if (user.getIsEmailVerified()) {
            throw new BadRequestException("Email is already verified");
        }

        sendVerificationEmail(user);
    }

    // ======================== HELPERS ========================

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .fullName(user.getFullName())
            .phone(user.getPhone())
            .avatarUrl(user.getAvatarUrl())
            .dateOfBirth(user.getDateOfBirth())
            .gender(user.getGender())
            .role(user.getRole())
            .isEmailVerified(user.getIsEmailVerified())
            .isPhoneVerified(user.getIsPhoneVerified())
            .isActive(user.getIsActive())
            .twoFactorEnabled(user.getTwoFactorEnabled())
            .lastLoginAt(user.getLastLoginAt())
            .createdAt(user.getCreatedAt())
            .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
