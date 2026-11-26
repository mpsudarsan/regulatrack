package com.regulatrack.service;

import com.regulatrack.entity.Customer;
import com.regulatrack.entity.RiskRule;
import com.regulatrack.entity.Transaction;
import com.regulatrack.entity.Watchlist;
import com.regulatrack.enums.RiskLevel;
import com.regulatrack.repository.CustomerRepository;
import com.regulatrack.repository.RiskRuleRepository;
import com.regulatrack.repository.TransactionRepository;
import com.regulatrack.repository.WatchlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Core AML Risk Analysis Engine (Rule-based, no ML).
 * Evaluates each incoming transaction against 6 regulatory risk rules,
 * computes an integer risk score (0-100), determines risk level,
 * and compiles human-readable explanation reasons.
 */
@Service
public class RiskAnalysisService {

    private final RiskRuleRepository riskRuleRepository;
    private final TransactionRepository transactionRepository;
    private final WatchlistRepository watchlistRepository;
    private final CustomerRepository customerRepository;

    public RiskAnalysisService(RiskRuleRepository riskRuleRepository,
                               TransactionRepository transactionRepository,
                               WatchlistRepository watchlistRepository,
                               CustomerRepository customerRepository) {
        this.riskRuleRepository = riskRuleRepository;
        this.transactionRepository = transactionRepository;
        this.watchlistRepository = watchlistRepository;
        this.customerRepository = customerRepository;
    }

    /**
     * Evaluates a transaction against all active compliance rules,
     * assigns risk points, determines risk level, and updates customer profile.
     */
    @Transactional
    public void evaluateTransaction(Transaction transaction) {
        Customer customer = transaction.getCustomer();
        List<String> reasons = new ArrayList<>();
        int totalScore = 0;

        // Fetch enabled rules configuration from DB
        Map<String, RiskRule> rulesMap = riskRuleRepository.findByEnabledTrue()
                .stream()
                .collect(Collectors.toMap(RiskRule::getRuleCode, r -> r, (r1, r2) -> r1));

        // Rule 1: Deviation from historical behaviour (5x or 10x higher)
        totalScore += evaluateRule1Deviation(transaction, customer, rulesMap.get("RULE_DEVIATION"), reasons);

        // Rule 2: High-value transaction (>= Rs 10,00,000)
        totalScore += evaluateRule2HighValue(transaction, rulesMap.get("RULE_HIGH_VALUE"), reasons);

        // Rule 3: Structuring / Smurfing (>= 3 transactions just below 10L within 24 hours)
        totalScore += evaluateRule3Structuring(transaction, customer, rulesMap.get("RULE_STRUCTURING"), reasons);

        // Rule 4: Rapid activity (> 5 transactions within 1 hour)
        totalScore += evaluateRule4RapidActivity(customer, rulesMap.get("RULE_RAPID_ACTIVITY"), reasons);

        // Rule 5: New customer risk (Account < 7 days old and amount > Rs 1,00,000)
        totalScore += evaluateRule5NewCustomer(transaction, customer, rulesMap.get("RULE_NEW_CUSTOMER"), reasons);

        // Rule 6: Watchlist match (PAN or Account Number in watchlist)
        totalScore += evaluateRule6Watchlist(customer, rulesMap.get("RULE_WATCHLIST"), reasons);

        // Score is capped at 100
        int finalScore = Math.min(100, totalScore);
        transaction.setRiskScore(finalScore);

        // Determine Risk Level: LOW (< 40), MEDIUM (40 - 69), HIGH (>= 70)
        RiskLevel level;
        boolean flagged;
        if (finalScore >= 70) {
            level = RiskLevel.HIGH;
            flagged = true;
        } else if (finalScore >= 40) {
            level = RiskLevel.MEDIUM;
            flagged = true;
        } else {
            level = RiskLevel.LOW;
            flagged = false;
        }

        transaction.setRiskLevel(level);
        transaction.setFlagged(flagged);

        if (reasons.isEmpty()) {
            transaction.setFlagReason("Normal transaction within acceptable regulatory thresholds.");
        } else {
            transaction.setFlagReason(String.join("; ", reasons));
        }

        // Update customer baseline and risk rating after transaction
        updateCustomerMetrics(customer, transaction.getAmount(), level);
    }

