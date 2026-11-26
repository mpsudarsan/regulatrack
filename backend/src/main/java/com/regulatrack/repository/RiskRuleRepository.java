package com.regulatrack.repository;

import com.regulatrack.entity.RiskRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for AML Risk Rules.
 */
@Repository
public interface RiskRuleRepository extends JpaRepository<RiskRule, Long> {
    Optional<RiskRule> findByRuleCode(String ruleCode);
    List<RiskRule> findByEnabledTrue();
    boolean existsByRuleCode(String ruleCode);
}
