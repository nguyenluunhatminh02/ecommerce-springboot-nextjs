package com.ecommerce.repository;

import com.ecommerce.entity.SagaInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SagaInstanceRepository extends JpaRepository<SagaInstance, UUID> {

    Optional<SagaInstance> findByCorrelationId(String correlationId);

    List<SagaInstance> findBySagaTypeAndStatus(String sagaType, String status);

    List<SagaInstance> findByStatus(String status);
}
