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
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class VNPayPaymentStrategy implements PaymentStrategy {

    @Value("${vnpay.tmn-code:VNPAY_DEMO}")
    private String tmnCode;

    @Value("${vnpay.hash-secret:}")
    private String hashSecret;

    @Value("${vnpay.pay-url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}")
    private String payUrl;

    @Value("${vnpay.return-url:http://localhost:3001/payment/vnpay/return}")
    private String returnUrl;

    @Override
    public Payment processPayment(Order order) {
        String transactionId = "VNPAY-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        Payment payment = Payment.builder()
                .order(order)
                .method(PaymentMethod.VNPAY)
                .amount(order.getTotalAmount())
                .currency("VND")
                .status(PaymentStatus.PENDING)
                .transactionId(transactionId)
                .gatewayResponse("VNPay payment initiated - awaiting bank confirmation")
                .build();
        log.info("VNPay payment created for order: {} with transactionId: {}", order.getOrderNumber(), transactionId);
        return payment;
    }

    @Override
    public Map<String, Object> initiatePayment(Order order) {
        String txnRef = order.getOrderNumber();
        long amount = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValue();
        String createDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // In production, this would build the VNPay payment URL with HMAC-SHA512 signature
        // using vnp_TmnCode, vnp_Amount, vnp_CurrCode, vnp_TxnRef, vnp_OrderInfo, etc.
        String redirectUrl = payUrl + "?vnp_TmnCode=" + tmnCode
                + "&vnp_Amount=" + amount
                + "&vnp_TxnRef=" + txnRef
                + "&vnp_CreateDate=" + createDate
                + "&vnp_ReturnUrl=" + returnUrl;

        log.info("VNPay payment initiated for order: {} amount: {}", txnRef, amount);

        return Map.of(
                "paymentMethod", "VNPAY",
                "txnRef", txnRef,
                "amount", order.getTotalAmount(),
                "currency", "VND",
                "payUrl", redirectUrl,
                "message", "Vui lòng thanh toán qua VNPay"
        );
    }

    @Override
    public Payment processRefund(Payment payment, BigDecimal refundAmount, String reason) {
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundAmount(refundAmount);
        payment.setRefundReason(reason);
        payment.setRefundedAt(LocalDateTime.now());
        log.info("VNPay refund processed for order: {} amount: {}", payment.getOrder().getOrderNumber(), refundAmount);
        return payment;
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "VNPAY".equals(paymentMethod);
    }
}
