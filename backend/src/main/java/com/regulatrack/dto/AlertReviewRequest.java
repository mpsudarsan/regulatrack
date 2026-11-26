package com.regulatrack.dto;

import com.regulatrack.enums.AlertStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for Compliance Officer reviewing an alert.
 */
public class AlertReviewRequest {

    @NotNull(message = "New status is required (UNDER_REVIEW, CLEARED, ESCALATED)")
    private AlertStatus status;

    @NotBlank(message = "Remarks are required for compliance audit trail")
    private String remarks;

    public AlertReviewRequest() {
    }

    public AlertReviewRequest(AlertStatus status, String remarks) {
        this.status = status;
        this.remarks = remarks;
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
}
