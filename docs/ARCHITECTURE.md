# RegulaTrack Platform Architecture & Technical Specification

## 1. High-Level Architecture Overview

RegulaTrack is an enterprise-grade financial transaction monitoring and regulatory compliance reporting platform built using **Java 17**, **Spring Boot 3**, **Spring Security**, **JWT**, **Spring Data JPA / Hibernate**, **MySQL / H2**, and **React.js**.

```mermaid
flowchart TD
    Client["React Frontend Dashboard (Vite / Tailwind / Lucide)"]
    API["Spring Boot 3 REST API Gateway (Port 8080)"]
    Sec["Spring Security 6 + JWT Authentication Filter"]
    
    subgraph CoreServices ["Application & Engine Layer"]
        TxnSvc["Transaction Service"]
        AML["Compliance Engine (Real-Time ML/Statistical Scoring)"]
        Baseline["Customer Baseline Profile Engine"]
        ReportSvc["Regulatory Report Batch Generator"]
        SHA["SHA-256 Cryptographic Non-Repudiation Service"]
        PDF["Apache PDFBox PDF Generator"]
        S3["AWS S3 Cloud Archival (SDK v2)"]
    end

    subgraph DataLayer ["Persistence & Storage Layer"]
        MySQL[("MySQL 8 / H2 In-Memory DB")]
        S3Bucket[("AWS S3 Bucket: regulatrack-compliance-reports")]
        LocalArchive[("Local Encrypted Archive Fallback")]
    end

    Client -->|Bearer JWT HTTP Requests| API
    API --> Sec
    Sec --> TxnSvc
    Sec --> ReportSvc
    TxnSvc --> AML
    AML --> Baseline
    TxnSvc --> MySQL
    ReportSvc --> SHA
    ReportSvc --> PDF
    ReportSvc --> S3
    S3 --> S3Bucket
    S3 -.-> LocalArchive
```

---

## 2. Statistical Baseline & 10× Anomaly Detection Engine

The core compliance surveillance requirement states:
> *"Implemented customer transaction analysis against historical behaviour, flagging transactions such as ₹2,00,000 against a historical average of ₹20,000 (10× higher) for compliance review."*

### Mathematical Formula:
Given a customer $C$ with an established historical average $\mu_{\text{hist}}$ and incoming transaction amount $A_{\text{txn}}$:

$$\text{Anomaly Multiplier } R = \frac{A_{\text{txn}}}{\mu_{\text{hist}}}$$

1. **Threshold Rule `RULE_ANOMALY_10X`**:
   $$\text{If } R \ge 10.0 \implies \text{Status} = \text{FLAGGED}, \quad \text{Risk Score} += 55$$
2. **Elevated Volume Rule `RULE_ELEVATED_VOLUME_5X`**:
   $$\text{If } 5.0 \le R < 10.0 \implies \text{Status} = \text{FLAGGED}, \quad \text{Risk Score} += 25$$
3. **Structuring / Smurfing Rule `RULE_STRUCTURING`**:
   $$\text{If } ₹45,000 \le A_{\text{txn}} < ₹50,000 \implies \text{Status} = \text{FLAGGED}, \quad \text{Risk Score} += 35$$
4. **Velocity Check**:
   $$\text{Count}(T_{\text{last } 60 \text{ min}}) \ge 3 \implies \text{Status} = \text{FLAGGED}, \quad \text{Risk Score} += 30$$
5. **Rolling Baseline Recalculation**:
   To prevent single sharp anomalies from permanently distorting future baseline averages overnight, historical baselines update using an exponentially weighted moving average (EWMA):
   $$\mu_{\text{new}} = 0.85 \cdot \mu_{\text{hist}} + 0.15 \cdot A_{\text{txn}}$$

---

## 3. Statutory 3-Record Batch Format

In accordance with FIU (Financial Intelligence Unit) and banking regulatory standards, batch reporting employs three structured record tiers:

### Record Type 1: HEADER (HDR)
Identifies the reporting financial institution, batch identifier, jurisdiction, and regulatory specification version:
```text
HDR|<BATCH_ID>|<REPORT_TYPE>|<REPORTING_ENTITY>|<JURISDICTION>|<TIMESTAMP>|<SPEC_VERSION>
Example:
HDR|REG-STR-20261123-205500|STR|BANK-FINTECH-9011|IN-RBI|2026-11-23T20:55:00|RBI-STR-V3.2
```

### Record Type 2: DETAIL (DTL)
One line per monitored transaction containing KYC identifiers, transaction attributes, and anomaly reasons:
```text
DTL|<TXN_REF>|<CUSTOMER_ID>|<CUSTOMER_NAME>|<PAN>|<ACCOUNT>|<TYPE>|<AMOUNT>|<CURR>|<RISK_SCORE>|<IS_ANOMALY>|<REASON>|<TIMESTAMP>
Example:
DTL|TXN-20261123-99812|CUST-100234|Rajesh Kumar Sharma|ABCDE1234F|ACC-9081234567|WIRE_TRANSFER|200000.00|INR|65|TRUE|RULE_ANOMALY_10X|2026-11-23T20:50:00
```

### Record Type 3: TRAILER (TRL)
Reconciles transaction count, total debit and credit amounts, and embeds a control hash:
```text
TRL|<BATCH_ID>|<RECORD_COUNT>|<TOTAL_DEBIT>|<TOTAL_CREDIT>|<SHA256_SEAL>
Example:
TRL|REG-STR-20261123-205500|COUNT=15|TOTAL_DEBIT=1450000.00|TOTAL_CREDIT=2200000.00|SHA256_SEAL=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855
```

---

## 4. Cryptographic Non-Repudiation & SHA-256 Verification

1. When a report is generated, the entire text content (Header + Details + Trailer) is hashed using SHA-256 (`MessageDigest.getInstance("SHA-256")`).
2. The 64-character hexadecimal digest is recorded in `regulatory_reports.sha256_checksum`.
3. An auditor or regulator can click **"Verify SHA-256"** or call `POST /api/reports/{batchId}/verify-integrity`.
4. The server re-computes the SHA-256 digest on the stored payload and verifies:
   $$\text{Hash}_{\text{computed}} \stackrel{?}{=} \text{Hash}_{\text{recorded}}$$
   If any character has been altered or tampered with, the platform immediately flags an `INTEGRITY_VIOLATION`.

---

## 5. Apache PDFBox Summary Generation

- Uses Apache PDFBox 2.0 to programmatically build an executive regulatory audit PDF.
- Renders:
  - Header branding & statutory classification banner
  - Batch metadata box (Batch ID, Generation Timestamp, Generated By, Total Volume)
  - Full 64-character SHA-256 Digital Checksum in monospace font
  - Transaction detail ledger table with anomaly rows highlighted in soft red
  - Compliance Officer Attestation & Digital Seal Block
- Streams directly via `GET /api/reports/{batchId}/download-pdf` with `Content-Type: application/pdf`.

---

## 6. AWS S3 Archival & Resilient Fallback

- Employs **AWS SDK for Java v2** (`software.amazon.awssdk:s3:2.25.16`).
- Uploads both raw `.txt` batch files and compiled `.pdf` reports into S3 bucket `regulatrack-compliance-reports`.
- **Zero-Config Local Fallback**: When deployed locally or in an interview without active AWS credentials, the service automatically routes files to `./regulatory-archive/` while logging full S3 telemetry, ensuring seamless offline demonstrations.
