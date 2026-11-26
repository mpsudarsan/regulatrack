package com.regulatrack.scheduler;

import com.regulatrack.service.DailySummaryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Scheduler Job 3: Generates end-of-day statutory compliance summary reports at 11 PM.
 * Captures flagged transaction metrics, volume, open/expired alerts, or records a NIL report.
 */
@Component
public class DailySummaryScheduler {

    private static final Logger log = LoggerFactory.getLogger(DailySummaryScheduler.class);

    private final DailySummaryService dailySummaryService;

    public DailySummaryScheduler(DailySummaryService dailySummaryService) {
        this.dailySummaryService = dailySummaryService;
    }

    /**
     * Executes daily at 11:00 PM (configurable via summary.cron).
     */
    @Scheduled(cron = "${summary.cron:0 0 23 * * *}")
    public void runDailySummaryJob() {
        LocalDate today = LocalDate.now();
        log.info("Starting automated daily compliance summary job for {}", today);
        dailySummaryService.generateDailySummary(today);
    }
}
