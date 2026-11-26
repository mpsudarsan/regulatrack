package com.regulatrack.controller;

import com.regulatrack.dto.AlertExtendRequest;
import com.regulatrack.dto.AlertHistoryResponse;
import com.regulatrack.dto.AlertResponse;
import com.regulatrack.dto.AlertReviewRequest;
import com.regulatrack.dto.ApiResponse;
import com.regulatrack.dto.OfficerAlertCountsResponse;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.enums.RoleName;
import com.regulatrack.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for Compliance Officer alert review and Admin deadline extension workflow.
 */
@RestController
@RequestMapping("/api/alerts")
@PreAuthorize("hasAnyAuthority('ROLE_COMPLIANCE_OFFICER', 'ROLE_ADMIN')")
@Tag(name = "Alerts & Cases", description = "Review flagged AML alerts and maintain case timeline")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    @Operation(summary = "List flagged compliance alerts. Compliance Officers see their assigned alerts; Admins see all.")
    public ResponseEntity<ApiResponse<Page<AlertResponse>>> getAlerts(
            @RequestParam(required = false) AlertStatus status,
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal UserDetails currentUser) {

        boolean isOfficer = currentUser != null && currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(RoleName.ROLE_COMPLIANCE_OFFICER.name()));

        Page<AlertResponse> alerts;
        if (isOfficer) {
            alerts = alertService.getAlertsForOfficer(currentUser.getUsername(), status, pageable);
        } else {
            alerts = alertService.getAlerts(status, pageable);
        }

        return ResponseEntity.ok(ApiResponse.success(alerts, "Alerts retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get alert details by ID")
    public ResponseEntity<ApiResponse<AlertResponse>> getAlertById(@PathVariable Long id) {
        AlertResponse alert = alertService.getAlertById(id);
        return ResponseEntity.ok(ApiResponse.success(alert, "Alert retrieved successfully"));
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Get chronological case timeline for an alert")
    public ResponseEntity<ApiResponse<List<AlertHistoryResponse>>> getAlertHistory(@PathVariable Long id) {
        List<AlertHistoryResponse> history = alertService.getAlertHistory(id);
        return ResponseEntity.ok(ApiResponse.success(history, "Alert case timeline retrieved successfully"));
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasAuthority('ROLE_COMPLIANCE_OFFICER')")
    @Operation(summary = "Review an alert: add remarks and set CLEARED or ESCALATED")
    public ResponseEntity<ApiResponse<AlertResponse>> reviewAlert(
            @PathVariable Long id,
            @Valid @RequestBody AlertReviewRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        String officer = currentUser != null ? currentUser.getUsername() : "officer";
        AlertResponse updated = alertService.reviewAlert(id, request, officer);
        return ResponseEntity.ok(ApiResponse.success(updated, "Alert status updated to " + updated.getStatus()));
    }

    @PutMapping("/{id}/extend")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Admin grants 1 more day (24 hours) for an EXPIRED alert")
    public ResponseEntity<ApiResponse<AlertResponse>> extendAlert(
            @PathVariable Long id,
            @Valid @RequestBody AlertExtendRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        String admin = currentUser != null ? currentUser.getUsername() : "admin";
        AlertResponse updated = alertService.extendAlert(id, request, admin);
        return ResponseEntity.ok(ApiResponse.success(updated, "Alert #" + id + " extended by 24 hours successfully"));
    }

    @GetMapping("/officer-counts")
    @PreAuthorize("hasAuthority('ROLE_COMPLIANCE_OFFICER')")
    @Operation(summary = "Get KPI counts for logged-in Compliance Officer dashboard (My open, Due soon, Expired, Escalated, Cleared)")
    public ResponseEntity<ApiResponse<OfficerAlertCountsResponse>> getOfficerCounts(
            @AuthenticationPrincipal UserDetails currentUser) {
        String officer = currentUser != null ? currentUser.getUsername() : "officer";
        OfficerAlertCountsResponse counts = alertService.getOfficerDashboardCounts(officer);
        return ResponseEntity.ok(ApiResponse.success(counts, "Officer alert counts retrieved successfully"));
    }

    @GetMapping("/expired-summary")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Get expired alerts summary grouped by assigned Compliance Officer")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getExpiredSummary() {
        List<Map<String, Object>> summary = alertService.getExpiredAlertsSummary();
        return ResponseEntity.ok(ApiResponse.success(summary, "Expired alerts summary retrieved successfully"));
    }
}
