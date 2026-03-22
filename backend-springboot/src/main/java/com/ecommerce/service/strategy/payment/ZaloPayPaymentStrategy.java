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
public class ZaloPayPaymentStrategy implements PaymentStrategy {

    @Value("${zalopay.app-id:ZALOPAY_DEMO}")
    private String appId;

    @Value("${zalopay.key1:}")
    private String key1;

    @Value("${zalopay.key2:}")
    private String key2;

    @Value("${zalopay.endpoint:https://sb-openapi.zalopay.vn/v2}")
    private String endpoint;

    @Override
    public Payment processPayment(Order order) {
        String transactionId = "ZPAY-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        Payment payment = Payment.builder()
                .order(order)
                .method(PaymentMethod.ZALOPAY)
                .amount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(PaymentStatus.PENDING)
                .transactionId(transactionId)
                .gatewayResponse("ZaloPay payment initiated - awaiting confirmation")
                .build();
        log.info("ZaloPay payment created for order: {} with transactionId: {}", order.getOrderNumber(), transactionId);
        return payment;
    }

    @Override
    public Map<String, Object> initiatePayment(Order order) {
        String appTransId = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyMMdd"))
                + "_" + order.getOrderNumber();
        long amount = order.getTotalAmount().longValue();

        // In production, this would call ZaloPay's create order API
        // POST to endpoint/create with app_id, app_trans_id, app_user, amount, etc.
        String orderUrl = endpoint + "/create?app_id=" + appId
                + "&app_trans_id=" + appTransId
                + "&amount=" + amount;

        log.info("ZaloPay payment initiated for order: {} amount: {}", order.getOrderNumber(), amount);

        return Map.of(
                "paymentMethod", "ZALOPAY",
                "appTransId", appTransId,
                "amount", order.getTotalAmount(),
                "currency", order.getCurrency(),
                "orderUrl", orderUrl,
                "message", "Vui lòng thanh toán qua ZaloPay"
        );
    }

    @Override
    public Payment processRefund(Payment payment, BigDecimal refundAmount, String reason) {
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundAmount(refundAmount);
        payment.setRefundReason(reason);
        payment.setRefundedAt(LocalDateTime.now());
        log.info("ZaloPay refund processed for order: {} amount: {}", payment.getOrder().getOrderNumber(), refundAmount);
        return payment;
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "ZALOPAY".equals(paymentMethod);
    }
}
