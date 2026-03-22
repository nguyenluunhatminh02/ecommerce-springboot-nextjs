package com.ecommerce.service.strategy.payment;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.Payment;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.enums.PaymentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Component
public class CODPaymentStrategy implements PaymentStrategy {

    @Override
    public Payment processPayment(Order order) {
        Payment payment = Payment.builder()
                .order(order)
                .method(PaymentMethod.COD)
                .amount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(PaymentStatus.PENDING)
                .gatewayResponse("COD - Pay on delivery")
                .build();
        log.info("COD payment created for order: {}", order.getOrderNumber());
        return payment;
    }

    @Override
    public Map<String, Object> initiatePayment(Order order) {
        log.info("COD payment initiated for order: {}", order.getOrderNumber());
        return Map.of(
                "paymentMethod", "COD",
                "message", "Pay on delivery",
                "amount", order.getTotalAmount(),
                "currency", order.getCurrency()
        );
    }

    @Override
    public Payment processRefund(Payment payment, BigDecimal refundAmount, String reason) {
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundAmount(refundAmount);
        payment.setRefundReason(reason);
        payment.setRefundedAt(LocalDateTime.now());
        log.info("COD refund processed for order: {}", payment.getOrder().getOrderNumber());
        return payment;
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "COD".equals(paymentMethod);
    }
}
