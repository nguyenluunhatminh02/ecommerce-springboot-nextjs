package com.ecommerce.event.listener;

import com.ecommerce.event.UserRegisteredEvent;
import com.ecommerce.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("New user registered: {} ({}) with role {}", event.getFullName(), event.getEmail(), event.getRole());

        try {
            // Send welcome email
            emailService.sendEmail(event.getEmail(), "Welcome to E-Commerce!",
                    "Hello " + event.getFullName() + ",\n\nWelcome to our platform! Start shopping now.\n\nBest regards,\nE-Commerce Team");
            log.info("Welcome email sent for: {}", event.getEmail());
        } catch (Exception e) {
            log.error("Failed to process user registration event for: {}", event.getEmail(), e);
        }
    }
}
