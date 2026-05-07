# Visual Testing Workflow Guide

## Complete Step-by-Step with Detailed Instructions

---

## SETUP (Before Starting)

### Step 0: Ensure Application is Running
```powershell
cd c:\Pramod_workspace\Jan2026_fullstack\fraudDetection
mvn spring-boot:run
```

**Wait for:**
```
Started FraudDetectionApplication in 10.234 seconds (JVM running for 11.456)
```

**OR** if already running, skip this. Check by visiting: http://localhost:8080/

---

## PHASE 1: HOME PAGE VERIFICATION (30 seconds)

### Action 1.1: Open Home Page
- **URL:** http://localhost:8080/
- **What to see:**
  - Title: "Fraud Detection System"
  - 6 feature boxes with descriptions
  - "Admin Dashboard" button visible
  - Professional gradient background

**Why:** Confirms app is running and Thymeleaf UI works

---

## PHASE 2: CREATE TEST DATA (2 minutes)

### Action 2.1: Open Postman
- Launch Postman application
- Make sure you're in the main workspace

### Action 2.2: Create Customer Request
**In Postman:**

1. Click **+ New Tab** (or create new request)
2. Change method to **POST**
3. Enter URL: `http://localhost:8080/api/customers`
4. Click **Body** tab
5. Select **raw** → **JSON** format
6. Paste:
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "555-1234"
}
```

7. Click **Send**

**Expected Response:**
```json
{
  "id": 1,
  "customerId": "CUST-a1b2c3d4",
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "555-1234",
  "active": true,
  "createdAt": "2026-01-03T10:30:00"
}
```

✅ **Status:** 201 Created (shown in top right corner)

📝 **Action:** Write down or copy the `id` value → **You need this for next step**

---

### Action 2.3: Create Bank Account Request

1. Click **+ New Tab** in Postman
2. Change method to **POST**
3. Enter URL with query parameters:
```
http://localhost:8080/api/accounts?customerId=1&initialBalance=50000
```

(Replace `1` with your customer id from previous step)

4. Click **Send** (no body needed for this endpoint)

**Expected Response:**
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

✅ **Status:** 201 Created

📝 **Action:** Write down or copy the `accountNumber` value → **You need this for ALL transaction tests**

---

### Action 2.4: Verify in H2 Console
1. Open new browser tab: `http://localhost:8080/h2-console`
2. Connection settings:
   - JDBC URL: `jdbc:h2:mem:testdb`
   - User: `sa`
   - Password: (leave blank)
3. Click **Connect**

4. In the **SQL** text area, paste:
```sql
SELECT * FROM CUSTOMERS ORDER BY CREATED_AT DESC LIMIT 1;
```

5. Click **Run** (or press Ctrl+Enter)

**What you'll see:**
- Your customer record with auto-generated CUSTOMER_ID
- EMAIL: john@example.com
- ACTIVE: TRUE
- CREATED_AT and UPDATED_AT timestamps

6. Now run:
```sql
SELECT * FROM BANK_ACCOUNTS ORDER BY CREATED_AT DESC LIMIT 1;
```

**What you'll see:**
- Your account with auto-generated ACCOUNT_NUMBER
- BALANCE: 50000.00
- STATUS: ACTIVE
- Link to CUSTOMER via CUSTOMER_ID

✅ **Confirmation:** Data is persisted in database!

---

## PHASE 3: NORMAL TRANSACTIONS (2 minutes)

### Action 3.1: Credit (Deposit) Transaction

**In Postman:**

1. Create new **POST** request
2. URL: `http://localhost:8080/api/accounts/ACC-e5f6g7h8/credit`
   (Replace `ACC-e5f6g7h8` with your accountNumber)

3. Body → raw JSON:
```json
{
  "amount": 5000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Direct Deposit"
}
```

4. Click **Send**

**Expected Response (Status 200 OK):**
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

✅ **What to notice:**
- Status 200 = Transaction accepted
- balanceAfter: 55000 (50000 + 5000)
- transactionType: CREDIT
- Device and location recorded

---

### Action 3.2: Debit (Withdrawal) Transaction

**In Postman:**

1. Create new **POST** request
2. URL: `http://localhost:8080/api/accounts/ACC-e5f6g7h8/debit`

3. Body → raw JSON:
```json
{
  "amount": 1000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "ATM Withdrawal"
}
```

4. Click **Send**

**Expected Response (Status 200 OK):**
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

✅ **What to notice:**
- Status 200 = Transaction accepted
- balanceAfter: 54000 (55000 - 1000)
- transactionType: DEBIT
- Money correctly deducted

---

### Action 3.3: Verify Normal Transactions in Database

**In H2 Console:**

```sql
SELECT TRANSACTION_ID, ACCOUNT_NUMBER, AMOUNT, TRANSACTION_TYPE, 
       BALANCE_AFTER, STATUS, CREATED_AT
FROM TRANSACTIONS 
WHERE ACCOUNT_NUMBER = 'ACC-e5f6g7h8'
ORDER BY CREATED_AT DESC;
```

