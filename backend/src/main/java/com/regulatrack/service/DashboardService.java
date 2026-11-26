package com.regulatrack.service;

import com.regulatrack.dto.DashboardResponse;
import com.regulatrack.entity.User;
import com.regulatrack.enums.AlertStatus;
import com.regulatrack.enums.RoleName;
import com.regulatrack.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service aggregating role-specific dashboard metrics and operational KPIs.
 */
@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final AlertRepository alertRepository;
    private final RiskRuleRepository riskRuleRepository;
    private final WatchlistRepository watchlistRepository;
    private final ReportRepository reportRepository;
    private final AuditService auditService;

    public DashboardService(UserRepository userRepository,
                            CustomerRepository customerRepository,
                            TransactionRepository transactionRepository,
                            AlertRepository alertRepository,
                            RiskRuleRepository riskRuleRepository,
                            WatchlistRepository watchlistRepository,
                            ReportRepository reportRepository,
                            AuditService auditService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.riskRuleRepository = riskRuleRepository;
        this.watchlistRepository = watchlistRepository;
        this.reportRepository = reportRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardMetrics(String username, String roleName) {
        DashboardResponse response = new DashboardResponse();
        response.setRole(roleName);

        if ("ROLE_ADMIN".equals(roleName)) {
            response.setTotalUsers(userRepository.count());
            response.setActiveUsers(userRepository.countByEnabledTrue());
            response.setTotalRules(riskRuleRepository.count());
            response.setWatchlistEntries(watchlistRepository.count());
            response.setRecentAuditLogs(auditService.getRecentLogs());
        } else if ("ROLE_BRANCH_OFFICER".equals(roleName)) {
            response.setMyTransactions(transactionRepository.countByCreatedBy(username));
            response.setMyFlaggedTransactions(transactionRepository.countByCreatedByAndFlaggedTrue(username));
            response.setTotalCustomers(customerRepository.count());
        } else if ("ROLE_COMPLIANCE_OFFICER".equals(roleName)) {
            response.setOpenAlerts(alertRepository.countByStatus(AlertStatus.OPEN));
            response.setUnderReviewAlerts(alertRepository.countByStatus(AlertStatus.UNDER_REVIEW));
            response.setEscalatedAlerts(alertRepository.countByStatus(AlertStatus.ESCALATED));
            response.setClearedAlerts(alertRepository.countByStatus(AlertStatus.CLEARED));
            response.setTotalReportsGenerated(reportRepository.count());
        }

        return response;
    }
}
