package org.example.scanpay.common.audit.service;

public interface AuditLogService {
    void log(
            String action,
            String actorType,
            Long actorId,
            String resourceType,
            String resourceId,
            String status,
            String details
    );
}
