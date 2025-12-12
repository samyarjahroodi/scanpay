package org.example.scanpay.common.audit.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.common.audit.entity.AuditLog;
import org.example.scanpay.common.audit.repository.AuditLogRepository;
import org.example.scanpay.common.audit.service.AuditLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /**
     * The log is for business matter, it can be used for regulators
     */
    @Override
    public void log(String action, String actorType, Long actorId,
                    String resourceType, String resourceId, String status, String details) {

        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setActorType(actorType);
        auditLog.setActorId(actorId);
        auditLog.setResourceType(resourceType);
        auditLog.setResourceId(resourceId);
        auditLog.setStatus(status);
        auditLog.setDetails(details);
        auditLog.setCreatedAt(LocalDateTime.now());

        auditLogRepository.save(auditLog);
    }
}
