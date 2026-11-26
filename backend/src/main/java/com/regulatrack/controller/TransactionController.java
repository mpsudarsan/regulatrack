package com.regulatrack.controller;

import com.regulatrack.dto.ApiResponse;
import com.regulatrack.dto.TransactionRequest;
import com.regulatrack.dto.TransactionResponse;
import com.regulatrack.enums.RiskLevel;
import com.regulatrack.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * REST controller for financial transaction intake and monitored surveillance ledger.
 */
@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transaction Management", description = "Record transactions, run risk analysis, and inspect ledger")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_BRANCH_OFFICER')")
    @Operation(summary = "Record a financial transaction and receive immediate risk analysis evaluation (Branch Officer)")
    public ResponseEntity<ApiResponse<TransactionResponse>> recordTransaction(
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        String officer = currentUser != null ? currentUser.getUsername() : "branch";
        TransactionResponse response = transactionService.recordTransaction(request, officer);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, response.isFlagged()
                        ? "Transaction flagged for compliance review: " + response.getFlagReason()
                        : "Transaction recorded successfully (Normal risk)."));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_BRANCH_OFFICER', 'ROLE_COMPLIANCE_OFFICER', 'ROLE_ADMIN')")
    @Operation(summary = "List transactions with optional customer, risk level, and date range filters")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getTransactions(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) RiskLevel riskLevel,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<TransactionResponse> page = transactionService.getTransactions(customerId, riskLevel, startDate, endDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(page, "Transactions retrieved successfully"));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('ROLE_BRANCH_OFFICER')")
    @Operation(summary = "List transactions created by the authenticated branch officer")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getMyTransactions(
            @AuthenticationPrincipal UserDetails currentUser,
            @PageableDefault(size = 10) Pageable pageable) {
        String officer = currentUser != null ? currentUser.getUsername() : "branch";
        Page<TransactionResponse> page = transactionService.getMyTransactions(officer, pageable);
        return ResponseEntity.ok(ApiResponse.success(page, "Branch officer transactions retrieved successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_BRANCH_OFFICER', 'ROLE_COMPLIANCE_OFFICER', 'ROLE_ADMIN')")
    @Operation(summary = "Get transaction details by ID")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionById(@PathVariable Long id) {
        TransactionResponse response = transactionService.getTransactionById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Transaction retrieved"));
    }
}
