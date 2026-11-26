-- RegulaTrack MySQL Schema Definition
CREATE DATABASE IF NOT EXISTS regulatrack_db;
USE regulatrack_db;

-- Roles Table
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE
);

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    department VARCHAR(80),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- User Roles Junction Table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Customers Table
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id VARCHAR(32) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(24),
    pan_number VARCHAR(20) NOT NULL,
    national_id VARCHAR(30),
    risk_category VARCHAR(20) NOT NULL DEFAULT 'LOW',
    historical_average_amount DECIMAL(15, 2) NOT NULL DEFAULT 20000.00,
    historical_std_dev DECIMAL(15, 2) DEFAULT 4500.00,
    transaction_count BIGINT DEFAULT 0,
    total_volume DECIMAL(18, 2) DEFAULT 0.00,
    is_pep BOOLEAN DEFAULT FALSE,
    kyc_verified BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Accounts Table
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(32) NOT NULL UNIQUE,
    account_type VARCHAR(30) NOT NULL DEFAULT 'SAVINGS',
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    balance DECIMAL(18, 2) NOT NULL DEFAULT 500000.00,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    customer_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

-- Compliance Rules Table
CREATE TABLE IF NOT EXISTS compliance_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_code VARCHAR(60) NOT NULL UNIQUE,
    rule_name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    threshold_multiplier DECIMAL(10, 2),
    fixed_threshold_amount DECIMAL(18, 2),
    time_window_minutes INT,
    severity VARCHAR(20) NOT NULL DEFAULT 'HIGH',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Transactions Table
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_reference VARCHAR(40) NOT NULL UNIQUE,
    account_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    counterparty_account VARCHAR(40),
    counterparty_name VARCHAR(120),
    counterparty_jurisdiction VARCHAR(10) DEFAULT 'IN',
    transaction_type VARCHAR(30) NOT NULL,
    amount DECIMAL(18, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS',
    risk_score INT DEFAULT 10,
    is_anomaly BOOLEAN DEFAULT FALSE,
    anomaly_reason VARCHAR(500),
    historical_ratio DECIMAL(10, 2),
    FOREIGN KEY (account_id) REFERENCES accounts(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Flagged Alerts Table
CREATE TABLE IF NOT EXISTS flagged_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_reference VARCHAR(40) NOT NULL UNIQUE,
    transaction_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    rule_code VARCHAR(60) NOT NULL,
    rule_description VARCHAR(500),
    flagged_amount DECIMAL(18, 2) NOT NULL,
    historical_average DECIMAL(18, 2) NOT NULL,
    anomaly_multiplier DECIMAL(10, 2),
    status VARCHAR(30) NOT NULL DEFAULT 'NEW',
    assigned_user_id BIGINT,
    officer_notes VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (transaction_id) REFERENCES transactions(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (assigned_user_id) REFERENCES users(id)
);

-- Regulatory Reports Table
CREATE TABLE IF NOT EXISTS regulatory_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id VARCHAR(60) NOT NULL UNIQUE,
    report_type VARCHAR(20) NOT NULL,
    jurisdiction VARCHAR(40) NOT NULL DEFAULT 'IN-RBI',
    header_record VARCHAR(500) NOT NULL,
    detail_records_count INT NOT NULL,
    trailer_record VARCHAR(500) NOT NULL,
    raw_report_content TEXT,
    total_debit_amount DECIMAL(18, 2) DEFAULT 0.00,
    total_credit_amount DECIMAL(18, 2) DEFAULT 0.00,
    sha256_checksum VARCHAR(64) NOT NULL,
    is_checksum_verified BOOLEAN DEFAULT TRUE,
    pdf_storage_path VARCHAR(255),
    s3_bucket VARCHAR(100),
    s3_key VARCHAR(255),
    s3_url VARCHAR(500),
    generated_by VARCHAR(100),
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Audit Logs Table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    action VARCHAR(60) NOT NULL,
    entity_name VARCHAR(60) NOT NULL,
    entity_id VARCHAR(60),
    performed_by VARCHAR(80) NOT NULL,
    details VARCHAR(1500),
    ip_address VARCHAR(50),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
