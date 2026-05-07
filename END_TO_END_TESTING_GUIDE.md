# End-to-End Testing Guide - Step by Step

## 📌 Complete Walkthrough: Create Customer → Account → Transactions → Fraud Detection → Admin Review

---

## Prerequisites

Before you start, ensure:
- ✅ Application is running: `mvn spring-boot:run`
- ✅ Port 8080 is accessible: http://localhost:8080/
- ✅ Postman is open with collection imported
- ✅ Browser tabs ready (Home, Admin Dashboard, H2 Console)

---

## Phase 1: Home Page Walkthrough (2 min)

### Step 1.1: Navigate to Home Page
**URL:** `http://localhost:8080/`

**What You'll See:**
- Fraud Detection System header
- 6 key features listed
- "Admin Dashboard" link
- System description

**Why This Matters:**
- Confirms application is running
- Shows Spring Boot + Thymeleaf rendering works

---

## Phase 2: Create Test Data via Postman (5 min)

### Step 2.1: Create a New Customer
**In Postman:**

1. Select **POST** `/api/customers` request
2. Set **Body** to `raw` JSON:
```json
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "555-1234-5678"
}
```

3. Click **Send**

**Expected Response (Status 201):**
```json
{
  "id": 1,
  "customerId": "CUST-a1b2c3d4",
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "555-1234-5678",
  "active": true,
  "createdAt": "2026-01-03T10:30:00"
}
```

**⚠️ CRITICAL:** Copy the `id` value from response (e.g., `1`). You'll need this for the next step.

**Why This Works:**
- ✅ CustomerService.createCustomer(CustomerDTO) receives JSON body
- ✅ Auto-generates unique customerId
- ✅ Sets active=true by default
- ✅ Returns 201 Created status

---

### Step 2.2: Create a Bank Account for the Customer
**In Postman:**

1. Select **POST** `/api/accounts` request
2. Set **Params** (or URL query string):
   ```
   customerId: 1
   initialBalance: 50000
   ```
   (Replace `1` with the id from Step 2.1)

3. Click **Send**

**Expected Response (Status 201):**
```json
{
  "id": 1,
  "accountNumber": "ACC-e5f6g7h8",
  "customerId": 1,
  "balance": 50000.00,
  "status": "ACTIVE",
  "createdAt": "2026-01-03T10:31:00"
}
```

**⚠️ CRITICAL:** Copy the `accountNumber` value (e.g., `ACC-e5f6g7h8`). You'll need this for all transaction tests.

**Why This Works:**
- ✅ BankAccountService.createBankAccount(Long customerId, BigDecimal initialBalance)
- ✅ Auto-generates unique accountNumber
- ✅ Validates customer exists (foreign key)
- ✅ Sets status to ACTIVE
- ✅ Returns 201 Created

---

### Step 2.3: Verify in H2 Console
**URL:** `http://localhost:8080/h2-console`

**Connection:**
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: (blank)

**Run Query:**
```sql
SELECT * FROM CUSTOMERS WHERE CUSTOMER_ID LIKE 'CUST-%' ORDER BY CREATED_AT DESC LIMIT 1;
```

**What You Should See:**
- Your newly created customer record
- Confirms data persisted to database
- Shows audit fields: CREATED_AT, UPDATED_AT, CREATED_BY, UPDATED_BY

**Run Query:**
```sql
SELECT * FROM BANK_ACCOUNTS WHERE ACCOUNT_NUMBER LIKE 'ACC-%' ORDER BY CREATED_AT DESC LIMIT 1;
```

**What You Should See:**
- Your newly created account
- Balance: 50000.00
- Status: ACTIVE

---

## Phase 3: Normal Transactions (No Fraud) - 5 min

### Step 3.1: Credit Transaction (Deposit)
**In Postman:**

1. Select **POST** `/api/accounts/{accountNumber}/credit` request
2. Replace `{accountNumber}` with your account number (from Step 2.2)
   - Example URL: `http://localhost:8080/api/accounts/ACC-e5f6g7h8/credit`

3. Set **Body** to raw JSON:
```json
{
  "amount": 5000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Direct Deposit"
}
```

4. Click **Send**

**Expected Response (Status 200):**
```json
{
  "transactionId": "TXN-abc123def456",
  "accountNumber": "ACC-e5f6g7h8",
  "amount": 5000.00,
  "transactionType": "CREDIT",
  "status": "COMPLETED",
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "balanceAfter": 55000.00,
  "createdAt": "2026-01-03T10:32:00"
}
```

