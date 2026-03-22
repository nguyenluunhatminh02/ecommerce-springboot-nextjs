package com.ecommerce.service;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.User;
import com.ecommerce.repository.EmailTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailTemplateRepository emailTemplateRepository;

    @Value("${spring.mail.username:noreply@ecommerce.com}")
    private String fromEmail;

    @Value("${app.name:E-Commerce}")
    private String appName;

    @Async
    public void sendOrderConfirmation(Order order) {
        try {
            String to = order.getUser().getEmail();
            String subject = "Order Confirmation - " + order.getOrderNumber();
            String body = String.format(
                "Dear %s,\n\nYour order %s has been placed successfully.\n\nTotal: %s %s\nPayment: %s\n\nShipping to: %s\n%s, %s\n\nThank you for shopping with us!\n\n%s",
                order.getShippingName(),
                order.getOrderNumber(),
                order.getCurrency(),
                order.getTotalAmount(),
                order.getPaymentMethod(),
                order.getShippingAddressLine1(),
                order.getShippingCity(),
                order.getShippingState(),
                appName
            );
            sendEmail(to, subject, body);
        } catch (Exception e) {
            log.error("Failed to send order confirmation email for order {}: {}", order.getOrderNumber(), e.getMessage());
        }
    }

    @Async
    public void sendOrderStatusUpdate(Order order) {
        try {
            String to = order.getUser().getEmail();
            String subject = "Order Update - " + order.getOrderNumber();
            String body = String.format(
                "Dear %s,\n\nYour order %s status has been updated to: %s\n\nThank you!\n%s",
                order.getShippingName(),
                order.getOrderNumber(),
                order.getStatus().name(),
                appName
            );
            sendEmail(to, subject, body);
        } catch (Exception e) {
            log.error("Failed to send order status email: {}", e.getMessage());
        }
    }

    @Async
    public void sendWelcomeEmail(User user) {
        try {
            String subject = "Welcome to " + appName;
            String body = String.format(
                "Dear %s,\n\nWelcome to %s! Your account has been created.\n\nStart shopping now!\n\nBest regards,\n%s Team",
                user.getFullName(),
                appName,
                appName
            );
            sendEmail(user.getEmail(), subject, body);
        } catch (Exception e) {
            log.error("Failed to send welcome email to {}: {}", user.getEmail(), e.getMessage());
        }
    }

    @Async
    public void sendPasswordResetEmail(String email, String resetToken) {
        try {
            String subject = "Password Reset - " + appName;
            String body = String.format(
                "You have requested a password reset.\n\nYour reset code: %s\n\nIf you did not request this, please ignore this email.\n\n%s",
                resetToken,
                appName
            );
            sendEmail(email, subject, body);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", email, e.getMessage());
        }
    }

    @Async
    public void sendShipmentTrackingEmail(String to, String orderNumber, String trackingNumber, String carrier) {
        try {
            String subject = "Shipment Update - " + orderNumber;
            String body = String.format(
                "Your order %s has been shipped!\n\nCarrier: %s\nTracking Number: %s\n\nThank you!\n%s",
                orderNumber, carrier, trackingNumber, appName
            );
            sendEmail(to, subject, body);
        } catch (Exception e) {
            log.error("Failed to send shipment tracking email: {}", e.getMessage());
        }
    }

    @Async
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}: {}", to, subject);
        } catch (Exception e) {
            log.warn("Email sending failed (mail server may not be configured): {} - {}", to, e.getMessage());
        }
    }
}
