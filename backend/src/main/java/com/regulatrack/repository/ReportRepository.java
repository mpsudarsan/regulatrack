package com.regulatrack.repository;

import com.regulatrack.entity.Report;
import com.regulatrack.enums.ReportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository for Regulatory Report records.
 */
@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    Page<Report> findAllByOrderByGeneratedAtDesc(Pageable pageable);
    long countByReportType(ReportType reportType);
}
