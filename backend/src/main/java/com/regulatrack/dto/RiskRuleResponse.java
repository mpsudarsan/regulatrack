package com.regulatrack.dto;

import com.regulatrack.entity.RiskRule;
import java.time.LocalDateTime;

/**
 * Response DTO returning risk rule details and configured thresholds.
 */
public class RiskRuleResponse {

    private Long id;
    private String ruleCode;
    private String ruleName;
    private String description;
    private Double thresholdValue;
    private Double secondaryThreshold;
    private Integer points;
    private boolean enabled;
    private LocalDateTime updatedAt;

    public RiskRuleResponse() {
    }

    public RiskRuleResponse(RiskRule rule) {
        this.id = rule.getId();
        this.ruleCode = rule.getRuleCode();
        this.ruleName = rule.getRuleName();
        this.description = rule.getDescription();
        this.thresholdValue = rule.getThresholdValue();
        this.secondaryThreshold = rule.getSecondaryThreshold();
        this.points = rule.getPoints();
        this.enabled = rule.isEnabled();
        this.updatedAt = rule.getUpdatedAt();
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
