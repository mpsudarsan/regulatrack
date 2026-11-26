# RegulaTrack — Technical Project Documentation & Comprehensive Interview Guide

> **Author / Engineer:** Full-Stack Java Engineer  
> **Target Audience:** Technical Interviewers, Hiring Managers & Mentors  
> **Voice:** First-Person ("I built...")  

---

## 1. Project Explanation in Simple English

### The 2-Minute Elevator Pitch
> *"I developed **RegulaTrack**, an enterprise financial transaction monitoring and regulatory compliance reporting platform using **Java 17, Spring Boot 3, Spring Security, JWT, Spring Data JPA, Hibernate, MySQL, and React.js**. In commercial banking, financial institutions are legally required by regulators like the RBI and FIU to monitor transactions in real time and detect money laundering. 
> 
> My platform implements a deterministic 6-rule AML risk analysis engine. For example, when customer Vikram Sharma—whose historical monthly average spending is ₹20,000—attempts a ₹2,00,000 transfer, the engine computes a 10.0× deviation ratio, elevates the transaction risk score to 60, and automatically raises an alert in the Compliance Officer's queue.
> 
> The platform enforces **Separation of Duties (SoD)** across three roles: **Branch Officers** (customer onboarding and transaction intake), **Compliance Officers** (alert investigation, status transitions, and PDF report compilation using Apache PDFBox), and **Administrators** (rule configuration, watchlist surveillance, and audit trails). To guarantee non-repudiation and prevent data tampering, I implemented cryptographic **SHA-256 checksum verification** over generated reports alongside AWS S3 cloud archival."*

---

## 2. Request Flow Architecture

```
User Action (React UI)
       │
       ▼
[Axios HTTP Request + Bearer JWT Header]
       │
       ▼
[JwtAuthenticationFilter (OncePerRequestFilter)]
   ├── 1. Extracts "Bearer <token>" from Authorization header
   ├── 2. Validates HMAC SHA-256 signature and expiration
   ├── 3. Extracts username and role claim (e.g. ROLE_BRANCH_OFFICER)
   └── 4. Populates SecurityContextHolder with UsernamePasswordAuthenticationToken
       │
       ▼
[Spring Security Filter Chain & RBAC RequestMatchers]
   ├── Checks endpoint permission (e.g. hasAuthority('ROLE_BRANCH_OFFICER'))
   └── Rejects invalid roles with 403 Forbidden or missing tokens with 401 Unauthorized
       │
       ▼
[REST Controller (e.g. TransactionController)]
   ├── Validates request payload (@Valid, Bean Validation constraints)
   └── Forwards DTO to Service Layer
       │
       ▼
[Service Layer (TransactionService + RiskAnalysisService)]
   ├── Runs business logic & evaluates all 6 AML compliance rules
   ├── Calculates risk score (0-100), sets risk level, flags if score >= 40
   ├── Updates rolling customer baseline & creates Alert if flagged
   └── Calls AuditService to record event in immutable log
       │
       ▼
[Spring Data JPA Repository Interface]
   └── Spring dynamically generates SQL queries
       │
       ▼
[Hibernate ORM Core]
   └── Maps Java Entity objects to relational database tables
       │
       ▼
[MySQL / H2 Relational Database]
```

---

## 3. How JWT and the Spring Security Filter Chain Work

1. **Authentication:** When a user logs in via `POST /api/auth/login`, Spring Security's `AuthenticationManager` verifies the username and BCrypt password hash.
2. **Token Minting:** Upon successful verification, `JwtTokenProvider` builds a cryptographically signed JWT containing:
   * **Subject (`sub`):** Username (e.g. `branch`).
   * **Claim (`role`):** Role (e.g. `ROLE_BRANCH_OFFICER`).
   * **Issued At (`iat`) & Expiration (`exp`):** Valid for 24 hours (86,400,000 ms).
   * **Signature:** Signed using HMAC-SHA256 with a 256-bit secret key.
3. **Stateless Session:** The session policy is explicitly set to `SessionCreationPolicy.STATELESS`. The backend never stores session cookies in memory, ensuring seamless horizontal scalability.
4. **Per-Request Inspection:** Every subsequent API request passes through `JwtAuthenticationFilter` (`OncePerRequestFilter`). If valid, the user's role authority is set in `SecurityContextHolder`, allowing `@PreAuthorize` and `requestMatchers` to permit or deny access.

---

