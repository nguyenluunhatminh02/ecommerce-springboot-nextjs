package com.ecommerce.repository;

import com.ecommerce.entity.DailyAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DailyAnalyticsRepository extends JpaRepository<DailyAnalytics, Long> {

    Optional<DailyAnalytics> findByShopIdAndAnalyticsDate(UUID shopId, LocalDate date);

    List<DailyAnalytics> findByShopIdAndAnalyticsDateBetweenOrderByAnalyticsDateAsc(UUID shopId, LocalDate start, LocalDate end);

    @Query("SELECT SUM(da.totalRevenue) FROM DailyAnalytics da WHERE da.shop.id = :shopId AND da.analyticsDate BETWEEN :start AND :end")
    BigDecimal getTotalRevenueInPeriod(@Param("shopId") UUID shopId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT SUM(da.totalOrders) FROM DailyAnalytics da WHERE da.shop.id = :shopId AND da.analyticsDate BETWEEN :start AND :end")
    Long getTotalOrdersInPeriod(@Param("shopId") UUID shopId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT AVG(da.conversionRate) FROM DailyAnalytics da WHERE da.shop.id = :shopId AND da.analyticsDate BETWEEN :start AND :end")
    Double getAverageConversionRate(@Param("shopId") UUID shopId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT SUM(da.uniqueVisitors) FROM DailyAnalytics da WHERE da.shop.id = :shopId AND da.analyticsDate BETWEEN :start AND :end")
    Long getTotalUniqueVisitors(@Param("shopId") UUID shopId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT SUM(da.newCustomers) FROM DailyAnalytics da WHERE da.shop.id = :shopId AND da.analyticsDate BETWEEN :start AND :end")
    Long getTotalNewCustomers(@Param("shopId") UUID shopId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT da FROM DailyAnalytics da WHERE da.analyticsDate BETWEEN :start AND :end ORDER BY da.analyticsDate ASC")
    List<DailyAnalytics> findAllByAnalyticsDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