**What This Demonstrates:**
- ✅ Transaction processed successfully
- ✅ Balance updated correctly (50000 + 5000 = 55000)
- ✅ Device and location tracked
- ✅ 200 OK status (normal transaction)
- ✅ Not flagged as fraud

---

### Step 3.2: Debit Transaction (Withdrawal)
**In Postman:**

1. Select **POST** `/api/accounts/{accountNumber}/debit` request
2. Use same account number

3. Set **Body** to raw JSON:
```json
{
  "amount": 1000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "ATM Withdrawal"
}
```

4. Click **Send**

**Expected Response (Status 200):**
```json
{
  "transactionId": "TXN-xyz789uvw012",
  "accountNumber": "ACC-e5f6g7h8",
  "amount": 1000.00,
  "transactionType": "DEBIT",
  "status": "COMPLETED",
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "balanceAfter": 54000.00,
  "createdAt": "2026-01-03T10:33:00"
}
```

**What This Demonstrates:**
- ✅ Debit transaction successful
- ✅ Balance decreased (55000 - 1000 = 54000)
- ✅ Sufficient balance check passed
- ✅ Normal transaction (no fraud)

---

### Step 3.3: Verify Normal Transactions in Database
**In H2 Console:**

```sql
SELECT TRANSACTION_ID, ACCOUNT_NUMBER, AMOUNT, TRANSACTION_TYPE, STATUS, DEVICE_ID, LOCATION
FROM TRANSACTIONS 
WHERE ACCOUNT_NUMBER = 'ACC-e5f6g7h8'
ORDER BY CREATED_AT DESC;
```

**What You Should See:**
- 2 transactions: CREDIT and DEBIT
- Both have STATUS = 'COMPLETED'
- Balance calculations are correct
- Device and location stored

---

## Phase 4: Trigger Fraud Detection - High Amount Rule (5 min)

### Step 4.1: Attempt High Amount Transaction
**In Postman:**

1. Select **POST** `/api/accounts/{accountNumber}/debit` request
2. Use same account number

3. Set **Body** to raw JSON:
```json
{
  "amount": 150000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Large withdrawal - FRAUD TEST"
}
```

4. Click **Send**

**Expected Response (Status 403):**
```json
{
  "timestamp": "2026-01-03T10:34:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "HIGH_AMOUNT_RULE: Transaction amount $150000.00 exceeds limit $100000.00"
}
```

**Critical Observations:**
- ❌ Status is **403 Forbidden** (transaction rejected)
- ✅ Fraud rule detected: HIGH_AMOUNT_RULE
- ✅ Account is now **FROZEN** (happens in background)
- ⚠️ Money NOT deducted from account (balance still 54000)

**Why This Works:**
```
1. TransactionService attempts to create transaction
2. FraudDetectionService.detectFraud() runs async
3. Amount ($150k) > threshold ($100k) → FRAUD
4. BankAccountService.freezeAccount() called
5. FlaggedTransaction record created
6. Transaction API returns 403 response
```

---

### Step 4.2: Verify Account is Frozen
**In Postman:**

1. Select **POST** `/api/accounts/{accountNumber}/debit` request (same account)

2. Try normal transaction:
```json
{
  "amount": 100,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Test - should fail"
}
```

3. Click **Send**

**Expected Response (Status 400):**
```json
{
  "timestamp": "2026-01-03T10:35:00",
  "status": 400,
  "error": "Frozen Account",
  "message": "Account is frozen due to fraud detection. Contact admin to unfreeze."
}
```

**What This Demonstrates:**
- ✅ Account status is now FROZEN
- ✅ ALL transactions blocked (not just large ones)
- ✅ Protection activated automatically
- ✅ Customer must contact admin

---

### Step 4.3: Verify in Database
**In H2 Console:**

```sql
SELECT ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, STATUS
FROM BANK_ACCOUNTS 
WHERE ACCOUNT_NUMBER = 'ACC-e5f6g7h8';
```

**What You Should See:**
- Status: **FROZEN** (changed from ACTIVE)
- Balance: 54000 (unchanged - fraud transaction rejected)

