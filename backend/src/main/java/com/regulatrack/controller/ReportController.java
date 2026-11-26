package com.regulatrack.controller;

import com.regulatrack.dto.ApiResponse;
import com.regulatrack.dto.ReportGenerateRequest;
import com.regulatrack.dto.ReportResponse;
import com.regulatrack.dto.ReportVerifyResponse;
import com.regulatrack.entity.Report;
import com.regulatrack.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Compliance Officer regulatory report generation,
 * Apache PDFBox downloads, and SHA-256 cryptographic integrity verification.
 */
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAuthority('ROLE_COMPLIANCE_OFFICER')")
@Tag(name = "Regulatory Reports (Compliance Officer)", description = "Generate PDF reports, download documents, and verify SHA-256 integrity")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/generate")
    @Operation(summary = "Generate official regulatory compliance PDF report with SHA-256 checksum and storage archival")
    public ResponseEntity<ApiResponse<ReportResponse>> generateReport(
            @Valid @RequestBody ReportGenerateRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        String officer = currentUser != null ? currentUser.getUsername() : "officer";
        ReportResponse report = reportService.generateReport(request, officer);
        return ResponseEntity.ok(ApiResponse.success(report, "Regulatory report generated and archived successfully"));
    }

    @GetMapping
    @Operation(summary = "List all generated regulatory compliance reports with pagination")
    public ResponseEntity<ApiResponse<Page<ReportResponse>>> getReports(@PageableDefault(size = 10) Pageable pageable) {
        Page<ReportResponse> reports = reportService.getReports(pageable);
        return ResponseEntity.ok(ApiResponse.success(reports, "Reports retrieved successfully"));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download official compliance summary PDF compiled via Apache PDFBox")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Long id) {
        Report report = reportService.getReportEntity(id);
        byte[] pdfBytes = reportService.downloadReportPdf(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + report.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/{id}/verify")
    @Operation(summary = "Perform real-time SHA-256 cryptographic verification against stored file to detect any tampering")
    public ResponseEntity<ApiResponse<ReportVerifyResponse>> verifyReport(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        String officer = currentUser != null ? currentUser.getUsername() : "officer";
        ReportVerifyResponse verification = reportService.verifyReport(id, officer);
        return ResponseEntity.ok(ApiResponse.success(verification, verification.getMessage()));
    }
}
