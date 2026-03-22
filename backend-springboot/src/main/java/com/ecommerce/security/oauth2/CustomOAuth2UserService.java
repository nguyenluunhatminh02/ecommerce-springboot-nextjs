package com.ecommerce.security.oauth2;

import com.ecommerce.entity.User;
import com.ecommerce.enums.AuthProvider;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        OAuth2UserInfo oAuth2UserInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(registrationId, oAuth2User.getAttributes());

        if (oAuth2UserInfo.getEmail() == null || oAuth2UserInfo.getEmail().isBlank()) {
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }

        AuthProvider provider = AuthProvider.valueOf(registrationId.toUpperCase());
        Optional<User> userOptional = userRepository.findByEmail(oAuth2UserInfo.getEmail());
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();
            if (!provider.equals(user.getAuthProvider()) && AuthProvider.LOCAL.equals(user.getAuthProvider())) {
                // Allow linking: local account can upgrade to OAuth2
                user.setAuthProvider(provider);
                user.setProviderId(oAuth2UserInfo.getId());
                if (oAuth2UserInfo.getImageUrl() != null) {
                    user.setAvatarUrl(oAuth2UserInfo.getImageUrl());
                }
                user.setIsEmailVerified(true);
                user = userRepository.save(user);
                log.info("Linked OAuth2 {} account to existing user: {}", provider, user.getEmail());
            } else if (!provider.equals(user.getAuthProvider())) {
                throw new BadRequestException(
                    "This email is already registered with " + user.getAuthProvider() + ". Please use that provider to sign in.");
            } else {
                user = updateExistingUser(user, oAuth2UserInfo);
            }
        } else {
            user = registerNewUser(provider, oAuth2UserInfo);
        }

        return OAuth2UserPrincipal.create(user, oAuth2User.getAttributes());
    }

    private User registerNewUser(AuthProvider provider, OAuth2UserInfo oAuth2UserInfo) {
        String fullName = oAuth2UserInfo.getName();
        String firstName;
        String lastName;
        if (fullName != null && fullName.contains(" ")) {
            firstName = fullName.substring(0, fullName.lastIndexOf(' '));
            lastName = fullName.substring(fullName.lastIndexOf(' ') + 1);
        } else {
            firstName = fullName != null ? fullName : "User";
            lastName = "";
        }

        User user = User.builder()
            .email(oAuth2UserInfo.getEmail().toLowerCase().trim())
            .firstName(firstName)
            .lastName(lastName)
            .avatarUrl(oAuth2UserInfo.getImageUrl())
            .authProvider(provider)
            .providerId(oAuth2UserInfo.getId())
            .role(Role.ROLE_CUSTOMER)
            .isEmailVerified(true) // OAuth2 emails are pre-verified
            .isPhoneVerified(false)
            .isActive(true)
            .isLocked(false)
            .failedLoginAttempts(0)
            .twoFactorEnabled(false)
            .build();

        user = userRepository.save(user);
        log.info("New OAuth2 user registered: {} via {}", user.getEmail(), provider);
        return user;
    }

    private User updateExistingUser(User user, OAuth2UserInfo oAuth2UserInfo) {
        if (oAuth2UserInfo.getImageUrl() != null) {
            user.setAvatarUrl(oAuth2UserInfo.getImageUrl());
        }
        user.setProviderId(oAuth2UserInfo.getId());
        return userRepository.save(user);
    }
}
