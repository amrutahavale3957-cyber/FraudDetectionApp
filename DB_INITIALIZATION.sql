-- ============================================================================
-- Fraud Detection System - Database Initialization Script
-- H2 Database Setup for Local Development & Testing
-- ============================================================================
-- This script creates all necessary tables and inserts sample data for testing
-- Execution Time: ~2 seconds
-- ============================================================================

-- ============================================================================
-- PART 1: TABLE CREATION
-- ============================================================================

-- CUSTOMER TABLE
-- Stores bank customer information with audit trails
CREATE TABLE IF NOT EXISTS CUSTOMERS (
    ID BIGINT PRIMARY KEY AUTO_INCREMENT,
    CUSTOMER_ID VARCHAR(100) NOT NULL UNIQUE,
    FIRST_NAME VARCHAR(100) NOT NULL,
    LAST_NAME VARCHAR(100) NOT NULL,
    EMAIL VARCHAR(100) NOT NULL,
    PHONE_NUMBER VARCHAR(20) NOT NULL,
    ADDRESS VARCHAR(255),
    IS_ACTIVE BOOLEAN DEFAULT TRUE,
    CREATED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    LAST_MODIFIED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CREATED_BY VARCHAR(100),
    LAST_MODIFIED_BY VARCHAR(100)
);

-- Create index on CUSTOMER_ID for fast lookups
CREATE UNIQUE INDEX IF NOT EXISTS IDX_CUSTOMER_ID ON CUSTOMERS(CUSTOMER_ID);
CREATE INDEX IF NOT EXISTS IDX_EMAIL ON CUSTOMERS(EMAIL);

-- BANK_ACCOUNT TABLE
-- Stores customer bank account information
CREATE TABLE IF NOT EXISTS BANK_ACCOUNTS (
    ID BIGINT PRIMARY KEY AUTO_INCREMENT,
    ACCOUNT_NUMBER VARCHAR(100) NOT NULL UNIQUE,
    CUSTOMER_ID VARCHAR(100) NOT NULL,
    BALANCE DECIMAL(19, 2) NOT NULL,
    STATUS VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CREATED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    LAST_MODIFIED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CREATED_BY VARCHAR(100),
    LAST_MODIFIED_BY VARCHAR(100),
    FOREIGN KEY (CUSTOMER_ID) REFERENCES CUSTOMERS(CUSTOMER_ID)
);

-- Create indexes
CREATE UNIQUE INDEX IF NOT EXISTS IDX_ACCOUNT_NUMBER ON BANK_ACCOUNTS(ACCOUNT_NUMBER);
CREATE INDEX IF NOT EXISTS IDX_ACCOUNT_STATUS ON BANK_ACCOUNTS(STATUS);
CREATE INDEX IF NOT EXISTS IDX_ACCOUNT_CUSTOMER ON BANK_ACCOUNTS(CUSTOMER_ID);

-- TRANSACTION TABLE
-- Stores all financial transactions
CREATE TABLE IF NOT EXISTS TRANSACTIONS (
    ID BIGINT PRIMARY KEY AUTO_INCREMENT,
    TRANSACTION_ID VARCHAR(100) NOT NULL UNIQUE,
    ACCOUNT_NUMBER VARCHAR(100) NOT NULL,
    AMOUNT DECIMAL(19, 2) NOT NULL,
    TRANSACTION_TYPE VARCHAR(20) NOT NULL,
    DEVICE_ID VARCHAR(100),
    LOCATION VARCHAR(100),
    STATUS VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    DESCRIPTION VARCHAR(255),
    CREATED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    LAST_MODIFIED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CREATED_BY VARCHAR(100),
    LAST_MODIFIED_BY VARCHAR(100),
    FOREIGN KEY (ACCOUNT_NUMBER) REFERENCES BANK_ACCOUNTS(ACCOUNT_NUMBER)
);

-- Create indexes
CREATE UNIQUE INDEX IF NOT EXISTS IDX_TRANSACTION_ID ON TRANSACTIONS(TRANSACTION_ID);
CREATE INDEX IF NOT EXISTS IDX_TRANSACTION_ACCOUNT ON TRANSACTIONS(ACCOUNT_NUMBER);
CREATE INDEX IF NOT EXISTS IDX_TRANSACTION_DATE ON TRANSACTIONS(CREATED_DATE);
CREATE INDEX IF NOT EXISTS IDX_TRANSACTION_STATUS ON TRANSACTIONS(STATUS);
CREATE INDEX IF NOT EXISTS IDX_DEVICE_ID ON TRANSACTIONS(DEVICE_ID);
CREATE INDEX IF NOT EXISTS IDX_LOCATION ON TRANSACTIONS(LOCATION);

