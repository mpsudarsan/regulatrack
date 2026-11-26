package com.regulatrack;

import com.regulatrack.entity.DailySummary;
import com.regulatrack.entity.Transaction;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.enums.RiskLevel;
import com.regulatrack.repository.AlertRepository;
import com.regulatrack.repository.DailySummaryRepository;
import com.regulatrack.repository.TransactionRepository;
import com.regulatrack.service.AuditService;
import com.regulatrack.service.DailySummaryService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying automated daily statutory compliance summary generation,
 * including flagged days, NIL incident reporting days, and duplicate prevention.
 */
@ExtendWith(MockitoExtension.class)
public class DailySummaryServiceTest {

    @Mock
    private DailySummaryRepository dailySummaryRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private DailySummaryService dailySummaryService;

    @Test
    @DisplayName("Generates complete daily summary when flagged transactions exist")
    void testGenerateDailySummaryWithFlaggedTransactions() {
        LocalDate today = LocalDate.of(2026, 11, 26);

        when(dailySummaryRepository.findBySummaryDate(today)).thenReturn(Optional.empty());

        Transaction t1 = new Transaction();
        t1.setFlagged(true);
        t1.setRiskLevel(RiskLevel.HIGH);
        t1.setAmount(BigDecimal.valueOf(2500000));

        Transaction t2 = new Transaction();
        t2.setFlagged(true);
        t2.setRiskLevel(RiskLevel.MEDIUM);
        t2.setAmount(BigDecimal.valueOf(500000));

        when(transactionRepository.findFlaggedBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(t1, t2));

        when(alertRepository.countByStatus(AlertStatus.OPEN)).thenReturn(1L);
        when(alertRepository.countByStatus(AlertStatus.EXPIRED)).thenReturn(0L);

        when(dailySummaryRepository.save(any(DailySummary.class))).thenAnswer(inv -> inv.getArgument(0));

        DailySummary result = dailySummaryService.generateDailySummary(today);

        assertNotNull(result);
        assertEquals(today, result.getSummaryDate());
        assertEquals(2, result.getTotalFlagged());
        assertEquals(1, result.getHighCount());
        assertEquals(1, result.getMediumCount());
        assertEquals(BigDecimal.valueOf(3000000), result.getTotalFlaggedAmount());
        assertFalse(result.isNilReport());
        assertEquals(1, result.getAlertsOpen());
        assertEquals(0, result.getAlertsExpired());

        verify(auditService, times(1)).logAction(eq("SYSTEM"), eq("DAILY_SUMMARY"), contains("Daily summary generated"));
    }

    @Test
    @DisplayName("Generates NIL report when 0 flagged transactions exist")
    void testGenerateDailySummaryNilReport() {
        LocalDate today = LocalDate.of(2026, 11, 25);

        when(dailySummaryRepository.findBySummaryDate(today)).thenReturn(Optional.empty());
        when(transactionRepository.findFlaggedBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        when(alertRepository.countByStatus(AlertStatus.OPEN)).thenReturn(0L);
        when(alertRepository.countByStatus(AlertStatus.EXPIRED)).thenReturn(0L);

        when(dailySummaryRepository.save(any(DailySummary.class))).thenAnswer(inv -> inv.getArgument(0));

        DailySummary result = dailySummaryService.generateDailySummary(today);

        assertNotNull(result);
        assertEquals(today, result.getSummaryDate());
        assertEquals(0, result.getTotalFlagged());
        assertEquals(0, result.getHighCount());
        assertEquals(0, result.getMediumCount());
        assertEquals(BigDecimal.ZERO, result.getTotalFlaggedAmount());
        assertTrue(result.isNilReport());
        assertTrue(result.getMessage().contains("NIL REPORT"));

        verify(auditService, times(1)).logAction(eq("SYSTEM"), eq("DAILY_SUMMARY"), contains("Daily summary generated"));
    }

    @Test
    @DisplayName("Returns existing summary without duplicate insertion if already generated")
    void testNoDuplicateSummaryForSameDate() {
        LocalDate today = LocalDate.of(2026, 11, 24);
        DailySummary existing = new DailySummary(today, 1, 1, 0, BigDecimal.valueOf(1000000), 0, 0, false, "Existing");

        when(dailySummaryRepository.findBySummaryDate(today)).thenReturn(Optional.of(existing));

        DailySummary result = dailySummaryService.generateDailySummary(today);

        assertSame(existing, result);
        verify(dailySummaryRepository, never()).save(any(DailySummary.class));
        verify(transactionRepository, never()).findFlaggedBetween(any(), any());
    }
}
