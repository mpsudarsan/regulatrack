package com.regulatrack.dto;

import java.util.List;

/**
 * Response DTO returning role-specific KPIs and summary metrics for dashboards.
 */
public class DashboardResponse {

    private String role;

    // Admin metrics
    private Long totalUsers;
    private Long activeUsers;
    private Long totalRules;
    private Long watchlistEntries;
    private List<AuditLogResponse> recentAuditLogs;

    // Branch Officer metrics
    private Long myTransactions;
    private Long myFlaggedTransactions;
    private Long totalCustomers;

    // Compliance Officer metrics
    private Long openAlerts;
    private Long underReviewAlerts;
    private Long escalatedAlerts;
    private Long clearedAlerts;
    private Long totalReportsGenerated;

    public DashboardResponse() {
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public Long getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(Long activeUsers) {
        this.activeUsers = activeUsers;
    }

    public Long getTotalRules() {
        return totalRules;
    }

    public void setTotalRules(Long totalRules) {
        this.totalRules = totalRules;
    }

    public Long getWatchlistEntries() {
        return watchlistEntries;
    }

    public void setWatchlistEntries(Long watchlistEntries) {
        this.watchlistEntries = watchlistEntries;
    }

    public List<AuditLogResponse> getRecentAuditLogs() {
        return recentAuditLogs;
    }

    public void setRecentAuditLogs(List<AuditLogResponse> recentAuditLogs) {
        this.recentAuditLogs = recentAuditLogs;
    }

    public Long getMyTransactions() {
        return myTransactions;
    }

    public void setMyTransactions(Long myTransactions) {
        this.myTransactions = myTransactions;
    }

    public Long getMyFlaggedTransactions() {
        return myFlaggedTransactions;
    }

    public void setMyFlaggedTransactions(Long myFlaggedTransactions) {
        this.myFlaggedTransactions = myFlaggedTransactions;
    }

    public Long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(Long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public Long getOpenAlerts() {
        return openAlerts;
    }

    public void setOpenAlerts(Long openAlerts) {
        this.openAlerts = openAlerts;
    }

    public Long getUnderReviewAlerts() {
        return underReviewAlerts;
    }

    public void setUnderReviewAlerts(Long underReviewAlerts) {
        this.underReviewAlerts = underReviewAlerts;
    }

    public Long getEscalatedAlerts() {
        return escalatedAlerts;
    }

    public void setEscalatedAlerts(Long escalatedAlerts) {
        this.escalatedAlerts = escalatedAlerts;
    }

    public Long getClearedAlerts() {
        return clearedAlerts;
    }

    public void setClearedAlerts(Long clearedAlerts) {
        this.clearedAlerts = clearedAlerts;
    }

    public Long getTotalReportsGenerated() {
        return totalReportsGenerated;
    }

    public void setTotalReportsGenerated(Long totalReportsGenerated) {
        this.totalReportsGenerated = totalReportsGenerated;
    }
}
