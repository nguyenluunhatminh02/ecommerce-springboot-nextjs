package com.ecommerce.service.strategy.payment;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.Payment;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Strategy Pattern: Defines a family of payment algorithms.
 * Each payment method (Stripe, COD, PayPal, Wallet) implements this interface.
 */
public interface PaymentStrategy {

    Payment processPayment(Order order) throws Exception;

    Map<String, Object> initiatePayment(Order order) throws Exception;

    Payment processRefund(Payment payment, BigDecimal refundAmount, String reason) throws Exception;

    boolean supports(String paymentMethod);
}