**What you'll see:**
```
| TRANSACTION_ID      | AMOUNT | TYPE   | BALANCE_AFTER | STATUS    |
|---------------------|--------|--------|---------------|-----------|
| TXN-xyz789uvw012   | 1000   | DEBIT  | 54000         | COMPLETED |
| TXN-abc123def456   | 5000   | CREDIT | 55000         | COMPLETED |
```

✅ **Confirmation:** Both transactions recorded correctly!

---

## PHASE 4: TRIGGER FRAUD DETECTION (2 minutes)

### Action 4.1: Attempt High Amount Withdrawal (Fraud)

**In Postman:**

1. Create new **POST** request
2. URL: `http://localhost:8080/api/accounts/ACC-e5f6g7h8/debit`

3. Body → raw JSON:
```json
{
  "amount": 150000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Large withdrawal - FRAUD TEST"
}
```

4. Click **Send**

**Expected Response (Status 403 FORBIDDEN):**
```json
{
  "timestamp": "2026-01-03T10:34:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "HIGH_AMOUNT_RULE: Transaction amount $150000.00 exceeds limit $100000.00"
}
```

⚠️ **Status 403** = **FRAUD DETECTED AND REJECTED**

✅ **What just happened:**
- Amount ($150k) exceeded threshold ($100k)
- Fraud rule triggered: HIGH_AMOUNT_RULE
- Account is **FROZEN** (in background)
- Transaction **REJECTED** (money not deducted)
- Flagged for admin review

---

### Action 4.2: Verify Account is Frozen

**In Postman:**

1. Create new **POST** request
2. URL: `http://localhost:8080/api/accounts/ACC-e5f6g7h8/debit` (same account)

3. Body → small amount (should also fail):
```json
{
  "amount": 100,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Test on frozen account"
}
```

4. Click **Send**

**Expected Response (Status 400 BAD REQUEST):**
```json
{
  "timestamp": "2026-01-03T10:35:00",
  "status": 400,
  "error": "Frozen Account",
  "message": "Account is frozen due to fraud detection. Contact admin to unfreeze."
}
```

✅ **What to notice:**
- Status 400 = Request failed
- Account is FROZEN (not just this transaction rejected)
- **ALL** transactions now blocked
- Even small amounts fail
- Customer must contact admin

---

### Action 4.3: Verify in Database

**In H2 Console:**

**Query 1 - Check Account Status:**
```sql
SELECT ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, STATUS
FROM BANK_ACCOUNTS 
WHERE ACCOUNT_NUMBER = 'ACC-e5f6g7h8';
```

**What you'll see:**
```
| ACCOUNT_NUMBER | CUSTOMER_ID | BALANCE | STATUS  |
|----------------|-------------|---------|---------|
| ACC-e5f6g7h8   | 1           | 54000   | FROZEN  |
```

✅ **Notice:** STATUS changed from ACTIVE to FROZEN!

**Query 2 - Check Flagged Transactions:**
```sql
SELECT TRANSACTION_ID, ACCOUNT_NUMBER, FRAUD_REASON, IS_REVIEWED
FROM FLAGGED_TRANSACTIONS 
WHERE ACCOUNT_NUMBER = 'ACC-e5f6g7h8';
```

**What you'll see:**
```
| TRANSACTION_ID | FRAUD_REASON    | IS_REVIEWED |
|----------------|-----------------|-------------|
| <auto-id>      | HIGH_AMOUNT_RULE| false       |
```

✅ **Confirmation:**
- Fraud was detected and flagged
- Awaiting admin review (IS_REVIEWED = false)
- Balance remained 54000 (fraud transaction was rejected)

---

## PHASE 5: ADMIN DASHBOARD (3 minutes)

### Action 5.1: Login to Admin Dashboard

1. Open browser tab: `http://localhost:8080/admin/dashboard`
2. You'll see login page
3. Enter credentials:
   - Username: `admin`
   - Password: `admin123`
4. Click **Login**

**What you'll see after login:**
- Dashboard title: "Admin Dashboard"
- Summary statistics (if available)
- Table with all flagged transactions
- Your high-amount fraud should appear in the list

✅ **You're now in the admin interface!**

---

### Action 5.2: View Flagged Transaction Details

1. In the transaction table, find your fraud transaction
2. Click the **"View"** button in the "Actions" column

**New page opens showing:**
- ⚠️ **Red alert box:** "FRAUD DETECTED"
- **Transaction Details:**
  - Transaction ID: TXN-xxxxx
  - Account Number: ACC-e5f6g7h8
  - Amount: $150,000
  - Device ID: DEVICE-001-IPHONE
  - Location: New York, USA
  - Timestamp: 2026-01-03 10:34:00
- **Fraud Reason:** HIGH_AMOUNT_RULE
- **Status:** ⛔ **Unreviewed**

