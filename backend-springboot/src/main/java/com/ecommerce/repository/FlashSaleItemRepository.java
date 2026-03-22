package com.ecommerce.repository;

import com.ecommerce.entity.FlashSaleItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlashSaleItemRepository extends JpaRepository<FlashSaleItem, Long> {

    List<FlashSaleItem> findByFlashSaleIdAndIsActiveTrue(Long flashSaleId);

    Page<FlashSaleItem> findByFlashSaleId(Long flashSaleId, Pageable pageable);

    Optional<FlashSaleItem> findByFlashSaleIdAndProductId(Long flashSaleId, UUID productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT fsi FROM FlashSaleItem fsi WHERE fsi.id = :itemId")
    Optional<FlashSaleItem> findAndLockById(@Param("itemId") Long itemId);

    @Modifying
    @Query("UPDATE FlashSaleItem fsi SET fsi.soldQuantity = fsi.soldQuantity + :qty WHERE fsi.id = :itemId AND (fsi.totalStock - fsi.soldQuantity) >= :qty")
    int incrementSoldQuantity(@Param("itemId") Long itemId, @Param("qty") Integer qty);

    @Query("SELECT fsi FROM FlashSaleItem fsi WHERE fsi.flashSale.id = :flashSaleId AND fsi.isActive = true AND (fsi.totalStock - fsi.soldQuantity) > 0")
    List<FlashSaleItem> findAvailableItems(@Param("flashSaleId") Long flashSaleId);

    @Query("SELECT fsi FROM FlashSaleItem fsi WHERE fsi.product.id = :productId AND fsi.flashSale.isActive = true")
    Optional<FlashSaleItem> findActiveFlashSaleForProduct(@Param("productId") UUID productId);
}