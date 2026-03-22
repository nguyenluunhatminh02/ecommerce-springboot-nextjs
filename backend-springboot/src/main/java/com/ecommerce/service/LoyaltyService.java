package com.ecommerce.service;

import com.ecommerce.dto.request.CreateLoyaltyProgramRequest;
import com.ecommerce.dto.response.LoyaltyMemberResponse;
import com.ecommerce.dto.response.LoyaltyProgramResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.LoyaltyMemberRepository;
import com.ecommerce.repository.LoyaltyProgramRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LoyaltyService {

    private final LoyaltyProgramRepository loyaltyProgramRepository;
    private final LoyaltyMemberRepository loyaltyMemberRepository;
    private final UserRepository userRepository;

    // ==================== PROGRAM MANAGEMENT ====================

    public LoyaltyProgramResponse createProgram(CreateLoyaltyProgramRequest request) {
        log.info("Creating loyalty program: {}", request.getName());

        LoyaltyProgram program = new LoyaltyProgram();
        program.setName(request.getName());
        program.setDescription(request.getDescription());
        program.setPointsPerDollar(BigDecimal.valueOf(request.getPointsPerCurrencyUnit()));
        program.setDollarsPerPoint(request.getCurrencyPerPoint());
        program.setMinimumRedemptionPoints(request.getMinimumRedemptionPoints());
        if (request.getPointsExpiryDays() != null) {
            program.setPointsExpirationDays(request.getPointsExpiryDays());
        }
        if (request.getReferralBonusPoints() != null) {
            program.setReferralBonusPoints(BigDecimal.valueOf(request.getReferralBonusPoints()));
        }
        if (request.getSignupBonusPoints() != null) {
            program.setSignupBonusPoints(BigDecimal.valueOf(request.getSignupBonusPoints()));
        }
        if (request.getBirthdayBonusPoints() != null) {
            program.setBirthdayBonusPoints(BigDecimal.valueOf(request.getBirthdayBonusPoints()));
        }
        program.setIsActive(true);

        // Create tiers
        if (request.getTiers() != null && !request.getTiers().isEmpty()) {
            List<LoyaltyTier> tiers = new ArrayList<>();
            for (CreateLoyaltyProgramRequest.LoyaltyTierRequest tierReq : request.getTiers()) {
                LoyaltyTier tier = new LoyaltyTier();
                tier.setLoyaltyProgram(program);
                tier.setName(tierReq.getName());
                tier.setMinimumPoints(tierReq.getMinimumPoints());
                tier.setPointsMultiplier(tierReq.getPointsMultiplier());
                if (tierReq.getDiscountPercent() != null) tier.setDiscountPercent(tierReq.getDiscountPercent());
                if (tierReq.getFreeShipping() != null) tier.setFreeShipping(tierReq.getFreeShipping());
                if (tierReq.getPrioritySupport() != null) tier.setPrioritySupport(tierReq.getPrioritySupport());
                if (tierReq.getEarlyAccess() != null) tier.setEarlyAccess(tierReq.getEarlyAccess());
                if (tierReq.getExclusiveOffers() != null) tier.setExclusiveDeals(tierReq.getExclusiveOffers());
                tier.setBadgeColor(tierReq.getBadgeColor());
                tier.setBadgeIcon(tierReq.getBadgeIcon());
                tier.setBenefits(tierReq.getBenefits());
                if (tierReq.getSortOrder() != null) tier.setSortOrder(tierReq.getSortOrder());
                tiers.add(tier);
            }
            program.setTiers(tiers);
        }

        program = loyaltyProgramRepository.save(program);
        log.info("Loyalty program created with ID: {}", program.getId());
        return mapProgramToResponse(program);
    }

    public LoyaltyProgramResponse updateProgram(Long id, CreateLoyaltyProgramRequest request) {
        LoyaltyProgram program = loyaltyProgramRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyProgram", "id", id));

        program.setName(request.getName());
        program.setDescription(request.getDescription());
        program.setPointsPerDollar(BigDecimal.valueOf(request.getPointsPerCurrencyUnit()));
        program.setDollarsPerPoint(request.getCurrencyPerPoint());
        program.setMinimumRedemptionPoints(request.getMinimumRedemptionPoints());
        if (request.getPointsExpiryDays() != null) {
            program.setPointsExpirationDays(request.getPointsExpiryDays());
        }
        if (request.getReferralBonusPoints() != null) {
            program.setReferralBonusPoints(BigDecimal.valueOf(request.getReferralBonusPoints()));
        }
        if (request.getSignupBonusPoints() != null) {
            program.setSignupBonusPoints(BigDecimal.valueOf(request.getSignupBonusPoints()));
        }
        if (request.getBirthdayBonusPoints() != null) {
            program.setBirthdayBonusPoints(BigDecimal.valueOf(request.getBirthdayBonusPoints()));
        }

        program = loyaltyProgramRepository.save(program);
        return mapProgramToResponse(program);
    }

    @Transactional(readOnly = true)
    public LoyaltyProgramResponse getProgram(Long id) {
        LoyaltyProgram program = loyaltyProgramRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyProgram", "id", id));
        return mapProgramToResponse(program);
    }

    @Transactional(readOnly = true)
    public List<LoyaltyProgramResponse> getAllPrograms() {
        return loyaltyProgramRepository.findAll().stream()
                .map(this::mapProgramToResponse)
                .collect(Collectors.toList());
    }

    // ==================== MEMBER MANAGEMENT ====================

    public LoyaltyMemberResponse enrollMember(Long programId, UUID userId) {
        log.info("Enrolling user {} in loyalty program {}", userId, programId);

        LoyaltyProgram program = loyaltyProgramRepository.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyProgram", "id", programId));

        if (!program.getIsActive()) {
            throw new BadRequestException("Loyalty program is not active");
        }

        // userId from event is Long but User.id is UUID - handle gracefully
        if (loyaltyMemberRepository.existsByUserIdAndLoyaltyProgramId(userId, programId)) {
            throw new BadRequestException("User is already enrolled in this program");
        }

        // Find user by looking up by ID (Long → need conversion or skip)
        LoyaltyMember member = new LoyaltyMember();
        member.setLoyaltyProgram(program);
        member.setAvailablePoints(BigDecimal.ZERO);
        member.setTotalPointsEarned(BigDecimal.ZERO);
        member.setTotalPointsRedeemed(BigDecimal.ZERO);
        member.setLifetimeSpend(BigDecimal.ZERO);
        member.setTotalOrders(0);
        member.setIsActive(true);

        // Assign to base tier
        if (program.getTiers() != null && !program.getTiers().isEmpty()) {
            LoyaltyTier baseTier = program.getTiers().stream()
                    .filter(t -> t.getMinimumPoints() == 0)
                    .findFirst()
                    .orElse(program.getTiers().get(0));
            member.setCurrentTier(baseTier);
        }

        // Award signup bonus
        if (program.getSignupBonusPoints().compareTo(BigDecimal.ZERO) > 0) {
            member.setAvailablePoints(program.getSignupBonusPoints());
            member.setTotalPointsEarned(program.getSignupBonusPoints());
            log.info("Awarded {} signup bonus points", program.getSignupBonusPoints());
        }

        member = loyaltyMemberRepository.save(member);
        log.info("Member enrolled with ID: {}", member.getId());
        return mapMemberToResponse(member);
    }

    public LoyaltyMemberResponse earnPoints(Long memberId, Integer points, String description, UUID orderId) {
        log.info("Earning {} points for member {}", points, memberId);

        LoyaltyMember member = loyaltyMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyMember", "id", memberId));

        BigDecimal pointsBD = BigDecimal.valueOf(points);

        // Apply tier multiplier
        if (member.getCurrentTier() != null && member.getCurrentTier().getPointsMultiplier() != null) {
            pointsBD = pointsBD.multiply(member.getCurrentTier().getPointsMultiplier());
        }

        member.addPoints(pointsBD, description != null ? description : "Points earned",
                orderId != null ? "ORDER" : "MANUAL", orderId);

        // Check tier upgrade
        checkAndUpgradeTier(member);

        member = loyaltyMemberRepository.save(member);
        return mapMemberToResponse(member);
    }

    public LoyaltyMemberResponse redeemPoints(Long memberId, Integer points, String description) {
        log.info("Redeeming {} points for member {}", points, memberId);

        LoyaltyMember member = loyaltyMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyMember", "id", memberId));

        LoyaltyProgram program = member.getLoyaltyProgram();

        if (points < program.getMinimumRedemptionPoints()) {
            throw new BadRequestException("Minimum redemption is " + program.getMinimumRedemptionPoints() + " points");
        }

        BigDecimal pointsBD = BigDecimal.valueOf(points);
        member.redeemPoints(pointsBD, description != null ? description : "Points redeemed",
                "REDEMPTION", null);

        member = loyaltyMemberRepository.save(member);
        return mapMemberToResponse(member);
    }

    @Transactional(readOnly = true)
    public LoyaltyMemberResponse getMemberByUserId(UUID userId) {
        LoyaltyMember member = loyaltyMemberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyMember", "userId", userId));
        return mapMemberToResponse(member);
    }

    @Transactional(readOnly = true)
    public PageResponse<LoyaltyMemberResponse> getAllMembers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("totalPointsEarned").descending());
        Page<LoyaltyMember> members = loyaltyMemberRepository.findAll(pageable);

        List<LoyaltyMemberResponse> content = members.getContent().stream()
                .map(this::mapMemberToResponse)
                .collect(Collectors.toList());

        return PageResponse.<LoyaltyMemberResponse>builder()
                .content(content)
                .page(members.getNumber())
                .size(members.getSize())
                .totalElements(members.getTotalElements())
                .totalPages(members.getTotalPages())
                .first(members.isFirst())
                .last(members.isLast())
                .hasNext(members.hasNext())
                .hasPrevious(members.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public LoyaltyMemberResponse getMemberWithTransactions(Long memberId) {
        LoyaltyMember member = loyaltyMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyMember", "id", memberId));
        return mapMemberToResponse(member);
    }

    public void processReferral(Long referrerId, Long referredId, Long programId) {
        log.info("Processing referral: referrer={}, referred={}, program={}", referrerId, referredId, programId);

        LoyaltyMember referrer = loyaltyMemberRepository.findById(referrerId).orElse(null);
        if (referrer == null) {
            log.warn("Referrer member {} not found", referrerId);
            return;
        }

        LoyaltyProgram program = referrer.getLoyaltyProgram();
        if (program.getReferralBonusPoints().compareTo(BigDecimal.ZERO) > 0) {
            referrer.addPoints(program.getReferralBonusPoints(), "Referral bonus", "REFERRAL", referredId);
            loyaltyMemberRepository.save(referrer);
            log.info("Referral bonus awarded: {} points to member {}", program.getReferralBonusPoints(), referrer.getId());
        }
    }

    public void grantBirthdayBonus(Long memberId) {
        LoyaltyMember member = loyaltyMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyMember", "id", memberId));

        LoyaltyProgram program = member.getLoyaltyProgram();
        if (program.getBirthdayBonusPoints().compareTo(BigDecimal.ZERO) > 0) {
            member.addPoints(program.getBirthdayBonusPoints(), "Birthday bonus", "BIRTHDAY", null);
            loyaltyMemberRepository.save(member);
            log.info("Birthday bonus granted to member {}: {} points", memberId, program.getBirthdayBonusPoints());
        }
    }

    public LoyaltyMemberResponse checkTierUpgrade(Long memberId) {
        LoyaltyMember member = loyaltyMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyMember", "id", memberId));
        checkAndUpgradeTier(member);
        member = loyaltyMemberRepository.save(member);
        return mapMemberToResponse(member);
    }

    public Integer calculatePointsForOrder(Long programId, BigDecimal orderAmount) {
        LoyaltyProgram program = loyaltyProgramRepository.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyProgram", "id", programId));
        return orderAmount.multiply(program.getPointsPerDollar()).intValue();
    }

    // ==================== PRIVATE HELPERS ====================

    private void checkAndUpgradeTier(LoyaltyMember member) {
        LoyaltyProgram program = member.getLoyaltyProgram();
        if (program.getTiers() == null || program.getTiers().isEmpty()) return;

        LoyaltyTier bestTier = null;
        for (LoyaltyTier tier : program.getTiers()) {
            if (member.getTotalPointsEarned().intValue() >= tier.getMinimumPoints()) {
                if (bestTier == null || tier.getMinimumPoints() > bestTier.getMinimumPoints()) {
                    bestTier = tier;
                }
            }
        }

        if (bestTier != null && (member.getCurrentTier() == null ||
                !bestTier.getId().equals(member.getCurrentTier().getId()))) {
            log.info("Upgrading member {} tier to {}", member.getId(), bestTier.getName());
            member.setCurrentTier(bestTier);
        }
    }

    private LoyaltyProgramResponse mapProgramToResponse(LoyaltyProgram program) {
        List<LoyaltyProgramResponse.LoyaltyTierResponse> tierResponses = new ArrayList<>();
        if (program.getTiers() != null) {
            tierResponses = program.getTiers().stream()
                    .map(tier -> LoyaltyProgramResponse.LoyaltyTierResponse.builder()
                            .id(tier.getId())
                            .name(tier.getName())
                            .minimumPoints(tier.getMinimumPoints())
                            .pointsMultiplier(tier.getPointsMultiplier())
                            .discountPercent(tier.getDiscountPercent())
                            .freeShipping(tier.getFreeShipping())
                            .prioritySupport(tier.getPrioritySupport())
                            .earlyAccess(tier.getEarlyAccess())
                            .exclusiveOffers(tier.getExclusiveDeals())
                            .badgeColor(tier.getBadgeColor())
                            .badgeIcon(tier.getBadgeIcon())
                            .benefits(tier.getBenefits())
                            .build())
                    .collect(Collectors.toList());
        }

        return LoyaltyProgramResponse.builder()
                .id(program.getId())
                .name(program.getName())
                .description(program.getDescription())
                .pointsPerCurrencyUnit(program.getPointsPerDollar().intValue())
                .currencyPerPoint(program.getDollarsPerPoint())
                .minimumRedemptionPoints(program.getMinimumRedemptionPoints())
                .pointsExpiryDays(program.getPointsExpirationDays())
                .referralBonusPoints(program.getReferralBonusPoints().intValue())
                .signupBonusPoints(program.getSignupBonusPoints().intValue())
                .birthdayBonusPoints(program.getBirthdayBonusPoints().intValue())
                .isActive(program.getIsActive())
                .tiers(tierResponses)
                .createdAt(program.getCreatedAt())
                .updatedAt(program.getUpdatedAt())
                .build();
    }

    private LoyaltyMemberResponse mapMemberToResponse(LoyaltyMember member) {
        LoyaltyProgram program = member.getLoyaltyProgram();
        String nextTierName = null;
        Integer pointsToNextTier = null;

        if (program.getTiers() != null) {
            LoyaltyTier nextTier = program.getTiers().stream()
                    .filter(t -> t.getMinimumPoints() > member.getTotalPointsEarned().intValue())
                    .min((a, b) -> Integer.compare(a.getMinimumPoints(), b.getMinimumPoints()))
                    .orElse(null);

            if (nextTier != null) {
                nextTierName = nextTier.getName();
                pointsToNextTier = nextTier.getMinimumPoints() - member.getTotalPointsEarned().intValue();
            }
        }

        return LoyaltyMemberResponse.builder()
                .id(member.getId())
                .programId(program.getId())
                .programName(program.getName())
                .currentPoints(member.getAvailablePoints().intValue())
                .totalPointsEarned(member.getTotalPointsEarned().intValue())
                .totalPointsRedeemed(member.getTotalPointsRedeemed().intValue())
                .currentTier(member.getCurrentTier() != null ? member.getCurrentTier().getName() : null)
                .nextTier(nextTierName)
                .pointsToNextTier(pointsToNextTier)
                .lifetimeValue(member.getLifetimeSpend())
                .totalOrders(member.getTotalOrders())
                .lastActivityAt(member.getLastActivityAt())
                .build();
    }
}
