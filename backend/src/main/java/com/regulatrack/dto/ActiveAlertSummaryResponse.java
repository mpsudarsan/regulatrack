package com.regulatrack.dto;

import com.regulatrack.enums.RiskLevel;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO representing an active alert for the Compliance Officer countdown queue.
 */
public class ActiveAlertSummaryResponse {

    private Long alertId;
    private String customerName;
    private BigDecimal amount;
    private RiskLevel riskLevel;
    private LocalDateTime assignedAt;
    private LocalDateTime deadline;

    public ActiveAlertSummaryResponse() {
    }

    public ActiveAlertSummaryResponse(Long alertId, String customerName, BigDecimal amount,
                                      RiskLevel riskLevel, LocalDateTime assignedAt, LocalDateTime deadline) {
        this.alertId = alertId;
        this.customerName = customerName;
        this.amount = amount;
        this.riskLevel = riskLevel;
        this.assignedAt = assignedAt;
        this.deadline = deadline;
    }

    public Long getAlertId() {
        return alertId;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }
}
