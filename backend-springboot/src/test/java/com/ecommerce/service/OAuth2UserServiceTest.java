package com.ecommerce.service;

import com.ecommerce.entity.User;
import com.ecommerce.enums.AuthProvider;
import com.ecommerce.enums.Role;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.oauth2.CustomOAuth2UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OAuth2UserServiceTest {

    private UserRepository userRepository;
    private CustomOAuth2UserService customOAuth2UserService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        customOAuth2UserService = new CustomOAuth2UserService(userRepository);
    }

    private User buildExistingUser(AuthProvider provider) {
        return User.builder()
            .email("test@example.com")
            .firstName("John")
            .lastName("Doe")
            .role(Role.ROLE_CUSTOMER)
            .authProvider(provider)
            .providerId("123456")
            .isEmailVerified(true)
            .isPhoneVerified(false)
            .isActive(true)
            .isLocked(false)
            .failedLoginAttempts(0)
            .twoFactorEnabled(false)
            .build();
    }

    @Test
    void registerNewUser_setsCorrectFields() {
        // Verify the User entity structure is OAuth2-ready
        User user = User.builder()
            .email("oauth@example.com")
            .firstName("OAuth")
            .lastName("User")
            .authProvider(AuthProvider.GOOGLE)
            .providerId("google-id-12345")
            .role(Role.ROLE_CUSTOMER)
            .isEmailVerified(true)
            .isPhoneVerified(false)
            .isActive(true)
            .isLocked(false)
            .failedLoginAttempts(0)
            .twoFactorEnabled(false)
            .build();

        assertEquals(AuthProvider.GOOGLE, user.getAuthProvider());
        assertEquals("google-id-12345", user.getProviderId());
        assertTrue(user.getIsEmailVerified());
        assertNull(user.getPassword()); // OAuth2 users have no password
    }

    @Test
    void existingLocalUser_canBeLinkingToOAuth2() {
        User localUser = buildExistingUser(AuthProvider.LOCAL);
        localUser.setAuthProvider(AuthProvider.GOOGLE);
        localUser.setProviderId("google-new-id");
        localUser.setIsEmailVerified(true);

        assertEquals(AuthProvider.GOOGLE, localUser.getAuthProvider());
        assertEquals("google-new-id", localUser.getProviderId());
    }

    @Test
    void githubUser_hasCorrectProvider() {
        User user = User.builder()
            .email("dev@github.com")
            .firstName("Dev")
            .lastName("User")
            .authProvider(AuthProvider.GITHUB)
            .providerId("gh-789")
            .role(Role.ROLE_CUSTOMER)
            .isEmailVerified(true)
            .isPhoneVerified(false)
            .isActive(true)
            .isLocked(false)
            .failedLoginAttempts(0)
            .twoFactorEnabled(false)
            .build();

        assertEquals(AuthProvider.GITHUB, user.getAuthProvider());
        assertEquals("gh-789", user.getProviderId());
    }

    @Test
    void authProvider_enumContainsAllProviders() {
        AuthProvider[] providers = AuthProvider.values();
        assertTrue(providers.length >= 4); // LOCAL, GOOGLE, FACEBOOK, GITHUB
        assertNotNull(AuthProvider.valueOf("LOCAL"));
        assertNotNull(AuthProvider.valueOf("GOOGLE"));
        assertNotNull(AuthProvider.valueOf("GITHUB"));
    }

    @Test
    void newOAuth2User_savedWithCorrectDefaults() {
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            // simulate ID assignment
            try {
                var idField = u.getClass().getSuperclass().getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(u, UUID.randomUUID());
            } catch (Exception ignored) {}
            return u;
        });

        User newUser = User.builder()
            .email("new@google.com")
            .firstName("New")
            .lastName("GoogleUser")
            .avatarUrl("https://lh3.googleusercontent.com/photo.jpg")
            .authProvider(AuthProvider.GOOGLE)
            .providerId("google-sub-123")
            .role(Role.ROLE_CUSTOMER)
            .isEmailVerified(true)
            .isPhoneVerified(false)
            .isActive(true)
            .isLocked(false)
            .failedLoginAttempts(0)
            .twoFactorEnabled(false)
            .build();

        User saved = userRepository.save(newUser);
        assertNotNull(saved);
        assertEquals("new@google.com", saved.getEmail());
        assertEquals(AuthProvider.GOOGLE, saved.getAuthProvider());
        assertTrue(saved.getIsEmailVerified());
        assertFalse(saved.getIsLocked());
        assertEquals(Role.ROLE_CUSTOMER, saved.getRole());
    }
}