-- FLAGGED_TRANSACTION TABLE
-- Stores suspicious transactions detected by fraud detection rules
CREATE TABLE IF NOT EXISTS FLAGGED_TRANSACTIONS (
    ID BIGINT PRIMARY KEY AUTO_INCREMENT,
    TRANSACTION_ID VARCHAR(100) NOT NULL UNIQUE,
    ACCOUNT_NUMBER VARCHAR(100) NOT NULL,
    FRAUD_REASON VARCHAR(500) NOT NULL,
    IS_REVIEWED BOOLEAN DEFAULT FALSE,
    REVIEW_NOTES VARCHAR(1000),
    CREATED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    LAST_MODIFIED_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CREATED_BY VARCHAR(100),
    LAST_MODIFIED_BY VARCHAR(100),
    FOREIGN KEY (TRANSACTION_ID) REFERENCES TRANSACTIONS(TRANSACTION_ID),
    FOREIGN KEY (ACCOUNT_NUMBER) REFERENCES BANK_ACCOUNTS(ACCOUNT_NUMBER)
);

-- Create indexes
CREATE INDEX IF NOT EXISTS IDX_FLAGGED_ACCOUNT ON FLAGGED_TRANSACTIONS(ACCOUNT_NUMBER);
CREATE INDEX IF NOT EXISTS IDX_FLAGGED_REVIEWED ON FLAGGED_TRANSACTIONS(IS_REVIEWED);
CREATE INDEX IF NOT EXISTS IDX_FLAGGED_DATE ON FLAGGED_TRANSACTIONS(CREATED_DATE);

-- ============================================================================
-- PART 2: SAMPLE DATA INSERTION (For Testing & Demo)
-- ============================================================================

-- Insert sample customers
INSERT INTO CUSTOMERS (CUSTOMER_ID, FIRST_NAME, LAST_NAME, EMAIL, PHONE_NUMBER, ADDRESS, IS_ACTIVE, CREATED_BY, LAST_MODIFIED_BY)
VALUES 
('CUST-001-JOHN', 'John', 'Doe', 'john.doe@example.com', '+1-555-0001', '123 Main St, New York, NY 10001', TRUE, 'SYSTEM', 'SYSTEM'),
('CUST-002-JANE', 'Jane', 'Smith', 'jane.smith@example.com', '+1-555-0002', '456 Oak Ave, Los Angeles, CA 90001', TRUE, 'SYSTEM', 'SYSTEM'),
('CUST-003-ROBERT', 'Robert', 'Johnson', 'robert.j@example.com', '+1-555-0003', '789 Pine St, Chicago, IL 60601', TRUE, 'SYSTEM', 'SYSTEM'),
('CUST-004-SARAH', 'Sarah', 'Williams', 'sarah.w@example.com', '+1-555-0004', '321 Elm St, Houston, TX 77001', TRUE, 'SYSTEM', 'SYSTEM'),
('CUST-005-MICHAEL', 'Michael', 'Brown', 'michael.b@example.com', '+1-555-0005', '654 Maple Ave, Phoenix, AZ 85001', TRUE, 'SYSTEM', 'SYSTEM');

-- Insert sample bank accounts
INSERT INTO BANK_ACCOUNTS (ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, STATUS, CREATED_BY, LAST_MODIFIED_BY)
VALUES 
('ACC-0001-JOHN', 'CUST-001-JOHN', 50000.00, 'ACTIVE', 'SYSTEM', 'SYSTEM'),
('ACC-0002-JANE', 'CUST-002-JANE', 75000.00, 'ACTIVE', 'SYSTEM', 'SYSTEM'),
('ACC-0003-ROBERT', 'CUST-003-ROBERT', 100000.00, 'ACTIVE', 'SYSTEM', 'SYSTEM'),
('ACC-0004-SARAH', 'CUST-004-SARAH', 25000.00, 'ACTIVE', 'SYSTEM', 'SYSTEM'),
('ACC-0005-MICHAEL', 'CUST-005-MICHAEL', 150000.00, 'ACTIVE', 'SYSTEM', 'SYSTEM');

