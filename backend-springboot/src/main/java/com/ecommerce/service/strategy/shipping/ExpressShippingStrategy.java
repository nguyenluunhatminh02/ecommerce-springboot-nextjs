package com.ecommerce.service.strategy.shipping;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ExpressShippingStrategy implements ShippingStrategy {

    private static final BigDecimal EXPRESS_RATE = new BigDecimal("14.99");
    private static final BigDecimal INTERNATIONAL_SURCHARGE = new BigDecimal("10.00");

    @Override
    public BigDecimal calculateShippingCost(BigDecimal orderTotal, double weightKg, String destinationCountry) {
        BigDecimal cost = EXPRESS_RATE;
        if (!"US".equalsIgnoreCase(destinationCountry) && !"VN".equalsIgnoreCase(destinationCountry)) {
            cost = cost.add(INTERNATIONAL_SURCHARGE);
        }
        return cost;
    }

    @Override
    public String getCarrierName() {
        return "Express Shipping (2-3 days)";
    }
}
