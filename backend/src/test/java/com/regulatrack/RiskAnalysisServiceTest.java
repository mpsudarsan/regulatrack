package com.regulatrack;

import com.regulatrack.entity.Customer;
import com.regulatrack.entity.RiskRule;
import com.regulatrack.entity.Transaction;
import com.regulatrack.enums.CustomerType;
import com.regulatrack.enums.RiskLevel;
import com.regulatrack.enums.TransactionType;
import com.regulatrack.repository.CustomerRepository;
import com.regulatrack.repository.RiskRuleRepository;
import com.regulatrack.repository.TransactionRepository;
import com.regulatrack.repository.WatchlistRepository;
import com.regulatrack.service.RiskAnalysisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RiskAnalysisService verifying all 6 AML compliance rules.
 */
@ExtendWith(MockitoExtension.class)
public class RiskAnalysisServiceTest {

    @Mock
    private RiskRuleRepository riskRuleRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private WatchlistRepository watchlistRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private RiskAnalysisService riskAnalysisService;

    private List<RiskRule> defaultRules;

    @BeforeEach
    void setUp() {
        defaultRules = new ArrayList<>();
        defaultRules.add(new RiskRule("RULE_DEVIATION", "Deviation", "Deviation", 5.0, 10.0, 40));
        defaultRules.add(new RiskRule("RULE_HIGH_VALUE", "High Value", "High Value", 1000000.0, null, 30));
        defaultRules.add(new RiskRule("RULE_STRUCTURING", "Structuring", "Structuring", 1000000.0, 900000.0, 40));
        defaultRules.add(new RiskRule("RULE_RAPID_ACTIVITY", "Rapid", "Rapid", 5.0, null, 20));
        defaultRules.add(new RiskRule("RULE_NEW_CUSTOMER", "New Customer", "New Customer", 100000.0, 7.0, 20));
        defaultRules.add(new RiskRule("RULE_WATCHLIST", "Watchlist", "Watchlist", 1.0, null, 50));

        lenient().when(riskRuleRepository.findByEnabledTrue()).thenReturn(defaultRules);
        lenient().when(customerRepository.save(any(Customer.class))).thenAnswer(i -> i.getArguments()[0]);
    }

    @Test
    @DisplayName("Rule 1: 10x Deviation - Flag Rs 2,00,000 against Rs 20,000 historical average")
    void test10xDeviationAnomalyFlagged() {
        Customer customer = new Customer("Vikram Sharma", "ACC-100201", "vikram@example.com",
                "+919876543210", "ABCDE1234F", CustomerType.INDIVIDUAL, new BigDecimal("20000.00"));
        customer.setCreatedAt(LocalDateTime.now().minusMonths(6));

        Transaction txn = new Transaction(customer, new BigDecimal("200000.00"), TransactionType.TRANSFER, "Offshore transfer", "branch");

        riskAnalysisService.evaluateTransaction(txn);

        assertTrue(txn.isFlagged(), "Transaction must be flagged");
        assertEquals(RiskLevel.MEDIUM, txn.getRiskLevel(), "Score 60 should be MEDIUM risk");
        assertEquals(60, txn.getRiskScore());
        assertTrue(txn.getFlagReason().contains("10.0x higher than customer average"), "Reason should mention 10.0x deviation");
    }

    @Test
    @DisplayName("Rule 1: 5x Deviation - Score +40 points")
    void test5xDeviationAnomalyFlagged() {
        Customer customer = new Customer("Vikram Sharma", "ACC-100201", "vikram@example.com",
                "+919876543210", "ABCDE1234F", CustomerType.INDIVIDUAL, new BigDecimal("20000.00"));
        customer.setCreatedAt(LocalDateTime.now().minusMonths(6));

        Transaction txn = new Transaction(customer, new BigDecimal("100000.00"), TransactionType.TRANSFER, "Transfer", "branch");

        riskAnalysisService.evaluateTransaction(txn);

        assertTrue(txn.isFlagged());
        assertEquals(40, txn.getRiskScore());
        assertEquals(RiskLevel.MEDIUM, txn.getRiskLevel());
    }

    @Test
    @DisplayName("Rule 1 Safe Skip: Customer with no history (0 average) does not throw divide by zero")
    void testCustomerWithNoHistoryHandledSafely() {
        Customer customer = new Customer("New User", "ACC-999999", "new@example.com",
                "+919876543210", "PQRST1234Z", CustomerType.INDIVIDUAL, BigDecimal.ZERO);
        customer.setCreatedAt(LocalDateTime.now().minusMonths(2));

        Transaction txn = new Transaction(customer, new BigDecimal("15000.00"), TransactionType.DEPOSIT, "First deposit", "branch");

        assertDoesNotThrow(() -> riskAnalysisService.evaluateTransaction(txn));
        assertFalse(txn.isFlagged());
        assertEquals(0, txn.getRiskScore());
        assertEquals(RiskLevel.LOW, txn.getRiskLevel());
    }

    @Test
    @DisplayName("Rule 2: High Value - Transaction >= Rs 10,00,000 adds +30 points")
    void testHighValueTransaction() {
        Customer customer = new Customer("Corporate", "ACC-800800", "corp@example.com",
                "+919876543210", "ABCDE9999C", CustomerType.BUSINESS, new BigDecimal("500000.00"));
        customer.setCreatedAt(LocalDateTime.now().minusYears(1));

        Transaction txn = new Transaction(customer, new BigDecimal("1500000.00"), TransactionType.TRANSFER, "Commercial settlement", "branch");

        riskAnalysisService.evaluateTransaction(txn);

        // 1.5M / 500k = 3.0x (< 5x deviation), High value = +30 pts -> Total: 30
        assertEquals(30, txn.getRiskScore());
        assertFalse(txn.isFlagged(), "30 points is LOW risk (< 40)");
        assertTrue(txn.getFlagReason().contains("High-value transaction"));
    }