## 4. The 6 Compliance Risk Rules with Worked Examples

| Rule Code | Rule Name | Threshold & Points | Worked Example |
| :--- | :--- | :--- | :--- |
| `RULE_DEVIATION` | Deviation from Historical Average | $\ge 5\times \rightarrow +40$ pts<br>$\ge 10\times \rightarrow +60$ pts | Vikram Sharma has a historical average of ₹20,000. He submits ₹2,00,000. Ratio = $2,00,000 / 20,000 = 10.0\times$. Triggers $+60$ pts $\rightarrow$ Flagged as MEDIUM risk. |
| `RULE_HIGH_VALUE` | High-Value Cash / Wire Limit | $\ge$ ₹10,00,000 $\rightarrow +30$ pts | Customer deposits ₹15,00,000. Amount $\ge$ statutory limit (₹10L) $\rightarrow$ Triggers $+30$ pts. |
| `RULE_STRUCTURING` | Structuring / Smurfing | 3 txns within 24h between ₹9L - ₹9.99L $\rightarrow +40$ pts | A user splits a ₹29,00,000 payment into 3 separate deposits of ₹9,50,000, ₹9,80,000, and ₹9,70,000 on the same day. Triggers $+40$ pts for attempting to evade the ₹10L reporting threshold. |
| `RULE_RAPID_ACTIVITY` | Velocity Spike | $> 5$ txns within 1 hour $\rightarrow +20$ pts | An account initiates 6 wire transfers within a 45-minute window. Triggers $+20$ pts for rapid automated velocity. |
| `RULE_NEW_CUSTOMER` | New Account Risk | Account $< 7$ days old & amount $>$ ₹1,00,000 $\rightarrow +20$ pts | An account opened 2 days ago attempts a ₹1,20,000 withdrawal before establishing normal banking history. Triggers $+20$ pts. |
| `RULE_WATCHLIST` | Regulatory Watchlist Match | PAN or Account in Watchlist $\rightarrow +50$ pts | Customer with PAN `XYZAB9012M` (flagged for shell company involvement) deposits ₹25,000. Triggers $+50$ pts $\rightarrow$ Flagged immediately. |

* **Final Score:** $\text{riskScore} = \min(100, \sum \text{points})$.
* **Verdict:** Score $< 40$ = **LOW** (Cleared); $40-69$ = **MEDIUM** (Flagged); $\ge 70$ = **HIGH** (Flagged).

---

## 5. How SHA-256 Verification Works & Why It Matters

### The Problem in Regulatory Audits
When a bank generates a Suspicious Activity Report (SAR) for the central bank or tax authority, a dishonest insider could theoretically alter transaction amounts or remove names from the archive to protect criminals.

### The Solution I Built
1. **Compilation:** When the Compliance Officer generates a report, `PdfReportService` compiles the document using Apache PDFBox into a raw byte array (`byte[]`).
2. **Digest Calculation:** `Sha256Util.calculateHash(pdfBytes)` passes the bytes through `java.security.MessageDigest.getInstance("SHA-256")`. This produces a unique 64-character lowercase hexadecimal checksum (e.g. `7a8f9c2d...`).
3. **Storage:** The hash is stored permanently in the `reports` database table alongside the file path (or S3 key).
4. **Verification Endpoint (`GET /api/reports/{id}/verify`):**
   * The server re-reads the physical PDF file from storage.
   * It recalculates the SHA-256 hash over the re-read bytes.
   * It performs a string equality comparison between the stored hash and the recalculated hash.
   * If identical $\rightarrow$ Returns `"VERIFIED - file not changed"`.
   * If even a single punctuation mark or character was modified, the cryptographic avalanche effect alters the hash completely $\rightarrow$ Returns `"TAMPERED - file was modified"`.

---

## 6. Database Design & Entity Relationships

The relational schema comprises **8 core tables**:

```
users (id, username, password, full_name, email, role, enabled, created_at)
  │
customers (id, name, account_number, email, phone, pan_number, customer_type, average_monthly_transaction, risk_rating, created_at)
  │ 1
  │ has many
  ▼ *
transactions (id, customer_id, amount, type, description, transaction_date, risk_score, risk_level, flagged, flag_reason, created_by)
  │ 1
  │ triggers
  ▼ 1
alerts (id, transaction_id, customer_id, status, remarks, reviewed_by, reviewed_at, created_at)
  │ 1
  │ tracks
  ▼ *
alert_history (id, alert_id, old_status, new_status, remarks, changed_by, changed_at)

risk_rules (id, rule_code, rule_name, description, threshold_value, secondary_threshold, points, enabled, updated_at)
watchlist (id, type, value, reason, added_by, added_at)
reports (id, report_type, start_date, end_date, file_name, file_path, file_hash, total_records, total_amount, generated_by, generated_at)
audit_logs (id, username, action, details, timestamp)
```

