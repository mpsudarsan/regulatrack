package com.regulatrack.dto;

import java.time.LocalDateTime;

/**
 * Response DTO returning cryptographic SHA-256 non-repudiation verification verdict.
 */
public class ReportVerifyResponse {

    private Long reportId;
    private String fileName;
    private String storedHash;
    private String recalculatedHash;
    private String status;
    private String message;
    private LocalDateTime verifiedAt;

    public ReportVerifyResponse() {
        this.verifiedAt = LocalDateTime.now();
    }

    public ReportVerifyResponse(Long reportId, String fileName, String storedHash,
                                String recalculatedHash, boolean valid) {
        this.reportId = reportId;
        this.fileName = fileName;
        this.storedHash = storedHash;
        this.recalculatedHash = recalculatedHash;
        this.status = valid ? "VERIFIED" : "TAMPERED";
        this.message = valid ? "VERIFIED - file not changed" : "TAMPERED - file was modified";
        this.verifiedAt = LocalDateTime.now();
    }

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStoredHash() {
        return storedHash;
    }

    public void setStoredHash(String storedHash) {
        this.storedHash = storedHash;
    }

    public String getRecalculatedHash() {
        return recalculatedHash;
    }

    public void setRecalculatedHash(String recalculatedHash) {
        this.recalculatedHash = recalculatedHash;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
}
