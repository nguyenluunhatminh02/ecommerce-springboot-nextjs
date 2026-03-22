package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.AccessDeniedException;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.PaymentException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.service.decorator.AuditLogDecorator;
import com.ecommerce.service.strategy.payment.PaymentStrategyFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final NotificationService notificationService;
    private final PaymentStrategyFactory paymentStrategyFactory;
    private final AuditLogDecorator auditLogDecorator;

    @Value("${stripe.secret-key:}")
    private String stripeSecretKey;

    @Value("${paypal.client-id:}")
    private String paypalClientId;

    @Value("${paypal.client-secret:}")
    private String paypalClientSecret;

    @Value("${paypal.base-url:https://api-m.sandbox.paypal.com}")
    private String paypalBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @PostConstruct
    public void init() {
        if (stripeSecretKey != null && !stripeSecretKey.isBlank()) {
            Stripe.apiKey = stripeSecretKey;
        }
    }

    @Transactional
    public Map<String, Object> createPaymentIntent(UUID orderId, UUID userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Access denied");
        }

        if (order.getPaymentStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Order is already paid");
        }

        try {
            long amountInCents = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValue();

            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amountInCents)
                    .setCurrency(order.getCurrency().toLowerCase())
                    .setDescription("Order " + order.getOrderNumber())
                    .putMetadata("orderId", orderId.toString())
                    .putMetadata("orderNumber", order.getOrderNumber())
                    .putMetadata("userId", userId.toString())
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build()
                    )
                    .build();

            PaymentIntent paymentIntent = PaymentIntent.create(params);

            // Save payment record - entity field is 'method' not 'paymentMethod'
            Payment payment = Payment.builder()
                    .order(order)
                    .method(PaymentMethod.CREDIT_CARD)
                    .amount(order.getTotalAmount())
                    .currency(order.getCurrency())
                    .status(PaymentStatus.PENDING)
                    .transactionId(paymentIntent.getId())
                    .gatewayResponse(paymentIntent.getStatus())
                    .build();
            paymentRepository.save(payment);

            log.info("Payment intent created: {} for order: {}", paymentIntent.getId(), order.getOrderNumber());

            return Map.of(
                    "clientSecret", paymentIntent.getClientSecret(),
                    "paymentIntentId", paymentIntent.getId(),
                    "amount", order.getTotalAmount(),
                    "currency", order.getCurrency()
            );

        } catch (StripeException e) {
            log.error("Stripe error creating payment intent: {}", e.getMessage());
            throw new PaymentException("Failed to create payment: " + e.getMessage());
        }
    }

    @Transactional
    public void handlePaymentSuccess(String paymentIntentId, UUID userId) {
        Payment payment = getPaymentByTransactionId(paymentIntentId);
        assertPaymentOwner(payment, userId);
        markPaymentCompleted(payment, "PAYMENT_SUCCESS");
    }

    @Transactional
    public void handlePaymentSuccess(String paymentIntentId) {
        Payment payment = getPaymentByTransactionId(paymentIntentId);
        markPaymentCompleted(payment, "PAYMENT_SUCCESS");
    }

    @Transactional
    public void handlePaymentFailure(String paymentIntentId, String failureReason) {
        Payment payment = paymentRepository.findByTransactionId(paymentIntentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "transactionId", paymentIntentId));

        payment.setStatus(PaymentStatus.FAILED);
        payment.setGatewayResponse(failureReason);
        paymentRepository.save(payment);

        Order order = payment.getOrder();
        order.setPaymentStatus(PaymentStatus.FAILED);
        orderRepository.save(order);

        log.warn("Payment failed for order: {}. Reason: {}", order.getOrderNumber(), failureReason);
    }

    @Transactional
    public Map<String, Object> processRefund(UUID orderId, BigDecimal refundAmount, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (order.getPaymentStatus() != PaymentStatus.COMPLETED) {
            throw new BadRequestException("Cannot refund unpaid order");
        }

        // findByOrderId returns Optional<Payment>
        Payment payment = paymentRepository.findByOrderId(orderId)
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .orElseThrow(() -> new BadRequestException("No completed payment found"));

        try {
            long refundAmountCents = refundAmount.multiply(BigDecimal.valueOf(100)).longValue();

            RefundCreateParams params = RefundCreateParams.builder()
                    .setPaymentIntent(payment.getTransactionId())
                    .setAmount(refundAmountCents)
                    .setReason(RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER)
                    .build();

            Refund refund = Refund.create(params);

            // Update payment with refund info
            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setRefundAmount(refundAmount);
            payment.setRefundReason(reason);
            payment.setRefundedAt(LocalDateTime.now());
            paymentRepository.save(payment);

            // Update order
            order.setPaymentStatus(PaymentStatus.REFUNDED);
            order.setRefundedAt(LocalDateTime.now());
            orderRepository.save(order);

            log.info("Refund processed for order: {}. Amount: {}", order.getOrderNumber(), refundAmount);

            return Map.of(
                    "refundId", refund.getId(),
                    "amount", refundAmount,
                    "status", refund.getStatus()
            );

        } catch (StripeException e) {
            log.error("Stripe refund error: {}", e.getMessage());
            throw new PaymentException("Refund failed: " + e.getMessage());
        }
    }

    @Transactional
    public void processCODPayment(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        Payment payment = Payment.builder()
                .order(order)
                .method(PaymentMethod.COD)
                .amount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(PaymentStatus.COMPLETED)
                .paidAt(LocalDateTime.now())
                .build();
        paymentRepository.save(payment);

        order.setPaymentStatus(PaymentStatus.COMPLETED);
        order.setPaidAt(LocalDateTime.now());
        orderRepository.save(order);

        log.info("COD payment recorded for order: {}", order.getOrderNumber());
    }

    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(UUID orderId) {
        return paymentRepository.findByOrderId(orderId).orElse(null);
    }

    @Transactional
    public void handleStripeWebhook(String eventType, String paymentIntentId) {
        switch (eventType) {
            case "payment_intent.succeeded" -> handlePaymentSuccess(paymentIntentId);
            case "payment_intent.payment_failed" -> handlePaymentFailure(paymentIntentId, "Payment failed via webhook");
            default -> log.debug("Unhandled Stripe event: {}", eventType);
        }
    }

    // ==================== PayPal Methods ====================

    private String getPayPalAccessToken() {
        String url = paypalBaseUrl + "/v1/oauth2/token";
        HttpHeaders headers = new HttpHeaders();
        String auth = paypalClientId + ":" + paypalClientSecret;
        headers.set("Authorization", "Basic " + Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8)));
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<String> request = new HttpEntity<>("grant_type=client_credentials", headers);
        ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, request, JsonNode.class);

        if (response.getBody() == null || !response.getBody().has("access_token")) {
            throw new PaymentException("Failed to get PayPal access token");
        }
        return response.getBody().get("access_token").asText();
    }

    @Transactional
    public Map<String, Object> createPayPalOrder(UUID orderId, UUID userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Access denied");
        }

        if (order.getPaymentStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Order is already paid");
        }

        try {
            String accessToken = getPayPalAccessToken();
            String url = paypalBaseUrl + "/v2/checkout/orders";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> purchaseUnit = Map.of(
                    "reference_id", order.getOrderNumber(),
                    "description", "Order " + order.getOrderNumber(),
                    "amount", Map.of(
                            "currency_code", order.getCurrency().toUpperCase(),
                            "value", order.getTotalAmount().toPlainString()
                    )
            );

            Map<String, Object> body = Map.of(
                    "intent", "CAPTURE",
                    "purchase_units", List.of(purchaseUnit)
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, request, JsonNode.class);

            JsonNode responseBody = response.getBody();
            if (responseBody == null || !responseBody.has("id")) {
                throw new PaymentException("Failed to create PayPal order");
            }

            String paypalOrderId = responseBody.get("id").asText();

            // Save payment record
            Payment payment = Payment.builder()
                    .order(order)
                    .method(PaymentMethod.PAYPAL)
                    .amount(order.getTotalAmount())
                    .currency(order.getCurrency())
                    .status(PaymentStatus.PENDING)
                    .transactionId(paypalOrderId)
                    .gatewayResponse(responseBody.toString())
                    .build();
            paymentRepository.save(payment);

            log.info("PayPal order created: {} for order: {}", paypalOrderId, order.getOrderNumber());

            return Map.of(
                    "paypalOrderId", paypalOrderId,
                    "amount", order.getTotalAmount(),
                    "currency", order.getCurrency()
            );

        } catch (PaymentException e) {
            throw e;
        } catch (Exception e) {
            log.error("PayPal error creating order: {}", e.getMessage());
            throw new PaymentException("Failed to create PayPal order: " + e.getMessage());
        }
    }

    @Transactional
    public Map<String, Object> capturePayPalOrder(String paypalOrderId, UUID userId) {
        Payment payment = getPaymentByTransactionId(paypalOrderId);
        assertPaymentOwner(payment, userId);

        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            return Map.of(
                    "status", "COMPLETED",
                    "paypalOrderId", paypalOrderId
            );
        }

        try {
            String accessToken = getPayPalAccessToken();
            String url = paypalBaseUrl + "/v2/checkout/orders/" + paypalOrderId + "/capture";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> request = new HttpEntity<>("{}", headers);
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, request, JsonNode.class);

            JsonNode responseBody = response.getBody();
            if (responseBody == null) {
                throw new PaymentException("Empty response from PayPal capture");
            }

            String status = responseBody.has("status") ? responseBody.get("status").asText() : "";

            if ("COMPLETED".equals(status)) {
                payment.setStatus(PaymentStatus.COMPLETED);
                payment.setPaidAt(LocalDateTime.now());
                payment.setGatewayResponse(responseBody.toString());
                paymentRepository.save(payment);

                Order order = payment.getOrder();
                order.setPaymentStatus(PaymentStatus.COMPLETED);
                order.setPaidAt(LocalDateTime.now());
                orderRepository.save(order);

                notificationService.sendPaymentConfirmation(
                        order.getUser().getId(),
                        order.getOrderNumber(),
                        order.getTotalAmount().toString()
                );

                auditLogDecorator.logPaymentAction(payment.getId().toString(), "PAYPAL_PAYMENT_SUCCESS",
                        "PayPal payment completed for order " + order.getOrderNumber());

                log.info("PayPal payment captured for order: {}", order.getOrderNumber());

                return Map.of(
                        "status", "COMPLETED",
                        "paypalOrderId", paypalOrderId
                );
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                payment.setGatewayResponse(responseBody.toString());
                paymentRepository.save(payment);

                throw new PaymentException("PayPal capture failed with status: " + status);
            }

        } catch (PaymentException e) {
            throw e;
        } catch (Exception e) {
            log.error("PayPal capture error: {}", e.getMessage());
            throw new PaymentException("Failed to capture PayPal payment: " + e.getMessage());
        }
    }

    private Payment getPaymentByTransactionId(String transactionId) {
        return paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "transactionId", transactionId));
    }

    private void assertPaymentOwner(Payment payment, UUID userId) {
        if (!payment.getOrder().getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
    }

    private void markPaymentCompleted(Payment payment, String auditAction) {
        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            return;
        }

        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        Order order = payment.getOrder();
        if (order.getPaymentStatus() != PaymentStatus.COMPLETED) {
            order.setPaymentStatus(PaymentStatus.COMPLETED);
            order.setPaidAt(LocalDateTime.now());
            orderRepository.save(order);

            notificationService.sendPaymentConfirmation(
                    order.getUser().getId(),
                    order.getOrderNumber(),
                    order.getTotalAmount().toString()
            );

            auditLogDecorator.logPaymentAction(payment.getId().toString(), auditAction,
                    "Payment completed for order " + order.getOrderNumber());
        }

        log.info("Payment completed for order: {}", order.getOrderNumber());
    }
}
