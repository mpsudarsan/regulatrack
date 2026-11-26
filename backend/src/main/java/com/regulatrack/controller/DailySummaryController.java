package com.regulatrack.controller;

import com.regulatrack.dto.ApiResponse;
import com.regulatrack.dto.DailySummaryResponse;
import com.regulatrack.service.DailySummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for retrieving daily compliance surveillance summaries.
 */
@RestController
@RequestMapping("/api/daily-summaries")
@PreAuthorize("hasAnyAuthority('ROLE_COMPLIANCE_OFFICER', 'ROLE_ADMIN')")
@Tag(name = "Daily Summaries", description = "Query daily AML surveillance snapshots and NIL reports")
public class DailySummaryController {

    private final DailySummaryService dailySummaryService;

    public DailySummaryController(DailySummaryService dailySummaryService) {
        this.dailySummaryService = dailySummaryService;
    }

    @GetMapping
    @Operation(summary = "Get recent daily compliance summaries (latest 30 days, newest first)")
    public ResponseEntity<ApiResponse<List<DailySummaryResponse>>> getRecentSummaries() {
        List<DailySummaryResponse> list = dailySummaryService.getRecentSummaries();
        return ResponseEntity.ok(ApiResponse.success(list, "Daily summaries retrieved successfully"));
    }

    @GetMapping("/latest")
    @Operation(summary = "Get the latest daily compliance summary snapshot")
    public ResponseEntity<ApiResponse<DailySummaryResponse>> getLatestSummary() {
        return dailySummaryService.getLatestSummary()
                .map(summary -> ResponseEntity.ok(ApiResponse.success(summary, "Latest daily summary retrieved")))
                .orElseGet(() -> ResponseEntity.ok(ApiResponse.success(null, "No daily summaries available yet")));
    }
}
