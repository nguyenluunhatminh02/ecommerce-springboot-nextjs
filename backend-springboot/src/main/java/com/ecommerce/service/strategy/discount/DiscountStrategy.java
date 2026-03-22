package com.ecommerce.service.strategy.discount;

import java.math.BigDecimal;

/**
 * Strategy Pattern: Different discount calculation algorithms.
 */
public interface DiscountStrategy {

    BigDecimal calculateDiscount(BigDecimal orderTotal, BigDecimal discountValue, BigDecimal maxDiscount);

    boolean supports(String discountType);
}
