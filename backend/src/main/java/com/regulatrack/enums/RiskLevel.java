package com.regulatrack.enums;

/**
 * Risk rating for transactions and customer accounts.
 * LOW: Score &lt; 40, normal activity.
 * MEDIUM: Score 40 - 69, requires monitoring.
 * HIGH: Score &gt;= 70, critical alert.
 */
public enum RiskLevel {
    LOW,
    MEDIUM,
    HIGH
}
