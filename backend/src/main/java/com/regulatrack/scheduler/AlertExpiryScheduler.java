package com.regulatrack.scheduler;

import com.regulatrack.entity.Alert;
import com.regulatrack.entity.AlertHistory;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.repository.AlertHistoryRepository;
import com.regulatrack.repository.AlertRepository;
import com.regulatrack.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Scheduler Job 2: Identifies alerts that were not reviewed within the 24-hour statutory deadline,
 * automatically transitions their status to EXPIRED, records expiredAt, and logs the event.
 */
@Component
public class AlertExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(AlertExpiryScheduler.class);

    private final AlertRepository alertRepository;
    private final AlertHistoryRepository alertHistoryRepository;
    private final AuditService auditService;

    @Value("${alert.expire.hours:24}")
    private int expireHours;

    public AlertExpiryScheduler(AlertRepository alertRepository,
                                AlertHistoryRepository alertHistoryRepository,
                                AuditService auditService) {
        this.alertRepository = alertRepository;
        this.alertHistoryRepository = alertHistoryRepository;
        this.auditService = auditService;
    }

    /**
     * Executes periodically to expire unreviewed OPEN or UNDER_REVIEW alerts
     * that were assigned more than 24 hours ago.
     */
    @Scheduled(fixedDelayString = "${alert.scheduler.interval:3600000}")
    @Transactional
    public void processAlertExpiries() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(expireHours);
        List<Alert> overdueAlerts = alertRepository.findByStatusInAndAssignedAtBefore(
                Arrays.asList(AlertStatus.OPEN, AlertStatus.UNDER_REVIEW), cutoff
        );

        for (Alert alert : overdueAlerts) {
            AlertStatus oldStatus = alert.getStatus();
            alert.setStatus(AlertStatus.EXPIRED);
            alert.setExpiredAt(LocalDateTime.now());
            alertRepository.save(alert);

            String officer = alert.getAssignedTo() != null ? alert.getAssignedTo().getUsername() : "unassigned";
            String logMsg = String.format("Alert #%d EXPIRED: not reviewed by %s within 24 hours", alert.getId(), officer);

            alertHistoryRepository.save(new AlertHistory(
                    alert,
                    oldStatus,
                    AlertStatus.EXPIRED,
                    "Automated deadline expiration: unreviewed within 24 hours",
                    "SYSTEM"
            ));

            auditService.logAction("SYSTEM", "ALERT_EXPIRED", logMsg);
            log.warn(logMsg);
        }
    }

    public void setExpireHours(int expireHours) {
        this.expireHours = expireHours;
    }
}
