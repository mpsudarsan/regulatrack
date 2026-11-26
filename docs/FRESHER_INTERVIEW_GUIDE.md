# 🎓 RegulaTrack — Fresher & Final Year Student Interview Guide

This guide is designed for **campus placements, fresher interviews, and final-year project viva/evaluations**.
It explains your project in **simple, friendly, and confident words** so you can explain every single part easily!

---

## 1. How to Answer: *"Tell Me About Your Final Year Project"*

> **Say this (Word-for-Word):**
>
> *"Sir/Ma'am, for my final year project, I built **RegulaTrack**, which is a **Financial Transaction Monitoring & Regulatory Compliance Platform** using **Java 17, Spring Boot, MySQL, and React.js**.*
>
> *In banking, monitoring fraudulent and suspicious money transfers is a statutory requirement. My system does two main things:*
>
> 1. ***Real-Time Anomaly Detection:*** *It compares every incoming customer transaction against their historical average. For example, if a customer normally spends an average of ₹20,000, and suddenly executes a transaction of ₹2,00,000—which is 10 times higher—the system instantly flags it as an anomaly for compliance review.*
>
> 2. ***Automated Regulatory Reporting:*** *It compiles standard compliance batches using the 3-record format required by financial authorities like RBI: Header, Detail, and Trailer records. It calculates a SHA-256 digital hash to ensure records are never tampered with, and automatically generates audit PDF reports using Apache PDFBox."*

---

## 2. The Core 10× Anomaly Math (Draw this on Paper/Whiteboard)

If the interviewer asks: *"How does the anomaly detection logic work in your Java code?"*

### **Explain this simple formula:**
```text
Anomaly Ratio = Current Transaction Amount / Customer Historical Average

Example from our system:
Customer: Rajesh Kumar Sharma
Historical Average: ₹20,000
Current Transaction: ₹2,00,000

Ratio = 2,00,000 / 20,000 = 10.0x
```
* **Rule Checked:** If `Ratio >= 10.0`, the system triggers `RULE_ANOMALY_10X`.
* **Action:** The transaction status is set to `FLAGGED`, risk score is increased to 65, and an alert is recorded.
* **Java file where this happens:** `backend/src/main/java/com/regulatrack/service/ComplianceEngineService.java`.

---

## 3. What Are the 3 Record Types? (Header, Detail, Trailer)

If the interviewer asks: *"Why did you use 3 record types in the report?"*

### **Explain:**
*"Banking regulatory bodies like the RBI (Reserve Bank of India) or FinCEN require structured text files rather than raw database dumps. We format reports with 3 standard lines:"*

| Record Type | Name | Purpose | Example from Code |
| :--- | :--- | :--- | :--- |
| **1. HDR** | **Header Record** | Identifies the file, bank license code, jurisdiction, and date. | `HDR\|REG-STR-001\|BANK9011\|IN-RBI\|2026-11-23` |
| **2. DTL** | **Detail Records** | One row per transaction with PAN number, amount, and flag reason. | `DTL\|TXN-01\|CUST-101\|Rajesh\|ABCDE1234F\|200000.00\|FLAGGED` |
| **3. TRL** | **Trailer Record** | Summary reconciliation: total records count, total debit, total credit. | `TRL\|REG-STR-001\|COUNT=10\|TOTAL=540000.00\|HASH=...` |

* **Java file where this happens:** `backend/src/main/java/com/regulatrack/service/RegulatoryReportService.java`.

---

## 4. Why SHA-256 & Apache PDFBox?

### **SHA-256 Cryptographic Checksum:**
- *"In compliance, reports must be **tamper-proof**. We pass the entire batch text through SHA-256 to generate a 64-character hash digest. If anyone alters even a single digit in the report file, re-running the verification will produce a completely different hash, immediately exposing tampering."*
- **Java file:** `backend/src/main/java/com/regulatrack/service/Sha256ChecksumService.java`.

### **Apache PDFBox:**
- *"Instead of using external tools, we use **Apache PDFBox** directly in Java to render official audit PDFs with tables, headers, metadata, and digitally signed blocks."*
- **Java file:** `backend/src/main/java/com/regulatrack/service/PdfExportService.java`.

---

## 5. Easy 2-Minute Demonstration Script

When presenting on your laptop to an interviewer:

1. **Open browser:** Go to `http://localhost:5173`.
2. **Tab 1 (Transaction Monitoring):**
   - Click the button: **`Simulate 10× Anomaly (₹2,00,000)`**.
   - Show them the screen:
     - *"See sir, customer Rajesh Kumar Sharma averages ₹20,000. His ₹2,00,000 transaction was instantly calculated as 10.0× higher and marked FLAGGED."*
3. **Tab 2 (Regulatory Reports):**
   - Click **`Generate New Batch Report`**.
   - Point to the screen:
     - *"Here are the 3 records: Header (HDR), Details (DTL), and Trailer (TRL)."*
   - Click **`Verify SHA-256`** -> Show the green verified checkmark.
   - Click **`Download PDFBox PDF`** -> Open the downloaded PDF in the browser.
4. **Tab 3 (Customer Baselines):**
   - Show the table listing customers, PAN cards, and historical averages.

---

## 6. Common Technical Questions & Simple Answers

### Q: *"Which Java and Spring Boot versions did you use?"*
> **Answer:** *"I used **Java 17** with **Spring Boot 3.2.5** and Maven for build management."*

### Q: *"How does Spring Security protect the endpoints?"*
> **Answer:** *"We use stateless **JWT (JSON Web Tokens)**. When a user logs in, the server signs a token using HMAC SHA-256. Every subsequent API request passes this token in the `Authorization: Bearer <token>` header, verified by a custom `JwtAuthenticationFilter`."*

### Q: *"What database did you use?"*
> **Answer:** *"We designed the schema for **MySQL 8** using **Spring Data JPA & Hibernate**. For ease of evaluation and instant local demonstration, we also configured an active in-memory H2 profile so it runs anywhere without needing a pre-installed MySQL database."*

### Q: *"What does the frontend use?"*
> **Answer:** *"The frontend is built with **React 18** using **Vite** for fast bundling, **Tailwind CSS** for clean styling, and **Axios** for communicating with Spring Boot REST endpoints."*