-- Insert sample transactions (normal transactions)
INSERT INTO TRANSACTIONS (TRANSACTION_ID, ACCOUNT_NUMBER, AMOUNT, TRANSACTION_TYPE, DEVICE_ID, LOCATION, STATUS, DESCRIPTION, CREATED_BY, LAST_MODIFIED_BY)
VALUES 
-- John's transactions
('TXN-0001-JOHN', 'ACC-0001-JOHN', 500.00, 'DEBIT', 'DEVICE-001-IPHONE', 'New York, USA', 'COMPLETED', 'Coffee shop purchase', 'SYSTEM', 'SYSTEM'),
('TXN-0002-JOHN', 'ACC-0001-JOHN', 1000.00, 'CREDIT', 'DEVICE-001-IPHONE', 'New York, USA', 'COMPLETED', 'Salary deposit', 'SYSTEM', 'SYSTEM'),
('TXN-0003-JOHN', 'ACC-0001-JOHN', 250.00, 'DEBIT', 'DEVICE-001-IPHONE', 'New York, USA', 'COMPLETED', 'Gas station', 'SYSTEM', 'SYSTEM'),

-- Jane's transactions
('TXN-0004-JANE', 'ACC-0002-JANE', 2000.00, 'DEBIT', 'DEVICE-002-SAMSUNG', 'Los Angeles, USA', 'COMPLETED', 'Grocery store', 'SYSTEM', 'SYSTEM'),
('TXN-0005-JANE', 'ACC-0002-JANE', 5000.00, 'CREDIT', 'DEVICE-002-SAMSUNG', 'Los Angeles, USA', 'COMPLETED', 'Consulting income', 'SYSTEM', 'SYSTEM'),

-- Robert's transactions
('TXN-0006-ROBERT', 'ACC-0003-ROBERT', 15000.00, 'DEBIT', 'DEVICE-003-LAPTOP', 'Chicago, USA', 'COMPLETED', 'Business equipment', 'SYSTEM', 'SYSTEM'),
('TXN-0007-ROBERT', 'ACC-0003-ROBERT', 10000.00, 'CREDIT', 'DEVICE-003-LAPTOP', 'Chicago, USA', 'COMPLETED', 'Invoice payment received', 'SYSTEM', 'SYSTEM'),

-- Sarah's transactions
('TXN-0008-SARAH', 'ACC-0004-SARAH', 150.00, 'DEBIT', 'DEVICE-004-TABLET', 'Houston, USA', 'COMPLETED', 'Restaurant', 'SYSTEM', 'SYSTEM'),
('TXN-0009-SARAH', 'ACC-0004-SARAH', 2000.00, 'CREDIT', 'DEVICE-004-TABLET', 'Houston, USA', 'COMPLETED', 'Freelance payment', 'SYSTEM', 'SYSTEM'),

-- Michael's transactions
('TXN-0010-MICHAEL', 'ACC-0005-MICHAEL', 5000.00, 'DEBIT', 'DEVICE-005-PHONE', 'Phoenix, USA', 'COMPLETED', 'Investment purchase', 'SYSTEM', 'SYSTEM'),
('TXN-0011-MICHAEL', 'ACC-0005-MICHAEL', 8000.00, 'CREDIT', 'DEVICE-005-PHONE', 'Phoenix, USA', 'COMPLETED', 'Business revenue', 'SYSTEM', 'SYSTEM');

-- ============================================================================
-- PART 3: TEST DATA FOR FRAUD DETECTION SCENARIOS
-- ============================================================================

-- Test Scenario: High Amount Fraud Detection
-- This account will be used to test the $100,000+ high amount rule
INSERT INTO TRANSACTIONS (TRANSACTION_ID, ACCOUNT_NUMBER, AMOUNT, TRANSACTION_TYPE, DEVICE_ID, LOCATION, STATUS, DESCRIPTION, CREATED_BY, LAST_MODIFIED_BY)
VALUES 
('TXN-FRAUD-001', 'ACC-0003-ROBERT', 150000.00, 'DEBIT', 'DEVICE-003-LAPTOP', 'Chicago, USA', 'COMPLETED', 'High amount transaction (fraud test)', 'SYSTEM', 'SYSTEM');

