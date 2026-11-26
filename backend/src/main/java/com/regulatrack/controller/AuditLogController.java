package com.regulatrack.controller;

import com.regulatrack.dto.ApiResponse;
import com.regulatrack.dto.AuditLogResponse;
import com.regulatrack.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for Admin inspecting statutory immutable audit logs.
 */
@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@Tag(name = "Audit Logs (Admin)", description = "View platform operational and security audit logs")
public class AuditLogController {

    private final AuditService auditService;

    public AuditLogController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    @Operation(summary = "List audit logs with optional filtering by username and action")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String action,
            @PageableDefault(size = 15) Pageable pageable) {
        Page<AuditLogResponse> logs = auditService.getLogs(username, action, pageable);
        return ResponseEntity.ok(ApiResponse.success(logs, "Audit logs retrieved successfully"));
    }
}
