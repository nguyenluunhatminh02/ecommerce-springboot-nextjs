package com.ecommerce.repository;

import com.ecommerce.entity.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {

    Optional<WalletTransaction> findByTransactionNumber(String transactionNumber);

    Page<WalletTransaction> findByWalletIdOrderByCreatedAtDesc(Long walletId, Pageable pageable);

    Page<WalletTransaction> findByWalletIdAndType(Long walletId, WalletTransaction.TransactionType type, Pageable pageable);

    @Query("SELECT SUM(wt.amount) FROM WalletTransaction wt WHERE wt.wallet.id = :walletId AND wt.type = :type AND wt.status = 'COMPLETED' AND wt.createdAt BETWEEN :start AND :end")
    BigDecimal getTotalAmountByTypeInPeriod(@Param("walletId") Long walletId, @Param("type") WalletTransaction.TransactionType type, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
