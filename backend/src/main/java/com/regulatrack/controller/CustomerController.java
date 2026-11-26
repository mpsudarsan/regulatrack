package com.regulatrack.controller;

import com.regulatrack.dto.ApiResponse;
import com.regulatrack.dto.CustomerRequest;
import com.regulatrack.dto.CustomerResponse;
import com.regulatrack.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for banking customer KYC and profile management.
 */
@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer Management", description = "Customer onboarding, KYC profiles, and baseline management")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_BRANCH_OFFICER', 'ROLE_ADMIN')")
    @Operation(summary = "List customers with search and pagination")
    public ResponseEntity<ApiResponse<Page<CustomerResponse>>> getCustomers(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<CustomerResponse> customers = customerService.getCustomers(search, pageable);
        return ResponseEntity.ok(ApiResponse.success(customers, "Customers retrieved successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_BRANCH_OFFICER', 'ROLE_ADMIN')")
    @Operation(summary = "Get customer details by ID")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomerById(@PathVariable Long id) {
        CustomerResponse customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(ApiResponse.success(customer, "Customer retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_BRANCH_OFFICER')")
    @Operation(summary = "Onboard a new customer (Branch Officer)")
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CustomerRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        String officer = currentUser != null ? currentUser.getUsername() : "branch";
        CustomerResponse created = customerService.createCustomer(request, officer);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Customer created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_BRANCH_OFFICER')")
    @Operation(summary = "Update customer details (Branch Officer)")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        String officer = currentUser != null ? currentUser.getUsername() : "branch";
        CustomerResponse updated = customerService.updateCustomer(id, request, officer);
        return ResponseEntity.ok(ApiResponse.success(updated, "Customer updated successfully"));
    }
}