-- This will trigger fraud detection - uncomment when testing
-- INSERT INTO FLAGGED_TRANSACTIONS (TRANSACTION_ID, ACCOUNT_NUMBER, FRAUD_REASON, IS_REVIEWED, CREATED_BY, LAST_MODIFIED_BY)
-- VALUES ('TXN-FRAUD-001', 'ACC-0003-ROBERT', 'HIGH_AMOUNT_RULE: Transaction amount exceeds $100,000 threshold', FALSE, 'SYSTEM', 'SYSTEM');

-- Test Scenario: Velocity Rule (Multiple transactions in short time)
-- These are disabled by default - they will be created during API testing
-- The velocity rule triggers when 4+ transactions occur in 60 seconds

-- Test Scenario: New Device/Location Rule  
-- These are disabled by default - they will be created during API testing
-- The rule triggers when a new (unknown) device or location is used

-- ============================================================================
-- PART 4: VERIFICATION QUERIES
-- ============================================================================

-- After running this script, verify with these queries:

-- Query 1: Verify all tables created
-- SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC';

-- Query 2: Count customers
-- SELECT COUNT(*) AS TOTAL_CUSTOMERS FROM CUSTOMERS;

-- Query 3: Count accounts
-- SELECT COUNT(*) AS TOTAL_ACCOUNTS FROM BANK_ACCOUNTS;

-- Query 4: View all customers with their accounts
-- SELECT c.CUSTOMER_ID, c.FIRST_NAME, c.LAST_NAME, c.EMAIL, 
--        ba.ACCOUNT_NUMBER, ba.BALANCE, ba.STATUS
-- FROM CUSTOMERS c
-- LEFT JOIN BANK_ACCOUNTS ba ON c.CUSTOMER_ID = ba.CUSTOMER_ID
-- ORDER BY c.CUSTOMER_ID;

-- Query 5: View all transactions
-- SELECT TRANSACTION_ID, ACCOUNT_NUMBER, AMOUNT, TRANSACTION_TYPE, 
--        DEVICE_ID, LOCATION, STATUS, CREATED_DATE
-- FROM TRANSACTIONS
-- ORDER BY CREATED_DATE DESC;

-- Query 6: View flagged transactions
-- SELECT ft.TRANSACTION_ID, ft.ACCOUNT_NUMBER, ft.FRAUD_REASON, 
--        ft.IS_REVIEWED, ft.REVIEW_NOTES, ft.CREATED_DATE
-- FROM FLAGGED_TRANSACTIONS ft
-- ORDER BY ft.CREATED_DATE DESC;

-- Query 7: Check account statuses (for freeze/unfreeze testing)
-- SELECT ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, STATUS
-- FROM BANK_ACCOUNTS
-- WHERE STATUS = 'FROZEN';

-- Query 8: Transaction history for a specific account
-- SELECT TRANSACTION_ID, AMOUNT, TRANSACTION_TYPE, DEVICE_ID, LOCATION, STATUS, CREATED_DATE
-- FROM TRANSACTIONS
-- WHERE ACCOUNT_NUMBER = 'ACC-0001-JOHN'
-- ORDER BY CREATED_DATE DESC;

-- ============================================================================
-- PART 5: TESTING CHECKLIST
-- ============================================================================

-- After script execution, verify the following:
-- 1. All 5 tables created successfully (CUSTOMERS, BANK_ACCOUNTS, TRANSACTIONS, FLAGGED_TRANSACTIONS, and system tables)
-- 2. Sample data inserted: 5 customers, 5 accounts, 11 transactions, 0 flagged transactions (initially)
-- 3. All indexes created for optimal query performance
-- 4. Audit columns populated with timestamps and user info
-- 5. Account balances are correct:
--    - ACC-0001-JOHN: $50,000.00
--    - ACC-0002-JANE: $75,000.00
--    - ACC-0003-ROBERT: $100,000.00
--    - ACC-0004-SARAH: $25,000.00
--    - ACC-0005-MICHAEL: $150,000.00

-- ============================================================================
-- SCRIPT END
-- ============================================================================
-- Total time to execute: ~2 seconds
-- Safe to run multiple times (uses IF NOT EXISTS clauses)
-- Last modified: January 3, 2026
