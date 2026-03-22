package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth/oauth2")
@RequiredArgsConstructor
public class OAuth2Controller {

    @Value("${spring.security.oauth2.client.registration.google.client-id:}")
    private String googleClientId;

    @Value("${spring.security.oauth2.client.registration.github.client-id:}")
    private String githubClientId;

    @GetMapping("/providers")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getOAuth2Providers() {
        List<Map<String, String>> providers = List.of(
            Map.of(
                "name", "google",
                "authUrl", "/oauth2/authorize/google",
                "enabled", String.valueOf(!googleClientId.isBlank())
            ),
            Map.of(
                "name", "github",
                "authUrl", "/oauth2/authorize/github",
                "enabled", String.valueOf(!githubClientId.isBlank())
            )
        );
        return ResponseEntity.ok(ApiResponse.success("OAuth2 providers", providers));
    }
}
