package com.regulatrack.config;

import com.regulatrack.entity.*;
import com.regulatrack.enums.*;
import com.regulatrack.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Database seed initializer (CommandLineRunner).
 * Seeds default administrative, branch officer, and compliance users,
 * 6 AML risk rules, sample watchlist entries, and 5 KYC customer profiles
 * with historical transaction baselines for immediate demonstration.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final RiskRuleRepository riskRuleRepository;
    private final WatchlistRepository watchlistRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final AlertRepository alertRepository;
    private final AlertHistoryRepository alertHistoryRepository;
    private final DailySummaryRepository dailySummaryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      RiskRuleRepository riskRuleRepository,
                      WatchlistRepository watchlistRepository,
                      CustomerRepository customerRepository,
                      TransactionRepository transactionRepository,
                      AlertRepository alertRepository,
                      AlertHistoryRepository alertHistoryRepository,
                      DailySummaryRepository dailySummaryRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.riskRuleRepository = riskRuleRepository;
        this.watchlistRepository = watchlistRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.alertHistoryRepository = alertHistoryRepository;
        this.dailySummaryRepository = dailySummaryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        log.info("Checking RegulaTrack seed data initialization...");

        seedUsers();
        seedRiskRules();
        seedWatchlist();
        seedCustomersAndTransactions();
        seedDemoAlerts();
        seedDailySummaries();

        log.info("RegulaTrack database seeding complete.");
    }

    /**
     * Seeds or resets default platform users: admin, branch, and officer.
     * Cleans up any deprecated 'analyst' account and ensures the three active users exist.
     */
    private void seedUsers() {
        log.info("Synchronizing platform users (admin, branch, officer)...");

        // 1. Remove legacy 'analyst' account if present in database
        userRepository.findByUsername("analyst").ifPresent(legacyUser -> {
            log.info("Removing legacy 'analyst' account to migrate to 'branch' (ROLE_BRANCH_OFFICER)...");
            userRepository.delete(legacyUser);
        });

        // 2. Admin User (admin / admin123)
        userRepository.findByUsername("admin").ifPresentOrElse(
                admin -> {
                    admin.setPassword(passwordEncoder.encode("admin123"));
                    admin.setRole(RoleName.ROLE_ADMIN);
                    admin.setEnabled(true);
                    userRepository.save(admin);
                },
                () -> {
                    User admin = new User(
                            "admin",
                            passwordEncoder.encode("admin123"),
                            "Chief System Administrator",
                            "admin@regulatrack.internal",
                            RoleName.ROLE_ADMIN
                    );
                    userRepository.save(admin);
                }
        );

        // 3. Branch Officer User (branch / branch123)
        userRepository.findByUsername("branch").ifPresentOrElse(
                branch -> {
                    branch.setPassword(passwordEncoder.encode("branch123"));
                    branch.setRole(RoleName.ROLE_BRANCH_OFFICER);
                    branch.setEnabled(true);
                    userRepository.save(branch);
                },
                () -> {
                    User branch = new User(
                            "branch",
                            passwordEncoder.encode("branch123"),
                            "Ramesh Patel",
                            "branch@regulatrack.internal",
                            RoleName.ROLE_BRANCH_OFFICER
                    );
                    userRepository.save(branch);
                }
        );

        // 4. Compliance Officer 1 (officer / officer123)
        userRepository.findByUsername("officer").ifPresentOrElse(
                officer -> {
                    officer.setPassword(passwordEncoder.encode("officer123"));
                    officer.setRole(RoleName.ROLE_COMPLIANCE_OFFICER);
                    officer.setEnabled(true);
                    userRepository.save(officer);
                },
                () -> {
                    User officer = new User(
                            "officer",
                            passwordEncoder.encode("officer123"),
                            "Sunita Rao",
                            "officer@regulatrack.internal",
                            RoleName.ROLE_COMPLIANCE_OFFICER
                    );
                    userRepository.save(officer);
                }
        );

        // 5. Compliance Officer 2 (officer2 / officer123)
        userRepository.findByUsername("officer2").ifPresentOrElse(
                officer2 -> {
                    officer2.setPassword(passwordEncoder.encode("officer123"));
                    officer2.setRole(RoleName.ROLE_COMPLIANCE_OFFICER);
                    officer2.setEnabled(true);
                    userRepository.save(officer2);
                },
                () -> {
                    User officer2 = new User(
                            "officer2",
                            passwordEncoder.encode("officer123"),
                            "Amitabh Sen",
                            "officer2@regulatrack.internal",
                            RoleName.ROLE_COMPLIANCE_OFFICER
                    );
                    userRepository.save(officer2);
                }
        );

        log.info("Platform users verified: admin/admin123, branch/branch123, officer/officer123, officer2/officer123");
    }

    private void seedRiskRules() {
        if (riskRuleRepository.count() == 0) {
            log.info("Seeding default AML risk analysis rules...");

            RiskRule r1 = new RiskRule(
                    "RULE_DEVIATION",
                    "Deviation from Historical Average",
                    "Flags transactions exceeding customer historical average by 5x (+40 pts) or 10x (+60 pts)",
                    5.0,
                    10.0,
                    40
            );

            RiskRule r2 = new RiskRule(
                    "RULE_HIGH_VALUE",
                    "High-Value Transaction Threshold",
                    "Flags single transactions reaching or exceeding Rs 10,00,000 statutory reporting threshold (+30 pts)",
                    1000000.0,
                    null,
                    30
            );

            RiskRule r3 = new RiskRule(
                    "RULE_STRUCTURING",
                    "Structuring / Smurfing",
                    "Flags 3 or more transactions within 24 hours between Rs 9,00,000 and Rs 9,99,999 to evade reporting (+40 pts)",
                    1000000.0,
                    900000.0,
                    40
            );

            RiskRule r4 = new RiskRule(
                    "RULE_RAPID_ACTIVITY",
                    "Rapid Activity Velocity",
                    "Flags more than 5 transactions by the same customer within a 1-hour window (+20 pts)",
                    5.0,
                    null,
                    20
            );

            RiskRule r5 = new RiskRule(
                    "RULE_NEW_CUSTOMER",
                    "New Customer Risk",
                    "Flags transactions exceeding Rs 1,00,000 on accounts created less than 7 days ago (+20 pts)",
                    100000.0,
                    7.0,
                    20
            );

            RiskRule r6 = new RiskRule(
                    "RULE_WATCHLIST",
                    "Watchlist Match",
                    "Flags customer account or PAN matching the administrative surveillance watchlist (+50 pts)",
                    1.0,
                    null,
                    50
            );

            riskRuleRepository.save(r1);
            riskRuleRepository.save(r2);
            riskRuleRepository.save(r3);
            riskRuleRepository.save(r4);
            riskRuleRepository.save(r5);
            riskRuleRepository.save(r6);
        }
    }

    private void seedWatchlist() {
        if (watchlistRepository.count() == 0) {
            log.info("Seeding surveillance watchlist entries...");

            Watchlist w1 = new Watchlist(
                    WatchlistType.PAN,
                    "XYZAB9012M",
                    "Suspected director of designated high-risk corporate shell entities",
                    "admin"
            );

            Watchlist w2 = new Watchlist(
                    WatchlistType.ACCOUNT_NUMBER,
                    "ACC-999888",
                    "Account flagged by financial intelligence unit for suspicious wire diversions",
                    "admin"
            );

            watchlistRepository.save(w1);
            watchlistRepository.save(w2);
        }
    }

    private void seedCustomersAndTransactions() {
        if (customerRepository.count() == 0) {
            log.info("Seeding sample customers with baseline transaction history...");

            // Customer 1: Vikram Sharma - Perfect for the Rs 2,00,000 vs Rs 20,000 demo (10x higher!)
            Customer c1 = new Customer(
                    "Vikram Sharma",
                    "ACC-100201",
                    "vikram.sharma@example.com",
                    "+91 9876543210",
                    "ABCDE1234F",
                    CustomerType.INDIVIDUAL,
                    new BigDecimal("20000.00")
            );
            c1.setCreatedAt(LocalDateTime.now().minusMonths(6));
            customerRepository.save(c1);

            // Seed past normal transactions for Vikram
            createHistoricalTxn(c1, new BigDecimal("18500.00"), TransactionType.DEPOSIT, "Monthly salary credit", 15);
            createHistoricalTxn(c1, new BigDecimal("21200.00"), TransactionType.TRANSFER, "Utility and rent payment", 10);
            createHistoricalTxn(c1, new BigDecimal("20300.00"), TransactionType.WITHDRAWAL, "Personal retail expense", 5);

            // Customer 2: Priya Sundaram
            Customer c2 = new Customer(
                    "Priya Sundaram",
                    "ACC-100202",
                    "priya.sundaram@example.com",
                    "+91 9845012345",
                    "BKFPS8821K",
                    CustomerType.INDIVIDUAL,
                    new BigDecimal("35000.00")
            );
            c2.setCreatedAt(LocalDateTime.now().minusMonths(4));
            customerRepository.save(c2);
            createHistoricalTxn(c2, new BigDecimal("34000.00"), TransactionType.DEPOSIT, "Consulting fee deposit", 20);

            // Customer 3: Apex Global Logistics Pvt Ltd
            Customer c3 = new Customer(
                    "Apex Global Logistics Pvt Ltd",
                    "ACC-900301",
                    "accounts@apexlogistics.in",
                    "+91 22 40012345",
                    "AABCA5541L",
                    CustomerType.BUSINESS,
                    new BigDecimal("250000.00")
            );
            c3.setCreatedAt(LocalDateTime.now().minusYears(1));
            customerRepository.save(c3);
            createHistoricalTxn(c3, new BigDecimal("245000.00"), TransactionType.TRANSFER, "Freight vendor settlement", 12);

            // Customer 4: Rajesh Khanna
            Customer c4 = new Customer(
                    "Rajesh Khanna",
                    "ACC-100204",
                    "rajesh.khanna@example.com",
                    "+91 9711234567",
                    "CDEFG5678H",
                    CustomerType.INDIVIDUAL,
                    new BigDecimal("15000.00")
            );
            c4.setCreatedAt(LocalDateTime.now().minusMonths(3));
            customerRepository.save(c4);
            createHistoricalTxn(c4, new BigDecimal("14800.00"), TransactionType.DEPOSIT, "Retail business proceeds", 8);

            // Customer 5: Ananya Deshmukh (Matches Watchlist PAN XYZAB9012M)
            Customer c5 = new Customer(
                    "Ananya Deshmukh",
                    "ACC-100205",
                    "ananya.d@example.com",
                    "+91 9920123456",
                    "XYZAB9012M",
                    CustomerType.INDIVIDUAL,
                    new BigDecimal("50000.00")
            );
            c5.setCreatedAt(LocalDateTime.now().minusMonths(2));
            customerRepository.save(c5);
            createHistoricalTxn(c5, new BigDecimal("49000.00"), TransactionType.DEPOSIT, "General deposit", 14);
        }
    }

    private void createHistoricalTxn(Customer customer, BigDecimal amount, TransactionType type, String desc, int daysAgo) {
        Transaction t = new Transaction(customer, amount, type, desc, "system_seed");
        t.setTransactionDate(LocalDateTime.now().minusDays(daysAgo));
        t.setRiskScore(15);
        t.setRiskLevel(RiskLevel.LOW);
        t.setFlagged(false);
        t.setFlagReason("Normal transaction within acceptable regulatory thresholds.");
        transactionRepository.save(t);
    }

    /**
     * Seeds an alert already in EXPIRED status assigned to 'officer' (with extensionCount = 0),
     * enabling the Admin deadline extension feature ("Give 1 more day") to be demonstrated immediately.
     */
    /**
     * Seeds demo alerts for Compliance Officer to demonstrate all countdown states:
     * - Alert with < 4h left (RED)
     * - Alert with 4-8h left (ORANGE)
     * - Alert with > 8h left (GREEN)
     * - Alert in EXPIRED status (DARK RED) for Admin extension demo
     */
    private void seedDemoAlerts() {
        if (alertRepository.countByStatus(AlertStatus.EXPIRED) == 0) {
            log.info("Seeding sample alerts for countdown and Admin extension demonstrations...");

            User officer = userRepository.findByUsername("officer").orElse(null);
            if (officer == null) return;

            // 1. EXPIRED Alert (Vikram Sharma) - For Admin extension demonstration
            Customer c1 = customerRepository.findByAccountNumber("ACC-100201").orElse(null);
            if (c1 != null) {
                Transaction overdueTxn = new Transaction(
                        c1,
                        new BigDecimal("250000.00"),
                        TransactionType.TRANSFER,
                        "Unverified offshore remittance",
                        "branch"
                );
                overdueTxn.setTransactionDate(LocalDateTime.now().minusDays(2));
                overdueTxn.setRiskScore(80);
                overdueTxn.setRiskLevel(RiskLevel.HIGH);
                overdueTxn.setFlagged(true);
                overdueTxn.setFlagReason("Anomaly: Amount is 12.5x higher than customer average (Rs 20,000.00)");
                Transaction savedTxn = transactionRepository.save(overdueTxn);

                Alert expiredAlert = new Alert(savedTxn, c1);
                expiredAlert.setStatus(AlertStatus.EXPIRED);
                expiredAlert.setAssignedTo(officer);
                expiredAlert.setAssignedAt(LocalDateTime.now().minusHours(28));
                expiredAlert.setExpiredAt(LocalDateTime.now().minusHours(4));
                expiredAlert.setReminderSent(true);
                expiredAlert.setExtensionCount(0);
                expiredAlert.setExtensionReason(null);
                Alert savedAlert = alertRepository.save(expiredAlert);

                AlertHistory h1 = new AlertHistory(
                        savedAlert,
                        null,
                        AlertStatus.OPEN,
                        "Automated alert created and assigned to " + officer.getUsername(),
                        "SYSTEM"
                );
                AlertHistory h2 = new AlertHistory(
                        savedAlert,
                        AlertStatus.OPEN,
                        AlertStatus.EXPIRED,
                        "Automated deadline expiration: not reviewed within 24 hours",
                        "SYSTEM"
                );
                alertHistoryRepository.save(h1);
                alertHistoryRepository.save(h2);

                log.info("Seeded EXPIRED alert #{} assigned to {}", savedAlert.getId(), officer.getUsername());
            }

            // 2. Alert with < 4h left (Due Soon - RED)
            Customer c2 = customerRepository.findByAccountNumber("ACC-100202").orElse(null);
            if (c2 != null) {
                Transaction t2 = new Transaction(
                        c2,
                        new BigDecimal("340000.00"),
                        TransactionType.TRANSFER,
                        "International business wire transfer",
                        "branch"
                );
                t2.setTransactionDate(LocalDateTime.now().minusHours(22));
                t2.setRiskScore(75);
                t2.setRiskLevel(RiskLevel.HIGH);
                t2.setFlagged(true);
                t2.setFlagReason("Anomaly: Amount is 9.7x higher than customer baseline (Rs 35,000.00)");
                Transaction savedT2 = transactionRepository.save(t2);

                Alert redAlert = new Alert(savedT2, c2);
                redAlert.setStatus(AlertStatus.OPEN);
                redAlert.setAssignedTo(officer);
                redAlert.setAssignedAt(LocalDateTime.now().minusHours(21).minusMinutes(15)); // ~2h 45m left
                redAlert.setReminderSent(true);
                Alert savedRed = alertRepository.save(redAlert);

                AlertHistory hr = new AlertHistory(
                        savedRed,
                        null,
                        AlertStatus.OPEN,
                        "Automated alert created and assigned to " + officer.getUsername(),
                        "SYSTEM"
                );
                alertHistoryRepository.save(hr);
                log.info("Seeded Due Soon alert #{} (<4h left, RED) assigned to {}", savedRed.getId(), officer.getUsername());
            }

            // 3. Alert with 4 to 8h left (ORANGE)
            Customer c4 = customerRepository.findByAccountNumber("ACC-100204").orElse(null);
            if (c4 != null) {
                Transaction t4 = new Transaction(
                        c4,
                        new BigDecimal("150000.00"),
                        TransactionType.WITHDRAWAL,
                        "Substantial cash withdrawal at branch",
                        "branch"
                );
                t4.setTransactionDate(LocalDateTime.now().minusHours(18));
                t4.setRiskScore(45);
                t4.setRiskLevel(RiskLevel.MEDIUM);
                t4.setFlagged(true);
                t4.setFlagReason("Anomaly: Amount is 10.0x higher than customer baseline (Rs 15,000.00)");
                Transaction savedT4 = transactionRepository.save(t4);

                Alert orangeAlert = new Alert(savedT4, c4);
                orangeAlert.setStatus(AlertStatus.OPEN);
                orangeAlert.setAssignedTo(officer);
                orangeAlert.setAssignedAt(LocalDateTime.now().minusHours(18).minusMinutes(20)); // ~5h 40m left
                orangeAlert.setReminderSent(false);
                Alert savedOrange = alertRepository.save(orangeAlert);

                AlertHistory ho = new AlertHistory(
                        savedOrange,
                        null,
                        AlertStatus.OPEN,
                        "Automated alert created and assigned to " + officer.getUsername(),
                        "SYSTEM"
                );
                alertHistoryRepository.save(ho);
                log.info("Seeded Warning alert #{} (4-8h left, ORANGE) assigned to {}", savedOrange.getId(), officer.getUsername());
            }

            // 4. Alert with > 8h left (Fresh - GREEN)
            Customer c3 = customerRepository.findByAccountNumber("ACC-900301").orElse(null);
            if (c3 != null) {
                Transaction t3 = new Transaction(
                        c3,
                        new BigDecimal("1500000.00"),
                        TransactionType.DEPOSIT,
                        "Bulk commercial vendor advance",
                        "branch"
                );
                t3.setTransactionDate(LocalDateTime.now().minusHours(2));
                t3.setRiskScore(50);
                t3.setRiskLevel(RiskLevel.MEDIUM);
                t3.setFlagged(true);
                t3.setFlagReason("High-value transaction exceeding CTR statutory threshold (Rs 10,00,000.00)");
                Transaction savedT3 = transactionRepository.save(t3);

                Alert greenAlert = new Alert(savedT3, c3);
                greenAlert.setStatus(AlertStatus.OPEN);
                greenAlert.setAssignedTo(officer);
                greenAlert.setAssignedAt(LocalDateTime.now().minusHours(2).minusMinutes(30)); // ~21h 30m left
                greenAlert.setReminderSent(false);
                Alert savedGreen = alertRepository.save(greenAlert);

                AlertHistory hg = new AlertHistory(
                        savedGreen,
                        null,
                        AlertStatus.OPEN,
                        "Automated alert created and assigned to " + officer.getUsername(),
                        "SYSTEM"
                );
                alertHistoryRepository.save(hg);
                log.info("Seeded Fresh alert #{} (>8h left, GREEN) assigned to {}", savedGreen.getId(), officer.getUsername());
            }
        }
    }

    /**
     * Seeds 3 sample past daily summaries, including one official NIL report.
     */
    private void seedDailySummaries() {
        if (dailySummaryRepository.count() == 0) {
            log.info("Seeding past daily compliance surveillance summaries...");

            DailySummary s1 = new DailySummary(
                    java.time.LocalDate.now().minusDays(3),
                    4,
                    1,
                    3,
                    new BigDecimal("1850000.00"),
                    2,
                    0,
                    false,
                    "4 flagged transactions (1 HIGH, 3 MEDIUM)"
            );

            DailySummary s2 = new DailySummary(
                    java.time.LocalDate.now().minusDays(2),
                    0,
                    0,
                    0,
                    BigDecimal.ZERO,
                    2,
                    0,
                    true,
                    "NIL REPORT: no flagged transactions on this date"
            );

            DailySummary s3 = new DailySummary(
                    java.time.LocalDate.now().minusDays(1),
                    2,
                    1,
                    1,
                    new BigDecimal("1200000.00"),
                    1,
                    1,
                    false,
                    "2 flagged transactions (1 HIGH, 1 MEDIUM)"
            );

            dailySummaryRepository.save(s1);
            dailySummaryRepository.save(s2);
            dailySummaryRepository.save(s3);

            log.info("Seeded 3 past daily summaries (including 1 NIL report).");
        }
    }
}