    /**
     * Rule 1: Compares transaction amount with customer's historical average.
     * >= 10x average -> +60 points
     * >= 5x average  -> +40 points
     * If customer has no prior history, safely skips without division by zero.
     */
    private int evaluateRule1Deviation(Transaction txn, Customer customer, RiskRule rule, List<String> reasons) {
        if (rule != null && !rule.isEnabled()) return 0;

        BigDecimal historicalAvg = customer.getAverageMonthlyTransaction();
        if (historicalAvg == null || historicalAvg.compareTo(BigDecimal.ZERO) <= 0) {
            return 0; // Skip safely for first-time / zero-history customers
        }

        double multiplier10x = (rule != null && rule.getSecondaryThreshold() != null) ? rule.getSecondaryThreshold() : 10.0;
        double multiplier5x = (rule != null && rule.getThresholdValue() != null) ? rule.getThresholdValue() : 5.0;
        int points10x = 60;
        int points5x = (rule != null) ? rule.getPoints() : 40;

        BigDecimal ratio = txn.getAmount().divide(historicalAvg, 2, RoundingMode.HALF_UP);
        double ratioValue = ratio.doubleValue();

        if (ratioValue >= multiplier10x) {
            reasons.add(String.format("Amount is %.1fx higher than customer average (Rs %,.2f)", ratioValue, historicalAvg));
            return points10x;
        } else if (ratioValue >= multiplier5x) {
            reasons.add(String.format("Amount is %.1fx higher than customer average (Rs %,.2f)", ratioValue, historicalAvg));
            return points5x;
        }
        return 0;
    }

    /**
     * Rule 2: High-value transaction threshold (>= Rs 10,00,000) -> +30 points.
     */
    private int evaluateRule2HighValue(Transaction txn, RiskRule rule, List<String> reasons) {
        if (rule != null && !rule.isEnabled()) return 0;

        double threshold = (rule != null && rule.getThresholdValue() != null) ? rule.getThresholdValue() : 1000000.0;
        int points = (rule != null) ? rule.getPoints() : 30;

        if (txn.getAmount().compareTo(BigDecimal.valueOf(threshold)) >= 0) {
            reasons.add(String.format("High-value transaction exceeding reporting threshold (>= Rs %,.2f)", threshold));
            return points;
        }
        return 0;
    }

    /**
     * Rule 3: Structuring / Smurfing detection:
     * 3 or more transactions by the same customer in 24 hours between Rs 9,00,000 and Rs 9,99,999 -> +40 points.
     */
    private int evaluateRule3Structuring(Transaction txn, Customer customer, RiskRule rule, List<String> reasons) {
        if (rule != null && !rule.isEnabled()) return 0;

        double minRange = (rule != null && rule.getSecondaryThreshold() != null) ? rule.getSecondaryThreshold() : 900000.0;
        double maxRange = (rule != null && rule.getThresholdValue() != null) ? rule.getThresholdValue() : 1000000.0;
        int points = (rule != null) ? rule.getPoints() : 40;

        // Check if current transaction is in the structuring window
        boolean currentInRange = txn.getAmount().compareTo(BigDecimal.valueOf(minRange)) >= 0 &&
                                 txn.getAmount().compareTo(BigDecimal.valueOf(maxRange)) < 0;

        LocalDateTime windowStart = LocalDateTime.now().minusHours(24);
        List<Transaction> pastTxns = transactionRepository.findByCustomerIdAndTransactionDateBetween(
                customer.getId(), windowStart, LocalDateTime.now()
        );

        long count = pastTxns.stream()
                .filter(t -> t.getAmount().compareTo(BigDecimal.valueOf(minRange)) >= 0 &&
                             t.getAmount().compareTo(BigDecimal.valueOf(maxRange)) < 0)
                .count();

        if (currentInRange) {
            count++;
        }

        if (count >= 3) {
            reasons.add(String.format("Potential structuring: %d transactions just below Rs 10,00,000 limit within 24 hours", count));
            return points;
        }
        return 0;
    }

