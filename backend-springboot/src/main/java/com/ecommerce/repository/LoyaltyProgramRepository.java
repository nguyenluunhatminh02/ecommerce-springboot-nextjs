package com.ecommerce.repository;

import com.ecommerce.entity.LoyaltyProgram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface LoyaltyProgramRepository extends JpaRepository<LoyaltyProgram, Long> {

    List<LoyaltyProgram> findByIsActiveTrue();

    Optional<LoyaltyProgram> findByShopIdAndIsActiveTrue(UUID shopId);

    Optional<LoyaltyProgram> findByShopId(UUID shopId);
}
