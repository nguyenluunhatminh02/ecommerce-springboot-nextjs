package com.ecommerce.service.strategy.discount;

import com.ecommerce.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DiscountStrategyFactory {

    private final List<DiscountStrategy> strategies;

    public DiscountStrategy getStrategy(String discountType) {
        return strategies.stream()
                .filter(s -> s.supports(discountType))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Unsupported discount type: " + discountType));
    }
}
