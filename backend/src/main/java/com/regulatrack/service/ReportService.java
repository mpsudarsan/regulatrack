package com.regulatrack.service;

import com.regulatrack.dto.ReportGenerateRequest;
import com.regulatrack.dto.ReportResponse;
import com.regulatrack.dto.ReportVerifyResponse;
import com.regulatrack.entity.Report;
import com.regulatrack.entity.Transaction;
import com.regulatrack.enums.ReportType;
import com.regulatrack.exception.BadRequestException;
import com.regulatrack.exception.ResourceNotFoundException;
import com.regulatrack.repository.ReportRepository;
import com.regulatrack.repository.TransactionRepository;
import com.regulatrack.util.Sha256Util;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service managing regulatory report generation, Apache PDFBox document compilation,
 * SHA-256 cryptographic hashing, storage archival, and tamper-evident verification.
 */
@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final TransactionRepository transactionRepository;
    private final PdfReportService pdfReportService;
    private final StorageService storageService;
    private final AuditService auditService;

    public ReportService(ReportRepository reportRepository,
                         TransactionRepository transactionRepository,
                         PdfReportService pdfReportService,
                         StorageService storageService,
                         AuditService auditService) {
        this.reportRepository = reportRepository;
        this.transactionRepository = transactionRepository;
        this.pdfReportService = pdfReportService;
        this.storageService = storageService;
        this.auditService = auditService;
    }

    /**
     * Generates a regulatory PDF report, computes SHA-256 hash, and archives it.
     */
    @Transactional
    public ReportResponse generateReport(ReportGenerateRequest request, String officer) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BadRequestException("Start date cannot be after end date");
        }

        LocalDateTime startDateTime = request.getStartDate().atStartOfDay();
        LocalDateTime endDateTime = request.getEndDate().atTime(LocalTime.MAX);

        List<Transaction> transactions;
        if (request.getReportType() == ReportType.SUSPICIOUS_ACTIVITY) {
            transactions = transactionRepository.findFlaggedBetween(startDateTime, endDateTime);
        } else {
            transactions = transactionRepository.findHighValueBetween(new BigDecimal("1000000.00"), startDateTime, endDateTime);
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = String.format("regulatrack_%s_%s.pdf", request.getReportType().name().toLowerCase(), timestamp);

        try {
            // 1. Generate PDF document using Apache PDFBox
            byte[] pdfBytes = pdfReportService.generatePdfReport(
                    request.getReportType(), request.getStartDate(), request.getEndDate(), officer, transactions
            );

            // 2. Compute SHA-256 cryptographic hash over generated PDF bytes
            String fileHash = Sha256Util.calculateHash(pdfBytes);

            // 3. Store PDF to AWS S3 or local reports folder
            String storagePath = storageService.storeFile(fileName, pdfBytes);

            BigDecimal totalAmount = transactions.stream()
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Report report = new Report(
                    request.getReportType(),
                    request.getStartDate(),
                    request.getEndDate(),
                    fileName,
                    storagePath,
                    fileHash,
                    transactions.size(),
                    totalAmount,
                    officer
            );

            Report saved = reportRepository.save(report);

            auditService.logAction(
                    officer,
                    "GENERATE_REPORT",
                    String.format("Generated %s report (#%d): %s (SHA-256: %s)",
                            request.getReportType(), saved.getId(), fileName, fileHash)
            );

            return new ReportResponse(saved);
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate or archive regulatory PDF report: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public Page<ReportResponse> getReports(Pageable pageable) {
        return reportRepository.findAllByOrderByGeneratedAtDesc(pageable)
                .map(ReportResponse::new);
    }

    @Transactional(readOnly = true)
    public byte[] downloadReportPdf(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));

        try {
            return storageService.readFile(report.getFilePath());
        } catch (IOException e) {
            throw new RuntimeException("Failed to read report PDF from storage: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public Report getReportEntity(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));
    }

    /**
     * Verifies report integrity by recalculating SHA-256 of stored bytes and comparing with saved hash.
     */
    @Transactional
    public ReportVerifyResponse verifyReport(Long id, String verifiedBy) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));

        try {
            byte[] fileBytes = storageService.readFile(report.getFilePath());
            String recalculatedHash = Sha256Util.calculateHash(fileBytes);
            boolean match = recalculatedHash.equalsIgnoreCase(report.getFileHash());

            auditService.logAction(
                    verifiedBy,
                    "VERIFY_REPORT",
                    String.format("Verified report #%d (%s): Verdict = %s",
                            id, report.getFileName(), match ? "VERIFIED" : "TAMPERED")
            );

            return new ReportVerifyResponse(
                    report.getId(),
                    report.getFileName(),
                    report.getFileHash(),
                    recalculatedHash,
                    match
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to read report file for SHA-256 verification: " + e.getMessage(), e);
        }
    }
}
