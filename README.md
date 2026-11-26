# RegulaTrack — Financial Transaction Monitoring & Regulatory Compliance Reporting Platform

> **A production-quality full-stack banking compliance application built with Java 17, Spring Boot 3, Spring Security, JWT, Spring Data JPA, Hibernate, MySQL, React.js, Apache PDFBox, and AWS S3.**

---

## 📌 Project Overview
**RegulaTrack** is an enterprise-grade financial transaction monitoring platform designed for commercial banks and fintechs. It monitors live transactions in real time, flags suspicious anti-money laundering (AML) anomalies using a deterministic 6-rule scoring engine, manages an investigatory case review workflow with audit timelines, and automates regulatory PDF reporting with cryptographic **SHA-256 non-repudiation seals** and **AWS S3 cloud archival**.

---

## 🛠️ Tech Stack

| Layer | Technologies Used |
| :--- | :--- |
| **Backend** | Java 17, Spring Boot 3.2.5, Spring Security 6, JWT (jjwt 0.12.5), Spring Data JPA, Hibernate, MySQL 8 / H2, Maven |
| **DevOps & Cloud** | Docker, Docker Compose, Nginx (Reverse Proxy & SPA server), Git, GitHub, AWS EC2 (Ubuntu 22.04 LTS) |
| **Document & Storage** | Apache PDFBox 2.0.30, AWS SDK for Java v2 (S3) with local filesystem fallback |
| **Cryptography** | SHA-256 (`java.security.MessageDigest`) for mathematical non-repudiation |
| **Frontend** | React 18 (Plain JavaScript, Functional Components, `useState`, `useEffect`), Axios, React Router v6, Plain CSS (`App.css`) |
| **API & Documentation** | Springdoc OpenAPI 3 (Swagger UI at `/swagger-ui.html`) |
| **Testing** | JUnit 5, Mockito (27 comprehensive unit tests, 100% pass rate) |

*Note: Lombok, Redux, Tailwind, and external UI libraries are intentionally excluded so every line of code is clean, transparent, and easy to explain in a technical interview.*

---

## 👥 Three Roles & Access Control Matrix (RBAC)

The application enforces **Banking Separation of Duties (SoD)** and the **Principle of Least Privilege**:

| Capability / API | `ROLE_ADMIN` | `ROLE_BRANCH_OFFICER` | `ROLE_COMPLIANCE_OFFICER` |
| :--- | :---: | :---: | :---: |
| **Create / Update / Disable Users** | ✅ Full Access | ❌ | ❌ |
| **Configure AML Risk Rules & Thresholds** | ✅ Full Access | ❌ | ❌ |
| **Manage High-Scrutiny Watchlist** | ✅ Full Access | ❌ | ❌ |
| **View Statutory Audit Trail Logs** | ✅ Full Access | ❌ | ❌ |
| **Onboard Customers & Calibrate KYC** | 👁️ Read-Only | ✅ Create & Edit | ❌ |
| **Record Financial Transactions** | ❌ | ✅ Create | ❌ |
| **View Real-Time Transaction Screening** | 👁️ Read-Only | ✅ My Ledger | 👁️ Read-Only |
| **Triage & Review Flagged AML Alerts** | ❌ | ❌ | ✅ Review & Escalate |
| **Generate Official Regulatory Reports** | ❌ | ❌ | ✅ PDFBox & S3 |
| **Cryptographic SHA-256 Hash Verification** | ❌ | ❌ | ✅ Live Verification |

---

## ⚡ The 6 AML Compliance Rules

When a branch officer records a transaction, `RiskAnalysisService` evaluates 6 rules and adds risk points (capped at 100):

