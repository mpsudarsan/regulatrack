package com.regulatrack.controller;

import com.regulatrack.dto.ApiResponse;
import com.regulatrack.dto.RiskRuleRequest;
import com.regulatrack.dto.RiskRuleResponse;
import com.regulatrack.service.RiskRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Admin compliance risk rule threshold management.
 */
@RestController
@RequestMapping("/api/rules")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@Tag(name = "Risk Rules (Admin)", description = "View and configure AML risk rules and thresholds")
public class RiskRuleController {

    private final RiskRuleService riskRuleService;

    public RiskRuleController(RiskRuleService riskRuleService) {
        this.riskRuleService = riskRuleService;
    }

    @GetMapping
    @Operation(summary = "List all active and configured compliance risk rules")
    public ResponseEntity<ApiResponse<List<RiskRuleResponse>>> getAllRules() {
        List<RiskRuleResponse> rules = riskRuleService.getAllRules();
        return ResponseEntity.ok(ApiResponse.success(rules, "Risk rules retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get risk rule details by ID")
    public ResponseEntity<ApiResponse<RiskRuleResponse>> getRuleById(@PathVariable Long id) {
        RiskRuleResponse rule = riskRuleService.getRuleById(id);
        return ResponseEntity.ok(ApiResponse.success(rule, "Risk rule retrieved"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update rule thresholds, points, and active status")
    public ResponseEntity<ApiResponse<RiskRuleResponse>> updateRule(
            @PathVariable Long id,
            @Valid @RequestBody RiskRuleRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        String adminUser = currentUser != null ? currentUser.getUsername() : "admin";
        RiskRuleResponse updated = riskRuleService.updateRule(id, request, adminUser);
        return ResponseEntity.ok(ApiResponse.success(updated, "Risk rule updated successfully"));
    }
}
