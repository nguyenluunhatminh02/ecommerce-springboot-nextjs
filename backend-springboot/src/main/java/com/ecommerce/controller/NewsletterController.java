package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.Newsletter;
import com.ecommerce.repository.NewsletterRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/newsletters")
@RequiredArgsConstructor
@Tag(name = "Newsletter", description = "APIs for newsletter subscription management")
public class NewsletterController {

    private final NewsletterRepository newsletterRepository;

    @PostMapping("/subscribe")
    @Operation(summary = "Subscribe to newsletter")
    public ResponseEntity<ApiResponse<Map<String, Object>>> subscribe(
            @RequestParam String email,
            @RequestParam(required = false) String name) {
        if (newsletterRepository.existsByEmail(email)) {
            Newsletter existing = newsletterRepository.findByEmail(email).orElseThrow();
            if (existing.getStatus() == Newsletter.SubscriptionStatus.ACTIVE) {
                return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .message("Email already subscribed")
                    .data(mapSubscriber(existing))
                    .build());
            }
            existing.setStatus(Newsletter.SubscriptionStatus.ACTIVE);
            Newsletter saved = newsletterRepository.save(existing);
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Re-subscribed successfully")
                .data(mapSubscriber(saved))
                .build());
        }

        Newsletter newsletter = Newsletter.builder()
            .email(email)
            .name(name)
            .status(Newsletter.SubscriptionStatus.ACTIVE)
            .source("FOOTER")
            .build();

        Newsletter saved = newsletterRepository.save(newsletter);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Subscribed successfully")
                .data(mapSubscriber(saved))
                .build());
    }

    @PostMapping("/unsubscribe")
    @Operation(summary = "Unsubscribe from newsletter")
    public ResponseEntity<ApiResponse<Void>> unsubscribe(@RequestParam String email) {
        Newsletter newsletter = newsletterRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Email not found"));
        newsletter.setStatus(Newsletter.SubscriptionStatus.UNSUBSCRIBED);
        newsletter.setUnsubscribedAt(java.time.LocalDateTime.now());
        newsletterRepository.save(newsletter);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
            .success(true)
            .message("Unsubscribed successfully")
            .build());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all newsletter subscribers")
    public ResponseEntity<PageResponse<Map<String, Object>>> getAllSubscribers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Boolean active) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Newsletter> newsletters;
        if (active != null && active) {
            newsletters = newsletterRepository.findByStatus(Newsletter.SubscriptionStatus.ACTIVE, pageRequest);
        } else {
            newsletters = newsletterRepository.findAll(pageRequest);
        }

        List<Map<String, Object>> content = newsletters.getContent().stream()
            .map(this::mapSubscriber)
            .collect(Collectors.toList());

        return ResponseEntity.ok(PageResponse.<Map<String, Object>>builder()
            .content(content)
            .page(newsletters.getNumber())
            .size(newsletters.getSize())
            .totalElements(newsletters.getTotalElements())
            .totalPages(newsletters.getTotalPages())
            .last(newsletters.isLast())
            .build());
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get active subscriber count")
    public ResponseEntity<ApiResponse<Long>> getSubscriberCount() {
        long count = newsletterRepository.countActiveSubscribers();
        return ResponseEntity.ok(ApiResponse.<Long>builder()
            .success(true)
            .data(count)
            .build());
    }

    @GetMapping("/check/{email}")
    @Operation(summary = "Check if email is subscribed")
    public ResponseEntity<ApiResponse<Boolean>> checkSubscription(@PathVariable String email) {
        boolean subscribed = newsletterRepository.findByEmail(email)
            .map(n -> n.getStatus() == Newsletter.SubscriptionStatus.ACTIVE)
            .orElse(false);
        return ResponseEntity.ok(ApiResponse.<Boolean>builder()
            .success(true)
            .data(subscribed)
            .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete newsletter subscriber")
    public ResponseEntity<ApiResponse<Void>> deleteSubscriber(@PathVariable Long id) {
        newsletterRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
            .success(true)
            .message("Subscriber deleted")
            .build());
    }

    private Map<String, Object> mapSubscriber(Newsletter n) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", n.getId());
        map.put("email", n.getEmail());
        map.put("name", n.getName());
        map.put("status", n.getStatus() != null ? n.getStatus().name() : null);
        map.put("source", n.getSource());
        map.put("createdAt", n.getCreatedAt());
        map.put("unsubscribedAt", n.getUnsubscribedAt());
        return map;
    }
}
