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
public class MomoPaymentStrategy implements PaymentStrategy {

    @Value("${momo.partner-code:MOMO_DEMO}")
    private String partnerCode;

    @Value("${momo.access-key:}")
    private String accessKey;

    @Value("${momo.secret-key:}")
    private String secretKey;

    @Value("${momo.endpoint:https://test-payment.momo.vn/v2/gateway/api}")
    private String endpoint;

    @Override
    public Payment processPayment(Order order) {
        String transactionId = "MOMO-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        Payment payment = Payment.builder()
                .order(order)
                .method(PaymentMethod.MOMO)
                .amount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(PaymentStatus.PENDING)
                .transactionId(transactionId)
                .gatewayResponse("MoMo payment initiated - awaiting confirmation")
                .build();
        log.info("MoMo payment created for order: {} with transactionId: {}", order.getOrderNumber(), transactionId);
        return payment;
    }

    @Override
    public Map<String, Object> initiatePayment(Order order) {
        String requestId = UUID.randomUUID().toString();
        String orderId = order.getOrderNumber();
        long amount = order.getTotalAmount().longValue();

        // In production, this would call MoMo's API to create a payment request
        // and return the payUrl for redirect or deeplink/qrCodeUrl for QR payment
        String payUrl = endpoint + "/create?partnerCode=" + partnerCode
                + "&orderId=" + orderId + "&amount=" + amount;

        log.info("MoMo payment initiated for order: {} amount: {}", orderId, amount);

        return Map.of(
                "paymentMethod", "MOMO",
                "requestId", requestId,
                "orderId", orderId,
                "amount", order.getTotalAmount(),
                "currency", order.getCurrency(),
                "payUrl", payUrl,
                "message", "Vui lòng thanh toán qua ví MoMo"
        );
    }

    @Override
    public Payment processRefund(Payment payment, BigDecimal refundAmount, String reason) {
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundAmount(refundAmount);
        payment.setRefundReason(reason);
        payment.setRefundedAt(LocalDateTime.now());
        log.info("MoMo refund processed for order: {} amount: {}", payment.getOrder().getOrderNumber(), refundAmount);
        return payment;
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "MOMO".equals(paymentMethod);
    }
}