1. **Rule 1 — Deviation from History (`RULE_DEVIATION`):** Compares amount against customer historical average. $\ge 5\times \rightarrow +40$ pts; $\ge 10\times \rightarrow +60$ pts *(e.g. ₹2,00,000 vs ₹20,000 baseline = 10.0×)*.
2. **Rule 2 — High-Value Transaction (`RULE_HIGH_VALUE`):** Any single transaction $\ge$ ₹10,00,000 triggers statutory Cash Transaction Reporting (CTR) $\rightarrow +30$ pts.
3. **Rule 3 — Structuring / Smurfing (`RULE_STRUCTURING`):** 3 or more transactions within 24 hours between ₹9,00,000 and ₹9,99,999 to evade the ₹10L reporting threshold $\rightarrow +40$ pts.
4. **Rule 4 — Rapid Velocity (`RULE_RAPID_ACTIVITY`):** More than 5 transactions by the same customer in 1 hour $\rightarrow +20$ pts.
5. **Rule 5 — New Account Risk (`RULE_NEW_CUSTOMER`):** Account created less than 7 days ago with a transaction $>$ ₹1,00,000 $\rightarrow +20$ pts.
6. **Rule 6 — Watchlist Match (`RULE_WATCHLIST`):** Customer PAN or Account number matches the surveillance watchlist $\rightarrow +50$ pts.

*Risk Scoring:* **LOW** ($< 40$, Cleared), **MEDIUM** ($40-69$, Flagged), **HIGH** ($\ge 70$, Flagged).

---

## 🐳 Run with Docker (Recommended / Zero Setup)

You can launch the entire production stack (MySQL 8, Spring Boot Backend, and Nginx + React Frontend) using a single command:

