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
import java.util.UUID;

@Slf4j
@Component
public class WalletPaymentStrategy implements PaymentStrategy {

    @Override
    public Payment processPayment(Order order) {
        Payment payment = Payment.builder()
                .order(order)
                .method(PaymentMethod.BANK_TRANSFER)
                .amount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(PaymentStatus.COMPLETED)
                .transactionId("WALLET-" + UUID.randomUUID().toString().substring(0, 8))
                .paidAt(LocalDateTime.now())
                .gatewayResponse("Wallet payment completed")
                .build();
        log.info("Wallet payment completed for order: {}", order.getOrderNumber());
        return payment;
    }

    @Override
    public Map<String, Object> initiatePayment(Order order) {
        return Map.of(
                "paymentMethod", "WALLET",
                "status", "COMPLETED",
                "amount", order.getTotalAmount(),
                "currency", order.getCurrency(),
                "message", "Payment deducted from wallet"
        );
    }

    @Override
    public Payment processRefund(Payment payment, BigDecimal refundAmount, String reason) {
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundAmount(refundAmount);
        payment.setRefundReason(reason);
        payment.setRefundedAt(LocalDateTime.now());
        log.info("Wallet refund completed for order: {}", payment.getOrder().getOrderNumber());
        return payment;
    }

    @Override
    public boolean supports(String paymentMethod) {
        return "BANK_TRANSFER".equals(paymentMethod);
    }
}
