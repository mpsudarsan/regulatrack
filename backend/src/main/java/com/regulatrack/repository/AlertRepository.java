package com.regulatrack.repository;

import com.regulatrack.entity.Alert;
import com.regulatrack.entity.User;
import com.regulatrack.enums.AlertStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Alert workflow management.
 */
@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    Page<Alert> findByStatus(AlertStatus status, Pageable pageable);
    Optional<Alert> findByTransactionId(Long transactionId);
    long countByStatus(AlertStatus status);

    // Queries scoped by assigned Compliance Officer
    Page<Alert> findByAssignedTo(User assignedTo, Pageable pageable);
    Page<Alert> findByAssignedToAndStatus(User assignedTo, AlertStatus status, Pageable pageable);

    long countByAssignedToAndStatus(User assignedTo, AlertStatus status);
    long countByAssignedToAndStatusAndReminderSentTrue(User assignedTo, AlertStatus status);

    // Active alerts for countdown table (nearest deadline first)
    List<Alert> findTop10ByAssignedToAndStatusInOrderByAssignedAtAsc(User assignedTo, List<AlertStatus> statuses);

    // Scheduler queries: reminder and expiry
    List<Alert> findByStatusAndReminderSentFalseAndAssignedAtBefore(AlertStatus status, LocalDateTime cutoff);
    List<Alert> findByStatusInAndAssignedAtBefore(List<AlertStatus> statuses, LocalDateTime cutoff);

    // Admin expired alerts breakdown query
    @Query("SELECT a.assignedTo.fullName, a.assignedTo.username, COUNT(a) FROM Alert a WHERE a.status = com.regulatrack.enums.AlertStatus.EXPIRED GROUP BY a.assignedTo.fullName, a.assignedTo.username")
    List<Object[]> countExpiredAlertsByOfficer();
}