```sql
SELECT TRANSACTION_ID, ACCOUNT_NUMBER, FRAUD_REASON, IS_REVIEWED
FROM FLAGGED_TRANSACTIONS 
WHERE ACCOUNT_NUMBER = 'ACC-e5f6g7h8';
```

**What You Should See:**
- Transaction flagged with reason: HIGH_AMOUNT_RULE
- IS_REVIEWED: false (pending admin review)

---

## Phase 5: Admin Dashboard - Review & Unfreeze (5 min)

### Step 5.1: Login to Admin Dashboard
**URL:** `http://localhost:8080/admin/dashboard`

**Credentials:**
- Username: `admin`
- Password: `admin123`

**What You'll See:**
- Dashboard title: "Admin Dashboard"
- Summary box showing statistics
- Table with flagged transactions
- Your high-amount fraud should appear in the list

---

### Step 5.2: View Flagged Transaction Details
**In Dashboard:**

1. Look for the flagged transaction row
2. Click **"View"** button

**What You'll See:**
- Red alert box: "⚠️ FRAUD DETECTED"
- Transaction details:
  - Transaction ID
  - Account Number
  - Amount: $150,000
  - Device ID: DEVICE-001-IPHONE
  - Location: New York, USA
  - Timestamp
- **Fraud Reason:** HIGH_AMOUNT_RULE
- **Status:** Unreviewed

---

### Step 5.3: Add Review Notes
**In Transaction Details Page:**

1. Scroll down to "Review Notes" section
2. Enter review notes:
```
Reviewed by Admin. Customer contacted.
Confirmed transaction is legitimate business payment.
Account to be unfrozen.
```

3. Click **"Submit Review"** button

**Expected:**
- Page redirects to dashboard
- Transaction status changes to **"Reviewed"**
- Review notes are saved with timestamp

---

### Step 5.4: Access Account Management
**In Dashboard:**

1. Find the same transaction row
2. Click **"Account"** button

**What You'll See:**
- Account Details:
  - Account Number: ACC-e5f6g7h8
  - Customer ID: 1
  - Current Balance: 54000
  - **Status: FROZEN** (red alert)
- Action buttons:
  - **"Unfreeze Account"** button (red/prominent)
- List of all flagged transactions for this account

---

### Step 5.5: Unfreeze the Account
**In Account Management Page:**

1. Click **"Unfreeze Account"** button

**Expected:**
- Status changes from **FROZEN** to **ACTIVE** (green)
- Success message appears
- Button changes to "Freeze Account"

**What This Enables:**
- ✅ Customer can now make transactions again
- ✅ Account is restored to normal
- ✅ Audit trail shows who unfroze it and when

---

### Step 5.6: Verify Account is Unfrozen
**In Postman:**

1. Select **POST** `/api/accounts/{accountNumber}/debit` request

2. Try a normal transaction:
```json
{
  "amount": 100,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Test after unfreeze"
}
```

3. Click **Send**

**Expected Response (Status 200):**
```json
{
  "transactionId": "TXN-zzz999aaa111",
  "accountNumber": "ACC-e5f6g7h8",
  "amount": 100.00,
  "transactionType": "DEBIT",
  "status": "COMPLETED",
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "balanceAfter": 53900.00,
  "createdAt": "2026-01-03T10:36:00"
}
```

**What This Demonstrates:**
- ✅ Account is now ACTIVE
- ✅ Transactions work again
- ✅ Balance is correct (54000 - 100 = 53900)
- ✅ Fraud control was temporary & reversible

---

## Phase 6: Velocity Fraud Rule Test (Optional - 5 min)

### Step 6.1: Create Second Test Account
**In Postman:**

1. Create a **new customer** with different email:
```json
{
  "name": "Jane Smith",
  "email": "jane.smith@example.com",
  "phone": "555-9876-5432"
}
```

**Save the id** from response.

