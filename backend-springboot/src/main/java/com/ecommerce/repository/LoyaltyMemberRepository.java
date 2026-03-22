package com.ecommerce.repository;

import com.ecommerce.entity.LoyaltyMember;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;

import java.util.Optional;

@Repository
public interface LoyaltyMemberRepository extends JpaRepository<LoyaltyMember, Long> {

    Optional<LoyaltyMember> findByUserIdAndLoyaltyProgramId(UUID userId, Long loyaltyProgramId);

    Optional<LoyaltyMember> findByUserId(UUID userId);

    Page<LoyaltyMember> findByLoyaltyProgramId(Long loyaltyProgramId, Pageable pageable);

    Page<LoyaltyMember> findByCurrentTierId(Long tierId, Pageable pageable);

    @Query("SELECT lm FROM LoyaltyMember lm WHERE lm.loyaltyProgram.id = :programId AND lm.isActive = true ORDER BY lm.totalPointsEarned DESC")
    Page<LoyaltyMember> findTopMembers(@Param("programId") Long programId, Pageable pageable);

    @Query("SELECT COUNT(lm) FROM LoyaltyMember lm WHERE lm.loyaltyProgram.id = :programId AND lm.isActive = true")
    long countActiveMembers(@Param("programId") Long programId);

    @Query("SELECT lm FROM LoyaltyMember lm WHERE lm.isActive = true AND lm.nextTierEvaluationAt <= CURRENT_TIMESTAMP")
    List<LoyaltyMember> findMembersForTierEvaluation();

    boolean existsByUserIdAndLoyaltyProgramId(UUID userId, Long loyaltyProgramId);
}
