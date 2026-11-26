package com.regulatrack.service;

import com.regulatrack.dto.DailySummaryResponse;
import com.regulatrack.entity.DailySummary;
import com.regulatrack.entity.Transaction;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.enums.RiskLevel;
import com.regulatrack.repository.AlertRepository;
import com.regulatrack.repository.DailySummaryRepository;
import com.regulatrack.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service generating and querying daily statutory compliance surveillance summaries.
 */
@Service
public class DailySummaryService {

    private static final Logger log = LoggerFactory.getLogger(DailySummaryService.class);

    private final DailySummaryRepository dailySummaryRepository;
    private final TransactionRepository transactionRepository;
    private final AlertRepository alertRepository;
    private final AuditService auditService;

    public DailySummaryService(DailySummaryRepository dailySummaryRepository,
                               TransactionRepository transactionRepository,
                               AlertRepository alertRepository,
                               AuditService auditService) {
        this.dailySummaryRepository = dailySummaryRepository;
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.auditService = auditService;
    }

    /**
     * Generates a daily compliance summary for a given date.
     * Prevents duplicate entries for the same date.
     */
    @Transactional
    public DailySummary generateDailySummary(LocalDate date) {
        Optional<DailySummary> existing = dailySummaryRepository.findBySummaryDate(date);
        if (existing.isPresent()) {
            log.info("Daily summary already exists for date: {}", date);
            return existing.get();
        }

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        List<Transaction> flaggedTxns = transactionRepository.findFlaggedBetween(start, end);

        long totalFlagged = flaggedTxns.size();
        long highCount = flaggedTxns.stream().filter(t -> t.getRiskLevel() == RiskLevel.HIGH).count();
        long mediumCount = flaggedTxns.stream().filter(t -> t.getRiskLevel() == RiskLevel.MEDIUM).count();

        BigDecimal totalFlaggedAmount = flaggedTxns.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long alertsOpen = alertRepository.countByStatus(AlertStatus.OPEN);
        long alertsExpired = alertRepository.countByStatus(AlertStatus.EXPIRED);

        boolean nilReport = (totalFlagged == 0);
        String message;
        if (nilReport) {
            message = "NIL REPORT: no flagged transactions on this date";
        } else {
            message = String.format("%d flagged transactions (%d HIGH, %d MEDIUM)", totalFlagged, highCount, mediumCount);
        }

        DailySummary summary = new DailySummary(
                date,
                totalFlagged,
                highCount,
                mediumCount,
                totalFlaggedAmount,
                alertsOpen,
                alertsExpired,
                nilReport,
                message
        );

        DailySummary saved = dailySummaryRepository.save(summary);

        auditService.logAction("SYSTEM", "DAILY_SUMMARY", "Daily summary generated for " + date);
        log.info("Daily summary generated successfully for {}: {}", date, message);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<DailySummaryResponse> getRecentSummaries() {
        return dailySummaryRepository.findTop30ByOrderBySummaryDateDesc()
                .stream()
                .map(DailySummaryResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<DailySummaryResponse> getLatestSummary() {
        return dailySummaryRepository.findTopByOrderBySummaryDateDesc()
                .map(DailySummaryResponse::new);
    }
}
