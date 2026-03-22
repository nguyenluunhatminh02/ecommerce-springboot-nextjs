package com.ecommerce.service.decorator;

import com.ecommerce.entity.AuditLog;
import com.ecommerce.repository.AuditLogRepository;
import com.ecommerce.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Decorator Pattern: Adds audit logging behavior to any service operation.
 * Wraps service calls with automatic audit trail recording.
 * Can be called explicitly by services to log important actions.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditLogDecorator {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void logAction(String entityType, String entityId, String action, String details) {
        try {
            java.util.UUID userId = getCurrentUserId();

            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .description(details)
                    .userId(userId)
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit: {} {} on {} id={}", userId, action, entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to record audit log: {}", e.getMessage());
        }
    }

    @Async
    public void logOrderAction(String orderId, String action, String details) {
        logAction("Order", orderId, action, details);
    }

    @Async
    public void logPaymentAction(String paymentId, String action, String details) {
        logAction("Payment", paymentId, action, details);
    }

    @Async
    public void logProductAction(String productId, String action, String details) {
        logAction("Product", productId, action, details);
    }

    @Async
    public void logUserAction(String userId, String action, String details) {
        logAction("User", userId, action, details);
    }

    @Async
    public void logAdminAction(String action, String details) {
        logAction("Admin", "system", action, details);
    }

    private java.util.UUID getCurrentUserId() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof UserPrincipal userPrincipal) {
                return userPrincipal.getId();
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
