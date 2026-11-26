package com.regulatrack.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Request payload for Admin updating risk rule thresholds, points, and active status.
 */
public class RiskRuleRequest {

    @NotNull(message = "Threshold value is required")
    private Double thresholdValue;

    private Double secondaryThreshold;

    @NotNull(message = "Points value is required")
    private Integer points;

    private boolean enabled;

    public RiskRuleRequest() {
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
}