    /**
     * Rule 4: Rapid activity: more than 5 transactions by the same customer within 1 hour -> +20 points.
     */
    private int evaluateRule4RapidActivity(Customer customer, RiskRule rule, List<String> reasons) {
        if (rule != null && !rule.isEnabled()) return 0;

        double threshold = (rule != null && rule.getThresholdValue() != null) ? rule.getThresholdValue() : 5.0;
        int points = (rule != null) ? rule.getPoints() : 20;

        LocalDateTime windowStart = LocalDateTime.now().minusHours(1);
        List<Transaction> pastTxns = transactionRepository.findByCustomerIdAndTransactionDateBetween(
                customer.getId(), windowStart, LocalDateTime.now()
        );

        int totalTxnCount = pastTxns.size() + 1; // including current

        if (totalTxnCount > (int) threshold) {
            reasons.add(String.format("High transaction velocity: %d transactions in the last hour", totalTxnCount));
            return points;
        }
        return 0;
    }

    /**
     * Rule 5: New customer risk: Account created < 7 days ago and transaction > Rs 1,00,000 -> +20 points.
     */
    private int evaluateRule5NewCustomer(Transaction txn, Customer customer, RiskRule rule, List<String> reasons) {
        if (rule != null && !rule.isEnabled()) return 0;

        double maxDays = (rule != null && rule.getSecondaryThreshold() != null) ? rule.getSecondaryThreshold() : 7.0;
        double amountThreshold = (rule != null && rule.getThresholdValue() != null) ? rule.getThresholdValue() : 100000.0;
        int points = (rule != null) ? rule.getPoints() : 20;

        LocalDateTime cutoff = LocalDateTime.now().minusDays((long) maxDays);

        if (customer.getCreatedAt() != null && customer.getCreatedAt().isAfter(cutoff)) {
            if (txn.getAmount().compareTo(BigDecimal.valueOf(amountThreshold)) > 0) {
                reasons.add(String.format("New account activity: large transaction (> Rs %,.2f) on account created less than 7 days ago", amountThreshold));
                return points;
            }
        }
        return 0;
    }

    /**
     * Rule 6: Watchlist match: Customer PAN or Account Number exists on high-scrutiny watchlist -> +50 points.
     */
    private int evaluateRule6Watchlist(Customer customer, RiskRule rule, List<String> reasons) {
        if (rule != null && !rule.isEnabled()) return 0;

        int points = (rule != null) ? rule.getPoints() : 50;

        boolean panMatch = customer.getPanNumber() != null && watchlistRepository.existsByValue(customer.getPanNumber().toUpperCase());
        boolean accountMatch = customer.getAccountNumber() != null && watchlistRepository.existsByValue(customer.getAccountNumber());

        if (panMatch || accountMatch) {
            String matchedOn = panMatch ? "PAN (" + customer.getPanNumber() + ")" : "Account (" + customer.getAccountNumber() + ")";
            reasons.add(String.format("Critical: Customer %s is on the regulatory surveillance watchlist", matchedOn));
            return points;
        }
        return 0;
    }

    /**
     * Updates customer rolling historical average and escalates risk rating if flagged.
     */
    private void updateCustomerMetrics(Customer customer, BigDecimal newAmount, RiskLevel txnRiskLevel) {
        BigDecimal currentAvg = customer.getAverageMonthlyTransaction();
        if (currentAvg == null || currentAvg.compareTo(BigDecimal.ZERO) == 0) {
            customer.setAverageMonthlyTransaction(newAmount);
        } else {
            // Weighted smoothing towards new transaction: (oldAvg * 0.8) + (newAmount * 0.2)
            BigDecimal smoothed = currentAvg.multiply(new BigDecimal("0.8"))
                    .add(newAmount.multiply(new BigDecimal("0.2")))
                    .setScale(2, RoundingMode.HALF_UP);
            customer.setAverageMonthlyTransaction(smoothed);
        }

        // Elevate customer risk rating if transaction was HIGH
        if (txnRiskLevel == RiskLevel.HIGH) {
            customer.setRiskRating(RiskLevel.HIGH);
        } else if (txnRiskLevel == RiskLevel.MEDIUM && customer.getRiskRating() == RiskLevel.LOW) {
            customer.setRiskRating(RiskLevel.MEDIUM);
        }

        customerRepository.save(customer);
    }
}
