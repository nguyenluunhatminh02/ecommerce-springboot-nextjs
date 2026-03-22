package com.ecommerce.repository;

import com.ecommerce.entity.GiftCard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface GiftCardRepository extends JpaRepository<GiftCard, Long> {

    Optional<GiftCard> findByCode(String code);

    boolean existsByCode(String code);

    Page<GiftCard> findByPurchasedById(UUID userId, Pageable pageable);

    Page<GiftCard> findByRecipientId(UUID userId, Pageable pageable);

    Page<GiftCard> findByStatus(GiftCard.GiftCardStatus status, Pageable pageable);

    @Query("SELECT gc FROM GiftCard gc WHERE gc.status = 'ACTIVE' AND gc.expiresAt IS NOT NULL AND gc.expiresAt < :now")
    List<GiftCard> findExpiredGiftCards(@Param("now") LocalDateTime now);

    @Query("SELECT gc FROM GiftCard gc WHERE gc.recipientEmail = :email AND gc.status = 'ACTIVE' AND gc.notificationSent = false")
    List<GiftCard> findUnnotifiedGiftCards(@Param("email") String email);

    @Query("SELECT SUM(gc.currentBalance) FROM GiftCard gc WHERE gc.status = 'ACTIVE'")
    BigDecimal getTotalOutstandingBalance();

    @Query("SELECT gc FROM GiftCard gc WHERE gc.status = 'ACTIVE' AND gc.expiresAt BETWEEN :start AND :end")
    List<GiftCard> findExpiringGiftCards(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
