package com.regulatrack.service;

import com.regulatrack.dto.ActiveAlertSummaryResponse;
import com.regulatrack.dto.AlertExtendRequest;
import com.regulatrack.dto.AlertHistoryResponse;
import com.regulatrack.dto.AlertResponse;
import com.regulatrack.dto.AlertReviewRequest;
import com.regulatrack.dto.OfficerAlertCountsResponse;
import com.regulatrack.entity.Alert;
import com.regulatrack.entity.AlertHistory;
import com.regulatrack.entity.Customer;
import com.regulatrack.entity.Transaction;
import com.regulatrack.entity.User;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.enums.RiskLevel;
import com.regulatrack.enums.RoleName;
import com.regulatrack.exception.BadRequestException;
import com.regulatrack.exception.ResourceNotFoundException;
import com.regulatrack.repository.AlertHistoryRepository;
import com.regulatrack.repository.AlertRepository;
import com.regulatrack.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service managing AML compliance alert assignment, reviews, deadline extensions,
 * and officer-scoped case queues.
 */
@Service
public class AlertService {

    @Value("${alert.expire.hours:24}")
    private int expireHours = 24;

    private final AlertRepository alertRepository;
    private final AlertHistoryRepository alertHistoryRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public AlertService(AlertRepository alertRepository,
                        AlertHistoryRepository alertHistoryRepository,
                        UserRepository userRepository,
                        AuditService auditService) {
        this.alertRepository = alertRepository;
        this.alertHistoryRepository = alertHistoryRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    /**
     * Retrieves all alerts (used by Admin and global monitoring).
     */
    @Transactional(readOnly = true)
    public Page<AlertResponse> getAlerts(AlertStatus status, Pageable pageable) {
        if (status != null) {
            return alertRepository.findByStatus(status, pageable).map(AlertResponse::new);
        }
        return alertRepository.findAll(pageable).map(AlertResponse::new);
    }

    /**
     * Retrieves alerts assigned to a specific Compliance Officer (officer-scoped queue).
     */
    @Transactional(readOnly = true)
    public Page<AlertResponse> getAlertsForOfficer(String username, AlertStatus status, Pageable pageable) {
        User officer = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        if (status != null) {
            return alertRepository.findByAssignedToAndStatus(officer, status, pageable).map(AlertResponse::new);
        }
        return alertRepository.findByAssignedTo(officer, pageable).map(AlertResponse::new);
    }

    @Transactional(readOnly = true)
    public AlertResponse getAlertById(Long id) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found with id: " + id));
        return new AlertResponse(alert);
    }

