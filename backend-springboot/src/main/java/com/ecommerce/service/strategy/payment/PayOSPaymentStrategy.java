package com.ecommerce.service.strategy.payment;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.Payment;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.enums.PaymentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class PayOSPaymentStrategy implements PaymentStrategy {

    @Value("${payos.client-id:PAYOS_DEMO}")
    private String clientId;

    @Value("${payos.api-key:}")
    private String apiKey;

    @Value("${payos.checksum-key:}")
    private String checksumKey;

    @Value("${payos.endpoint:https://api-merchant.payos.vn}")
    private String endpoint;

    @Override
    public Payment processPayment(Order order) {
        String transactionId = "PAYOS-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        Payment payment = Payment.builder()
                .order(order)
                .method(PaymentMethod.PAYOS)
                .amount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(PaymentStatus.PENDING)
                .transactionId(transactionId)
                .gatewayResponse("PayOS payment initiated - awaiting confirmation")
                .build();
        log.info("PayOS payment created for order: {} with transactionId: {}", order.getOrderNumber(), transactionId);
        return payment;
    }

    @Override
    public Map<String, Object> initiatePayment(Order order) {
        long orderCode = System.currentTimeMillis();
        long amount = order.getTotalAmount().longValue();

        // In production, this would call PayOS's create payment link API
        // POST to endpoint/v2/payment-requests with orderCode, amount, description, etc.
        String checkoutUrl = endpoint + "/v2/payment-requests?orderCode=" + orderCode
                + "&amount=" + amount;

        log.info("PayOS payment initiated for order: {} amount: {} orderCode: {}", order.getOrderNumber(), amount, orderCode);

        return Map.of(
                "paymentMethod", "PAYOS",
                "orderCode", orderCode,
                "amount", order.getTotalAmount(),
                "currency", order.getCurrency(),
                "checkoutUrl", checkoutUrl,
                "message", "Vui lòng thanh toán qua PayOS"
        );
    }

    @Override
    public Payment processRefund(Payment payment, BigDecimal refundAmount, String reason) {
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundAmount(refundAmount);
        payment.setRefundReason(reason);
        payment.setRefundedAt(LocalDateTime.now());
        log.info("PayOS refund processed for order: {} amount: {}", payment.getOrder().getOrderNumber(), refundAmount);
        return payment;
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "PAYOS".equals(paymentMethod);
    }
}
