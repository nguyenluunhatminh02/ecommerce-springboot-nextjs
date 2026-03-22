package com.ecommerce.repository;

import com.ecommerce.entity.Affiliate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface AffiliateRepository extends JpaRepository<Affiliate, Long>, JpaSpecificationExecutor<Affiliate> {

    Optional<Affiliate> findByAffiliateCode(String affiliateCode);

    Optional<Affiliate> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    boolean existsByAffiliateCode(String affiliateCode);

    Page<Affiliate> findByStatus(Affiliate.AffiliateStatus status, Pageable pageable);

    Page<Affiliate> findByAffiliateProgramId(Long programId, Pageable pageable);

    @Query("SELECT a FROM Affiliate a WHERE a.status = 'APPROVED' ORDER BY a.totalEarnings DESC")
    Page<Affiliate> findTopAffiliates(Pageable pageable);

    @Query("SELECT SUM(a.pendingEarnings) FROM Affiliate a WHERE a.affiliateProgram.id = :programId")
    BigDecimal getTotalPendingEarnings(@Param("programId") Long programId);

    @Query("SELECT a FROM Affiliate a WHERE a.status = 'APPROVED' AND a.pendingEarnings >= :minAmount")
    List<Affiliate> findAffiliatesReadyForPayout(@Param("minAmount") BigDecimal minAmount);

    @Query("SELECT COUNT(a) FROM Affiliate a WHERE a.affiliateProgram.id = :programId AND a.status = :status")
    long countByProgramAndStatus(@Param("programId") Long programId, @Param("status") Affiliate.AffiliateStatus status);
}