    @Test
    @DisplayName("Rule 3: Structuring - 3 transactions near Rs 10L within 24h triggers +40 points")
    void testStructuringSmurfingDetection() {
        Customer customer = new Customer("Smurfing Suspect", "ACC-700700", "suspect@example.com",
                "+919876543210", "SMURF1234S", CustomerType.INDIVIDUAL, new BigDecimal("100000.00"));
        customer.setId(700L);
        customer.setCreatedAt(LocalDateTime.now().minusMonths(3));

        // 2 past transactions in last 24h with amounts 9,50,000 each
        Transaction t1 = new Transaction(customer, new BigDecimal("950000.00"), TransactionType.DEPOSIT, "Deposit 1", "branch");
        Transaction t2 = new Transaction(customer, new BigDecimal("980000.00"), TransactionType.DEPOSIT, "Deposit 2", "branch");
        when(transactionRepository.findByCustomerIdAndTransactionDateBetween(eq(700L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(t1, t2));

        // 3rd transaction also just below 10L: Rs 9,60,000
        Transaction currentTxn = new Transaction(customer, new BigDecimal("960000.00"), TransactionType.DEPOSIT, "Deposit 3", "branch");

        riskAnalysisService.evaluateTransaction(currentTxn);

        assertTrue(currentTxn.getRiskScore() >= 40);
        assertTrue(currentTxn.isFlagged());
        assertTrue(currentTxn.getFlagReason().contains("Potential structuring"));
    }

    @Test
    @DisplayName("Rule 4: Rapid Activity - More than 5 transactions in 1 hour adds +20 points")
    void testRapidActivityVelocity() {
        Customer customer = new Customer("Fast User", "ACC-600600", "fast@example.com",
                "+919876543210", "RAPID1234R", CustomerType.INDIVIDUAL, new BigDecimal("5000.00"));
        customer.setId(600L);
        customer.setCreatedAt(LocalDateTime.now().minusMonths(2));

        // 5 past transactions in the last hour
        List<Transaction> pastTxns = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            pastTxns.add(new Transaction(customer, new BigDecimal("1000.00"), TransactionType.TRANSFER, "Quick transfer", "branch"));
        }
        when(transactionRepository.findByCustomerIdAndTransactionDateBetween(eq(600L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(pastTxns);

        // 6th transaction
        Transaction currentTxn = new Transaction(customer, new BigDecimal("1000.00"), TransactionType.TRANSFER, "Quick transfer 6", "branch");

        riskAnalysisService.evaluateTransaction(currentTxn);

        assertEquals(20, currentTxn.getRiskScore());
        assertTrue(currentTxn.getFlagReason().contains("High transaction velocity"));
    }

    @Test
    @DisplayName("Rule 5: New Customer Risk - Account < 7 days old with > Rs 1,00,000 adds +20 points")
    void testNewCustomerRisk() {
        Customer customer = new Customer("Brand New", "ACC-500500", "new@example.com",
                "+919876543210", "NEWCU1234N", CustomerType.INDIVIDUAL, new BigDecimal("50000.00"));
        customer.setCreatedAt(LocalDateTime.now().minusDays(2)); // only 2 days old!

        Transaction txn = new Transaction(customer, new BigDecimal("120000.00"), TransactionType.DEPOSIT, "Large early deposit", "branch");

        riskAnalysisService.evaluateTransaction(txn);

        assertTrue(txn.getRiskScore() >= 20);
        assertTrue(txn.getFlagReason().contains("New account activity"));
    }

    @Test
    @DisplayName("Rule 6: Watchlist Match - Customer PAN in surveillance watchlist adds +50 points")
    void testWatchlistMatch() {
        Customer customer = new Customer("Watchlist Target", "ACC-400400", "target@example.com",
                "+919876543210", "XYZAB9012M", CustomerType.INDIVIDUAL, new BigDecimal("30000.00"));
        customer.setCreatedAt(LocalDateTime.now().minusMonths(5));

        when(watchlistRepository.existsByValue("XYZAB9012M")).thenReturn(true);

        Transaction txn = new Transaction(customer, new BigDecimal("25000.00"), TransactionType.DEPOSIT, "Routine deposit", "branch");

        riskAnalysisService.evaluateTransaction(txn);

        assertTrue(txn.isFlagged());
        assertEquals(50, txn.getRiskScore());
        assertEquals(RiskLevel.MEDIUM, txn.getRiskLevel());
        assertTrue(txn.getFlagReason().contains("surveillance watchlist"));
    }

    @Test
    @DisplayName("Normal Transaction - Within normal baseline -> LOW risk, not flagged")
    void testNormalTransactionNotFlagged() {
        Customer customer = new Customer("Ordinary Citizen", "ACC-300300", "citizen@example.com",
                "+919876543210", "NORML1234N", CustomerType.INDIVIDUAL, new BigDecimal("20000.00"));
        customer.setCreatedAt(LocalDateTime.now().minusMonths(6));

        Transaction txn = new Transaction(customer, new BigDecimal("18000.00"), TransactionType.DEPOSIT, "Monthly salary", "branch");

        riskAnalysisService.evaluateTransaction(txn);

        assertFalse(txn.isFlagged());
        assertEquals(0, txn.getRiskScore());
        assertEquals(RiskLevel.LOW, txn.getRiskLevel());
        assertTrue(txn.getFlagReason().contains("Normal transaction"));
    }
}
