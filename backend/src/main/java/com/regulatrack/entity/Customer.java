package com.regulatrack.entity;

import com.regulatrack.enums.CustomerType;
import com.regulatrack.enums.RiskLevel;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing a banking customer.
 * Contains KYC profile data, bank account number, PAN,
 * automatically calculated historical average transaction amount,
 * and current risk rating.
 */
@Entity
@Table(name = "customers", indexes = {
    @Index(name = "idx_customer_account_number", columnList = "accountNumber"),
    @Index(name = "idx_customer_pan", columnList = "panNumber")
})
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 30)
    private String accountNumber;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(nullable = false, length = 10)
    private String panNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CustomerType customerType;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal averageMonthlyTransaction = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskLevel riskRating = RiskLevel.LOW;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Customer() {
    }

    public Customer(String name, String accountNumber, String email, String phone,
                    String panNumber, CustomerType customerType, BigDecimal averageMonthlyTransaction) {
        this.name = name;
        this.accountNumber = accountNumber;
        this.email = email;
        this.phone = phone;
        this.panNumber = panNumber;
        this.customerType = customerType;
        this.averageMonthlyTransaction = averageMonthlyTransaction != null ? averageMonthlyTransaction : BigDecimal.ZERO;
        this.riskRating = RiskLevel.LOW;
        this.createdAt = LocalDateTime.now();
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
