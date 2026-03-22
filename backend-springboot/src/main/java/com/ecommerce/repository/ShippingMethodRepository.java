package com.ecommerce.repository;

import com.ecommerce.entity.ShippingMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShippingMethodRepository extends JpaRepository<ShippingMethod, Long> {

    Optional<ShippingMethod> findByCode(String code);

    boolean existsByCode(String code);

    List<ShippingMethod> findByIsActiveTrueOrderBySortOrderAsc();

    List<ShippingMethod> findByShopIdAndIsActiveTrue(UUID shopId);

    List<ShippingMethod> findByCarrier(String carrier);

    List<ShippingMethod> findByType(ShippingMethod.ShippingType type);
}
