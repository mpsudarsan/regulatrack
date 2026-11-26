package com.regulatrack.repository;

import com.regulatrack.entity.Transaction;
import com.regulatrack.enums.RiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA Repository for Transaction entity operations and AML queries.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByCustomerId(Long customerId, Pageable pageable);

    Page<Transaction> findByRiskLevel(RiskLevel riskLevel, Pageable pageable);

    Page<Transaction> findByCreatedBy(String createdBy, Pageable pageable);

    List<Transaction> findByCustomerIdOrderByTransactionDateDesc(Long customerId);

    List<Transaction> findByCustomerIdAndTransactionDateBetween(Long customerId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT t FROM Transaction t WHERE t.flagged = true AND t.transactionDate >= :start AND t.transactionDate <= :end ORDER BY t.transactionDate DESC")
    List<Transaction> findFlaggedBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT t FROM Transaction t WHERE t.amount >= :minAmount AND t.transactionDate >= :start AND t.transactionDate <= :end ORDER BY t.transactionDate DESC")
    List<Transaction> findHighValueBetween(@Param("minAmount") BigDecimal minAmount, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT t FROM Transaction t WHERE " +
           "(:customerId IS NULL OR t.customer.id = :customerId) AND " +
           "(:riskLevel IS NULL OR t.riskLevel = :riskLevel) AND " +
           "(:startDate IS NULL OR t.transactionDate >= :startDate) AND " +
           "(:endDate IS NULL OR t.transactionDate <= :endDate)")
    Page<Transaction> findFiltered(
            @Param("customerId") Long customerId,
            @Param("riskLevel") RiskLevel riskLevel,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    long countByCreatedBy(String createdBy);

    long countByCreatedByAndFlaggedTrue(String createdBy);

    long countByFlaggedTrue();
}
