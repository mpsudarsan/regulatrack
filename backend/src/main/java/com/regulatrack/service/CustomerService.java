package com.regulatrack.service;

import com.regulatrack.dto.CustomerRequest;
import com.regulatrack.dto.CustomerResponse;
import com.regulatrack.entity.Customer;
import com.regulatrack.exception.BadRequestException;
import com.regulatrack.exception.ResourceNotFoundException;
import com.regulatrack.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Service managing Customer profiles, KYC records, and baseline historical averages.
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AuditService auditService;

    public CustomerService(CustomerRepository customerRepository, AuditService auditService) {
        this.customerRepository = customerRepository;
        this.auditService = auditService;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request, String createdBy) {
        if (customerRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new BadRequestException("Account number already registered: " + request.getAccountNumber());
        }
        if (customerRepository.existsByPanNumber(request.getPanNumber())) {
            throw new BadRequestException("PAN number already registered: " + request.getPanNumber());
        }

        BigDecimal initialAvg = request.getInitialAverage() != null ? request.getInitialAverage() : new BigDecimal("20000.00");

        Customer customer = new Customer(
                request.getName(),
                request.getAccountNumber(),
                request.getEmail(),
                request.getPhone(),
                request.getPanNumber(),
                request.getCustomerType(),
                initialAvg
        );

        Customer saved = customerRepository.save(customer);
        auditService.logAction(createdBy, "CREATE_CUSTOMER", "Created customer: " + saved.getName() + " (" + saved.getAccountNumber() + ")");
        return new CustomerResponse(saved);
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request, String updatedBy) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setCustomerType(request.getCustomerType());
        if (request.getInitialAverage() != null) {
            customer.setAverageMonthlyTransaction(request.getInitialAverage());
        }

        Customer saved = customerRepository.save(customer);
        auditService.logAction(updatedBy, "UPDATE_CUSTOMER", "Updated customer: " + saved.getName() + " (ID: " + id + ")");
        return new CustomerResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return new CustomerResponse(customer);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> getCustomers(String query, Pageable pageable) {
        if (query != null && !query.trim().isEmpty()) {
            return customerRepository.searchCustomers(query.trim(), pageable).map(CustomerResponse::new);
        }
        return customerRepository.findAll(pageable).map(CustomerResponse::new);
    }
}