    @Transactional(readOnly = true)
    public List<AlertHistoryResponse> getAlertHistory(Long alertId) {
        if (!alertRepository.existsById(alertId)) {
            throw new ResourceNotFoundException("Alert not found with id: " + alertId);
        }
        return alertHistoryRepository.findByAlertIdOrderByChangedAtAsc(alertId)
                .stream()
                .map(AlertHistoryResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Creates an alert for a flagged transaction and assigns it to the Compliance Officer
     * who currently has the fewest OPEN alerts. Starts the 24-hour deadline timer.
     */
    @Transactional
    public Alert createAndAssignAlert(Transaction transaction, Customer customer) {
        Alert alert = new Alert(transaction, customer);
        alert.setStatus(AlertStatus.OPEN);
        alert.setAssignedAt(LocalDateTime.now());
        alert.setReminderSent(false);
        alert.setExtensionCount(0);

        // Find available compliance officers to assign using fewest OPEN count
        List<User> officers = userRepository.findByRoleAndEnabledTrue(RoleName.ROLE_COMPLIANCE_OFFICER);
        if (officers.isEmpty()) {
            officers = userRepository.findByRole(RoleName.ROLE_COMPLIANCE_OFFICER);
        }

        User selectedOfficer = null;
        long minCount = Long.MAX_VALUE;

        for (User officer : officers) {
            long openCount = alertRepository.countByAssignedToAndStatus(officer, AlertStatus.OPEN);
            if (openCount < minCount) {
                minCount = openCount;
                selectedOfficer = officer;
            }
        }

        if (selectedOfficer != null) {
            alert.setAssignedTo(selectedOfficer);
        }

        Alert savedAlert = alertRepository.save(alert);

        AlertHistory history = new AlertHistory(
                savedAlert,
                null,
                AlertStatus.OPEN,
                "Automated alert created and assigned: " + transaction.getFlagReason(),
                "SYSTEM"
        );
        alertHistoryRepository.save(history);

        String officerUser = selectedOfficer != null ? selectedOfficer.getUsername() : "unassigned";
        auditService.logAction(
                "SYSTEM",
                "ASSIGN_ALERT",
                String.format("Alert #%d assigned to Compliance Officer %s", savedAlert.getId(), officerUser)
        );

        return savedAlert;
    }

    /**
     * Reviews and updates alert status with compliance remarks.
     * Allowed: OPEN or UNDER_REVIEW or EXPIRED -> CLEARED or ESCALATED.
     * Only the automated scheduler can set EXPIRED.
     */
    @Transactional
    public AlertResponse reviewAlert(Long id, AlertReviewRequest request, String reviewedBy) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found with id: " + id));

        AlertStatus oldStatus = alert.getStatus();
        AlertStatus newStatus = request.getStatus();

        // Enforce role assignment: officer must review their own alert
        if (alert.getAssignedTo() != null && !alert.getAssignedTo().getUsername().equalsIgnoreCase(reviewedBy)) {
            // Check if reviewer is admin or another officer
            User reviewer = userRepository.findByUsername(reviewedBy).orElse(null);
            if (reviewer != null && reviewer.getRole() == RoleName.ROLE_COMPLIANCE_OFFICER) {
                throw new BadRequestException("You can only review alerts assigned to you (" + alert.getAssignedTo().getUsername() + ").");
            }
        }

        if (newStatus == AlertStatus.EXPIRED) {
            throw new BadRequestException("Only the automated background scheduler can mark an alert as EXPIRED.");
        }

        if (oldStatus == AlertStatus.CLEARED || oldStatus == AlertStatus.ESCALATED) {
            throw new BadRequestException("Alert #" + id + " is in a terminal state (" + oldStatus + ") and cannot be modified.");
        }

        if (!oldStatus.canTransitionTo(newStatus)) {
            throw new BadRequestException(String.format(
                    "Invalid alert status transition from %s to %s.", oldStatus, newStatus
            ));
        }

        alert.setStatus(newStatus);
        alert.setRemarks(request.getRemarks());
        alert.setReviewedBy(reviewedBy);
        alert.setReviewedAt(LocalDateTime.now());

        Alert saved = alertRepository.save(alert);

        AlertHistory history = new AlertHistory(
                saved,
                oldStatus,
                newStatus,
                request.getRemarks(),
                reviewedBy
        );
        alertHistoryRepository.save(history);

        auditService.logAction(
                reviewedBy,
                "REVIEW_ALERT",
                String.format("Alert #%d transitioned from %s to %s with remarks: %s",
                        id, oldStatus, newStatus, request.getRemarks())
        );

        return new AlertResponse(saved);
    }

    /**
     * Admin extension: Grants 1 more day (24 hours) for an EXPIRED alert.
     * Allowed only once per alert (extensionCount == 0 and status == EXPIRED).
     */
    @Transactional
    public AlertResponse extendAlert(Long id, AlertExtendRequest request, String adminUsername) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found with id: " + id));

        if (alert.getStatus() != AlertStatus.EXPIRED) {
            throw new BadRequestException(String.format(
                    "Alert #%d cannot be extended because its status is %s. Only EXPIRED alerts can be extended.",
                    id, alert.getStatus()
            ));
        }

        if (alert.getExtensionCount() > 0) {
            throw new BadRequestException("Alert #" + id + " has already received an extension and cannot be extended again.");
        }

        if (request == null || request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new BadRequestException("A valid extension reason is required.");
        }

        String reason = request.getReason().trim();
        AlertStatus oldStatus = alert.getStatus();

        // On success: status = OPEN, assignedAt = now (new 24-hr timer), reminderSent = false, extensionCount = 1
        alert.setStatus(AlertStatus.OPEN);
        alert.setAssignedAt(LocalDateTime.now());
        alert.setReminderSent(false);
        alert.setExtensionCount(1);
        alert.setExtensionReason(reason);
        // keep same assigned officer

        Alert saved = alertRepository.save(alert);

        AlertHistory history = new AlertHistory(
                saved,
                oldStatus,
                AlertStatus.OPEN,
                "Admin deadline extension granted: " + reason,
                adminUsername
        );
        alertHistoryRepository.save(history);

        String officerName = alert.getAssignedTo() != null ? alert.getAssignedTo().getUsername() : "unassigned";
        auditService.logAction(
                adminUsername,
                "EXTEND_ALERT",
                String.format("Admin %s extended alert #%d for %s by 24 hours. Reason: %s",
                        adminUsername, id, officerName, reason)
        );

        return new AlertResponse(saved);
    }

