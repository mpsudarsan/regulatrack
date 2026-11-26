package com.regulatrack.dto;

import com.regulatrack.enums.ReportType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Request payload for Compliance Officer generating an official PDF regulatory report.
 */
public class ReportGenerateRequest {

    @NotNull(message = "Report type is required (SUSPICIOUS_ACTIVITY or HIGH_VALUE_SUMMARY)")
    private ReportType reportType;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    public ReportGenerateRequest() {
    }

    public ReportGenerateRequest(ReportType reportType, LocalDate startDate, LocalDate endDate) {
        this.reportType = reportType;
        this.startDate = startDate;
        this.endDate = endDate;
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
}