---

## 7. Technical Challenges Faced & How I Solved Them

1. **Challenge: Divide-by-Zero on First-Time Customers**  
   * *Problem:* When calculating the 10x deviation ratio for a brand new customer who has no prior deposits, the average is zero, causing an arithmetic division exception.  
   * *Solution:* I structured `evaluateRule1Deviation` to safely check if `historicalAvg <= 0`. If so, Rule 1 is safely bypassed without throwing an error, while other rules (e.g. high-value or new account checks) continue running.
2. **Challenge: Preventing State Skipping in Case Review**  
   * *Problem:* A rogue operator could attempt to mark a brand new `OPEN` alert directly as `CLEARED` without opening an investigation.  
   * *Solution:* In `AlertStatus.java`, I implemented a state machine check `canTransitionTo()` enforcing the legal path: `OPEN -> UNDER_REVIEW -> CLEARED or ESCALATED`. Any invalid transition throws a `BadRequestException` with a clear regulatory explanation.
3. **Challenge: Seamless Cloud Archival with Zero Setup Friction**  
   * *Problem:* Evaluators and interviewers running the project locally might not have active AWS S3 credentials.  
   * *Solution:* I architected `StorageService` with a hybrid fallback. When `aws.s3.enabled=false`, the system automatically archives files to a local `./reports` directory while executing the exact same SHA-256 verification and PDFBox compilation logic.

---

## 8. 30 Technical Interview Questions & Answers

### Java & Object-Oriented Design
1. **Q: Why did you write plain getters/setters instead of using Lombok?**  
   *A:* In an interview setting, Lombok can hide generated bytecode. Writing plain Java methods demonstrates mastery of encapsulation, makes debugging transparent, and allows any interviewer to inspect the exact constructor and accessor logic.
2. **Q: Why use `BigDecimal` instead of `double` or `float` for transaction amounts?**  
   *A:* `double` and `float` use IEEE-754 binary floating-point representation, which introduces rounding errors (e.g., $0.1 + 0.2 = 0.30000000000000004$). For banking calculations, `BigDecimal` provides arbitrary-precision arithmetic and exact rounding modes (`RoundingMode.HALF_UP`).
3. **Q: How does `java.security.MessageDigest` work?**  
   *A:* It provides the cryptographic hash functionality. It takes input bytes via `digest(data)` and computes a fixed-length 256-bit hash. We format the resulting 32 bytes into a 64-character hexadecimal string.
4. **Q: Is `MessageDigest` thread-safe?**  
   *A:* No. `MessageDigest` objects are stateful and not thread-safe. That is why in `Sha256Util`, I create a new instance via `MessageDigest.getInstance("SHA-256")` on each call rather than sharing a static instance.
5. **Q: What is the benefit of making utility constructors private?**  
   *A:* Classes like `Sha256Util` contain only static helper methods. Making the constructor `private` prevents accidental instantiation.

### Spring Boot & Web
6. **Q: What does `@SpringBootApplication` do behind the scenes?**  
   *A:* It is a convenience annotation combining three annotations: `@Configuration` (declares bean definitions), `@EnableAutoConfiguration` (configures beans based on classpath dependencies), and `@ComponentScan` (scans the package and sub-packages for components).
7. **Q: How does dependency injection work in your services?**  
   *A:* I used constructor-based dependency injection throughout. Spring automatically injects required repository and service beans. Constructor injection makes dependencies immutable (`final`) and facilitates unit testing with Mockito without needing reflection.
8. **Q: Why use DTOs instead of exposing JPA entities directly in REST controllers?**  
   *A:* DTOs decouple the database schema from the API contract, prevent over-fetching and mass-assignment vulnerabilities, and ensure sensitive fields (like password hashes) are never leaked to the client.
9. **Q: What is the role of `@RestControllerAdvice` in your project?**  
   *A:* It intercepts exceptions thrown by any `@RestController` across the application, converting exceptions like `ResourceNotFoundException` or `BadRequestException` into clean, predictable JSON error responses with proper HTTP status codes.
