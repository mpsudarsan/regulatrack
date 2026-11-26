package com.regulatrack;

import com.regulatrack.dto.AlertExtendRequest;
import com.regulatrack.entity.Alert;
import com.regulatrack.entity.Customer;
import com.regulatrack.entity.Transaction;
import com.regulatrack.entity.User;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.enums.RoleName;
import com.regulatrack.exception.BadRequestException;
import com.regulatrack.repository.AlertHistoryRepository;
import com.regulatrack.repository.AlertRepository;
import com.regulatrack.repository.UserRepository;
import com.regulatrack.scheduler.AlertExpiryScheduler;
import com.regulatrack.scheduler.AlertReminderScheduler;
import com.regulatrack.service.AlertService;
import com.regulatrack.service.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests covering alert assignment to officer with fewest open cases,
 * admin deadline extension rules, and reminder/expiry scheduler tasks.
 */
@ExtendWith(MockitoExtension.class)
public class AlertWorkflowTest {

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private AlertHistoryRepository alertHistoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AlertService alertService;

    private User officer1;
    private User officer2;
    private Customer sampleCust;
    private Transaction sampleTxn;

    @BeforeEach
    void setUp() {
        officer1 = new User("officer", "pass", "Officer One", "o1@bank.com", RoleName.ROLE_COMPLIANCE_OFFICER);
        officer1.setId(1L);

        officer2 = new User("officer2", "pass", "Officer Two", "o2@bank.com", RoleName.ROLE_COMPLIANCE_OFFICER);
        officer2.setId(2L);

        sampleCust = new Customer("Test Cust", "ACC-100", "cust@bank.com", "9999999999", "ABCDE1234F", null, BigDecimal.valueOf(50000));
        sampleTxn = new Transaction(sampleCust, BigDecimal.valueOf(300000), null, "Transfer", "branch");
        sampleTxn.setId(10L);
        sampleTxn.setFlagged(true);
        sampleTxn.setFlagReason("High value transaction");
    }

    @Test
    @DisplayName("Should assign alert to Compliance Officer with fewest OPEN alerts")
    void testAssignToOfficerWithFewestOpenAlerts() {
        when(userRepository.findByRoleAndEnabledTrue(RoleName.ROLE_COMPLIANCE_OFFICER))
                .thenReturn(Arrays.asList(officer1, officer2));

        // officer1 has 3 open alerts, officer2 has 1 open alert
        when(alertRepository.countByAssignedToAndStatus(officer1, AlertStatus.OPEN)).thenReturn(3L);
        when(alertRepository.countByAssignedToAndStatus(officer2, AlertStatus.OPEN)).thenReturn(1L);

        when(alertRepository.save(any(Alert.class))).thenAnswer(invocation -> {
            Alert saved = invocation.getArgument(0);
            saved.setId(101L);
            return saved;
        });

        Alert created = alertService.createAndAssignAlert(sampleTxn, sampleCust);

        assertNotNull(created);
        assertEquals(officer2, created.getAssignedTo());
        assertEquals(AlertStatus.OPEN, created.getStatus());
        assertFalse(created.isReminderSent());
        assertEquals(0, created.getExtensionCount());
        assertNotNull(created.getAssignedAt());
        verify(alertRepository, times(1)).save(any(Alert.class));
    }

    @Test
    @DisplayName("Admin extension succeeds for EXPIRED alert with 0 extensions")
    void testAdminExtensionSuccess() {
        Alert alert = new Alert(sampleTxn, sampleCust);
        alert.setId(50L);
        alert.setAssignedTo(officer1);
        alert.setStatus(AlertStatus.EXPIRED);
        alert.setExpiredAt(LocalDateTime.now().minusHours(2));
        alert.setExtensionCount(0);
        alert.setReminderSent(true);

        when(alertRepository.findById(50L)).thenReturn(Optional.of(alert));
        when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        AlertExtendRequest req = new AlertExtendRequest("Customer provided verified documentation");
        var response = alertService.extendAlert(50L, req, "admin");

        assertNotNull(response);
        assertEquals(AlertStatus.OPEN, alert.getStatus());
        assertEquals(1, alert.getExtensionCount());
        assertEquals("Customer provided verified documentation", alert.getExtensionReason());
        assertFalse(alert.isReminderSent());
        verify(auditService, times(1)).logAction(eq("admin"), eq("EXTEND_ALERT"), anyString());
    }

