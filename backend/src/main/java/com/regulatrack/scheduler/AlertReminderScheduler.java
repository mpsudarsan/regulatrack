package com.regulatrack.scheduler;

import com.regulatrack.entity.Alert;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.repository.AlertRepository;
import com.regulatrack.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler Job 1: Checks for open compliance alerts approaching the 24-hour deadline
 * and triggers a "Due soon" reminder when reaching the 20-hour mark.
 */
@Component
public class AlertReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(AlertReminderScheduler.class);

    private final AlertRepository alertRepository;
    private final AuditService auditService;

    @Value("${alert.reminder.hours:20}")
    private int reminderHours;

    public AlertReminderScheduler(AlertRepository alertRepository, AuditService auditService) {
        this.alertRepository = alertRepository;
        this.auditService = auditService;
    }

    /**
     * Executes periodically to identify open alerts assigned more than 20 hours ago
     * without a reminder sent yet. Sets reminderSent = true and writes an audit log.
     */
    @Scheduled(fixedDelayString = "${alert.scheduler.interval:3600000}")
    @Transactional
    public void processAlertReminders() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(reminderHours);
        List<Alert> dueAlerts = alertRepository.findByStatusAndReminderSentFalseAndAssignedAtBefore(
                AlertStatus.OPEN, cutoff
        );

        for (Alert alert : dueAlerts) {
            alert.setReminderSent(true);
            alertRepository.save(alert);

            String officer = alert.getAssignedTo() != null ? alert.getAssignedTo().getUsername() : "unassigned";
            String logMsg = String.format("Reminder: alert #%d assigned to %s is due in 4 hours", alert.getId(), officer);

            auditService.logAction("SYSTEM", "ALERT_REMINDER", logMsg);
            log.info(logMsg);
        }
    }

    public void setReminderHours(int reminderHours) {
        this.reminderHours = reminderHours;
    }
}
