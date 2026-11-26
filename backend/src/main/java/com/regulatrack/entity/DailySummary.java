package com.regulatrack.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity representing an automated end-of-day compliance summary snapshot.
 * Captures daily transaction anomalies, volume, open/expired alerts, or records a NIL report.
 */
@Entity
@Table(name = "daily_summaries", indexes = {
    @Index(name = "idx_summary_date", columnList = "summaryDate", unique = true)
})
public class DailySummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate summaryDate;

    @Column(nullable = false)
    private long totalFlagged;

    @Column(nullable = false)
    private long highCount;

    @Column(nullable = false)
    private long mediumCount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalFlaggedAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    private long alertsOpen;

    @Column(nullable = false)
    private long alertsExpired;

    @Column(nullable = false)
    private boolean nilReport;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private LocalDateTime generatedAt = LocalDateTime.now();

    public DailySummary() {
    }

    public DailySummary(LocalDate summaryDate, long totalFlagged, long highCount, long mediumCount,
                        BigDecimal totalFlaggedAmount, long alertsOpen, long alertsExpired,
                        boolean nilReport, String message) {
        this.summaryDate = summaryDate;
        this.totalFlagged = totalFlagged;
        this.highCount = highCount;
        this.mediumCount = mediumCount;
        this.totalFlaggedAmount = totalFlaggedAmount != null ? totalFlaggedAmount : BigDecimal.ZERO;
        this.alertsOpen = alertsOpen;
        this.alertsExpired = alertsExpired;
        this.nilReport = nilReport;
        this.message = message;
        this.generatedAt = LocalDateTime.now();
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
