package com.ecommerce.repository;

import com.ecommerce.entity.RecentlyViewed;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Optional;

@Repository
public interface RecentlyViewedRepository extends JpaRepository<RecentlyViewed, Long> {

    Page<RecentlyViewed> findByUserIdOrderByLastViewedAtDesc(UUID userId, Pageable pageable);

    Optional<RecentlyViewed> findByUserIdAndProductId(UUID userId, UUID productId);

    @Modifying
    @Query("DELETE FROM RecentlyViewed rv WHERE rv.user.id = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);

    @Modifying
    @Query("DELETE FROM RecentlyViewed rv WHERE rv.lastViewedAt < :cutoff")
    void deleteOldEntries(@Param("cutoff") LocalDateTime cutoff);

    long countByUserId(UUID userId);
}