    @Test
    @DisplayName("Admin extension rejected when alert is not EXPIRED")
    void testAdminExtensionFailsIfNotExpired() {
        Alert alert = new Alert(sampleTxn, sampleCust);
        alert.setId(51L);
        alert.setAssignedTo(officer1);
        alert.setStatus(AlertStatus.OPEN);
        alert.setExtensionCount(0);

        when(alertRepository.findById(51L)).thenReturn(Optional.of(alert));

        AlertExtendRequest req = new AlertExtendRequest("Need more time");
        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                alertService.extendAlert(51L, req, "admin")
        );

        assertTrue(ex.getMessage().contains("Only EXPIRED alerts can be extended"));
    }

    @Test
    @DisplayName("Admin extension rejected if already extended once")
    void testAdminExtensionFailsIfAlreadyExtended() {
        Alert alert = new Alert(sampleTxn, sampleCust);
        alert.setId(52L);
        alert.setAssignedTo(officer1);
        alert.setStatus(AlertStatus.EXPIRED);
        alert.setExtensionCount(1); // Already extended once

        when(alertRepository.findById(52L)).thenReturn(Optional.of(alert));

        AlertExtendRequest req = new AlertExtendRequest("Second extension attempt");
        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                alertService.extendAlert(52L, req, "admin")
        );

        assertTrue(ex.getMessage().contains("cannot be extended again"));
    }

    @Test
    @DisplayName("AlertReminderScheduler marks reminderSent=true and logs audit")
    void testAlertReminderScheduler() {
        AlertReminderScheduler scheduler = new AlertReminderScheduler(alertRepository, auditService);
        ReflectionTestUtils.setField(scheduler, "reminderHours", 20);

        Alert alert = new Alert(sampleTxn, sampleCust);
        alert.setId(77L);
        alert.setAssignedTo(officer1);
        alert.setStatus(AlertStatus.OPEN);
        alert.setReminderSent(false);
        alert.setAssignedAt(LocalDateTime.now().minusHours(21));

        when(alertRepository.findByStatusAndReminderSentFalseAndAssignedAtBefore(eq(AlertStatus.OPEN), any(LocalDateTime.class)))
                .thenReturn(Collections.singletonList(alert));

        scheduler.processAlertReminders();

        assertTrue(alert.isReminderSent());
        verify(alertRepository, times(1)).save(alert);
        verify(auditService, times(1)).logAction(eq("SYSTEM"), eq("ALERT_REMINDER"), contains("due in 4 hours"));
    }

    @Test
    @DisplayName("AlertExpiryScheduler expires overdue unreviewed alerts")
    void testAlertExpiryScheduler() {
        AlertExpiryScheduler scheduler = new AlertExpiryScheduler(alertRepository, alertHistoryRepository, auditService);
        ReflectionTestUtils.setField(scheduler, "expireHours", 24);

        Alert alert = new Alert(sampleTxn, sampleCust);
        alert.setId(88L);
        alert.setAssignedTo(officer1);
        alert.setStatus(AlertStatus.OPEN);
        alert.setAssignedAt(LocalDateTime.now().minusHours(25));

        when(alertRepository.findByStatusInAndAssignedAtBefore(anyList(), any(LocalDateTime.class)))
                .thenReturn(Collections.singletonList(alert));

        scheduler.processAlertExpiries();

        assertEquals(AlertStatus.EXPIRED, alert.getStatus());
        assertNotNull(alert.getExpiredAt());
        verify(alertRepository, times(1)).save(alert);
        verify(auditService, times(1)).logAction(eq("SYSTEM"), eq("ALERT_EXPIRED"), contains("EXPIRED: not reviewed"));
    }

    @Test
    @DisplayName("Should accurately calculate statutory deadline based on configurable expire hours")
    void testCalculateDeadline() {
        LocalDateTime assignedAt = LocalDateTime.of(2026, 11, 26, 10, 0, 0);
        ReflectionTestUtils.setField(alertService, "expireHours", 24);

        LocalDateTime deadline = alertService.calculateDeadline(assignedAt);

        assertNotNull(deadline);
        assertEquals(LocalDateTime.of(2026, 11, 27, 10, 0, 0), deadline);
        assertEquals(24, java.time.Duration.between(assignedAt, deadline).toHours());

        assertNull(alertService.calculateDeadline(null));
    }
}
