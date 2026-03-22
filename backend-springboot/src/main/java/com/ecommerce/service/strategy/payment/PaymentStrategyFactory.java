package com.ecommerce.service.strategy.payment;

import com.ecommerce.exception.PaymentException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Strategy Pattern: Factory that selects the appropriate PaymentStrategy
 * based on the payment method string.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentStrategyFactory {

    private final List<PaymentStrategy> strategies;

    public PaymentStrategy getStrategy(String paymentMethod) {
        return strategies.stream()
                .filter(s -> s.supports(paymentMethod))
                .findFirst()
                .orElseThrow(() -> new PaymentException("Unsupported payment method: " + paymentMethod));
    }
}
