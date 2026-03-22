package com.ecommerce.service.strategy.shipping;

import java.math.BigDecimal;

/**
 * Strategy Pattern: Different shipping cost calculation algorithms.
 */
public interface ShippingStrategy {

    BigDecimal calculateShippingCost(BigDecimal orderTotal, double weightKg, String destinationCountry);

    String getCarrierName();
}
