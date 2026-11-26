package com.regulatrack.dto;

import com.regulatrack.entity.DailySummary;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO returning daily statutory compliance summary data.
 */
public class DailySummaryResponse {

    private Long id;
    private LocalDate summaryDate;
    private long totalFlagged;
    private long highCount;
    private long mediumCount;
    private BigDecimal totalFlaggedAmount;
    private long alertsOpen;
    private long alertsExpired;
    private boolean nilReport;
    private String message;
    private LocalDateTime generatedAt;

    public DailySummaryResponse() {
    }

    public DailySummaryResponse(DailySummary entity) {
        this.id = entity.getId();
        this.summaryDate = entity.getSummaryDate();
        this.totalFlagged = entity.getTotalFlagged();
        this.highCount = entity.getHighCount();
        this.mediumCount = entity.getMediumCount();
        this.totalFlaggedAmount = entity.getTotalFlaggedAmount();
        this.alertsOpen = entity.getAlertsOpen();
        this.alertsExpired = entity.getAlertsExpired();
        this.nilReport = entity.isNilReport();
        this.message = entity.getMessage();
        this.generatedAt = entity.getGeneratedAt();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getSummaryDate() {
        return summaryDate;
    }

    public void setSummaryDate(LocalDate summaryDate) {
        this.summaryDate = summaryDate;
    }

    public long getTotalFlagged() {
        return totalFlagged;
    }

    public void setTotalFlagged(long totalFlagged) {
        this.totalFlagged = totalFlagged;
    }

    public long getHighCount() {
        return highCount;
    }

    public void setHighCount(long highCount) {
        this.highCount = highCount;
    }

    public long getMediumCount() {
        return mediumCount;
    }

    public void setMediumCount(long mediumCount) {
        this.mediumCount = mediumCount;
    }

    public BigDecimal getTotalFlaggedAmount() {
        return totalFlaggedAmount;
    }

    public void setTotalFlaggedAmount(BigDecimal totalFlaggedAmount) {
        this.totalFlaggedAmount = totalFlaggedAmount;
    }

    public long getAlertsOpen() {
        return alertsOpen;
    }

    public void setAlertsOpen(long alertsOpen) {
        this.alertsOpen = alertsOpen;
    }

    public long getAlertsExpired() {
        return alertsExpired;
    }

    public void setAlertsExpired(long alertsExpired) {
        this.alertsExpired = alertsExpired;
    }

    public boolean isNilReport() {
        return nilReport;
    }

    public void setNilReport(boolean nilReport) {
        this.nilReport = nilReport;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
