package com.ecommerce.service.strategy.payment;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.Payment;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.PaymentException;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Component
public class StripePaymentStrategy implements PaymentStrategy {

    @Value("${stripe.secret-key:}")
    private String stripeSecretKey;

    @PostConstruct
    public void init() {
        if (stripeSecretKey != null && !stripeSecretKey.isBlank()) {
            Stripe.apiKey = stripeSecretKey;
        }
    }

    @Override
    public Payment processPayment(Order order) throws Exception {
        Map<String, Object> result = initiatePayment(order);
        return Payment.builder()
                .order(order)
                .method(PaymentMethod.CREDIT_CARD)
                .amount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(PaymentStatus.PENDING)
                .transactionId((String) result.get("paymentIntentId"))
                .build();
    }

    @Override
    public Map<String, Object> initiatePayment(Order order) throws Exception {
        try {
            long amountInCents = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValue();

            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amountInCents)
                    .setCurrency(order.getCurrency().toLowerCase())
                    .setDescription("Order " + order.getOrderNumber())
                    .putMetadata("orderId", order.getId().toString())
                    .putMetadata("orderNumber", order.getOrderNumber())
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build()
                    )
                    .build();

            PaymentIntent paymentIntent = PaymentIntent.create(params);
            log.info("Stripe payment intent created: {} for order: {}", paymentIntent.getId(), order.getOrderNumber());

            return Map.of(
                    "clientSecret", paymentIntent.getClientSecret(),
                    "paymentIntentId", paymentIntent.getId(),
                    "amount", order.getTotalAmount(),
                    "currency", order.getCurrency()
            );
        } catch (Exception e) {
            log.error("Stripe payment initiation failed: {}", e.getMessage());
            throw new PaymentException("Stripe payment failed: " + e.getMessage());
        }
    }

    @Override
    public Payment processRefund(Payment payment, BigDecimal refundAmount, String reason) throws Exception {
        try {
            long refundAmountCents = refundAmount.multiply(BigDecimal.valueOf(100)).longValue();

            RefundCreateParams params = RefundCreateParams.builder()
                    .setPaymentIntent(payment.getTransactionId())
                    .setAmount(refundAmountCents)
                    .setReason(RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER)
                    .build();

            Refund.create(params);

            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setRefundAmount(refundAmount);
            payment.setRefundReason(reason);
            payment.setRefundedAt(LocalDateTime.now());
            return payment;
        } catch (Exception e) {
            throw new PaymentException("Stripe refund failed: " + e.getMessage());
        }
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "CREDIT_CARD".equals(paymentMethod) || "DEBIT_CARD".equals(paymentMethod) || "STRIPE".equals(paymentMethod);
    }
}
