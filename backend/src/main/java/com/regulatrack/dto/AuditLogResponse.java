package com.regulatrack.dto;

import com.regulatrack.entity.AuditLog;
import java.time.LocalDateTime;

/**
 * Response DTO returning an audit log entry.
 */
public class AuditLogResponse {

    private Long id;
    private String username;
    private String action;
    private String details;
    private LocalDateTime timestamp;

    public AuditLogResponse() {
    }

    public AuditLogResponse(AuditLog log) {
        this.id = log.getId();
        this.username = log.getUsername();
        this.action = log.getAction();
        this.details = log.getDetails();
        this.timestamp = log.getTimestamp();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
