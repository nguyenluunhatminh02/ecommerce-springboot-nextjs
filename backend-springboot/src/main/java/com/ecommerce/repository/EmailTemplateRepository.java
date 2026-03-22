package com.ecommerce.repository;

import com.ecommerce.entity.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, UUID> {
    Optional<EmailTemplate> findByCode(String code);
    Optional<EmailTemplate> findByCodeAndIsActiveTrue(String code);
}
