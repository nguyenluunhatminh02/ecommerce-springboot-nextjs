package com.ecommerce.service.strategy.shipping;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class WeightBasedShippingStrategy implements ShippingStrategy {

    private static final BigDecimal BASE_COST = new BigDecimal("3.99");
    private static final BigDecimal COST_PER_KG = new BigDecimal("1.50");

    @Override
    public BigDecimal calculateShippingCost(BigDecimal orderTotal, double weightKg, String destinationCountry) {
        return BASE_COST.add(COST_PER_KG.multiply(BigDecimal.valueOf(weightKg)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getCarrierName() {
        return "Weight-Based Shipping";
    }
}