10. **Q: How does Bean Validation work?**  
    *A:* Annotations like `@NotBlank`, `@Email`, and `@DecimalMin` declare constraints on DTO fields. When the controller receives a request annotated with `@Valid`, Spring validates the payload before method execution. If validation fails, `MethodArgumentNotValidException` is caught by `GlobalExceptionHandler`.

### Spring Security & JWT
11. **Q: Explain the lifecycle of an incoming request in your security filter chain.**  
    *A:* The request hits `JwtAuthenticationFilter`, which checks for the `Authorization: Bearer <token>` header. It validates the token's signature and expiration, retrieves the user's granted authorities, and stores a `UsernamePasswordAuthenticationToken` in `SecurityContextHolder`. Downstream filters then authorize access based on role permissions.
12. **Q: Why is your security session policy set to `STATELESS`?**  
    *A:* Stateless security means the server stores no session state in memory. Each request is self-contained and authenticated via its JWT, enabling effortless horizontal scaling across multiple servers.
13. **Q: How are passwords secured in the database?**  
    *A:* Passwords are never stored in plaintext. They are salted and hashed using `BCryptPasswordEncoder` with a default cost factor of 10, protecting against rainbow table and brute-force attacks.
14. **Q: What is the difference between `AuthenticationEntryPoint` and `AccessDeniedHandler`?**  
    *A:* `AuthenticationEntryPoint` handles 401 Unauthorized errors (missing or invalid credentials), whereas `AccessDeniedHandler` handles 403 Forbidden errors (user is logged in, but lacks the required role).
15. **Q: What claims are stored inside your JWT?**  
    *A:* Subject (`username`), custom claim (`role`), issued-at (`iat`), and expiration (`exp`).

### Spring Data JPA & Database
16. **Q: What is the difference between JPA and Hibernate?**  
    *A:* JPA (Jakarta Persistence API) is a standard specification defining object-relational mapping interfaces in Java. Hibernate is the underlying implementation that executes SQL queries against the database.
17. **Q: Why did you add database indexes on `accountNumber` and `panNumber`?**  
    *A:* These columns are frequently searched in high-throughput banking lookups and watchlist checks. Indexes change lookup complexity from $O(N)$ full-table scans to $O(\log N)$ B-tree lookups.
18. **Q: What does `@Transactional` do on your service methods?**  
    *A:* It defines transaction boundaries. If any unchecked runtime exception occurs (for instance, during alert creation), the entire database transaction is rolled back, preventing orphaned or corrupt records.
19. **Q: What is the N+1 query problem and how did you prevent it?**  
    *A:* The N+1 problem occurs when fetching an entity causes N additional queries for associated foreign entities. In `Transaction` and `Alert`, I configured explicit join fetching and DTO projections to fetch required data in single SQL queries.
20. **Q: How does the application switch between H2 and MySQL?**  
    *A:* Spring profiles control the datasource configuration. By default, `dev` uses in-memory H2 with MySQL syntax mode. Setting `spring.profiles.active=mysql` switches to production MySQL using `com.mysql.cj.jdbc.Driver`.

### React & Frontend Architecture
21. **Q: Why use plain CSS instead of Tailwind or component libraries like Material UI?**  
    *A:* Using plain CSS proves that I understand CSS fundamentals—the box model, CSS variables, Flexbox, CSS Grid, and responsive layout—without relying on heavy third-party framework abstractions.
22. **Q: How does your frontend manage authentication state?**  
    *A:* On login, the JWT and user metadata are saved in `localStorage`. An Axios request interceptor attaches the token to every outgoing request, while a response interceptor automatically handles 401 responses by clearing storage and redirecting to `/login`.
23. **Q: How does `ProtectedRoute` work in React Router?**  
    *A:* It acts as a wrapper around role-specific route elements. It reads the current authenticated user and checks if their role is included in the `allowedRoles` array. If unauthorized, it displays an access denied view or redirects.
24. **Q: What are the dependencies of your `useEffect` hooks?**  
    *A:* Each `useEffect` explicitly lists state dependencies (like `id` or `page`) so the component only re-fetches data when those variables change, preventing infinite re-rendering loops.
25. **Q: Why avoid Redux for this application?**  
    *A:* Redux introduces unnecessary boilerplate for applications of this scope. React's built-in `useState`, `useEffect`, and component props handle application state cleanly and efficiently.

