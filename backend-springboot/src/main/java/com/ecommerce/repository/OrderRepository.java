package com.ecommerce.repository;

import com.ecommerce.entity.Order;
import com.ecommerce.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> {

    Optional<Order> findByOrderNumber(String orderNumber);
    Optional<Order> findByIdAndUserId(UUID id, UUID userId);
    
    Page<Order> findByUserIdAndIsDeletedFalseOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    Page<Order> findByUserIdAndStatusAndIsDeletedFalseOrderByCreatedAtDesc(UUID userId, OrderStatus status, Pageable pageable);
    Page<Order> findByShopIdAndIsDeletedFalseOrderByCreatedAtDesc(UUID shopId, Pageable pageable);
    Page<Order> findByShopIdAndStatusAndIsDeletedFalseOrderByCreatedAtDesc(UUID shopId, OrderStatus status, Pageable pageable);
    Page<Order> findByStatusAndIsDeletedFalseOrderByCreatedAtDesc(OrderStatus status, Pageable pageable);
    Page<Order> findByIsDeletedFalseOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.isDeleted = false AND o.status = :status")
    long countByStatus(@Param("status") OrderStatus status);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.isDeleted = false AND o.createdAt >= :date")
    long countOrdersAfter(@Param("date") LocalDateTime date);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.isDeleted = false AND o.shop.id = :shopId AND o.status = :status")
    long countByShopIdAndStatus(@Param("shopId") UUID shopId, @Param("status") OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.isDeleted = false AND o.paymentStatus = 'COMPLETED'")
    BigDecimal getTotalRevenue();

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.isDeleted = false AND o.paymentStatus = 'COMPLETED' AND o.createdAt >= :date")
    BigDecimal getRevenueAfter(@Param("date") LocalDateTime date);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.isDeleted = false AND o.paymentStatus = 'COMPLETED' AND o.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getRevenueBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.isDeleted = false AND o.shop.id = :shopId AND o.paymentStatus = 'COMPLETED'")
    BigDecimal getShopTotalRevenue(@Param("shopId") UUID shopId);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.isDeleted = false AND o.shop.id = :shopId AND o.paymentStatus = 'COMPLETED' AND o.createdAt >= :date")
    BigDecimal getShopRevenueAfter(@Param("shopId") UUID shopId, @Param("date") LocalDateTime date);

    @Query(value = "SELECT DATE(o.created_at) as date, SUM(o.total_amount) as revenue, COUNT(o.id) as orders " +
                   "FROM orders o WHERE o.is_deleted = false AND o.payment_status = 'COMPLETED' " +
                   "AND o.created_at BETWEEN :startDate AND :endDate " +
                   "GROUP BY DATE(o.created_at) ORDER BY date", nativeQuery = true)
    List<Object[]> getRevenueChart(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT o FROM Order o WHERE o.isDeleted = false AND " +
           "(o.orderNumber LIKE %:keyword% OR " +
           "o.user.email LIKE %:keyword% OR " +
           "o.shippingName LIKE %:keyword%)")
    Page<Order> searchOrders(@Param("keyword") String keyword, Pageable pageable);

        @Query(
            value = "SELECT DISTINCT o FROM Order o LEFT JOIN o.items item " +
                "WHERE o.isDeleted = false AND o.user.id = :userId " +
                "AND (:status IS NULL OR o.status = :status) " +
                "AND (:keyword IS NULL OR :keyword = '' OR " +
                "LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(o.shippingName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(item.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
                "ORDER BY o.createdAt DESC",
            countQuery = "SELECT COUNT(DISTINCT o) FROM Order o LEFT JOIN o.items item " +
                "WHERE o.isDeleted = false AND o.user.id = :userId " +
                "AND (:status IS NULL OR o.status = :status) " +
                "AND (:keyword IS NULL OR :keyword = '' OR " +
                "LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(o.shippingName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(item.productName) LIKE LOWER(CONCAT('%', :keyword, '%')))"
        )
        Page<Order> searchUserOrders(@Param("userId") UUID userId,
                     @Param("status") OrderStatus status,
                     @Param("keyword") String keyword,
                     Pageable pageable);

        @Query(
            value = "SELECT DISTINCT o FROM Order o LEFT JOIN o.items item " +
                "WHERE o.isDeleted = false AND o.shop.id = :shopId " +
                "AND (:status IS NULL OR o.status = :status) " +
                "AND (:keyword IS NULL OR :keyword = '' OR " +
                "LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(o.shippingName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(item.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
                "ORDER BY o.createdAt DESC",
            countQuery = "SELECT COUNT(DISTINCT o) FROM Order o LEFT JOIN o.items item " +
                "WHERE o.isDeleted = false AND o.shop.id = :shopId " +
                "AND (:status IS NULL OR o.status = :status) " +
                "AND (:keyword IS NULL OR :keyword = '' OR " +
                "LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(o.shippingName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(item.productName) LIKE LOWER(CONCAT('%', :keyword, '%')))"
        )
        Page<Order> searchShopOrders(@Param("shopId") UUID shopId,
                     @Param("status") OrderStatus status,
                     @Param("keyword") String keyword,
                     Pageable pageable);

        @Query(
            value = "SELECT DISTINCT o FROM Order o LEFT JOIN o.items item " +
                "WHERE o.isDeleted = false " +
                "AND (:status IS NULL OR o.status = :status) " +
                "AND (:keyword IS NULL OR :keyword = '' OR " +
                "LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(o.user.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(o.shippingName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(item.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
                "ORDER BY o.createdAt DESC",
            countQuery = "SELECT COUNT(DISTINCT o) FROM Order o LEFT JOIN o.items item " +
                "WHERE o.isDeleted = false " +
                "AND (:status IS NULL OR o.status = :status) " +
                "AND (:keyword IS NULL OR :keyword = '' OR " +
                "LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(o.user.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(o.shippingName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(item.productName) LIKE LOWER(CONCAT('%', :keyword, '%')))"
        )
        Page<Order> searchAllOrders(@Param("status") OrderStatus status,
                    @Param("keyword") String keyword,
                    Pageable pageable);
}
