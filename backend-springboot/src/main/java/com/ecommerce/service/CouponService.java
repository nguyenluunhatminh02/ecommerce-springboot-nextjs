package com.ecommerce.service;

import com.ecommerce.dto.request.CreateCouponRequest;
import com.ecommerce.entity.Coupon;
import com.ecommerce.enums.DiscountType;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CouponRepository;
import com.ecommerce.service.strategy.discount.DiscountStrategy;
import com.ecommerce.service.strategy.discount.DiscountStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final DiscountStrategyFactory discountStrategyFactory;

    @Transactional
    public Coupon createCoupon(CreateCouponRequest request) {
        if (couponRepository.existsByCode(request.getCode().toUpperCase().trim())) {
            throw new DuplicateResourceException("Coupon", "code", request.getCode());
        }

        if (request.getStartsAt() != null && request.getExpiresAt() != null
            && request.getExpiresAt().isBefore(request.getStartsAt())) {
            throw new BadRequestException("End date must be after start date");
        }

        Coupon coupon = Coupon.builder()
            .code(request.getCode().toUpperCase().trim())
            .name(request.getName())
            .description(request.getDescription())
            .discountType(request.getDiscountType())
            .discountValue(request.getDiscountValue())
            .minOrderAmount(request.getMinOrderAmount())
            .maxDiscountAmount(request.getMaxDiscountAmount())
            .maxUses(request.getMaxUses())
            .maxUsesPerUser(request.getMaxUsesPerUser() != null ? request.getMaxUsesPerUser() : 1)
            .usedCount(0)
            .startsAt(request.getStartsAt())
            .expiresAt(request.getExpiresAt())
            .isActive(true)
            .isPublic(request.getIsPublic() != null ? request.getIsPublic() : true)
            .build();

        coupon = couponRepository.save(coupon);
        log.info("Coupon created: {}", coupon.getCode());
        return coupon;
    }

    @Transactional
    public Coupon updateCoupon(UUID id, CreateCouponRequest request) {
        Coupon coupon = couponRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));

        if (request.getDescription() != null) coupon.setDescription(request.getDescription());
        if (request.getDiscountType() != null) coupon.setDiscountType(request.getDiscountType());
        if (request.getDiscountValue() != null) coupon.setDiscountValue(request.getDiscountValue());
        if (request.getMinOrderAmount() != null) coupon.setMinOrderAmount(request.getMinOrderAmount());
        if (request.getMaxDiscountAmount() != null) coupon.setMaxDiscountAmount(request.getMaxDiscountAmount());
        if (request.getMaxUses() != null) coupon.setMaxUses(request.getMaxUses());
        if (request.getStartsAt() != null) coupon.setStartsAt(request.getStartsAt());
        if (request.getExpiresAt() != null) coupon.setExpiresAt(request.getExpiresAt());

        coupon = couponRepository.save(coupon);
        return coupon;
    }

    @Transactional(readOnly = true)
    public Coupon getCouponById(UUID id) {
        return couponRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));
    }

    @Transactional(readOnly = true)
    public Coupon getCouponByCode(String code) {
        return couponRepository.findByCodeAndIsActiveTrue(code.toUpperCase())
            .orElseThrow(() -> new ResourceNotFoundException("Coupon", "code", code));
    }

    @Transactional(readOnly = true)
    public Page<Coupon> getAllCoupons(Pageable pageable) {
        return couponRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Coupon> getActiveCoupons() {
        return couponRepository.findActiveCoupons(LocalDateTime.now());
    }

    @Transactional
    public BigDecimal validateAndCalculateDiscount(String code, BigDecimal orderTotal) {
        Coupon coupon = couponRepository.findByCodeAndIsActiveTrue(code.toUpperCase())
            .orElseThrow(() -> new BadRequestException("Invalid coupon code"));

        if (coupon.getExpiresAt() != null && coupon.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Coupon has expired");
        }

        if (coupon.getStartsAt() != null && coupon.getStartsAt().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Coupon is not yet active");
        }

        if (coupon.getMaxUses() != null && coupon.getUsedCount() >= coupon.getMaxUses()) {
            throw new BadRequestException("Coupon usage limit reached");
        }

        if (coupon.getMinOrderAmount() != null && orderTotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BadRequestException("Minimum order amount of $" + coupon.getMinOrderAmount() + " required");
        }

        // Strategy Pattern: Use the appropriate discount strategy based on type
        DiscountStrategy strategy = discountStrategyFactory.getStrategy(coupon.getDiscountType().name());
        BigDecimal discount = strategy.calculateDiscount(orderTotal, coupon.getDiscountValue(), coupon.getMaxDiscountAmount());

        return discount;
    }

    @Transactional
    public void toggleCouponStatus(UUID id) {
        Coupon coupon = couponRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));
        coupon.setIsActive(!coupon.getIsActive());
        couponRepository.save(coupon);
    }

    @Transactional
    public void deleteCoupon(UUID id) {
        Coupon coupon = couponRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));
        couponRepository.delete(coupon);
        log.info("Coupon deleted: {}", coupon.getCode());
    }
}
