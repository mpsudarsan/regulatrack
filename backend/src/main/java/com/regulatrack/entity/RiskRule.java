package com.regulatrack.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity storing AML compliance detection rules, numerical thresholds,
 * and associated risk scoring points.
 * Configurable by Administrator users at runtime.
 */
@Entity
@Table(name = "risk_rules")
public class RiskRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String ruleCode;

    @Column(nullable = false, length = 100)
    private String ruleName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Double thresholdValue;

    private Double secondaryThreshold;

    @Column(nullable = false)
    private Integer points;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public RiskRule() {
    }

    public RiskRule(String ruleCode, String ruleName, String description,
                    Double thresholdValue, Double secondaryThreshold, Integer points) {
        this.ruleCode = ruleCode;
        this.ruleName = ruleName;
        this.description = description;
        this.thresholdValue = thresholdValue;
        this.secondaryThreshold = secondaryThreshold;
        this.points = points;
        this.enabled = true;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(Double thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public Double getSecondaryThreshold() {
        return secondaryThreshold;
    }

    public void setSecondaryThreshold(Double secondaryThreshold) {
        this.secondaryThreshold = secondaryThreshold;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
