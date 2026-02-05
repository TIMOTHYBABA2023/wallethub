package com.tim.wallet_system.service.serviceImpl;

import com.tim.wallet_system.entity.AuditLog;
import com.tim.wallet_system.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {
    
    private final AuditLogRepository auditLogRepository;

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(String entityType, Long entityId, String action, Long userId, String details) {
        log.debug("Logging audit: entityType={}, entityId={}, action={}, userId={}",
            entityType, entityId, action, userId);
        
        AuditLog auditLog = AuditLog.builder()
            .entityType(entityType)
            .entityId(entityId)
            .action(action)
            .userId(userId)
            .details(details)
            .build();
        
        auditLogRepository.save(auditLog);
    }
}