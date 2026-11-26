package com.regulatrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for Admin extending an expired alert deadline by 24 hours.
 */
public class AlertExtendRequest {

    @NotBlank(message = "Extension reason is required")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;

    public AlertExtendRequest() {
    }

    public AlertExtendRequest(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
