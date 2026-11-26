package com.regulatrack.dto;

import com.regulatrack.entity.Transaction;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.enums.RiskLevel;
import com.regulatrack.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO returning evaluated transaction with risk score, level, and trigger reasons.
 */
public class TransactionResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private String accountNumber;
    private BigDecimal amount;
    private TransactionType type;
    private String description;
    private LocalDateTime transactionDate;
    private Integer riskScore;
    private RiskLevel riskLevel;
    private boolean flagged;
    private String flagReason;
    private AlertStatus alertStatus;
    private String createdBy;

    public TransactionResponse() {
    }

    public TransactionResponse(Transaction transaction) {
        this.id = transaction.getId();
        if (transaction.getCustomer() != null) {
            this.customerId = transaction.getCustomer().getId();
            this.customerName = transaction.getCustomer().getName();
            this.accountNumber = transaction.getCustomer().getAccountNumber();
        }
        this.amount = transaction.getAmount();
        this.type = transaction.getType();
        this.description = transaction.getDescription();
        this.transactionDate = transaction.getTransactionDate();
        this.riskScore = transaction.getRiskScore();
        this.riskLevel = transaction.getRiskLevel();
        this.flagged = transaction.isFlagged();
        this.flagReason = transaction.getFlagReason();
        this.createdBy = transaction.getCreatedBy();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public boolean isFlagged() {
        return flagged;
    }

    public void setFlagged(boolean flagged) {
        this.flagged = flagged;
    }

    public String getFlagReason() {
        return flagReason;
    }

    public void setFlagReason(String flagReason) {
        this.flagReason = flagReason;
    }

    public com.regulatrack.enums.AlertStatus getAlertStatus() {
        return alertStatus;
    }

    public void setAlertStatus(com.regulatrack.enums.AlertStatus alertStatus) {
        this.alertStatus = alertStatus;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}
