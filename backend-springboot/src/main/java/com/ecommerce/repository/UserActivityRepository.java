package com.ecommerce.repository;

import com.ecommerce.entity.UserActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

    Page<UserActivity> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Page<UserActivity> findByActivityType(UserActivity.ActivityType activityType, Pageable pageable);

    @Query("SELECT ua FROM UserActivity ua WHERE ua.user.id = :userId AND ua.activityType = :type ORDER BY ua.createdAt DESC")
    Page<UserActivity> findByUserIdAndType(@Param("userId") UUID userId, @Param("type") UserActivity.ActivityType type, Pageable pageable);

    @Query("SELECT ua.activityType, COUNT(ua) FROM UserActivity ua WHERE ua.createdAt BETWEEN :start AND :end GROUP BY ua.activityType ORDER BY COUNT(ua) DESC")
    List<Object[]> getActivityCountsByType(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("DELETE FROM UserActivity ua WHERE ua.createdAt < :cutoff")
    void deleteOldActivities(@Param("cutoff") LocalDateTime cutoff);
}