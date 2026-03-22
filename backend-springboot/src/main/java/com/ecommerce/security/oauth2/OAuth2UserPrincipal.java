package com.ecommerce.security.oauth2;

import com.ecommerce.entity.User;
import com.ecommerce.security.UserPrincipal;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class OAuth2UserPrincipal extends UserPrincipal implements OAuth2User {

    private final Map<String, Object> attributes;

    public OAuth2UserPrincipal(UserPrincipal userPrincipal, Map<String, Object> attributes) {
        super(
            userPrincipal.getId(),
            userPrincipal.getEmail(),
            userPrincipal.getPassword(),
            userPrincipal.getFirstName(),
            userPrincipal.getLastName(),
            userPrincipal.getRole(),
            userPrincipal.getIsActive(),
            userPrincipal.getIsLocked(),
            userPrincipal.getAuthorities()
        );
        this.attributes = attributes;
    }

    public static OAuth2UserPrincipal create(User user, Map<String, Object> attributes) {
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        return new OAuth2UserPrincipal(userPrincipal, attributes);
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public String getName() {
        return getId().toString();
    }
}
