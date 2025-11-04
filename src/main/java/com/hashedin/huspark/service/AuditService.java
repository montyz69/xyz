package com.hashedin.huspark.service;

import com.hashedin.huspark.model.AuditLog;
import com.hashedin.huspark.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Transactional
    public void logAction(String action, Long userId, Long serviceProviderId, String details) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setAction(action);
            auditLog.setUserId(userId);
            auditLog.setServiceProviderId(serviceProviderId);
            auditLog.setDetails(details);

            auditLogRepository.save(auditLog);
            logger.info("Audit log created: action={}, userId={}, serviceProviderId={}",
                    action, userId, serviceProviderId);
        } catch (Exception e) {
            logger.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    public Page<AuditLog> getAllAuditLogs(Pageable pageable) {
        logger.info("Fetching all audit logs with pagination");
        return auditLogRepository.findAll(pageable);
    }

    public Page<AuditLog> getAuditLogsByUserId(Long userId, Pageable pageable) {
        logger.info("Fetching audit logs for user: {}", userId);
        return auditLogRepository.findByUserId(userId, pageable);
    }

    public Page<AuditLog> getAuditLogsByServiceProviderId(Long serviceProviderId, Pageable pageable) {
        logger.info("Fetching audit logs for service provider: {}", serviceProviderId);
        return auditLogRepository.findByServiceProviderId(serviceProviderId, pageable);
    }

    public Page<AuditLog> getAuditLogsByAction(String action, Pageable pageable) {
        logger.info("Fetching audit logs for action: {}", action);
        return auditLogRepository.findByAction(action, pageable);
    }
}