package com.ecommerce.service.strategy.payment;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.Payment;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.PaymentException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Component
public class PayPalPaymentStrategy implements PaymentStrategy {

    @Override
    public Payment processPayment(Order order) throws Exception {
        Map<String, Object> result = initiatePayment(order);
        return Payment.builder()
                .order(order)
                .method(PaymentMethod.PAYPAL)
                .amount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(PaymentStatus.PENDING)
                .transactionId((String) result.get("paypalOrderId"))
                .build();
    }

    @Override
    public Map<String, Object> initiatePayment(Order order) throws Exception {
        // PayPal order creation is handled by PaymentService.createPayPalOrder()
        // This strategy is used by the factory pattern for routing
        log.info("PayPal payment initiated for order: {}", order.getOrderNumber());
        return Map.of(
                "paymentMethod", "PAYPAL",
                "amount", order.getTotalAmount(),
                "currency", order.getCurrency()
        );
    }

    @Override
    public Payment processRefund(Payment payment, BigDecimal refundAmount, String reason) throws Exception {
        // PayPal refund would be handled via PayPal API
        log.info("PayPal refund requested for payment: {}", payment.getTransactionId());
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundAmount(refundAmount);
        payment.setRefundReason(reason);
        payment.setRefundedAt(LocalDateTime.now());
        return payment;
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "PAYPAL".equalsIgnoreCase(paymentMethod);
    }
}
