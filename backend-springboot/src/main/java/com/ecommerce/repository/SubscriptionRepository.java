package com.ecommerce.repository;

import com.ecommerce.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findBySubscriptionNumber(String subscriptionNumber);

    Page<Subscription> findByUserId(UUID userId, Pageable pageable);

    Optional<Subscription> findByUserIdAndStatus(UUID userId, Subscription.SubscriptionStatus status);

    Page<Subscription> findByShopId(UUID shopId, Pageable pageable);

    Page<Subscription> findByStatus(Subscription.SubscriptionStatus status, Pageable pageable);

    @Query("SELECT s FROM Subscription s WHERE s.autoRenew = true AND s.status = 'ACTIVE' AND s.currentPeriodEnd <= :now")
    List<Subscription> findSubscriptionsNeedingRenewal(@Param("now") LocalDateTime now);

    @Query("SELECT s FROM Subscription s WHERE s.status = 'TRIALING' AND s.trialEndDate <= :now")
    List<Subscription> findExpiredTrials(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.subscriptionPlan.id = :planId AND s.status = 'ACTIVE'")
    long countActiveByPlanId(@Param("planId") Long planId);

    @Query("SELECT s FROM Subscription s WHERE s.status = 'ACTIVE' AND s.currentPeriodEnd BETWEEN :start AND :end")
    List<Subscription> findExpiringSubscriptions(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
