package com.regulatrack.service;

import com.regulatrack.dto.AuditLogResponse;
import com.regulatrack.entity.AuditLog;
import com.regulatrack.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for logging all critical system actions to the immutable AuditLog table.
 * Called directly by services (no AOP) for simplicity and transparency.
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Records an audit event with username, action, and details.
     */
    @Transactional
    public void logAction(String username, String action, String details) {
        AuditLog log = new AuditLog(username != null ? username : "SYSTEM", action, details);
        auditLogRepository.save(log);
    }

    /**
     * Retrieves audit logs with optional filters for Admin inspection.
     */
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getLogs(String username, String action, Pageable pageable) {
        String userFilter = (username != null && !username.trim().isEmpty()) ? username.trim() : null;
        String actionFilter = (action != null && !action.trim().isEmpty()) ? action.trim() : null;

        return auditLogRepository.findFiltered(userFilter, actionFilter, pageable)
                .map(AuditLogResponse::new);
    }

    /**
     * Retrieves the top 10 most recent audit logs for the Admin dashboard.
     */
    @Transactional(readOnly = true)
    public List<AuditLogResponse> getRecentLogs() {
        return auditLogRepository.findTop10ByOrderByTimestampDesc()
                .stream()
                .map(AuditLogResponse::new)
                .collect(Collectors.toList());
    }
}