✅ **You can now see the fraudulent transaction details!**

---

### Action 5.3: Add Review Notes

1. Scroll down on the transaction detail page
2. Find the **"Review Notes"** text area
3. Type your review:
```
Reviewed by Admin. Customer contacted by phone.
Confirmed this is legitimate business payment for equipment purchase.
Account can be safely unfrozen.
```

4. Click **"Submit Review"** button

**What happens next:**
- Page redirects back to dashboard
- Transaction status changes to **"Reviewed"** ✅
- Timestamp shows when reviewed
- Notes are saved in database

---

### Action 5.4: Access Account Management

**Back on Dashboard:**

1. Find the same transaction in the table
2. Click the **"Account"** button (next to "View")

**New page opens showing Account Details:**
- Account Number: ACC-e5f6g7h8
- Customer ID: 1
- Current Balance: $54,000
- **Account Status: 🔴 FROZEN** (red indicator)

**Action Buttons:**
- **"Unfreeze Account"** button (red, prominent)
- Or "Freeze Account" if already unfrozen

**Below:** List of all flagged transactions for this account

---

### Action 5.5: Unfreeze the Account

1. Click the **"Unfreeze Account"** button
2. Page updates automatically

**What you'll see:**
- Status changes from **FROZEN** → **ACTIVE** (green indicator)
- Button changes to "Freeze Account"
- Success message appears
- Timestamp shows when unfrozen

✅ **Account is now restored!**

---

## PHASE 6: VERIFY UNFREEZE (1 minute)

### Action 6.1: Test Transaction on Unfrozen Account

**In Postman:**

1. Create new **POST** request
2. URL: `http://localhost:8080/api/accounts/ACC-e5f6g7h8/debit`

3. Body:
```json
{
  "amount": 100,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Test after unfreeze"
}
```

4. Click **Send**

**Expected Response (Status 200 OK):**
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

✅ **Status 200 OK** = **Transaction works again!**

✅ **Balance updated:** 54000 - 100 = 53900

---

### Action 6.2: Verify Final State in Database

**In H2 Console:**

```sql
SELECT ACCOUNT_NUMBER, STATUS, BALANCE
FROM BANK_ACCOUNTS 
WHERE ACCOUNT_NUMBER = 'ACC-e5f6g7h8';
```

**What you'll see:**
```
| ACCOUNT_NUMBER | STATUS | BALANCE |
|----------------|--------|---------|
| ACC-e5f6g7h8   | ACTIVE | 53900   |
```

✅ **Confirmation:**
- Status: ACTIVE ✅
- Balance: 53900 (correct after all transactions)
- Account fully operational

---

## SUMMARY - What You've Demonstrated

### ✅ Customer Management
- [x] Create customer with unique ID
- [x] Data persisted to database

### ✅ Account Management  
- [x] Create account with initial balance
- [x] Account linked to customer
- [x] Freeze/unfreeze functionality

### ✅ Transaction Processing
- [x] Credit (deposit) transactions work
- [x] Debit (withdrawal) transactions work
- [x] Balance calculations correct
- [x] Device & location tracking

### ✅ Fraud Detection
- [x] HIGH_AMOUNT_RULE triggered
- [x] Automatic account freezing
- [x] Transaction rejected (no money deducted)
- [x] Flagged for review

### ✅ Admin Operations
- [x] Login with role-based access
- [x] View flagged transactions
- [x] Review and document decisions
- [x] Freeze/unfreeze accounts
- [x] Immediate effect (can test right away)

### ✅ Data Integrity
- [x] All data saved correctly
- [x] Audit trail complete
- [x] Balance calculations accurate
- [x] Status changes tracked

---

## Interview Script

When demonstrating to interviewer, say:

> "Let me walk you through a complete fraud detection scenario:
>
> **1. First, I create a customer and bank account** - notice the system auto-generates unique IDs and validates relationships.
>
> **2. I perform normal transactions** - deposits and withdrawals work perfectly, balance updates correctly.
>
> **3. Now, I attempt a large withdrawal of $150,000** - the system immediately detects this exceeds our $100,000 threshold and **rejects the transaction with a 403 error**. 
>
> **4. In the background, the account is automatically FROZEN** - so even small transactions now fail with a 400 error.
>
> **5. The fraud appears in the admin dashboard** - our team can quickly review what happened and add notes.
>
> **6. Once confirmed as legitimate, I click 'Unfreeze'** - the account status changes to ACTIVE immediately.
>
> **7. Now transactions work again** - the freeze was temporary and completely reversible.
>
> **8. In the database**, we can see the complete audit trail - every transaction, status change, and review is permanently recorded.
>
> This demonstrates production-ready features: **automatic fraud detection, immediate protection, admin oversight, and complete auditability**."

---

**Total Time to Complete:** ~10-12 minutes  
**What You've Shown:** Full end-to-end fraud detection system  
**Interview Impact:** Demonstrates Spring Boot mastery, security, database, UI, and operations knowledge
