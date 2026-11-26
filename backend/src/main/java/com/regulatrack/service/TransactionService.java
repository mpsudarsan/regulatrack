package com.regulatrack.service;

import com.regulatrack.dto.TransactionRequest;
import com.regulatrack.dto.TransactionResponse;
import com.regulatrack.entity.Alert;
import com.regulatrack.entity.AlertHistory;
import com.regulatrack.entity.Customer;
import com.regulatrack.entity.Transaction;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.enums.RiskLevel;
import com.regulatrack.exception.ResourceNotFoundException;
import com.regulatrack.repository.AlertHistoryRepository;
import com.regulatrack.repository.AlertRepository;
import com.regulatrack.repository.CustomerRepository;
import com.regulatrack.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service managing financial transaction intake, AML analysis evaluation,
 * and automatic alert generation for flagged transactions.
 */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final AlertRepository alertRepository;
    private final AlertService alertService;
    private final RiskAnalysisService riskAnalysisService;
    private final AuditService auditService;

    public TransactionService(TransactionRepository transactionRepository,
                              CustomerRepository customerRepository,
                              AlertRepository alertRepository,
                              AlertService alertService,
                              RiskAnalysisService riskAnalysisService,
                              AuditService auditService) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.alertRepository = alertRepository;
        this.alertService = alertService;
        this.riskAnalysisService = riskAnalysisService;
        this.auditService = auditService;
    }

    /**
     * Records a new transaction, executes risk rules, and triggers alert workflow if flagged.
     */
    @Transactional
    public TransactionResponse recordTransaction(TransactionRequest request, String createdBy) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        Transaction transaction = new Transaction(
                customer,
                request.getAmount(),
                request.getType(),
                request.getDescription(),
                createdBy != null ? createdBy : "BRANCH_OFFICER"
        );

        // Run AML Risk Rules Evaluation
        riskAnalysisService.evaluateTransaction(transaction);

        Transaction savedTxn = transactionRepository.save(transaction);

        // If flagged (MEDIUM or HIGH risk), automatically create compliance Alert and assign with 24h deadline
        if (savedTxn.isFlagged()) {
            alertService.createAndAssignAlert(savedTxn, customer);
        }

        auditService.logAction(
                createdBy,
                "RECORD_TRANSACTION",
                String.format("Recorded Rs %,.2f for %s - Score: %d, Level: %s",
                        savedTxn.getAmount(), customer.getAccountNumber(), savedTxn.getRiskScore(), savedTxn.getRiskLevel())
        );

        return new TransactionResponse(savedTxn);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        return new TransactionResponse(transaction);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(Long customerId, RiskLevel riskLevel,
                                                     LocalDateTime start, LocalDateTime end,
                                                     Pageable pageable) {
        return transactionRepository.findFiltered(customerId, riskLevel, start, end, pageable)
                .map(TransactionResponse::new);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getMyTransactions(String username, Pageable pageable) {
        return transactionRepository.findByCreatedBy(username, pageable)
                .map(t -> {
                    TransactionResponse resp = new TransactionResponse(t);
                    if (t.isFlagged()) {
                        alertRepository.findByTransactionId(t.getId())
                                .ifPresent(a -> resp.setAlertStatus(a.getStatus()));
                    }
                    return resp;
                });
    }
}
