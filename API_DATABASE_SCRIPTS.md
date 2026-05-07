# Complete API & Database Scripts Reference Guide

## 🎯 Overview

This document contains all SQL scripts, API requests, and step-by-step instructions needed to set up and demonstrate the Fraud Detection System.

---

## 📋 Table of Contents

1. [Database Scripts](#database-scripts)
2. [API Requests Reference](#api-requests-reference)
3. [Step-by-Step Demo Script](#step-by-step-demo-script)
4. [Common Test Scenarios](#common-test-scenarios)
5. [Troubleshooting SQL Queries](#troubleshooting-sql-queries)

---

## 🗄️ Database Scripts

### Script 1: Initialize H2 Database

**File**: `DB_INITIALIZATION.sql`

**What it does**:
- Creates 5 tables: CUSTOMERS, BANK_ACCOUNTS, TRANSACTIONS, FLAGGED_TRANSACTIONS
- Inserts 5 sample customers
- Inserts 5 sample accounts ($25k-$150k balance)
- Inserts 11 sample transactions
- Creates necessary indexes for performance
- Sets up audit columns

**How to run**:
1. Start application: `mvn spring-boot:run`
2. Open browser: http://localhost:8080/h2-console
3. Login: user=`sa`, password=blank
4. Copy all SQL from DB_INITIALIZATION.sql
5. Paste into H2 console
6. Click "Run"

**Execution time**: ~2 seconds

**Result**: 5 customers ready for testing with sample data

---

### Script 2: Verify Database Setup

After running DB_INITIALIZATION.sql, verify with these queries:

#### Query 2.1: Count Tables
```sql
SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES 
WHERE TABLE_SCHEMA = 'PUBLIC' 
ORDER BY TABLE_NAME;
```

**Expected Result**: 4 tables (CUSTOMERS, BANK_ACCOUNTS, TRANSACTIONS, FLAGGED_TRANSACTIONS)

---

#### Query 2.2: List All Customers
```sql
SELECT CUSTOMER_ID, FIRST_NAME, LAST_NAME, EMAIL, PHONE_NUMBER, IS_ACTIVE 
FROM CUSTOMERS 
ORDER BY CUSTOMER_ID;
```

**Expected Result**:
```
CUST-001-JOHN    | John    | Doe     | john.doe@example.com
CUST-002-JANE    | Jane    | Smith   | jane.smith@example.com
CUST-003-ROBERT  | Robert  | Johnson | robert.j@example.com
CUST-004-SARAH   | Sarah   | Williams| sarah.w@example.com
CUST-005-MICHAEL | Michael | Brown   | michael.b@example.com
```

---

#### Query 2.3: List All Accounts with Balances
```sql
SELECT ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, STATUS 
FROM BANK_ACCOUNTS 
ORDER BY BALANCE DESC;
```

**Expected Result**:
```
ACC-0005-MICHAEL | CUST-005-MICHAEL | 150000.00 | ACTIVE
ACC-0003-ROBERT  | CUST-003-ROBERT  | 100000.00 | ACTIVE
ACC-0002-JANE    | CUST-002-JANE    | 75000.00  | ACTIVE
ACC-0001-JOHN    | CUST-001-JOHN    | 50000.00  | ACTIVE
ACC-0004-SARAH   | CUST-004-SARAH   | 25000.00  | ACTIVE
```

---

#### Query 2.4: View Sample Transactions
```sql
SELECT TRANSACTION_ID, ACCOUNT_NUMBER, AMOUNT, TRANSACTION_TYPE, 
       DEVICE_ID, LOCATION, CREATED_DATE 
FROM TRANSACTIONS 
ORDER BY CREATED_DATE DESC 
LIMIT 5;
```

**Expected Result**: 11 sample transactions showing credits, debits, devices, locations

---

### Script 3: Clean Up (Reset Database)

If you need to start fresh:

```sql
-- Delete flagged transactions
DELETE FROM FLAGGED_TRANSACTIONS;

-- Delete all transactions
DELETE FROM TRANSACTIONS;

-- Delete all accounts
DELETE FROM BANK_ACCOUNTS;

-- Delete all customers
DELETE FROM CUSTOMERS;
```

**Note**: Database will auto-recreate schema on next app restart due to `spring.jpa.hibernate.ddl-auto=create-drop`

---

### Script 4: Demo Fraud Scenarios (Manual Insert)

#### Scenario 4.1: Manual Fraud Flag (for testing dashboard)

If fraud detection doesn't trigger automatically, manually insert:

```sql
-- First, create a high-amount transaction
INSERT INTO TRANSACTIONS 
(TRANSACTION_ID, ACCOUNT_NUMBER, AMOUNT, TRANSACTION_TYPE, DEVICE_ID, LOCATION, STATUS, DESCRIPTION, CREATED_BY)
VALUES 
('TXN-MANUAL-001', 'ACC-0003-ROBERT', 125000, 'DEBIT', 'DEVICE-003-LAPTOP', 'Chicago, USA', 'COMPLETED', 'Manual test', 'SYSTEM');

-- Then flag it
INSERT INTO FLAGGED_TRANSACTIONS 
(TRANSACTION_ID, ACCOUNT_NUMBER, FRAUD_REASON, IS_REVIEWED, CREATED_BY)
VALUES 
('TXN-MANUAL-001', 'ACC-0003-ROBERT', 'HIGH_AMOUNT_RULE: Transaction amount exceeds $100,000 threshold', FALSE, 'SYSTEM');
```

Then refresh admin dashboard to see the flagged transaction.

---

#### Scenario 4.2: Freeze Account Manually

```sql
-- Freeze an account for testing unfreeze workflow
UPDATE BANK_ACCOUNTS 
SET STATUS = 'FROZEN', LAST_MODIFIED_DATE = CURRENT_TIMESTAMP, LAST_MODIFIED_BY = 'ADMIN'
WHERE ACCOUNT_NUMBER = 'ACC-0001-JOHN';

-- Verify it's frozen
SELECT ACCOUNT_NUMBER, STATUS FROM BANK_ACCOUNTS WHERE ACCOUNT_NUMBER = 'ACC-0001-JOHN';
```

---

#### Scenario 4.3: Unfreeze Account

```sql
-- Unfreeze the account
UPDATE BANK_ACCOUNTS 
SET STATUS = 'ACTIVE', LAST_MODIFIED_DATE = CURRENT_TIMESTAMP, LAST_MODIFIED_BY = 'ADMIN'
WHERE ACCOUNT_NUMBER = 'ACC-0001-JOHN';

-- Verify it's unfrozen
SELECT ACCOUNT_NUMBER, STATUS FROM BANK_ACCOUNTS WHERE ACCOUNT_NUMBER = 'ACC-0001-JOHN';
```

---

## 📡 API Requests Reference

### Base URL
```
http://localhost:8080
```

---

### REQUEST GROUP 1: Customer Management

#### Request 1.1: Create Customer
```
POST /api/customers
Content-Type: application/json

{
  "firstName": "Demo",
  "lastName": "User",
  "email": "demo@example.com",
  "phoneNumber": "+1-555-9999",
  "address": "123 Demo St, City, State"
}
```

**Expected Response** (201 Created):
```json
{
  "customerId": "CUST-1704131400000-a1b2c3d4",
  "firstName": "Demo",
  "lastName": "User",
  "email": "demo@example.com",
  "phoneNumber": "+1-555-9999",
  "address": "123 Demo St, City, State",
  "active": true
}
```

**Save the customerId** - you'll need it for account creation!

---

#### Request 1.2: Get Customer
```
GET /api/customers/{customerId}
```

**Example**:
```
GET /api/customers/CUST-001-JOHN
```

**Expected Response** (200 OK):
```json
{
  "customerId": "CUST-001-JOHN",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phoneNumber": "+1-555-0001",
  "address": "123 Main St, New York, NY 10001",
  "active": true
}
```

---

### REQUEST GROUP 2: Account Management

#### Request 2.1: Create Account
```
POST /api/accounts
Content-Type: application/json

{
  "customerId": "CUST-001-JOHN",
  "initialBalance": 50000
}
```

**Expected Response** (201 Created):
```json
{
  "accountNumber": "ACC-0001-DEMO",
  "customerId": "CUST-001-JOHN",
  "balance": 50000.00,
  "status": "ACTIVE"
}
```

**Save the accountNumber** - you'll need it for transactions!

---

#### Request 2.2: Get Account
```
GET /api/accounts/{accountNumber}
```

**Example**:
```
GET /api/accounts/ACC-0001-JOHN
```

**Expected Response** (200 OK):
```json
{
  "accountNumber": "ACC-0001-JOHN",
  "customerId": "CUST-001-JOHN",
  "balance": 50000.00,
  "status": "ACTIVE"
}
```

---

### REQUEST GROUP 3: Normal Transactions

#### Request 3.1: Credit Transaction (Deposit)
```
POST /api/accounts/{accountNumber}/credit
Content-Type: application/json

{
  "amount": 1000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Salary deposit"
}
```

**Example**:
```
POST /api/accounts/ACC-0001-JOHN/credit
```

**Expected Response** (200 OK):
```json
{
  "transactionId": "TXN-1704131400001-xyz123",
  "accountNumber": "ACC-0001-JOHN",
  "amount": 1000.00,
  "transactionType": "CREDIT",
  "status": "COMPLETED",
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "balanceAfter": 51000.00,
  "description": "Salary deposit"
}
```

---

#### Request 3.2: Debit Transaction (Withdrawal)
```
POST /api/accounts/{accountNumber}/debit
Content-Type: application/json

{
  "amount": 500,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "ATM withdrawal"
}
```

**Example**:
```
POST /api/accounts/ACC-0001-JOHN/debit
```

**Expected Response** (200 OK):
```json
{
  "transactionId": "TXN-1704131400002-xyz124",
  "accountNumber": "ACC-0001-JOHN",
  "amount": 500.00,
  "transactionType": "DEBIT",
  "status": "COMPLETED",
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "balanceAfter": 50500.00,
  "description": "ATM withdrawal"
}
```

---

#### Request 3.3: Get Account Transactions
```
GET /api/accounts/{accountNumber}/transactions
```

**Example**:
```
GET /api/accounts/ACC-0001-JOHN/transactions
```

**Expected Response** (200 OK):
```json
[
  {
    "transactionId": "TXN-0003-JOHN",
    "accountNumber": "ACC-0001-JOHN",
    "amount": 250.00,
    "transactionType": "DEBIT",
    "status": "COMPLETED",
    "deviceId": "DEVICE-001-IPHONE",
    "location": "New York, USA",
    "createdDate": "2026-01-03T10:15:00"
  },
  ...
]
```

---

#### Request 3.4: Get Single Transaction
```
GET /api/transactions/{transactionId}
```

**Example**:
```
GET /api/transactions/TXN-0001-JOHN
```

**Expected Response** (200 OK):
```json
{
  "transactionId": "TXN-0001-JOHN",
  "accountNumber": "ACC-0001-JOHN",
  "amount": 500.00,
  "transactionType": "DEBIT",
  "status": "COMPLETED",
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "createdDate": "2026-01-03T10:15:00"
}
```

---

### REQUEST GROUP 4: Fraud Detection Tests

#### Request 4.1: HIGH AMOUNT FRAUD ($150,000+)
```
POST /api/accounts/{accountNumber}/debit
Content-Type: application/json

{
  "amount": 150000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "High amount test"
}
```

**Expected Response** (403 Forbidden):
```json
{
  "timestamp": "2026-01-03T10:30:45",
  "status": 403,
  "error": "Fraud Detected",
  "message": "HIGH_AMOUNT_RULE: Transaction amount exceeds $100,000 threshold"
}
```

**Result**: Account is FROZEN, transaction is flagged for admin review

---

#### Request 4.2: VELOCITY FRAUD (4+ transactions in 60 seconds)

**Step 1**: Create test account with sufficient balance (use Request 2.1)

**Step 2**: Run these 4 transactions in quick succession (within 60 seconds):

```
POST /api/accounts/{accountNumber}/debit
Content-Type: application/json

{
  "amount": 100,
  "deviceId": "DEVICE-VELOCITY-001",
  "location": "New York, USA",
  "description": "Velocity test 1"
}
```

Repeat 3 more times (transactions 2, 3, 4)

**Expected**:
- Transactions 1-3: Status 200 OK (accepted)
- Transaction 4: Status 403 Forbidden with message "VELOCITY_RULE: Detected 4 transactions from account in 60 seconds"

**Result**: Account is FROZEN on 4th transaction

---

#### Request 4.3: NEW DEVICE FRAUD

```
POST /api/accounts/{accountNumber}/debit
Content-Type: application/json

{
  "amount": 1000,
  "deviceId": "DEVICE-UNKNOWN-999",
  "location": "New York, USA",
  "description": "New device test"
}
```

**Expected Response** (403 Forbidden) - if device is truly unknown:
```json
{
  "timestamp": "2026-01-03T10:35:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "NEW_DEVICE_LOCATION_RULE: Unknown device ID or location detected"
}
```

---

#### Request 4.4: NEW LOCATION FRAUD

```
POST /api/accounts/{accountNumber}/debit
Content-Type: application/json

{
  "amount": 1000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "Tokyo, Japan",
  "description": "New location test"
}
```

**Expected Response** (403 Forbidden) - if location is truly unknown:
```json
{
  "timestamp": "2026-01-03T10:36:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "NEW_DEVICE_LOCATION_RULE: Unknown device ID or location detected"
}
```

---

### REQUEST GROUP 5: Error Scenarios

#### Request 5.1: Insufficient Balance
```
POST /api/accounts/{accountNumber}/debit
Content-Type: application/json

{
  "amount": 999999,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Insufficient funds test"
}
```

**Expected Response** (400 Bad Request):
```json
{
  "timestamp": "2026-01-03T10:40:00",
  "status": 400,
  "error": "Insufficient Balance",
  "message": "Account balance insufficient for transaction. Required: $999,999.00, Available: $50,000.00"
}
```

---

#### Request 5.2: Account Not Found
```
GET /api/accounts/ACC-INVALID
```

**Expected Response** (404 Not Found):
```json
{
  "timestamp": "2026-01-03T10:41:00",
  "status": 404,
  "error": "Not Found",
  "message": "Account not found with account number: ACC-INVALID"
}
```

---

#### Request 5.3: Frozen Account
```
POST /api/accounts/ACC-FROZEN/debit
Content-Type: application/json

{
  "amount": 100,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Test on frozen account"
}
```

**Expected Response** (400 Bad Request):
```json
{
  "timestamp": "2026-01-03T10:42:00",
  "status": 400,
  "error": "Frozen Account",
  "message": "Account is frozen due to fraud detection. Contact admin to unfreeze."
}
```

---

### REQUEST GROUP 6: Admin Operations (UI-based)

These are accessed via browser/Thymeleaf UI, not direct API:

#### Admin 6.1: Dashboard
```
GET /admin/dashboard
```
**Login Required**: admin / admin123

**Shows**: List of all flagged transactions with summary stats

---

#### Admin 6.2: Transaction Detail & Review
```
GET /admin/flagged/{transactionId}
POST /admin/flagged/{transactionId}/review
```

**POST Body**:
```
reviewNotes: "Customer confirmed transaction. No fraud detected. Account to be unfrozen."
```

---

#### Admin 6.3: Account Management
```
GET /admin/account/{accountNumber}
POST /admin/account/{accountNumber}/freeze
POST /admin/account/{accountNumber}/unfreeze
```

---

## 📝 Step-by-Step Demo Script

### Demo Sequence (36 Minutes)

**Minute 0-2: Introduction**
```
"I'll show you a Fraud Detection System that monitors financial 
transactions in real-time using event-driven architecture with 3 
configurable fraud rules."
```

**Minute 2-5: Show Landing Page**
```
URL: http://localhost:8080/
Show 6 key features
Click "Admin Dashboard" link
```

**Minute 5-8: Create Customer & Account (Postman)**
```
Request 1.1: Create Customer (copy customerId)
Request 2.1: Create Account (copy accountNumber)
Explain auto-generated IDs
```

**Minute 8-10: Normal Transactions**
```
Request 3.1: Credit $1,000 (balance increases)
Request 3.2: Debit $500 (balance decreases)
Explain device/location tracking
```

**Minute 10-13: High Amount Fraud**
```
Request 4.1: Debit $150,000 (403 Fraud Detected)
Explain: Amount > $100k triggers fraud
Explain: Account is auto-frozen
```

**Minute 13-15: Frozen Account Test**
```
Request 5.3: Try transaction on frozen account (400 error)
Explain: Protects customer from further unauthorized activity
```

**Minute 15-20: Admin Dashboard**
```
URL: http://localhost:8080/admin/dashboard
Login: admin / admin123
Show flagged transactions list
Click "View" to see details
Click "Account" to manage
Add review notes
Show unfreeze button
```

**Minute 20-25: Database Verification**
```
URL: http://localhost:8080/h2-console
Query 2.3: List all accounts
Query 2.4: View transactions
Show CREATED_DATE, CREATED_BY columns (audit trail)
```

**Minute 25-28: Architecture Explanation**
```
Explain 7-layer architecture
Explain event-driven async processing
Explain 3 fraud detection rules
```

**Minute 28-30: Key Differentiators**
```
Async fraud detection (fast response)
3 independent rules
Admin dashboard for operations
Complete audit trail
Configurable thresholds
```

**Minute 30-33: Closing & Next Steps**
```
"This system is production-ready with Spring Boot, uses 
event-driven architecture, and includes complete audit trails 
for compliance. Ready for questions!"
```

**Minute 33-36: Buffer for unexpected issues or slow response**

---

## 🧪 Common Test Scenarios

### Scenario 1: Test High Amount Rule (5 minutes)

```sql
-- 1. Create test account
POST /api/accounts
{
  "customerId": "CUST-001-JOHN",
  "initialBalance": 200000
}
-- Save: ACC-TEST-001

-- 2. Verify balance is sufficient
GET /api/accounts/ACC-TEST-001
-- Expected: Balance = $200,000

-- 3. Try to withdraw $150,000 (exceeds $100k threshold)
POST /api/accounts/ACC-TEST-001/debit
{
  "amount": 150000,
  "deviceId": "DEVICE-TEST-001",
  "location": "Test City",
  "description": "High amount test"
}
-- Expected: 403 Fraud Detected

-- 4. Verify account is frozen
GET /api/accounts/ACC-TEST-001
-- Expected: Status = FROZEN

-- 5. Verify transaction is flagged
SELECT * FROM FLAGGED_TRANSACTIONS 
WHERE ACCOUNT_NUMBER = 'ACC-TEST-001';
-- Expected: Shows fraud reason = HIGH_AMOUNT_RULE
```

---

### Scenario 2: Test Velocity Rule (7 minutes)

```sql
-- 1. Create test account
POST /api/accounts
{
  "customerId": "CUST-002-JANE",
  "initialBalance": 10000
}
-- Save: ACC-VEL-001

-- 2. Send 3 quick transactions (should succeed)
POST /api/accounts/ACC-VEL-001/debit { amount: 100, ... }
POST /api/accounts/ACC-VEL-001/debit { amount: 100, ... }
POST /api/accounts/ACC-VEL-001/debit { amount: 100, ... }
-- Expected: All 200 OK

-- 3. Send 4th transaction immediately
POST /api/accounts/ACC-VEL-001/debit { amount: 100, ... }
-- Expected: 403 Fraud Detected (VELOCITY_RULE)

-- 4. Verify account is frozen
GET /api/accounts/ACC-VEL-001
-- Expected: Status = FROZEN
```

---

### Scenario 3: Test New Device Rule (5 minutes)

```sql
-- 1. Create account and do normal transaction with known device
POST /api/accounts/ACC-DEVICE-001/credit
{
  "amount": 5000,
  "deviceId": "DEVICE-KNOWN-001",
  "location": "New York",
  "description": "Known device"
}
-- Expected: 200 OK

-- 2. Try unknown device
POST /api/accounts/ACC-DEVICE-001/debit
{
  "amount": 1000,
  "deviceId": "DEVICE-UNKNOWN-999",
  "location": "New York",
  "description": "Unknown device"
}
-- Expected: 403 Fraud Detected (if device is truly new)
```

---

### Scenario 4: Admin Review Workflow (8 minutes)

```sql
-- 1. Create fraud (use high amount request)
POST /api/accounts/ACC-ADMIN-001/debit
{
  "amount": 150000,
  ...
}
-- Expected: 403 Fraud Detected

-- 2. Go to admin dashboard
GET /admin/dashboard
-- Login: admin / admin123
-- See flagged transaction in list

-- 3. Click "View" to see details
GET /admin/flagged/{transactionId}
-- See transaction details

-- 4. Add review notes
POST /admin/flagged/{transactionId}/review
{
  "reviewNotes": "Reviewed and confirmed as fraud. Account frozen."
}
-- Expected: Transaction marked as reviewed

-- 5. Unfreeze account
POST /admin/account/ACC-ADMIN-001/unfreeze
-- Expected: Status = ACTIVE

-- 6. Verify unfreeze
GET /api/accounts/ACC-ADMIN-001
-- Expected: Status = ACTIVE

-- 7. Try transaction on unfrozen account
POST /api/accounts/ACC-ADMIN-001/debit
{
  "amount": 100,
  ...
}
-- Expected: 200 OK (now allowed)
```

---

## 🔧 Troubleshooting SQL Queries

### Query T1: Check All Accounts & Their Status
```sql
SELECT ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, STATUS, CREATED_DATE 
FROM BANK_ACCOUNTS 
ORDER BY CREATED_DATE DESC;
```

**Use when**: Verifying accounts exist, checking freeze status

---

### Query T2: Find All Flagged Transactions for an Account
```sql
SELECT ft.TRANSACTION_ID, ft.FRAUD_REASON, ft.IS_REVIEWED, 
       ft.REVIEW_NOTES, ft.CREATED_DATE
FROM FLAGGED_TRANSACTIONS ft
WHERE ft.ACCOUNT_NUMBER = 'ACC-0001-JOHN'
ORDER BY ft.CREATED_DATE DESC;
```

**Use when**: Verifying fraud detection triggered, checking admin reviews

---

### Query T3: View Recent Transactions for Velocity Check
```sql
SELECT TRANSACTION_ID, AMOUNT, CREATED_DATE, DEVICE_ID, LOCATION
FROM TRANSACTIONS
WHERE ACCOUNT_NUMBER = 'ACC-0001-JOHN'
  AND CREATED_DATE > DATEADD('SECOND', -60, CURRENT_TIMESTAMP)
ORDER BY CREATED_DATE DESC;
```

**Use when**: Checking velocity rule triggers, time window analysis

---

### Query T4: View Complete Audit Trail
```sql
SELECT TRANSACTION_ID, AMOUNT, CREATED_DATE, CREATED_BY, 
       LAST_MODIFIED_DATE, LAST_MODIFIED_BY
FROM TRANSACTIONS
WHERE ACCOUNT_NUMBER = 'ACC-0001-JOHN'
ORDER BY CREATED_DATE DESC;
```

**Use when**: Checking audit compliance, proving who did what when

---

### Query T5: Find Frozen Accounts
```sql
SELECT ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, 
       STATUS, LAST_MODIFIED_DATE, LAST_MODIFIED_BY
FROM BANK_ACCOUNTS
WHERE STATUS = 'FROZEN'
ORDER BY LAST_MODIFIED_DATE DESC;
```

**Use when**: Checking which accounts need admin attention

---

### Query T6: Verify Device/Location History
```sql
SELECT DISTINCT DEVICE_ID, LOCATION, COUNT(*) as USAGE_COUNT
FROM TRANSACTIONS
WHERE ACCOUNT_NUMBER = 'ACC-0001-JOHN'
GROUP BY DEVICE_ID, LOCATION
ORDER BY USAGE_COUNT DESC;
```

**Use when**: Understanding device/location fraud rule triggers

---

## 📌 Important Notes

1. **All API IDs are case-sensitive** - Save them exactly as returned
2. **Fraud detection requires prior transactions** - New device/location rule needs history
3. **Timestamps are in UTC** - Check timezone if times look off
4. **Audit columns are auto-populated** - Don't insert them manually
5. **H2 is in-memory** - Restarts when application restarts
6. **Async processing takes 1-2 seconds** - Account freeze isn't instant in DB

---

**Last Updated**: January 3, 2026  
**Status**: Complete Reference Guide  
**Ready for**: Interview, Demo, Testing

