package com.ecommerce.repository;

import com.ecommerce.entity.Shop;
import com.ecommerce.entity.ShopFollower;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShopFollowerRepository extends JpaRepository<ShopFollower, UUID> {
    boolean existsByUserIdAndShopId(UUID userId, UUID shopId);
    Optional<ShopFollower> findByUserIdAndShopId(UUID userId, UUID shopId);
    void deleteByUserIdAndShopId(UUID userId, UUID shopId);
    long countByShopId(UUID shopId);

    @Query("SELECT sf.shop FROM ShopFollower sf WHERE sf.user.id = :userId ORDER BY sf.createdAt DESC")
    Page<Shop> findFollowedShopsByUserId(@Param("userId") UUID userId, Pageable pageable);
}
