package com.regulatrack.dto;

import com.regulatrack.entity.AlertHistory;
import com.regulatrack.enums.AlertStatus;
import java.time.LocalDateTime;

/**
 * Response DTO for an entry in the alert review case timeline.
 */
public class AlertHistoryResponse {

    private Long id;
    private Long alertId;
    private AlertStatus oldStatus;
    private AlertStatus newStatus;
    private String remarks;
    private String changedBy;
    private LocalDateTime changedAt;

    public AlertHistoryResponse() {
    }

    public AlertHistoryResponse(AlertHistory history) {
        this.id = history.getId();
        if (history.getAlert() != null) {
            this.alertId = history.getAlert().getId();
        }
        this.oldStatus = history.getOldStatus();
        this.newStatus = history.getNewStatus();
        this.remarks = history.getRemarks();
        this.changedBy = history.getChangedBy();
        this.changedAt = history.getChangedAt();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAlertId() {
        return alertId;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
    }

    public AlertStatus getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(AlertStatus oldStatus) {
        this.oldStatus = oldStatus;
    }

    public AlertStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(AlertStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
