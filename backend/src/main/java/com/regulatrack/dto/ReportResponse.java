package com.regulatrack.dto;

import com.regulatrack.entity.Report;
import com.regulatrack.enums.ReportType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO returning regulatory report metadata, SHA-256 hash, and download link info.
 */
public class ReportResponse {

    private Long id;
    private ReportType reportType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String fileName;
    private String filePath;
    private String fileHash;
    private Integer totalRecords;
    private BigDecimal totalAmount;
    private String generatedBy;
    private LocalDateTime generatedAt;

    public ReportResponse() {
    }

    public ReportResponse(Report report) {
        this.id = report.getId();
        this.reportType = report.getReportType();
        this.startDate = report.getStartDate();
        this.endDate = report.getEndDate();
        this.fileName = report.getFileName();
        this.filePath = report.getFilePath();
        this.fileHash = report.getFileHash();
        this.totalRecords = report.getTotalRecords();
        this.totalAmount = report.getTotalAmount();
        this.generatedBy = report.getGeneratedBy();
        this.generatedAt = report.getGeneratedAt();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ReportType getReportType() {
        return reportType;
    }

    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileHash() {
        return fileHash;
    }

    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }

    public Integer getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(Integer totalRecords) {
        this.totalRecords = totalRecords;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = generatedBy;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