### Testing, Schedulers & Regulatory Compliance
26. **Q: What testing tools did you use and what did you test?**  
    *A:* I used JUnit 5 and Mockito to write 26 unit tests covering all 6 risk rules (10x deviation, structuring, velocity, watchlist matches, new accounts, and zero-history cases), alert assignment algorithms (least-loaded compliance officer), statutory 20-hour reminder and 24-hour expiry schedulers, administrator 1-day deadline extension rules, daily compliance summary generation (including NIL reports), SHA-256 repeatability, and PDF report verification logic.
27. **Q: How does the alert deadline and scheduler workflow operate?**  
    *A:* When a transaction is flagged, it is assigned to the Compliance Officer with the fewest OPEN cases and a 24-hour statutory timer starts. An `@Scheduled` reminder job checks every hour and triggers a `reminderSent = true` warning at the 20-hour mark. If 24 hours elapse without review, an `@Scheduled` expiry job transitions the alert to `EXPIRED`. An Administrator can grant a one-time 24-hour extension with a required audit reason.
28. **Q: What is a Statutory NIL Incident Report and how is it automated?**  
    *A:* In statutory banking compliance, financial regulators require daily affirmative confirmation that surveillance was active. If zero suspicious transactions were flagged during the day, an automated EOD scheduler running at 11:00 PM certifies a formal NIL INCIDENT REPORT, guaranteeing non-omission of compliance records.
29. **Q: What is "Structuring" in banking?**  
    *A:* Structuring (or smurfing) is the illegal practice of splitting a large financial transaction into multiple smaller transactions just below the regulatory reporting threshold (e.g. ₹9.8 lakhs instead of ₹10 lakhs) to evade scrutiny.
30. **Q: What is a Suspicious Transaction Report (STR)?**  
    *A:* An STR is a formal regulatory filing submitted by a financial institution to the national Financial Intelligence Unit (FIU) when a transaction is suspected of being linked to money laundering or illicit funds.
31. **Q: How does Apache PDFBox compile reports and handle layout borders?**  
    *A:* PDFBox creates a `PDDocument`, adds `PDPage` instances, and uses `PDPageContentStream` to programmatically render headers, lines, tables, and double border lines. Dynamic Y-coordinate tracking calculates row heights and margins, and anchors the official three-party regulatory audit sign-off block strictly to the bottom margin.
32. **Q: What happens if AWS S3 is down or unconfigured?**  
    *A:* The `StorageService` catches the exception and immediately falls back to writing the PDF file to a designated local directory (`./reports`), ensuring uninterrupted business continuity.

---

## 9. Future Enhancements
* **Machine Learning Anomaly Detection:** Integrate an Isolation Forest or XGBoost model alongside the deterministic rule engine to detect multi-dimensional behavioral outliers.
* **Apache Kafka Streaming:** Ingest millions of high-velocity credit card and UPI transactions per second via distributed Kafka event streams.
* **Automated Webhook & Email Notifications:** Dispatch instant alerts to compliance officers via SendGrid or AWS SNS when a transaction score exceeds 70.
* **Docker Multi-Stage Containerization:** Package backend and frontend into lightweight Docker containers orchestrated via Kubernetes.

---

## 10. Five Bullet Points for Your CV / Resume

* **Engineered a full-stack financial transaction monitoring platform** using Java 17, Spring Boot 3, MySQL, and React.js, implementing JWT authentication, role-based access control (RBAC), and RESTful APIs for customer onboarding and transaction intake.
* **Designed a deterministic 6-rule AML risk analysis engine** evaluating live transactions against customer historical baselines, successfully detecting anomalies like ₹2,00,000 against a baseline of ₹20,000 (10.0× higher) with zero arithmetic flaws.
* **Implemented statutory alert deadline lifecycle and Spring schedulers** featuring least-loaded officer auto-assignment, 20-hour due soon notifications, 24-hour auto-expiry transitions, and admin one-time 24-hour deadline extension workflows.
* **Automated end-of-day statutory compliance summaries** via Spring `@Scheduled` cron jobs, generating certified NIL incident reports for clean days and aggregating daily AML surveillance metrics across high and medium risk transactions.
* **Architected regulatory report generation & SHA-256 integrity verification** using Apache PDFBox to render double-bordered audit reports with historical anomaly stacks and anchored three-party sign-offs, backed by 26 comprehensive JUnit 5 & Mockito unit tests (100% pass rate).
