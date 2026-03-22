package com.ecommerce.service.strategy.discount;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FreeShippingDiscountStrategy implements DiscountStrategy {

    private static final BigDecimal STANDARD_SHIPPING = new BigDecimal("9.99");

    @Override
    public BigDecimal calculateDiscount(BigDecimal orderTotal, BigDecimal discountValue, BigDecimal maxDiscount) {
        // Free shipping discount equals the shipping cost
        return STANDARD_SHIPPING;
    }

    @Override
    public boolean supports(String discountType) {
        return "FREE_SHIPPING".equals(discountType);
    }
}
