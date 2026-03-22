package com.ecommerce.service;

import com.ecommerce.dto.request.CreateSubscriptionPlanRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.SubscriptionResponse;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.SubscriptionRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;
    private final NotificationService notificationService;

    // ==================== PLAN MANAGEMENT ====================

    public SubscriptionPlan createPlan(CreateSubscriptionPlanRequest request) {
        log.info("Creating subscription plan: {}", request.getName());

        SubscriptionPlan plan = new SubscriptionPlan();
        plan.setName(request.getName());
        plan.setSlug(generateSlug(request.getName()));
        plan.setDescription(request.getDescription());
        plan.setPrice(request.getPrice());
        plan.setCurrency(request.getCurrency() != null ? request.getCurrency() : "USD");
        if (request.getBillingInterval() != null) {
            try {
                plan.setBillingCycle(SubscriptionPlan.BillingCycle.valueOf(request.getBillingInterval().toUpperCase()));
            } catch (IllegalArgumentException e) {
                plan.setBillingCycle(SubscriptionPlan.BillingCycle.MONTHLY);
            }
        }
        plan.setTrialDays(request.getTrialDays() != null ? request.getTrialDays() : 0);
        plan.setFeatures(request.getFeatures());
        plan.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        plan.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);

        entityManager.persist(plan);
        entityManager.flush();
        return plan;
    }

    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    public List<SubscriptionPlan> getAllPlans() {
        return entityManager.createQuery(
                "SELECT p FROM SubscriptionPlan p WHERE p.isActive = true ORDER BY p.sortOrder ASC")
                .getResultList();
    }

    @Transactional(readOnly = true)
    public SubscriptionPlan getPlan(Long id) {
        SubscriptionPlan plan = entityManager.find(SubscriptionPlan.class, id);
        if (plan == null) throw new ResourceNotFoundException("Subscription plan not found");
        return plan;
    }

    public SubscriptionPlan updatePlan(Long id, CreateSubscriptionPlanRequest request) {
        SubscriptionPlan plan = entityManager.find(SubscriptionPlan.class, id);
        if (plan == null) throw new ResourceNotFoundException("Plan not found");

        plan.setName(request.getName());
        plan.setDescription(request.getDescription());
        plan.setPrice(request.getPrice());
        if (request.getCurrency() != null) plan.setCurrency(request.getCurrency());
        if (request.getBillingInterval() != null) {
            try {
                plan.setBillingCycle(SubscriptionPlan.BillingCycle.valueOf(request.getBillingInterval().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // ignore invalid
            }
        }
        if (request.getTrialDays() != null) plan.setTrialDays(request.getTrialDays());
        if (request.getFeatures() != null) plan.setFeatures(request.getFeatures());
        if (request.getIsActive() != null) plan.setIsActive(request.getIsActive());
        if (request.getSortOrder() != null) plan.setSortOrder(request.getSortOrder());

        return entityManager.merge(plan);
    }

    public void deletePlan(Long id) {
        SubscriptionPlan plan = entityManager.find(SubscriptionPlan.class, id);
        if (plan == null) throw new ResourceNotFoundException("Plan not found");
        plan.setIsActive(false);
        entityManager.merge(plan);
    }

    // ==================== SUBSCRIPTION MANAGEMENT ====================

    public SubscriptionResponse subscribe(UUID userId, Long planId) {
        log.info("Creating subscription - user:{}, plan:{}", userId, planId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        SubscriptionPlan plan = entityManager.find(SubscriptionPlan.class, planId);
        if (plan == null) {
            throw new ResourceNotFoundException("Subscription plan not found");
        }

        if (!plan.getIsActive()) {
            throw new BadRequestException("Subscription plan is not active");
        }

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setSubscriptionPlan(plan);
        subscription.setSubscriptionNumber("SUB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        subscription.setAmount(plan.getPrice());
        subscription.setCurrency(plan.getCurrency());
        subscription.setAutoRenew(true);
        subscription.setRenewalCount(0);
        subscription.setStartDate(LocalDateTime.now());

        // Handle trial period
        if (plan.getTrialDays() != null && plan.getTrialDays() > 0) {
            subscription.setStatus(Subscription.SubscriptionStatus.TRIALING);
            subscription.setTrialEndDate(LocalDateTime.now().plusDays(plan.getTrialDays()));
            subscription.setCurrentPeriodStart(LocalDateTime.now());
            subscription.setCurrentPeriodEnd(LocalDateTime.now().plusDays(plan.getTrialDays()));
        } else {
            subscription.setStatus(Subscription.SubscriptionStatus.ACTIVE);
            subscription.setCurrentPeriodStart(LocalDateTime.now());
            subscription.setCurrentPeriodEnd(calculateNextBillingDate(LocalDateTime.now(), plan.getBillingCycle()));
        }

        subscription = subscriptionRepository.save(subscription);

        notificationService.sendSystemNotification(user.getId(),
                "Subscription Created",
                "Your subscription to " + plan.getName() + " has been created");

        log.info("Subscription created with ID: {}", subscription.getId());
        return mapToResponse(subscription);
    }

    public SubscriptionResponse cancelSubscription(Long subscriptionId, String reason) {
        log.info("Cancelling subscription: {}", subscriptionId);

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        if (subscription.getStatus() == Subscription.SubscriptionStatus.CANCELLED
                || subscription.getStatus() == Subscription.SubscriptionStatus.EXPIRED) {
            throw new BadRequestException("Subscription is already " + subscription.getStatus().name().toLowerCase());
        }

        subscription.setStatus(Subscription.SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(LocalDateTime.now());
        subscription.setCancellationReason(reason);
        subscription.setAutoRenew(false);

        subscription = subscriptionRepository.save(subscription);

        notificationService.sendSystemNotification(subscription.getUser().getId(),
                "Subscription Cancelled",
                "Your subscription has been cancelled. It will remain active until " + subscription.getCurrentPeriodEnd());

        return mapToResponse(subscription);
    }

    public SubscriptionResponse pauseSubscription(Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        if (subscription.getStatus() != Subscription.SubscriptionStatus.ACTIVE) {
            throw new BadRequestException("Can only pause active subscriptions");
        }

        subscription.setStatus(Subscription.SubscriptionStatus.PAUSED);
        subscription.setPausedAt(LocalDateTime.now());
        subscription = subscriptionRepository.save(subscription);

        return mapToResponse(subscription);
    }

    public SubscriptionResponse resumeSubscription(Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        if (subscription.getStatus() != Subscription.SubscriptionStatus.PAUSED) {
            throw new BadRequestException("Can only resume paused subscriptions");
        }

        subscription.setStatus(Subscription.SubscriptionStatus.ACTIVE);
        subscription.setResumedAt(LocalDateTime.now());
        subscription.setPausedAt(null);
        subscription = subscriptionRepository.save(subscription);

        return mapToResponse(subscription);
    }

    public SubscriptionResponse changePlan(Long subscriptionId, Long newPlanId) {
        log.info("Changing subscription {} to plan {}", subscriptionId, newPlanId);

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        SubscriptionPlan newPlan = entityManager.find(SubscriptionPlan.class, newPlanId);
        if (newPlan == null) {
            throw new ResourceNotFoundException("New plan not found");
        }

        subscription.setSubscriptionPlan(newPlan);
        subscription.setAmount(newPlan.getPrice());

        subscription = subscriptionRepository.save(subscription);
        return mapToResponse(subscription);
    }

    // ==================== BILLING ====================

    @Scheduled(cron = "0 0 0 * * ?")
    public void processRenewals() {
        log.info("Processing subscription renewals");

        List<Subscription> dueSubscriptions = subscriptionRepository
                .findSubscriptionsNeedingRenewal(LocalDateTime.now());

        for (Subscription subscription : dueSubscriptions) {
            try {
                processRenewal(subscription);
            } catch (Exception e) {
                log.error("Failed to renew subscription: {}", subscription.getId(), e);
                subscription.setStatus(Subscription.SubscriptionStatus.PAST_DUE);
                subscriptionRepository.save(subscription);
            }
        }

        // Handle trial expirations
        List<Subscription> expiredTrials = subscriptionRepository
                .findExpiredTrials(LocalDateTime.now());

        for (Subscription trial : expiredTrials) {
            trial.setStatus(Subscription.SubscriptionStatus.ACTIVE);
            trial.setCurrentPeriodStart(LocalDateTime.now());
            trial.setCurrentPeriodEnd(calculateNextBillingDate(
                    LocalDateTime.now(), trial.getSubscriptionPlan().getBillingCycle()));
            subscriptionRepository.save(trial);
            log.info("Trial expired and subscription activated: {}", trial.getId());
        }
    }

    private void processRenewal(Subscription subscription) {
        log.info("Renewing subscription: {}", subscription.getId());

        subscription.renew();
        subscriptionRepository.save(subscription);
        log.info("Subscription renewed: {}", subscription.getId());
    }

    // ==================== QUERIES ====================

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        return mapToResponse(subscription);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getUserSubscriptions(UUID userId) {
        Pageable pageable = PageRequest.of(0, 100, Sort.by("createdAt").descending());
        return subscriptionRepository.findByUserId(userId, pageable).getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getActiveSubscription(UUID userId) {
        return subscriptionRepository.findByUserIdAndStatus(userId, Subscription.SubscriptionStatus.ACTIVE)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No active subscription found"));
    }

    @Transactional(readOnly = true)
    public PageResponse<SubscriptionResponse> getAllSubscriptions(int page, int size, String status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Subscription> subscriptions;

        if (status != null && !status.isEmpty()) {
            try {
                Subscription.SubscriptionStatus statusEnum =
                        Subscription.SubscriptionStatus.valueOf(status.toUpperCase());
                subscriptions = subscriptionRepository.findByStatus(statusEnum, pageable);
            } catch (IllegalArgumentException e) {
                subscriptions = subscriptionRepository.findAll(pageable);
            }
        } else {
            subscriptions = subscriptionRepository.findAll(pageable);
        }

        List<SubscriptionResponse> content = subscriptions.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        PageResponse<SubscriptionResponse> response = new PageResponse<>();
        response.setContent(content);
        response.setPage(subscriptions.getNumber());
        response.setSize(subscriptions.getSize());
        response.setTotalElements(subscriptions.getTotalElements());
        response.setTotalPages(subscriptions.getTotalPages());
        response.setLast(subscriptions.isLast());
        return response;
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscriptionWithInvoices(Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        return mapToResponse(subscription);
    }

    private LocalDateTime calculateNextBillingDate(LocalDateTime from, SubscriptionPlan.BillingCycle cycle) {
        if (cycle == null) return from.plusMonths(1);
        return switch (cycle) {
            case MONTHLY -> from.plusMonths(1);
            case QUARTERLY -> from.plusMonths(3);
            case SEMI_ANNUAL -> from.plusMonths(6);
            case ANNUAL -> from.plusYears(1);
        };
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }

    private SubscriptionResponse mapToResponse(Subscription subscription) {
        List<SubscriptionResponse.SubscriptionInvoiceResponse> invoiceResponses = new ArrayList<>();
        if (subscription.getInvoices() != null) {
            invoiceResponses = subscription.getInvoices().stream()
                    .sorted((a, b) -> b.getCreatedAt() != null && a.getCreatedAt() != null
                            ? b.getCreatedAt().compareTo(a.getCreatedAt()) : 0)
                    .limit(5)
                    .map(inv -> SubscriptionResponse.SubscriptionInvoiceResponse.builder()
                            .id(inv.getId())
                            .invoiceNumber(inv.getInvoiceNumber())
                            .amount(inv.getSubtotal())
                            .taxAmount(inv.getTaxAmount())
                            .totalAmount(inv.getTotalAmount())
                            .status(inv.getStatus() != null ? inv.getStatus().name() : null)
                            .dueDate(inv.getDueDate())
                            .paidAt(inv.getPaidAt())
                            .billingPeriod(inv.getPeriodStart() + " to " + inv.getPeriodEnd())
                            .build())
                    .collect(Collectors.toList());
        }

        Integer trialDaysRemaining = null;
        if (subscription.isInTrial() && subscription.getTrialEndDate() != null) {
            long days = java.time.Duration.between(LocalDateTime.now(), subscription.getTrialEndDate()).toDays();
            trialDaysRemaining = Math.max(0, (int) days);
        }

        // Calculate total paid from invoices
        BigDecimal totalPaid = BigDecimal.ZERO;
        int paidInvoiceCount = 0;
        if (subscription.getInvoices() != null) {
            for (SubscriptionInvoice inv : subscription.getInvoices()) {
                if (inv.getStatus() == SubscriptionInvoice.InvoiceStatus.PAID) {
                    totalPaid = totalPaid.add(inv.getTotalAmount());
                    paidInvoiceCount++;
                }
            }
        }

        SubscriptionPlan plan = subscription.getSubscriptionPlan();

        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .userId(subscription.getUser() != null ?
                        subscription.getUser().getId() : null)
                .userName(subscription.getUser() != null ? subscription.getUser().getFullName() : null)
                .userEmail(subscription.getUser() != null ? subscription.getUser().getEmail() : null)
                .planId(plan != null ? plan.getId() : null)
                .planName(plan != null ? plan.getName() : null)
                .status(subscription.getStatus() != null ? subscription.getStatus().name() : null)
                .price(subscription.getAmount())
                .billingInterval(plan != null && plan.getBillingCycle() != null ?
                        plan.getBillingCycle().name() : null)
                .currentPeriodStart(subscription.getCurrentPeriodStart())
                .currentPeriodEnd(subscription.getCurrentPeriodEnd())
                .autoRenew(subscription.getAutoRenew())
                .trialDaysRemaining(trialDaysRemaining)
                .isInTrial(subscription.isInTrial())
                .totalPaid(totalPaid)
                .totalInvoices(subscription.getInvoices() != null ? subscription.getInvoices().size() : 0)
                .paidInvoices(paidInvoiceCount)
                .cancelledAt(subscription.getCancelledAt())
                .cancellationReason(subscription.getCancellationReason())
                .pausedAt(subscription.getPausedAt())
                .recentInvoices(invoiceResponses)
                .createdAt(subscription.getCreatedAt())
                .updatedAt(subscription.getUpdatedAt())
                .build();
    }
}
