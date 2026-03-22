package com.ecommerce.repository;

import com.ecommerce.entity.Newsletter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NewsletterRepository extends JpaRepository<Newsletter, Long> {

    Optional<Newsletter> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<Newsletter> findByStatus(Newsletter.SubscriptionStatus status, Pageable pageable);

    Optional<Newsletter> findByConfirmationToken(String token);

    @Query("SELECT n FROM Newsletter n WHERE n.status = 'ACTIVE'")
    List<Newsletter> findActiveSubscribers();

    @Query("SELECT COUNT(n) FROM Newsletter n WHERE n.status = 'ACTIVE'")
    long countActiveSubscribers();

    @Query("SELECT n.source, COUNT(n) FROM Newsletter n GROUP BY n.source")
    List<Object[]> getSubscribersBySource();
}
