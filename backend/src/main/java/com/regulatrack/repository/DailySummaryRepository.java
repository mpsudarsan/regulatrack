package com.regulatrack.repository;

import com.regulatrack.entity.DailySummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for daily compliance audit snapshots.
 */
@Repository
public interface DailySummaryRepository extends JpaRepository<DailySummary, Long> {
    Optional<DailySummary> findBySummaryDate(LocalDate summaryDate);
    boolean existsBySummaryDate(LocalDate summaryDate);
    List<DailySummary> findTop30ByOrderBySummaryDateDesc();
    Optional<DailySummary> findTopByOrderBySummaryDateDesc();
}
