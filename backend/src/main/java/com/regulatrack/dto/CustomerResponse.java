package com.regulatrack.dto;

import com.regulatrack.entity.Customer;
import com.regulatrack.enums.CustomerType;
import com.regulatrack.enums.RiskLevel;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO returning complete Customer KYC and baseline profile.
 */
public class CustomerResponse {

    private Long id;
    private String name;
    private String accountNumber;
    private String email;
    private String phone;
    private String panNumber;
    private CustomerType customerType;
    private BigDecimal averageMonthlyTransaction;
    private RiskLevel riskRating;
    private LocalDateTime createdAt;

    public CustomerResponse() {
    }

    public CustomerResponse(Customer customer) {
        this.id = customer.getId();
        this.name = customer.getName();
        this.accountNumber = customer.getAccountNumber();
        this.email = customer.getEmail();
        this.phone = customer.getPhone();
        this.panNumber = customer.getPanNumber();
        this.customerType = customer.getCustomerType();
        this.averageMonthlyTransaction = customer.getAverageMonthlyTransaction();
        this.riskRating = customer.getRiskRating();
        this.createdAt = customer.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }

    public BigDecimal getAverageMonthlyTransaction() {
        return averageMonthlyTransaction;
    }

    public void setAverageMonthlyTransaction(BigDecimal averageMonthlyTransaction) {
        this.averageMonthlyTransaction = averageMonthlyTransaction;
    }

    public RiskLevel getRiskRating() {
        return riskRating;
    }

    public void setRiskRating(RiskLevel riskRating) {
        this.riskRating = riskRating;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
