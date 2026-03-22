package com.ecommerce.repository;

import com.ecommerce.entity.TaxRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;

@Repository
public interface TaxRuleRepository extends JpaRepository<TaxRule, Long> {

    List<TaxRule> findByIsActiveTrueOrderByPriorityDesc();

    @Query("SELECT tr FROM TaxRule tr WHERE tr.isActive = true AND tr.country = :country ORDER BY tr.priority DESC")
    List<TaxRule> findByCountry(@Param("country") String country);

    @Query("SELECT tr FROM TaxRule tr WHERE tr.isActive = true AND tr.country = :country AND (tr.state IS NULL OR tr.state = '' OR tr.state = :state) ORDER BY tr.priority DESC")
    List<TaxRule> findByCountryAndState(@Param("country") String country, @Param("state") String state);

    List<TaxRule> findByShopIdAndIsActiveTrue(UUID shopId);
}
