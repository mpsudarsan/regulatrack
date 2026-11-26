package com.regulatrack.service;

import com.regulatrack.dto.RiskRuleRequest;
import com.regulatrack.dto.RiskRuleResponse;
import com.regulatrack.entity.RiskRule;
import com.regulatrack.exception.ResourceNotFoundException;
import com.regulatrack.repository.RiskRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing AML compliance risk rules, thresholds, and scoring points.
 */
@Service
public class RiskRuleService {

    private final RiskRuleRepository riskRuleRepository;
    private final AuditService auditService;

    public RiskRuleService(RiskRuleRepository riskRuleRepository, AuditService auditService) {
        this.riskRuleRepository = riskRuleRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<RiskRuleResponse> getAllRules() {
        return riskRuleRepository.findAll()
                .stream()
                .map(RiskRuleResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RiskRuleResponse getRuleById(Long id) {
        RiskRule rule = riskRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Risk rule not found with id: " + id));
        return new RiskRuleResponse(rule);
    }

    @Transactional
    public RiskRuleResponse updateRule(Long id, RiskRuleRequest request, String adminUsername) {
        RiskRule rule = riskRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Risk rule not found with id: " + id));

        rule.setThresholdValue(request.getThresholdValue());
        if (request.getSecondaryThreshold() != null) {
            rule.setSecondaryThreshold(request.getSecondaryThreshold());
        }
        rule.setPoints(request.getPoints());
        rule.setEnabled(request.isEnabled());
        rule.setUpdatedAt(LocalDateTime.now());

        RiskRule saved = riskRuleRepository.save(rule);

        auditService.logAction(
                adminUsername,
                "UPDATE_RULE",
                String.format("Updated rule %s: Threshold=%.1f, Points=%d, Enabled=%s",
                        saved.getRuleCode(), saved.getThresholdValue(), saved.getPoints(), saved.isEnabled())
        );

        return new RiskRuleResponse(saved);
    }
}
