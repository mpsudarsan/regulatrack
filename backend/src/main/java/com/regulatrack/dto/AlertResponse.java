package com.regulatrack.dto;

import com.regulatrack.entity.Alert;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.enums.RiskLevel;
import com.regulatrack.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO returning alert case details, underlying transaction, and review status.
 */
public class AlertResponse {

    private Long id;
    private Long transactionId;
    private Long customerId;
    private String customerName;
    private String accountNumber;
    private BigDecimal amount;
    private TransactionType transactionType;
    private LocalDateTime transactionDate;
    private Integer riskScore;
    private RiskLevel riskLevel;
    private String flagReason;
    private AlertStatus status;
    private String remarks;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private String assignedToUsername;
    private String assignedToFullName;
    private LocalDateTime assignedAt;
    private LocalDateTime deadline;
    private boolean reminderSent;
    private LocalDateTime expiredAt;
    private int extensionCount;
    private String extensionReason;
    private LocalDateTime createdAt;

    public AlertResponse() {
    }

    public AlertResponse(Alert alert) {
        this.id = alert.getId();
        this.status = alert.getStatus();
        this.remarks = alert.getRemarks();
        this.reviewedBy = alert.getReviewedBy();
        this.reviewedAt = alert.getReviewedAt();
        this.createdAt = alert.getCreatedAt();
        this.assignedAt = alert.getAssignedAt();
        this.deadline = alert.getAssignedAt() != null ? alert.getAssignedAt().plusHours(24) : null;
        this.reminderSent = alert.isReminderSent();
        this.expiredAt = alert.getExpiredAt();
        this.extensionCount = alert.getExtensionCount();
        this.extensionReason = alert.getExtensionReason();

        if (alert.getAssignedTo() != null) {
            this.assignedToUsername = alert.getAssignedTo().getUsername();
            this.assignedToFullName = alert.getAssignedTo().getFullName();
        }

        if (alert.getTransaction() != null) {
            this.transactionId = alert.getTransaction().getId();
            this.amount = alert.getTransaction().getAmount();
            this.transactionType = alert.getTransaction().getType();
            this.transactionDate = alert.getTransaction().getTransactionDate();
            this.riskScore = alert.getTransaction().getRiskScore();
            this.riskLevel = alert.getTransaction().getRiskLevel();
            this.flagReason = alert.getTransaction().getFlagReason();
        }

        if (alert.getCustomer() != null) {
            this.customerId = alert.getCustomer().getId();
            this.customerName = alert.getCustomer().getName();
            this.accountNumber = alert.getCustomer().getAccountNumber();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public Integer getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Integer riskScore) {
        this.riskScore = riskScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getFlagReason() {
        return flagReason;
    }

    public void setFlagReason(String flagReason) {
        this.flagReason = flagReason;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getAssignedToUsername() {
        return assignedToUsername;
    }

    public void setAssignedToUsername(String assignedToUsername) {
        this.assignedToUsername = assignedToUsername;
    }

    public String getAssignedToFullName() {
        return assignedToFullName;
    }

    public void setAssignedToFullName(String assignedToFullName) {
        this.assignedToFullName = assignedToFullName;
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

    public boolean isReminderSent() {
        return reminderSent;
    }

    public void setReminderSent(boolean reminderSent) {
        this.reminderSent = reminderSent;
    }

    public LocalDateTime getExpiredAt() {
        return expiredAt;
    }

    public void setExpiredAt(LocalDateTime expiredAt) {
        this.expiredAt = expiredAt;
    }

    public int getExtensionCount() {
        return extensionCount;
    }

    public void setExtensionCount(int extensionCount) {
        this.extensionCount = extensionCount;
    }

    public String getExtensionReason() {
        return extensionReason;
    }

    public void setExtensionReason(String extensionReason) {
        this.extensionReason = extensionReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
