package com.ecommerce.service.strategy.discount;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FixedAmountDiscountStrategy implements DiscountStrategy {

    @Override
    public BigDecimal calculateDiscount(BigDecimal orderTotal, BigDecimal discountValue, BigDecimal maxDiscount) {
        return discountValue.min(orderTotal);
    }

    @Override
    public boolean supports(String discountType) {
        return "FIXED_AMOUNT".equals(discountType);
    }
}
