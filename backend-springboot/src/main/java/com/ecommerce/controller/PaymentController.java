package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import com.stripe.model.EventDataObjectDeserializer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @Value("${stripe.webhook-secret:}")
    private String stripeWebhookSecret;

    @PostMapping("/create-intent/{orderId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPaymentIntent(
            @PathVariable UUID orderId,
            @CurrentUser UserPrincipal principal) {
        Map<String, Object> result = paymentService.createPaymentIntent(orderId, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Payment intent created", result));
    }

    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmPayment(
            @RequestParam String paymentIntentId,
            @CurrentUser UserPrincipal principal) {
        paymentService.handlePaymentSuccess(paymentIntentId, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Payment confirmed", null));
    }

    @PostMapping("/refund/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> processRefund(
            @PathVariable UUID orderId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String reason) {
        Map<String, Object> result = paymentService.processRefund(orderId, amount, reason);
        return ResponseEntity.ok(ApiResponse.success("Refund processed", result));
    }

    @PostMapping("/cod/{orderId}")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> processCODPayment(@PathVariable UUID orderId) {
        paymentService.processCODPayment(orderId);
        return ResponseEntity.ok(ApiResponse.success("COD payment recorded", null));
    }

    // ==================== PayPal Endpoints ====================

    @PostMapping("/paypal/create-order/{orderId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPayPalOrder(
            @PathVariable UUID orderId,
            @CurrentUser UserPrincipal principal) {
        Map<String, Object> result = paymentService.createPayPalOrder(orderId, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("PayPal order created", result));
    }

    @PostMapping("/paypal/capture-order")
    public ResponseEntity<ApiResponse<Map<String, Object>>> capturePayPalOrder(
            @RequestParam String paypalOrderId,
            @CurrentUser UserPrincipal principal) {
        Map<String, Object> result = paymentService.capturePayPalOrder(paypalOrderId, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("PayPal payment captured", result));
    }

    @PostMapping("/webhook/stripe")
    public ResponseEntity<Void> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        if (stripeWebhookSecret == null || stripeWebhookSecret.isBlank()) {
            throw new BadRequestException("Stripe webhook secret is not configured");
        }

        try {
            Event event = Webhook.constructEvent(payload, sigHeader, stripeWebhookSecret);
            EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
            StripeObject stripeObject = dataObjectDeserializer.getObject().orElse(null);

            if (stripeObject instanceof PaymentIntent paymentIntent) {
                paymentService.handleStripeWebhook(event.getType(), paymentIntent.getId());
            }

            return ResponseEntity.ok().build();
        } catch (SignatureVerificationException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