```bash
# 1. Clone repository
git clone https://github.com/<your-username>/regulatrack.git
cd regulatrack

# 2. Copy the environment variables template
cp .env.example .env

# 3. Build and launch all container services
docker compose up --build
```
* **Frontend Web Application:** [http://localhost](http://localhost) (Port 80)
* **Backend REST API:** [http://localhost/api](http://localhost/api) (Proxied via Nginx)
* **Swagger API Docs:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
* **Default Database:** MySQL 8 running inside Docker with healthcheck and persistent volumes.

---

## ☁️ Deploy on AWS EC2

RegulaTrack is pre-configured for automated single-command cloud deployment on **AWS EC2 (Ubuntu 22.04 LTS Free Tier)**.

👉 **Complete Step-by-Step Guide:** See [DEPLOYMENT.md](file:///C:/Users/mpsud/OneDrive/Desktop/RegulaTrack/DEPLOYMENT.md) for full instructions:
1. Launching EC2 instance & configuring security groups (Ports 22 & 80).
2. Configuring 2 GB swap space for micro instances.
3. Installing Docker & Docker Compose plugin.
4. Starting containers & verifying production endpoints.
5. Automated one-click updates via `./deploy.sh`.

---

## 🚀 Quick Setup (Local Development without Docker)

### Prerequisites
* **Java 17+** (`java -version`)
* **Node.js 18+** (`node -v`)
* **Maven 3.9+** (or use included `./mvnw.cmd`)

### 1. Start Backend (Port 8080)
```powershell
cd C:\Users\mpsud\OneDrive\Desktop\RegulaTrack\backend
.\mvnw.cmd spring-boot:run
```
* The backend starts automatically with an in-memory H2 database pre-seeded with sample data.
* Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
* H2 Console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:regulatrack_db`)

### 2. Start Frontend (Port 5173)
In a second terminal:
```powershell
cd C:\Users\mpsud\OneDrive\Desktop\RegulaTrack\frontend
npm install
npm start
```
* Open your browser at: **`http://localhost:5173`**

---

## 🔑 Demo Login Credentials

The database automatically seeds 3 ready-to-use accounts:

| Role | Username | Password | Purpose |
| :--- | :--- | :--- | :--- |
| **Branch Officer** | `branch` | `branch123` | Record transactions & customer onboarding |
| **Compliance Officer** | `officer` | `officer123` | Case review, live countdown, reports & verification |
| **Administrator** | `admin` | `admin123` | User accounts, expired alert extensions & audit trail |

*(The login screen features 1-click demo buttons to autofill these credentials. An alternate Compliance Officer `officer2` / `officer123` is also seeded for least-loaded workload assignment testing).*

---

## ⏱️ Alert Deadline Workflow & Schedulers

RegulaTrack enforces statutory review deadlines in accordance with financial regulatory directives:

1. **Least-Loaded Officer Assignment:**
   * When a flagged transaction creates an alert, `AlertService` queries all active Compliance Officers and assigns it to the officer with the fewest `OPEN` cases.
   * Starts an immutable 24-hour statutory countdown timer from `assignedAt`.

2. **Scheduler Job 1: Reminder Scheduler (`AlertReminderScheduler`):**
   * Runs periodically. Any `OPEN` alert assigned $> 20$ hours ago triggers an automated warning: `reminderSent = true` and logs `"Reminder: alert #<id> assigned to <officer> is due in 4 hours"`.
   * Surfaces a high-priority red **`Due soon`** badge in the officer's dashboard.

3. **Scheduler Job 2: Expiry Scheduler (`AlertExpiryScheduler`):**
   * Runs periodically. Any `OPEN` or `UNDER_REVIEW` alert not completed within 24 hours is automatically transitioned to **`EXPIRED`**, records `expiredAt = now`, and logs statutory non-compliance.
   * EXPIRED alerts can still be investigated and closed as `CLEARED` or `ESCALATED` by the assigned officer.

4. **Admin Deadline Extension (`PUT /api/alerts/{id}/extend`):**
   * Administrator can review overdue expired cases and grant a single 24-hour extension with a required audit reason.
   * Resets status to `OPEN`, resets `assignedAt = now` with a fresh 24h timer, and locks `extensionCount = 1` (subsequent extension requests are strictly rejected).

5. **Scheduler Job 3: Daily Compliance Summary (`DailySummaryScheduler`):**
   * Runs every day at 11:00 PM (`summary.cron=0 0 23 * * *`).
   * Aggregates total flagged volume, breakdown by HIGH/MEDIUM risk, open alerts, and expired alerts.
   * If 0 violations were flagged during the day, it automatically generates a certified **NIL INCIDENT REPORT** with a distinct green status badge.
   * Accessible via `/api/daily-summaries` by both Compliance Officers and Administrators.

---

## 🎬 Step-by-Step Interview Demo Script

Follow this exact story to demonstrate the complete full-stack flow to an interviewer:

1. **Login as Branch Officer (`branch` / `branch123`):**
   * Go to **"Add Transaction"** in the navigation bar.
   * Notice **Vikram Sharma (ACC-100201)** is selected, with a historical baseline average of **₹20,000.00**.
   * Enter amount: **`200000`** (₹2,00,000). The ratio preview shows **`10.0×`**.
   * Click **"Process Transaction"**.
   * *Instant Verdict:* The red banner fires: **`🚨 SUSPICIOUS ACTIVITY FLAGGED (Score: 60 / 100, MEDIUM Risk)`**. Reason: `"Amount is 10.0x higher than customer average (Rs 20,000.00)"`.
   * An alert is automatically created in the database.
   * Logout.

2. **Login as Compliance Officer (`officer` / `officer123`):**
   * Go to **"Alerts"**. You will see the new open alert for Vikram Sharma.
   * Click **"Review Case"**.
   * Inspect the transaction details and the **Case Audit Timeline**.
   * Under **Officer Review Disposition**, change status to `UNDER_REVIEW`, type remarks: `"Contacted branch manager to verify commercial invoice"`, and submit.
   * Next, change status to `ESCALATED`, type remarks: `"Customer unable to substantiate fund source. Filing STR with FIU"`, and submit.
   * Notice the timeline immediately appends each event with officer username and timestamp.

3. **Generate Regulatory PDF & Verify Non-Repudiation:**
   * Go to **"Regulatory Reports"**.
   * Select **Suspicious Activity Report (SAR / STR)** and click **"Generate Official Report"**.
   * Backend builds the PDF with **Apache PDFBox**, computes the **SHA-256 hash**, and archives it.
   * Click **"Download PDF"** to open and view the compiled regulatory document.
   * Click **"Verify Hash"**: The backend reads the stored bytes, recalculates the SHA-256 hash using Java `MessageDigest`, and displays:
     **`✓ CRYPTOGRAPHIC VERIFICATION PASSED: NON-REPUDIATED & TAMPER-PROOF`** with stored vs recalculated checksums matching character-for-character.

4. **Login as Administrator (`admin` / `admin123`):**
   * Go to **"Audit Logs"**.
   * See the complete immutable audit trail: user logins, transaction recording, alert review status changes, report generation, and SHA-256 verification events!
   * Go to **"Risk Rules"** to show how rules and multipliers can be updated at runtime.
   * Go to **"Watchlist"** to show how high-risk PAN numbers and accounts are maintained.
