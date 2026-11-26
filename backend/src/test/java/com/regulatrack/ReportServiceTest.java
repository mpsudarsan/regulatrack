package com.regulatrack;

import com.regulatrack.dto.ReportVerifyResponse;
import com.regulatrack.entity.Report;
import com.regulatrack.enums.ReportType;
import com.regulatrack.repository.ReportRepository;
import com.regulatrack.repository.TransactionRepository;
import com.regulatrack.service.AuditService;
import com.regulatrack.service.PdfReportService;
import com.regulatrack.service.ReportService;
import com.regulatrack.service.StorageService;
import com.regulatrack.util.Sha256Util;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ReportService verification logic.
 */
@ExtendWith(MockitoExtension.class)
public class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private PdfReportService pdfReportService;

    @Mock
    private StorageService storageService;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private ReportService reportService;

    @Test
    @DisplayName("Verify Report: Matches stored SHA-256 hash -> VERIFIED - file not changed")
    void testVerifyReportSuccess() throws Exception {
        byte[] originalContent = "Sample Official Report PDF Content 2026".getBytes(StandardCharsets.UTF_8);
        String correctHash = Sha256Util.calculateHash(originalContent);

        Report report = new Report(
                ReportType.SUSPICIOUS_ACTIVITY,
                LocalDate.now().minusDays(7),
                LocalDate.now(),
                "report_test.pdf",
                "./reports/report_test.pdf",
                correctHash,
                5,
                new BigDecimal("500000.00"),
                "officer"
        );
        report.setId(101L);

        when(reportRepository.findById(101L)).thenReturn(Optional.of(report));
        when(storageService.readFile("./reports/report_test.pdf")).thenReturn(originalContent);

        ReportVerifyResponse response = reportService.verifyReport(101L, "officer");

        assertNotNull(response);
        assertEquals("VERIFIED", response.getStatus());
        assertEquals("VERIFIED - file not changed", response.getMessage());
        assertEquals(correctHash, response.getStoredHash());
        assertEquals(correctHash, response.getRecalculatedHash());
        verify(auditService, times(1)).logAction(eq("officer"), eq("VERIFY_REPORT"), contains("VERIFIED"));
    }

    @Test
    @DisplayName("Verify Report: Modified bytes -> TAMPERED - file was modified")
    void testVerifyReportTampered() throws Exception {
        byte[] originalContent = "Original Content".getBytes(StandardCharsets.UTF_8);
        String originalHash = Sha256Util.calculateHash(originalContent);

        byte[] modifiedContent = "Tampered Malicious Content".getBytes(StandardCharsets.UTF_8);

        Report report = new Report(
                ReportType.SUSPICIOUS_ACTIVITY,
                LocalDate.now().minusDays(7),
                LocalDate.now(),
                "report_tampered.pdf",
                "./reports/report_tampered.pdf",
                originalHash,
                5,
                new BigDecimal("500000.00"),
                "officer"
        );
        report.setId(102L);

        when(reportRepository.findById(102L)).thenReturn(Optional.of(report));
        when(storageService.readFile("./reports/report_tampered.pdf")).thenReturn(modifiedContent);

        ReportVerifyResponse response = reportService.verifyReport(102L, "officer");

        assertNotNull(response);
        assertEquals("TAMPERED", response.getStatus());
        assertEquals("TAMPERED - file was modified", response.getMessage());
        assertNotEquals(response.getStoredHash(), response.getRecalculatedHash());
        verify(auditService, times(1)).logAction(eq("officer"), eq("VERIFY_REPORT"), contains("TAMPERED"));
    }
}