2. Create **bank account** for Jane:
   - customerId: (Jane's id)
   - initialBalance: 100000

**Save the accountNumber** from response.

---

### Step 6.2: Perform 4 Rapid Transactions
**In Postman:**

Perform these 4 transactions **in rapid succession** (within 10 seconds):

**Transaction 1:**
```
POST /api/accounts/{accountNumber}/debit
{
  "amount": 1000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Velocity Test 1"
}
```
**Result:** ✅ 200 OK

**Transaction 2:** (5 seconds later)
```
POST /api/accounts/{accountNumber}/debit
{
  "amount": 1000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Velocity Test 2"
}
```
**Result:** ✅ 200 OK

**Transaction 3:** (5 seconds later)
```
POST /api/accounts/{accountNumber}/debit
{
  "amount": 1000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Velocity Test 3"
}
```
**Result:** ✅ 200 OK

**Transaction 4:** (Immediately)
```
POST /api/accounts/{accountNumber}/debit
{
  "amount": 1000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Velocity Test 4"
}
```
**Result:** ❌ **403 Fraud Detected**

**Expected Response for Transaction 4:**
```json
{
  "timestamp": "2026-01-03T10:37:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "VELOCITY_RULE: Detected 4 transactions from account in 60 seconds"
}
```

**What This Demonstrates:**
- ✅ Rule: 4+ transactions in 60 seconds = FRAUD
- ✅ First 3 transactions succeed
- ✅ 4th transaction is rejected
- ✅ Account auto-freezes
- ✅ Prevents rapid account takeover

---

### Step 6.3: Verify in Dashboard
**In Admin Dashboard:**

1. Refresh the page
2. New flagged transaction should appear for Jane's account
3. Fraud reason: **VELOCITY_RULE**

---

## Phase 7: New Device/Location Fraud Test (Optional - 5 min)

### Step 7.1: Create Third Test Account
**In Postman:**

1. Create a **new customer**:
```json
{
  "name": "Bob Johnson",
  "email": "bob.johnson@example.com",
  "phone": "555-5555-5555"
}
```

2. Create **bank account**:
   - initialBalance: 50000

3. Make **2 normal transactions** with same device/location:
```json
{
  "amount": 1000,
  "deviceId": "DEVICE-001-LAPTOP",
  "location": "New York, USA",
  "description": "Normal transaction 1"
}
```

```json
{
  "amount": 500,
  "deviceId": "DEVICE-001-LAPTOP",
  "location": "New York, USA",
  "description": "Normal transaction 2"
}
```

**Result:** Both ✅ 200 OK (establishes known device/location)

---

### Step 7.2: Attempt Transaction from Unknown Device
**In Postman:**

```json
{
  "amount": 2000,
  "deviceId": "DEVICE-UNKNOWN-IPHONE",
  "location": "New York, USA",
  "description": "Unknown device test"
}
```

**Expected Response (Status 403):**
```json
{
  "timestamp": "2026-01-03T10:38:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "NEW_DEVICE_LOCATION_RULE: Unknown device ID or location detected for this account"
}
```

**What This Demonstrates:**
- ✅ System learns known devices from first transactions
- ✅ New/unknown device triggers fraud detection
- ✅ Prevents card cloning/theft
- ✅ Account auto-freezes

---

### Step 7.3: Verify in Dashboard
**In Admin Dashboard:**

- New flagged transaction appears
- Fraud reason: **NEW_DEVICE_LOCATION_RULE**
- Timestamp shows when detected

---

## Phase 8: Complete Database Audit Trail (5 min)

### Step 8.1: View All Transactions
**In H2 Console:**

```sql
SELECT TRANSACTION_ID, ACCOUNT_NUMBER, AMOUNT, TRANSACTION_TYPE, STATUS, CREATED_AT
FROM TRANSACTIONS 
ORDER BY CREATED_AT DESC 
LIMIT 10;
```

**What You'll See:**
- All transactions (normal and attempted fraud)
- Status shows which were accepted/rejected
- Timestamps in exact order

---

### Step 8.2: View All Flagged Transactions
**In H2 Console:**

```sql
SELECT TRANSACTION_ID, ACCOUNT_NUMBER, FRAUD_REASON, IS_REVIEWED, REVIEWED_BY, REVIEW_NOTES, CREATED_AT
FROM FLAGGED_TRANSACTIONS 
ORDER BY CREATED_AT DESC;
```

**What You'll See:**
- All 3 fraud detections (High Amount, Velocity, New Device)
- Which ones are reviewed
- Review notes from admin
- Who reviewed them

---

### Step 8.3: View Account Status Changes
**In H2 Console:**

```sql
SELECT ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, STATUS, CREATED_AT, UPDATED_AT
FROM BANK_ACCOUNTS 
ORDER BY UPDATED_AT DESC;
```

**What You'll See:**
- Accounts that were frozen and unfrozen
- Status change audit trail
- Current balance (fraud transactions didn't deduct money)

---

### Step 8.4: View Audit Trail (CreatedBy/LastModifiedBy)
**In H2 Console:**

```sql
SELECT TRANSACTION_ID, AMOUNT, CREATED_BY, CREATED_AT, LAST_MODIFIED_BY, LAST_MODIFIED_AT
FROM TRANSACTIONS 
LIMIT 5;
```

**What You'll See:**
- Who created each transaction (usually 'SYSTEM' or API user)
- When it was created and modified
- Complete audit compliance

---

## Quick Reference: Status Codes

| Code | Meaning | Example |
|------|---------|---------|
| **200** | Success - Normal transaction | Credit/debit worked |
| **201** | Created - New resource | Customer/account created |
| **400** | Bad Request - Frozen account | Can't transact on frozen account |
| **403** | Forbidden - Fraud detected | High amount, velocity, new device |
| **404** | Not found - Invalid account | Account doesn't exist |
| **500** | Server error | Unexpected error |

---

## Troubleshooting Common Issues

### Issue: "Customer not found" when creating account
**Solution:** 
- Make sure you copied the correct `id` from customer creation
- Use the `id` field (numeric), not `customerId`

### Issue: Transaction says "Insufficient balance"
**Solution:**
- Check balance in H2 console
- Amount cannot exceed current balance
- Fraud transactions don't affect balance

### Issue: "Account not found" error
**Solution:**
- Verify account number is correct from account creation response
- Check account exists in H2 console

### Issue: Admin dashboard shows no flagged transactions
**Solution:**
- Make sure you actually triggered fraud (amount > 100000)
- Check H2 console for FLAGGED_TRANSACTIONS table
- Refresh browser page

### Issue: Can't login to admin dashboard
**Solution:**
- Username: `admin` (lowercase)
- Password: `admin123` (no spaces)
- Clear browser cookies
- Try incognito mode

---

## End-to-End Timeline Summary

| Step | Action | Time | Expected Result |
|------|--------|------|-----------------|
| 1 | Create Customer | 1 min | 201 Created + customerId |
| 2 | Create Account | 1 min | 201 Created + accountNumber |
| 3 | Credit Transaction | 1 min | 200 OK, balance +5000 |
| 4 | Debit Transaction | 1 min | 200 OK, balance -1000 |
| 5 | **High Amount Fraud** | 1 min | **403 Fraud, Account FROZEN** |
| 6 | Attempt on Frozen Account | 1 min | 400 Bad Request |
| 7 | Admin Login & Review | 2 min | See flagged transaction |
| 8 | Admin Unfreeze | 1 min | Account status = ACTIVE |
| 9 | Verify Unfreeze | 1 min | 200 OK, transaction works |
| **TOTAL** | | **~12 min** | Complete end-to-end flow |

---

## What You've Demonstrated

✅ **Customer Management**: Create and retrieve customers  
✅ **Account Management**: Create and freeze/unfreeze accounts  
✅ **Normal Transactions**: Credit and debit operations  
✅ **Fraud Detection**: 3 different fraud rules working  
✅ **Auto-Freezing**: Accounts frozen automatically on fraud  
✅ **Admin Workflow**: Login, review, take action  
✅ **Database Persistence**: All data saved correctly  
✅ **Audit Trail**: Complete history of all actions  
✅ **Security**: Role-based access control working  
✅ **Error Handling**: Proper HTTP status codes  

---

## Interview Talking Points

When demonstrating this flow to an interviewer, emphasize:

1. **Event-Driven Architecture**: "Notice how fraud detection happens asynchronously - the API responds immediately, but account freezing happens in the background."

2. **Data Integrity**: "All transactions are ACID-compliant. Even when fraud is detected, the account balance is protected - no money is deducted."

3. **User Experience**: "From the customer's perspective, their account is immediately frozen when suspicious activity is detected, protecting them."

4. **Operational Efficiency**: "The admin doesn't have to hunt for fraud - it's automatically flagged and appears in the dashboard for review."

5. **Compliance**: "Every action is audited with timestamps and user information - perfect for regulatory compliance."

6. **Scalability**: "This event-driven design scales well - we can process thousands of transactions without blocking the API."

---

**Document Version:** 1.0.0  
**Last Updated:** January 3, 2026  
**Total E2E Testing Time:** ~12 minutes  
**Status:** Ready for Testing
