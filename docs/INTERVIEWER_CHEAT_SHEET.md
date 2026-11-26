# RegulaTrack — Interviewer Q&A & Demonstration Cheat Sheet

Use this guide when explaining **RegulaTrack** during technical interviews. It maps every resume bullet point to clear, technical answers.

---

## 1. Project Elevator Pitch (30-Second Summary)

> *"RegulaTrack is an enterprise-grade financial crime surveillance and regulatory reporting platform built with Java 17, Spring Boot 3, and React.js. It performs real-time AML anomaly detection by analyzing incoming customer transactions against historical baseline averages—such as instantly flagging a ₹2,00,000 transaction for a customer whose average is ₹20,000 (a 10× spike). It then automates regulatory compliance filings using a standard 3-tier record structure (Header, Detail, Trailer), generates cryptographically verifiable SHA-256 integrity checksums, renders executive PDF audit summaries with Apache PDFBox, and securely archives batches into AWS S3."*

---

## 2. Key Architecture & Interview Questions

### Q1: How does the anomaly detection algorithm work?
**Answer:**
- "We maintain a moving historical average and standard deviation for every customer's account.
- When an incoming transaction arrives (e.g. UPI, Wire, or Cross-Border), the `ComplianceEngineService` calculates the anomaly ratio:
  $$\text{Ratio} = \frac{\text{Transaction Amount}}{\text{Customer Historical Average}}$$
- If the ratio is $\ge 10.0\times$ (such as ₹2,00,000 against ₹20,000), it triggers `RULE_ANOMALY_10X`, adds +55 points to the risk score, and flags the transaction.
- We also check for structuring/smurfing (amounts between ₹45,000 and ₹49,999 to evade statutory ₹50k PAN logging), transaction velocity (> 3 transactions in 60 minutes), and FATF high-risk jurisdictions.
- To prevent single anomalies from distorting the customer's historical average, we update the baseline using an Exponentially Weighted Moving Average (EWMA: 85% existing baseline + 15% new volume)."

### Q2: Why did you implement a 3-record format (Header, Detail, Trailer)?
**Answer:**
- "Financial Intelligence Units (like RBI FIU-IND or US FinCEN) require strict batch reconciliation file structures rather than unstructured dumps.
  - **Header (HDR)** establishes batch identification, reporting entity license code, jurisdiction, and regulatory schema version.
  - **Detail (DTL)** records contain granular transaction data: transaction reference, customer PAN, amount, currency, anomaly indicator, and rule trigger code.
  - **Trailer (TRL)** provides reconciliation totals: record count, total debit volume, total credit volume, and a control hash.
- This guarantees batch integrity so downstream regulators can detect missing, dropped, or modified transactions immediately."

### Q3: How is SHA-256 integrity verification implemented?
**Answer:**
- "Non-repudiation and tamper prevention are critical in compliance. Once the 3-record batch is generated, we compute its SHA-256 cryptographic digest via Java's `MessageDigest`.
- This 64-character hash is embedded into the database record and the Trailer line.
- When an auditor clicks 'Verify SHA-256' in our UI or invokes `POST /api/reports/{batchId}/verify-integrity`, the server recomputes the SHA-256 digest on the stored payload and verifies:
  $$\text{Computed Hash} == \text{Recorded Hash}$$
- If a single character in the batch has been tampered with or modified, the integrity check fails with an alert."

### Q4: How is Apache PDFBox utilized?
**Answer:**
- "Instead of using heavy browser print stylesheets or HTML-to-PDF wrappers, we use Apache PDFBox 2.0 to programmatically generate vector-grade executive PDF summaries directly in Java.
- The document includes an executive classification banner, metadata grid, the 64-character SHA-256 cryptographic seal, an itemized ledger table highlighting anomalous transactions in red, and a compliance officer certification signature block."

### Q5: How is AWS S3 integrated, and how does it handle offline/local environments?
**Answer:**
- "We use the modern **AWS SDK for Java v2** (`software.amazon.awssdk:s3:2.25.16`).
- It streams both raw `.txt` batch files and compiled `.pdf` reports directly to our S3 bucket (`regulatrack-compliance-reports`).
- For resilience and local evaluation, we built an automatic fallback: if AWS credentials aren't configured or mock mode is active, it archives files to `./regulatory-archive/` while retaining full S3 key metadata, ensuring the app works 100% offline without crashing."

### Q6: How is Spring Security and JWT structured?
**Answer:**
- "We use stateless Spring Security 6 with `SessionCreationPolicy.STATELESS`.
- Incoming HTTP requests pass through `JwtAuthenticationFilter`, which verifies the HMAC SHA-256 signature and extracts the claims.
- We implement granular Role-Based Access Control (RBAC):
  - `ROLE_ADMIN`: User management and system governance.
  - `ROLE_COMPLIANCE_OFFICER`: Reviewing flagged alerts, filing STRs, and generating regulatory reports.
  - `ROLE_AUDITOR`: Read-only inspection of reports and statutory audit logs."

---

## 3. How to Demonstrate in 3 Minutes

1. **Launch App**: Double-click `start-all.bat` (launches backend at `:8080` and frontend at `:5173`).
2. **Show the Dashboard**: Point out the KPI cards (monitored volume, anomaly rate, pending alerts).
3. **Trigger the 10x Anomaly Demo**: Click the red button in the top navbar: **"Simulate 10x Anomaly (₹2L vs ₹20k)"**.
   - Show how the transaction ₹2,00,000 for customer Rajesh Kumar Sharma is instantly flagged against his ₹20,000 historical baseline.
   - Point out the Anomaly Multiplier: `10.00x`.
4. **Show Compliance Review**: Open the "Compliance Review" tab and demonstrate how an officer can review notes, escalate, or file an STR.
5. **Show Regulatory Report Generation**: Open "Regulatory Reports", click **"Generate Statutory Batch"**, and show the **Header**, **Detail**, and **Trailer** lines.
6. **Click "Verify SHA-256"**: Show the green cryptographic verification badge confirming zero tampering.
7. **Click "Download PDFBox Summary"**: Download and open the generated PDF with full tables, stamps, and checksum.
