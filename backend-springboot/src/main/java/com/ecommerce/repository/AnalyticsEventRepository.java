package com.ecommerce.repository;

import com.ecommerce.entity.AnalyticsEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Repository
public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, Long> {

    Page<AnalyticsEvent> findByEventType(AnalyticsEvent.EventType eventType, Pageable pageable);

    Page<AnalyticsEvent> findByUserId(UUID userId, Pageable pageable);

    @Query("SELECT ae.eventType, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.eventDate BETWEEN :start AND :end GROUP BY ae.eventType ORDER BY COUNT(ae) DESC")
    List<Object[]> getEventCountsByType(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT ae.productId, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.eventType = 'PRODUCT_VIEW' AND ae.eventDate BETWEEN :start AND :end GROUP BY ae.productId ORDER BY COUNT(ae) DESC")
    List<Object[]> getTopViewedProducts(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

    @Query("SELECT ae.searchQuery, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.eventType = 'SEARCH' AND ae.eventDate BETWEEN :start AND :end AND ae.searchQuery IS NOT NULL GROUP BY ae.searchQuery ORDER BY COUNT(ae) DESC")
    List<Object[]> getTopSearchQueries(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

    @Query("SELECT ae.source, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.eventType = 'PAGE_VIEW' AND ae.eventDate BETWEEN :start AND :end GROUP BY ae.source")
    List<Object[]> getTrafficSources(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT ae.deviceType, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.eventDate BETWEEN :start AND :end GROUP BY ae.deviceType")
    List<Object[]> getDeviceBreakdown(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT ae.country, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.eventDate BETWEEN :start AND :end GROUP BY ae.country ORDER BY COUNT(ae) DESC")
    List<Object[]> getTopCountries(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

    @Query("SELECT COUNT(DISTINCT ae.visitorId) FROM AnalyticsEvent ae WHERE ae.eventDate = :date")
    long countUniqueVisitors(@Param("date") LocalDate date);

    @Query("SELECT ae.eventDate, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.eventType = :eventType AND ae.eventDate BETWEEN :start AND :end GROUP BY ae.eventDate ORDER BY ae.eventDate")
    List<Object[]> getEventTrend(@Param("eventType") AnalyticsEvent.EventType eventType, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
