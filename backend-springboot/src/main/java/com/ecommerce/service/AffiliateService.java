package com.ecommerce.service;

import com.ecommerce.dto.response.AffiliateResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.AffiliateRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AffiliateService {

    private final AffiliateRepository affiliateRepository;
    private final UserRepository userRepository;

    // ==================== AFFILIATE REGISTRATION ====================

    public AffiliateResponse registerAffiliate(UUID userId, Long programId) {
        log.info("Registering affiliate - user:{}, program:{}", userId, programId);

        // UserRepository uses UUID
        User user = userRepository.findById(UUID.fromString(userId.toString()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Check if already registered - repo has findByUserId(Long)
        if (affiliateRepository.findByUserId(userId).isPresent()) {
            throw new BadRequestException("User is already registered as an affiliate");
        }

        // Entity field is 'affiliateProgram' not 'program'
        AffiliateProgram program = new AffiliateProgram();
        program.setId(programId);

        String affiliateCode = generateAffiliateCode();

        Affiliate affiliate = new Affiliate();
        affiliate.setUser(user);
        affiliate.setAffiliateProgram(program);
        affiliate.setAffiliateCode(affiliateCode);
        affiliate.setReferralLink("https://store.com/?ref=" + affiliateCode);
        // Entity uses AffiliateStatus enum, not String
        affiliate.setStatus(Affiliate.AffiliateStatus.PENDING);
        affiliate.setCommissionRate(BigDecimal.ZERO);
        affiliate.setTotalEarnings(BigDecimal.ZERO);
        affiliate.setPendingEarnings(BigDecimal.ZERO);
        affiliate.setPaidEarnings(BigDecimal.ZERO);
        affiliate.setAvailableBalance(BigDecimal.ZERO);
        affiliate.setTotalClicks(0);
        affiliate.setTotalConversions(0);
        affiliate.setTotalSalesAmount(BigDecimal.ZERO);
        affiliate.setConversionRate(BigDecimal.ZERO);
        affiliate.setPreferredPaymentMethod("PAYPAL");

        affiliate = affiliateRepository.save(affiliate);
        log.info("Affiliate registered with ID: {}", affiliate.getId());
        return mapAffiliateToResponse(affiliate);
    }

    public AffiliateResponse approveAffiliate(Long affiliateId) {
        log.info("Approving affiliate: {}", affiliateId);

        Affiliate affiliate = affiliateRepository.findById(affiliateId)
                .orElseThrow(() -> new ResourceNotFoundException("Affiliate not found"));

        if (affiliate.getStatus() != Affiliate.AffiliateStatus.PENDING) {
            throw new BadRequestException("Can only approve pending affiliates");
        }

        affiliate.setStatus(Affiliate.AffiliateStatus.APPROVED);
        affiliate.setApprovedAt(LocalDateTime.now());

        // Set default commission rate from program
        AffiliateProgram program = affiliate.getAffiliateProgram();
        if (program != null && program.getDefaultCommissionRate() != null) {
            affiliate.setCommissionRate(program.getDefaultCommissionRate());
        }

        affiliate = affiliateRepository.save(affiliate);
        log.info("Affiliate approved: {}", affiliateId);
        return mapAffiliateToResponse(affiliate);
    }

    public AffiliateResponse rejectAffiliate(Long affiliateId, String reason) {
        Affiliate affiliate = affiliateRepository.findById(affiliateId)
                .orElseThrow(() -> new ResourceNotFoundException("Affiliate not found"));

        affiliate.setStatus(Affiliate.AffiliateStatus.REJECTED);
        affiliate = affiliateRepository.save(affiliate);
        log.info("Affiliate rejected: {}", affiliateId);
        return mapAffiliateToResponse(affiliate);
    }

    public void suspendAffiliate(Long affiliateId, String reason) {
        Affiliate affiliate = affiliateRepository.findById(affiliateId)
                .orElseThrow(() -> new ResourceNotFoundException("Affiliate not found"));

        affiliate.setStatus(Affiliate.AffiliateStatus.SUSPENDED);
        affiliateRepository.save(affiliate);
        log.info("Affiliate suspended: {}", affiliateId);
    }

    // ==================== TRACKING ====================

    public void trackClick(String affiliateCode) {
        Affiliate affiliate = affiliateRepository.findByAffiliateCode(affiliateCode)
                .orElseThrow(() -> new ResourceNotFoundException("Affiliate not found"));

        if (affiliate.getStatus() != Affiliate.AffiliateStatus.APPROVED) return;

        affiliate.recordClick();
        affiliateRepository.save(affiliate);
    }

    public void trackConversion(String affiliateCode, BigDecimal orderAmount) {
        log.info("Tracking conversion - affiliate:{}, amount:{}", affiliateCode, orderAmount);

        Affiliate affiliate = affiliateRepository.findByAffiliateCode(affiliateCode)
                .orElseThrow(() -> new ResourceNotFoundException("Affiliate not found"));

        if (affiliate.getStatus() != Affiliate.AffiliateStatus.APPROVED) return;

        // Calculate commission
        BigDecimal commission = orderAmount.multiply(affiliate.getCommissionRate())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        // Use entity's built-in method
        affiliate.recordConversion(orderAmount, commission);
        affiliateRepository.save(affiliate);

        log.info("Conversion tracked - commission: {}", commission);
    }

    // ==================== PAYOUTS ====================

    public void requestPayout(Long affiliateId, BigDecimal amount) {
        log.info("Payout request - affiliate:{}, amount:{}", affiliateId, amount);

        Affiliate affiliate = affiliateRepository.findById(affiliateId)
                .orElseThrow(() -> new ResourceNotFoundException("Affiliate not found"));

        AffiliateProgram program = affiliate.getAffiliateProgram();
        if (program != null && amount.compareTo(program.getMinimumPayoutAmount()) < 0) {
            throw new BadRequestException("Minimum payout amount is " + program.getMinimumPayoutAmount());
        }

        if (affiliate.getAvailableBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient balance. Available: " + affiliate.getAvailableBalance());
        }

        AffiliatePayout payout = new AffiliatePayout();
        payout.setAffiliate(affiliate);
        payout.setAmount(amount);
        payout.setFee(BigDecimal.ZERO);
        payout.setNetAmount(amount);
        payout.setCurrency("USD");
        payout.setPaymentMethod(affiliate.getPreferredPaymentMethod());
        payout.setStatus(AffiliatePayout.PayoutStatus.PENDING);
        payout.setPayoutNumber("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        if (affiliate.getPayouts() == null) {
            affiliate.setPayouts(new ArrayList<>());
        }
        affiliate.getPayouts().add(payout);

        affiliate.setAvailableBalance(affiliate.getAvailableBalance().subtract(amount));
        affiliateRepository.save(affiliate);

        log.info("Payout requested: {} for affiliate: {}", amount, affiliateId);
    }

    public void approvePayout(Long payoutId) {
        log.info("Approving payout: {}", payoutId);
        // Implementation would process actual payment
    }

    // ==================== QUERIES ====================

    @Transactional(readOnly = true)
    public AffiliateResponse getAffiliate(Long id) {
        Affiliate affiliate = affiliateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Affiliate not found"));
        return mapAffiliateToResponse(affiliate);
    }

    @Transactional(readOnly = true)
    public AffiliateResponse getAffiliateByCode(String code) {
        Affiliate affiliate = affiliateRepository.findByAffiliateCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Affiliate not found"));
        return mapAffiliateToResponse(affiliate);
    }

    @Transactional(readOnly = true)
    public AffiliateResponse getUserAffiliate(UUID userId) {
        Affiliate affiliate = affiliateRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Affiliate not found"));
        return mapAffiliateToResponse(affiliate);
    }

    @Transactional(readOnly = true)
    public PageResponse<AffiliateResponse> getAffiliates(Long programId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        // Repo has findByAffiliateProgramId not findByProgramId
        Page<Affiliate> affiliates = affiliateRepository.findByAffiliateProgramId(programId, pageable);

        List<AffiliateResponse> content = affiliates.getContent().stream()
                .map(this::mapAffiliateToResponse)
                .collect(Collectors.toList());

        return PageResponse.<AffiliateResponse>builder()
                .content(content)
                .page(affiliates.getNumber())
                .size(affiliates.getSize())
                .totalElements(affiliates.getTotalElements())
                .totalPages(affiliates.getTotalPages())
                .last(affiliates.isLast())
                .first(affiliates.isFirst())
                .hasNext(affiliates.hasNext())
                .hasPrevious(affiliates.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<AffiliateResponse> getTopAffiliates(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Affiliate> affiliates = affiliateRepository.findTopAffiliates(pageable);

        List<AffiliateResponse> content = affiliates.getContent().stream()
                .map(this::mapAffiliateToResponse)
                .collect(Collectors.toList());

        return PageResponse.<AffiliateResponse>builder()
                .content(content)
                .page(affiliates.getNumber())
                .size(affiliates.getSize())
                .totalElements(affiliates.getTotalElements())
                .totalPages(affiliates.getTotalPages())
                .last(affiliates.isLast())
                .first(affiliates.isFirst())
                .hasNext(affiliates.hasNext())
                .hasPrevious(affiliates.hasPrevious())
                .build();
    }

    private String generateAffiliateCode() {
        String code;
        do {
            code = "AFF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (affiliateRepository.existsByAffiliateCode(code));
        return code;
    }

    private AffiliateResponse mapAffiliateToResponse(Affiliate affiliate) {
        AffiliateResponse.AffiliateResponseBuilder builder = AffiliateResponse.builder()
                .id(affiliate.getId())
                .affiliateCode(affiliate.getAffiliateCode())
                .referralLink(affiliate.getReferralLink())
                .status(affiliate.getStatus().name())
                .commissionRate(affiliate.getCommissionRate())
                .totalEarnings(affiliate.getTotalEarnings())
                .pendingEarnings(affiliate.getPendingEarnings())
                .paidEarnings(affiliate.getPaidEarnings())
                .availableBalance(affiliate.getAvailableBalance())
                .totalConversions(affiliate.getTotalConversions())
                .conversionRate(affiliate.getConversionRate())
                .totalRevenue(affiliate.getTotalSalesAmount())
                .totalClicks(affiliate.getTotalClicks())
                .paymentMethod(affiliate.getPreferredPaymentMethod())
                .approvedAt(affiliate.getApprovedAt())
                .joinedAt(affiliate.getCreatedAt())
                .lastActivityAt(affiliate.getUpdatedAt())
                .lastPayoutDate(affiliate.getLastPayoutAt());

        if (affiliate.getUser() != null) {
            builder.userId(affiliate.getUser().getId());
            builder.userName(affiliate.getUser().getFullName());
            builder.userEmail(affiliate.getUser().getEmail());
        }

        if (affiliate.getAffiliateProgram() != null) {
            builder.programId(affiliate.getAffiliateProgram().getId());
            builder.programName(affiliate.getAffiliateProgram().getName());
        }

        if (affiliate.getCurrentTier() != null) {
            builder.currentTier(affiliate.getCurrentTier().getName());
        }

        if (affiliate.getReferrals() != null) {
            builder.totalReferrals(affiliate.getReferrals().size());
        } else {
            builder.totalReferrals(0);
        }

        return builder.build();
    }
}