    /**
     * Calculates the statutory deadline for an alert given its assignment timestamp.
     */
    public LocalDateTime calculateDeadline(LocalDateTime assignedAt) {
        if (assignedAt == null) {
            return null;
        }
        return assignedAt.plusHours(expireHours);
    }

    /**
     * Returns KPI counts and active countdown alerts for the Compliance Officer dashboard:
     * My open, Expired, Cleared, and active alerts sorted by nearest deadline first.
     */
    @Transactional(readOnly = true)
    public OfficerAlertCountsResponse getOfficerDashboardCounts(String username) {
        User officer = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        long myOpen = alertRepository.countByAssignedToAndStatus(officer, AlertStatus.OPEN);
        long dueSoon = alertRepository.countByAssignedToAndStatusAndReminderSentTrue(officer, AlertStatus.OPEN);
        long expired = alertRepository.countByAssignedToAndStatus(officer, AlertStatus.EXPIRED);
        long escalated = alertRepository.countByAssignedToAndStatus(officer, AlertStatus.ESCALATED);
        long cleared = alertRepository.countByAssignedToAndStatus(officer, AlertStatus.CLEARED);

        OfficerAlertCountsResponse response = new OfficerAlertCountsResponse(myOpen, dueSoon, expired, escalated, cleared);
        response.setServerTime(LocalDateTime.now());

        // Fetch top 10 active alerts (OPEN and UNDER_REVIEW) sorted by earliest assignedAt (nearest deadline)
        List<Alert> activeAlerts = alertRepository.findTop10ByAssignedToAndStatusInOrderByAssignedAtAsc(
                officer, Arrays.asList(AlertStatus.OPEN, AlertStatus.UNDER_REVIEW)
        );

        List<ActiveAlertSummaryResponse> activeList = new ArrayList<>();
        for (Alert alert : activeAlerts) {
            String customerName = alert.getCustomer() != null ? alert.getCustomer().getName() : "Unknown Customer";
            BigDecimal amount = alert.getTransaction() != null ? alert.getTransaction().getAmount() : BigDecimal.ZERO;
            RiskLevel riskLevel = alert.getTransaction() != null ? alert.getTransaction().getRiskLevel() : RiskLevel.LOW;
            LocalDateTime deadline = calculateDeadline(alert.getAssignedAt());

            activeList.add(new ActiveAlertSummaryResponse(
                    alert.getId(),
                    customerName,
                    amount,
                    riskLevel,
                    alert.getAssignedAt(),
                    deadline
            ));
        }

        response.setMyActiveAlerts(activeList);
        return response;
    }

    /**
     * Returns a summary breakdown for Admin: officer name -> number of expired alerts.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getExpiredAlertsSummary() {
        List<Object[]> rows = alertRepository.countExpiredAlertsByOfficer();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> map = new HashMap<>();
            map.put("fullName", row[0] != null ? row[0] : "Unassigned");
            map.put("username", row[1] != null ? row[1] : "N/A");
            map.put("expiredCount", row[2]);
            result.add(map);
        }
        return result;
    }
}
