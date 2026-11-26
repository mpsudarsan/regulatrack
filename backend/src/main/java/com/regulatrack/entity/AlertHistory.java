package com.regulatrack.entity;

import com.regulatrack.enums.AlertStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing an audit timeline record of alert state changes.
 * Tracks who changed the status, what remarks were entered, and when it occurred.
 */
@Entity
@Table(name = "alert_history", indexes = {
    @Index(name = "idx_alert_history_alert", columnList = "alert_id")
})
public class AlertHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alert_id", nullable = false)
    private Alert alert;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private AlertStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertStatus newStatus;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(nullable = false, length = 50)
    private String changedBy;

    @Column(nullable = false)
    private LocalDateTime changedAt = LocalDateTime.now();

    public AlertHistory() {
    }

    public AlertHistory(Alert alert, AlertStatus oldStatus, AlertStatus newStatus, String remarks, String changedBy) {
        this.alert = alert;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.remarks = remarks;
        this.changedBy = changedBy;
        this.changedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Alert getAlert() {
        return alert;
    }

    public void setAlert(Alert alert) {
        this.alert = alert;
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
