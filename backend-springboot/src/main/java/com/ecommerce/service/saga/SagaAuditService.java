package com.ecommerce.service.saga;

import com.ecommerce.entity.SagaInstance;
import com.ecommerce.entity.SagaStepLog;
import com.ecommerce.repository.SagaInstanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SagaAuditService {

    private final SagaInstanceRepository sagaInstanceRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SagaInstance saveSagaInstance(SagaInstance saga) {
        return sagaInstanceRepository.save(saga);
    }
}
