package com.ecommerce.service.strategy.shipping;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FlatRateShippingStrategy implements ShippingStrategy {

    private static final BigDecimal FLAT_RATE = new BigDecimal("5.99");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("50.00");

    @Override
    public BigDecimal calculateShippingCost(BigDecimal orderTotal, double weightKg, String destinationCountry) {
        if (orderTotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }
        return FLAT_RATE;
    }

    @Override
    public String getCarrierName() {
        return "Standard Shipping";
    }
}
