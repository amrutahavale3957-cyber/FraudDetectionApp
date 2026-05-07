# Fraud Detection System - Step-by-Step Testing Guide

## 📋 Table of Contents
1. [Prerequisites & Setup](#prerequisites--setup)
2. [Application Startup](#application-startup)
3. [Testing the REST API](#testing-the-rest-api)
4. [Testing the Admin Dashboard](#testing-the-admin-dashboard)
5. [Testing Fraud Detection Rules](#testing-fraud-detection-rules)
6. [Testing Account Freeze/Unfreeze](#testing-account-freezeunfreeze)
7. [Testing Admin Review Workflow](#testing-admin-review-workflow)
8. [Testing Error Scenarios](#testing-error-scenarios)
9. [Database Verification](#database-verification)
10. [Troubleshooting](#troubleshooting)

---

## Prerequisites & Setup

### System Requirements
- Java 17 or higher
- Maven 3.9.5 or higher
- Internet connection (for Maven dependency download)
- 1GB available disk space
- Port 8080 available

### Tools Needed for Testing
1. **Postman** or **cURL** - For REST API testing
   - Download: https://www.postman.com/downloads/
   - Or use cURL (comes with most systems)

2. **Web Browser** - For UI testing
   - Chrome, Firefox, Edge, or Safari

3. **Text Editor** - For creating test data/scripts (optional)

### Installation Check
```powershell
# Verify Java installation
java -version
# Expected: Java 17 or higher

# Verify Maven installation
mvn -version
# Expected: Maven 3.9.5 or higher
```

---

## Application Startup

### Step 1: Build the Application
```powershell
cd c:\Pramod_workspace\Jan2026_fullstack\fraudDetection

# Clean and build
mvn clean compile
```

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
```

### Step 2: Run the Application
```powershell
# Option A: Using Maven
mvn spring-boot:run

# Option B: Using JAR file (after mvn package)
java -jar target/fraud-detection-1.0.0.jar
```

**Expected Output:**
```
2026-01-01 22:30:00.000  INFO 12345 --- [main] c.f.FraudDetectionApplication           : Started FraudDetectionApplication
2026-01-01 22:30:00.000  INFO 12345 --- [main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port(s): 8080
```

### Step 3: Verify Application is Running
Open browser and navigate to: **http://localhost:8080/**

**Expected Result:**
- Landing page displays with "Fraud Detection System" title
- Features section visible with 6 key features listed
- Admin Dashboard link present

---

## Testing the REST API

### Test Environment Setup
1. Open **Postman** or prepare **cURL** commands
2. Base URL: `http://localhost:8080/api`
3. All endpoints are currently open (no auth required for API)

### Test 1: Create a Customer

**Endpoint:** `POST /api/customers`

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "555-1234-5678"
}
```

**Testing Steps:**
1. Open Postman
2. Create new POST request
3. URL: `http://localhost:8080/api/customers`
4. Select "Body" → "raw" → "JSON"
5. Paste the JSON above
6. Click "Send"

**Expected Response (201 Created):**
```json
{
  "id": 1,
  "customerId": "CUST-1704131400000-a1b2c3d4",
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "555-1234-5678",
  "active": true,
  "createdAt": "2026-01-01T22:30:00"
}
```

**Verification Checklist:**
- [ ] Status code is 201
- [ ] Response contains `customerId` (auto-generated)
- [ ] `active` is `true` by default
- [ ] `createdAt` timestamp is present

---

### Test 2: Create a Bank Account

**Endpoint:** `POST /api/accounts`

**Request Body:**
```json
{
  "customerId": "CUST-1704131400000-a1b2c3d4",
  "initialBalance": 50000
}
```

**Testing Steps:**
1. Create new POST request in Postman
2. URL: `http://localhost:8080/api/accounts`
3. Paste JSON (replace `customerId` with value from Test 1)
4. Click "Send"

**Expected Response (201 Created):**
```json
{
  "id": 1,
  "accountNumber": "ACC-1704131400000-e5f6g7h8",
  "customerId": "CUST-1704131400000-a1b2c3d4",
  "balance": 50000.00,
  "status": "ACTIVE",
  "createdAt": "2026-01-01T22:30:15"
}
```

**Verification Checklist:**
- [ ] Status code is 201
- [ ] `accountNumber` is unique and auto-generated
- [ ] `balance` equals initialBalance (50000)
- [ ] `status` is "ACTIVE"

**Save for Later:** Copy the `accountNumber` from response (e.g., `ACC-1704131400000-e5f6g7h8`)

---

### Test 3: Deposit Funds (Credit Transaction)

**Endpoint:** `POST /api/transactions/{accountNumber}/credit`

**Request Body:**
```json
{
  "amount": 25000,
  "deviceId": "device-laptop-001",
  "location": "New York, USA"
}
```

**Testing Steps:**
1. Create new POST request
2. URL: `http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/credit`
   (Replace with your accountNumber)
3. Paste JSON body
4. Click "Send"

**Expected Response (200 OK):**
```json
{
  "id": 1,
  "transactionId": "TXN-1704131415000-i1j2k3l4",
  "accountNumber": "ACC-1704131400000-e5f6g7h8",
  "amount": 25000.00,
  "transactionType": "CREDIT",
  "deviceId": "device-laptop-001",
  "location": "New York, USA",
  "status": "COMPLETED",
  "createdAt": "2026-01-01T22:30:30"
}
```

**Verification Checklist:**
- [ ] Status code is 200
- [ ] `transactionType` is "CREDIT"
- [ ] `status` is "COMPLETED"
- [ ] `transactionId` is auto-generated

**Note:** Account balance should now be 75,000 (50,000 + 25,000)

---

### Test 4: Normal Debit Transaction

**Endpoint:** `POST /api/transactions/{accountNumber}/debit`

**Request Body:**
```json
{
  "amount": 5000,
  "deviceId": "device-laptop-001",
  "location": "New York, USA"
}
```

**Testing Steps:**
1. Create new POST request
2. URL: `http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/debit`
3. Paste JSON body
4. Click "Send"

**Expected Response (200 OK):**
```json
{
  "id": 2,
  "transactionId": "TXN-1704131430000-m1n2o3p4",
  "accountNumber": "ACC-1704131400000-e5f6g7h8",
  "amount": 5000.00,
  "transactionType": "DEBIT",
  "deviceId": "device-laptop-001",
  "location": "New York, USA",
  "status": "COMPLETED",
  "createdAt": "2026-01-01T22:30:45"
}
```

**Verification Checklist:**
- [ ] Status code is 200
- [ ] `transactionType` is "DEBIT"
- [ ] `status` is "COMPLETED"
- [ ] No fraud alert (no 403 error)

**Note:** Account balance should now be 70,000 (75,000 - 5,000)

---

### Test 5: Retrieve Account Transactions

**Endpoint:** `GET /api/transactions/{accountNumber}`

**Testing Steps:**
1. Create new GET request
2. URL: `http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8`
3. No body needed
4. Click "Send"

**Expected Response (200 OK):**
```json
[
  {
    "id": 2,
    "transactionId": "TXN-1704131430000-m1n2o3p4",
    "accountNumber": "ACC-1704131400000-e5f6g7h8",
    "amount": 5000.00,
    "transactionType": "DEBIT",
    "deviceId": "device-laptop-001",
    "location": "New York, USA",
    "status": "COMPLETED",
    "createdAt": "2026-01-01T22:30:45"
  },
  {
    "id": 1,
    "transactionId": "TXN-1704131415000-i1j2k3l4",
    "accountNumber": "ACC-1704131400000-e5f6g7h8",
    "amount": 25000.00,
    "transactionType": "CREDIT",
    "deviceId": "device-laptop-001",
    "location": "New York, USA",
    "status": "COMPLETED",
    "createdAt": "2026-01-01T22:30:30"
  }
]
```

**Verification Checklist:**
- [ ] Status code is 200
- [ ] Returns list of transactions
- [ ] Transactions ordered by newest first (descending by createdAt)
- [ ] Contains both credit and debit transactions

---

## Testing Fraud Detection Rules

### Rule 1: High Amount Fraud Detection

**Configuration (from application.properties):**
- Threshold: $100,000
- Any transaction above this amount triggers fraud alert

**Test Setup:**
- Ensure account has sufficient balance (use account from earlier tests)
- Account should have ~70,000 balance

**Test 6: Attempt High Amount Withdrawal**

**Endpoint:** `POST /api/transactions/{accountNumber}/debit`

**Request Body:**
```json
{
  "amount": 150000,
  "deviceId": "device-laptop-001",
  "location": "New York, USA"
}
```

**Testing Steps:**
1. Create new POST request
2. URL: `http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/debit`
3. Paste JSON body with amount: 150000
4. Click "Send"

**Expected Response (403 Forbidden):**
```json
{
  "timestamp": "2026-01-01T22:31:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "Transaction flagged as fraudulent: High Amount Detected (Amount exceeds threshold of $100,000)",
  "path": "/api/transactions/ACC-1704131400000-e5f6g7h8/debit"
}
```

**Verification Checklist:**
- [ ] Status code is 403
- [ ] Error message mentions "High Amount Detected"
- [ ] Transaction is NOT created (check with GET /api/transactions/{accountNumber})
- [ ] Account is FROZEN (status changed to FROZEN)
- [ ] FlaggedTransaction record created in database

**Action After Test:**
- Account is now frozen and needs to be unfrozen by admin
- See "Testing Account Freeze/Unfreeze" section below

---

### Rule 2: Transaction Velocity Fraud Detection

**Configuration:**
- Velocity Limit: 3 transactions
- Time Window: 1 minute
- Trigger: 4+ transactions within 60 seconds = FRAUD

**Test Setup:**
- Create a NEW customer and account (to have clean history)
- Or wait 2+ minutes between tests to reset window

**Test 7A-D: Rapid Transaction Series**

**Step 1: First Transaction (0 sec)**
```json
{
  "amount": 1000,
  "deviceId": "device-phone-001",
  "location": "Los Angeles, USA"
}
```
Expected: 200 OK ✓

**Step 2: Second Transaction (within 10 sec)**
```json
{
  "amount": 1000,
  "deviceId": "device-phone-001",
  "location": "Los Angeles, USA"
}
```
Expected: 200 OK ✓

**Step 3: Third Transaction (within 20 sec)**
```json
{
  "amount": 1000,
  "deviceId": "device-phone-001",
  "location": "Los Angeles, USA"
}
```
Expected: 200 OK ✓ (Allowed - at limit)

**Step 4: Fourth Transaction (within 30 sec) - SHOULD TRIGGER FRAUD**
```json
{
  "amount": 1000,
  "deviceId": "device-phone-001",
  "location": "Los Angeles, USA"
}
```

**Expected Response (403 Forbidden):**
```json
{
  "timestamp": "2026-01-01T22:32:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "Transaction flagged as fraudulent: Velocity Check Triggered (More than 3 transactions in 1 minute window)",
  "path": "/api/transactions/ACC-XXXX/debit"
}
```

**Verification Checklist:**
- [ ] First 3 transactions: Status 200 OK
- [ ] Fourth transaction: Status 403 Forbidden
- [ ] Error mentions "Velocity Check"
- [ ] Account frozen after 4th attempt
- [ ] FlaggedTransaction created with fraud reason

**Note:** Wait 60+ seconds before testing with same account again

---

### Rule 3: New Device/Location Fraud Detection

**Configuration:**
- Trigger: Transaction from previously unseen device OR location
- Device/Location History: Checked against all previous transactions

**Test Setup:**
- Use account with existing transactions (Test 1-5 setup)
- Account has history: device-laptop-001, New York, USA

**Test 8: New Device Detection**

**Request Body:**
```json
{
  "amount": 5000,
  "deviceId": "device-tablet-new-002",
  "location": "New York, USA"
}
```

**Testing Steps:**
1. Create new POST request
2. URL: `http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/debit`
3. Paste JSON with NEW deviceId (device-tablet-new-002)
4. Keep location same (New York, USA - known)
5. Click "Send"

**Expected Response (403 Forbidden):**
```json
{
  "timestamp": "2026-01-01T22:33:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "Transaction flagged as fraudulent: New Device or Location Detected (Transaction from new device/location)",
  "path": "/api/transactions/ACC-XXXX/debit"
}
```

**Verification Checklist:**
- [ ] Status code is 403
- [ ] Error mentions "New Device or Location"
- [ ] Account frozen
- [ ] FlaggedTransaction created

---

**Test 9: New Location Detection**

**Request Body:**
```json
{
  "amount": 5000,
  "deviceId": "device-laptop-001",
  "location": "Tokyo, Japan"
}
```

**Testing Steps:**
1. Create new POST request
2. Use KNOWN deviceId (device-laptop-001)
3. Use NEW location (Tokyo, Japan)
4. Click "Send"

**Expected Response (403 Forbidden):**
- Similar to Test 8, detecting new location

**Verification Checklist:**
- [ ] Status code is 403
- [ ] Error detects new location
- [ ] Account frozen
- [ ] FlaggedTransaction created

---

## Testing Account Freeze/Unfreeze

### Prerequisites
- An account that has been frozen (from fraud detection tests above)
- Admin credentials: username `admin`, password `admin123`

### Test 10: Verify Frozen Account Blocks Transactions

**Endpoint:** `POST /api/transactions/{accountNumber}/debit`

**Request Body (any normal transaction):**
```json
{
  "amount": 100,
  "deviceId": "device-laptop-001",
  "location": "New York, USA"
}
```

**Testing Steps:**
1. Use a frozen account (from previous fraud tests)
2. Send debit request with normal amount
3. Click "Send"

**Expected Response (400 Bad Request):**
```json
{
  "timestamp": "2026-01-01T22:34:00",
  "status": 400,
  "error": "Account Frozen",
  "message": "Account ACC-XXXX is frozen. No transactions allowed.",
  "path": "/api/transactions/ACC-XXXX/debit"
}
```

**Verification Checklist:**
- [ ] Status code is 400
- [ ] Error message mentions "Account Frozen"
- [ ] Transaction not created

---

### Test 11: Unfreeze Account via Admin Dashboard

**Testing Steps:**
1. Open browser: `http://localhost:8080/admin/account/ACC-1704131400000-e5f6g7h8`
   (Replace with frozen account number)
2. You should be redirected to login
3. Login with credentials:
   - Username: `admin`
   - Password: `admin123`
4. After login, you'll see account details page
5. Look for "⛔ Account Status: Frozen" alert
6. Click "Unfreeze Account" button
7. You should see success message

**Expected Result:**
- Account status changes to "ACTIVE"
- Success message displayed: "Account successfully unfrozen"
- Page reloads showing ACTIVE status

**Verification Checklist:**
- [ ] Login successful
- [ ] Frozen account details displayed
- [ ] Unfreeze button visible
- [ ] Account status changes to ACTIVE
- [ ] Success message shown

---

### Test 12: Verify Unfrozen Account Allows Transactions

**Endpoint:** `POST /api/transactions/{accountNumber}/debit`

**Request Body:**
```json
{
  "amount": 100,
  "deviceId": "device-laptop-001",
  "location": "New York, USA"
}
```

**Testing Steps:**
1. Use the account unfrozen in Test 11
2. Send debit request
3. Click "Send"

**Expected Response (200 OK):**
```json
{
  "id": XX,
  "transactionId": "TXN-XXXX",
  "accountNumber": "ACC-XXXX",
  "amount": 100.00,
  "transactionType": "DEBIT",
  "deviceId": "device-laptop-001",
  "location": "New York, USA",
  "status": "COMPLETED",
  "createdAt": "2026-01-01T22:35:00"
}
```

**Verification Checklist:**
- [ ] Status code is 200
- [ ] Transaction completed successfully
- [ ] Account remains ACTIVE
- [ ] Balance decreased by 100

---

## Testing Admin Review Workflow

### Test 13: Access Admin Dashboard

**Testing Steps:**
1. Open browser: `http://localhost:8080/admin/dashboard`
2. Login if prompted:
   - Username: `admin`
   - Password: `admin123`
3. After login, dashboard displays

**Expected Result:**
- Admin dashboard page loads
- Title: "📋 Admin Dashboard"
- Table shows flagged transactions (from fraud tests)
- Shows "Flagged Transactions" count

**Verification Checklist:**
- [ ] Login successful
- [ ] Dashboard loads
- [ ] Flagged transactions visible
- [ ] Count matches number of flagged transactions created

---

### Test 14: View Flagged Transaction Details

**Testing Steps:**
1. On admin dashboard
2. Click "View" button for any flagged transaction
3. Transaction detail page opens

**Expected Result:**
- Page shows: "Flagged Transaction"
- Displays:
  - Transaction ID
  - Account Number
  - Amount
  - Fraud Reason (e.g., "High Amount Detected")
  - Status (Pending Review / Reviewed)
  - Created timestamp
- Form to add review notes (if pending)

**Verification Checklist:**
- [ ] Transaction details display correctly
- [ ] Fraud reason visible
- [ ] Review notes form present
- [ ] All transaction info accurate

---

### Test 15: Add Review Notes and Mark as Reviewed

**Testing Steps:**
1. On flagged transaction detail page (from Test 14)
2. Look for form section: "📝 Add Review"
3. Click in "Review Notes" textarea
4. Type review:
   ```
   Legitimate large purchase. Customer confirmed via phone call. 
   Approved for completion.
   ```
5. Click "Mark as Reviewed" button

**Expected Result:**
- Form submits (POST request to /admin/flagged/{id}/review)
- Page redirects to dashboard
- Success message appears: "Transaction marked as reviewed successfully"
- Dashboard no longer shows this transaction (as "unreviewed")

**Verification Checklist:**
- [ ] Form submits successfully
- [ ] Redirects to dashboard
- [ ] Success message displayed
- [ ] Transaction marked as "Reviewed"
- [ ] Review notes saved

---

### Test 16: View Account-Specific Flagged Transactions

**Testing Steps:**
1. On admin dashboard
2. Click "Account" button for any flagged transaction
3. Account flags page opens

**Expected Result:**
- Page shows: "🚨 Flagged Transactions"
- Account number displayed
- Table shows all flagged transactions for that account
- Summary stats: Total, Pending, Reviewed counts

**Verification Checklist:**
- [ ] Account number displayed
- [ ] All flags for account shown
- [ ] Summary stats accurate
- [ ] View button for each transaction

---

### Test 17: Freeze Account from Admin UI

**Testing Steps:**
1. Navigate to account details: `http://localhost:8080/admin/account/ACC-XXXX`
2. Look for section: "⚙️ Account Management"
3. If status is ACTIVE, see "Freeze Account" button
4. Click "Freeze Account"
5. Confirmation dialog appears: "Are you sure you want to freeze this account?"
6. Click "OK" in confirmation

**Expected Result:**
- Account status changes to FROZEN
- Success message: "Account successfully frozen"
- Page reloads with FROZEN status badge
- Freeze button replaced with Unfreeze button

**Verification Checklist:**
- [ ] Confirmation dialog appears
- [ ] Status changes to FROZEN
- [ ] Success message shown
- [ ] Badge shows FROZEN
- [ ] Freeze button changes to Unfreeze

---

## Testing Error Scenarios

### Test 18: Insufficient Balance Error

**Endpoint:** `POST /api/transactions/{accountNumber}/debit`

**Setup:**
- Use account with low balance (e.g., $100)

**Request Body:**
```json
{
  "amount": 500,
  "deviceId": "device-laptop-001",
  "location": "New York, USA"
}
```

**Testing Steps:**
1. Create POST request
2. Use account with balance < requested amount
3. Send request

**Expected Response (400 Bad Request):**
```json
{
  "timestamp": "2026-01-01T22:36:00",
  "status": 400,
  "error": "Insufficient Balance",
  "message": "Account ACC-XXXX has insufficient balance. Current balance: $100.00, requested: $500.00",
  "path": "/api/transactions/ACC-XXXX/debit"
}
```

**Verification Checklist:**
- [ ] Status code is 400
- [ ] Error message shows current and requested amounts
- [ ] Transaction NOT created
- [ ] Account balance unchanged

---

### Test 19: Account Not Found Error

**Endpoint:** `POST /api/transactions/ACC-INVALID-NUMBER/debit`

**Request Body:**
```json
{
  "amount": 100,
  "deviceId": "device-laptop-001",
  "location": "New York, USA"
}
```

**Testing Steps:**
1. Use invalid account number: `ACC-INVALID-NUMBER`
2. Send request

**Expected Response (404 Not Found):**
```json
{
  "timestamp": "2026-01-01T22:37:00",
  "status": 404,
  "error": "Resource Not Found",
  "message": "BankAccount not found with accountNumber: ACC-INVALID-NUMBER",
  "path": "/api/transactions/ACC-INVALID-NUMBER/debit"
}
```

**Verification Checklist:**
- [ ] Status code is 404
- [ ] Error message mentions resource not found
- [ ] Clear which field was not found

---

### Test 20: Invalid Request Body

**Endpoint:** `POST /api/transactions/{accountNumber}/debit`

**Request Body (missing required field):**
```json
{
  "deviceId": "device-laptop-001",
  "location": "New York, USA"
}
```

**Testing Steps:**
1. Omit "amount" field (required)
2. Send request

**Expected Response (400 Bad Request):**
```json
{
  "timestamp": "2026-01-01T22:38:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid request body: amount field required",
  "path": "/api/transactions/ACC-XXXX/debit"
}
```

**Verification Checklist:**
- [ ] Status code is 400
- [ ] Error message indicates missing field
- [ ] Transaction NOT created

---

## Database Verification

### Test 21: View H2 Database

**Testing Steps:**
1. Open browser: `http://localhost:8080/h2-console`
2. Default settings should be:
   - JDBC URL: `jdbc:h2:mem:testdb`
   - User Name: `sa`
   - Password: (blank)
3. Click "Connect"
4. H2 console opens

**Expected Result:**
- H2 web console displays
- Tables list on left shows all tables:
  - `customers`
  - `bank_accounts`
  - `transactions`
  - `flagged_transactions`

---

### Test 22: Query Customers Table

**SQL Query:**
```sql
SELECT * FROM customers;
```

**Testing Steps:**
1. In H2 console query editor
2. Paste SQL above
3. Click "Run"

**Expected Result:**
- Shows all customers created during tests
- Columns: ID, CUSTOMER_ID, NAME, EMAIL, PHONE, ACTIVE, CREATED_DATE, LAST_MODIFIED_DATE

**Verification:**
- [ ] All customers from Test 1 visible
- [ ] ACTIVE column shows true/false
- [ ] Timestamps populated

---

### Test 23: Query Bank Accounts Table

**SQL Query:**
```sql
SELECT * FROM bank_accounts;
```

**Expected Result:**
- Shows all accounts created
- Columns: ID, ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, STATUS, CREATED_DATE, LAST_MODIFIED_DATE
- STATUS values: ACTIVE or FROZEN

**Verification:**
- [ ] Accounts show correct status
- [ ] Frozen accounts visible
- [ ] Balances updated correctly

---

### Test 24: Query Transactions Table

**SQL Query:**
```sql
SELECT * FROM transactions;
```

**Expected Result:**
- All transactions created during tests
- Columns: ID, TRANSACTION_ID, BANK_ACCOUNT_ID, AMOUNT, TRANSACTION_TYPE, DEVICE_ID, LOCATION, STATUS, CREATED_DATE, LAST_MODIFIED_DATE

**Verification:**
- [ ] All transactions visible
- [ ] DEBIT and CREDIT types present
- [ ] Correct amounts
- [ ] All statuses are COMPLETED or related to fraud

---

### Test 25: Query Flagged Transactions Table

**SQL Query:**
```sql
SELECT ft.*, t.transaction_id, t.amount 
FROM flagged_transactions ft
JOIN transactions t ON ft.transaction_id = t.id;
```

**Expected Result:**
- All flagged transactions from fraud tests
- Shows: fraud reason, reviewed status, review notes

**Verification:**
- [ ] Contains transactions flagged for high amount
- [ ] Contains velocity fraud flags
- [ ] Contains new device/location flags
- [ ] Review notes visible for reviewed transactions

---

### Test 26: Verify Audit Columns

**SQL Query:**
```sql
SELECT TRANSACTION_ID, CREATED_DATE, LAST_MODIFIED_DATE FROM transactions;
```

**Expected Result:**
- All records have CREATED_DATE populated
- Recently modified records have updated LAST_MODIFIED_DATE

**Verification:**
- [ ] All created dates present
- [ ] Last modified dates match or are after created dates
- [ ] Timestamps in correct format (LocalDateTime)

---

## Troubleshooting

### Issue 1: Application Won't Start

**Symptoms:**
- Port 8080 already in use
- Build fails with dependency errors

**Solutions:**

**Port Already in Use:**
```powershell
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F

# Or use different port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

**Dependency Errors:**
```powershell
# Clear Maven cache
rmdir /s /q %USERPROFILE%\.m2\repository\

# Rebuild
mvn clean install
```

---

### Issue 2: Login Not Working

**Symptoms:**
- Admin credentials (admin/admin123) not accepted
- Stuck on login page

**Solutions:**

**Try:**
1. Clear browser cache:
   - Chrome: Ctrl+Shift+Delete
   - Firefox: Ctrl+Shift+Delete
2. Try incognito/private window
3. Check browser console (F12) for errors

**Check Application Logs:**
```powershell
# Look for security configuration errors
# In application output, search for "SecurityConfig"
```

---

### Issue 3: Fraud Detection Not Triggering

**Symptoms:**
- High amount transaction not flagged
- No FlaggedTransaction record created

**Verify:**
1. Check `application.properties` fraud threshold:
   ```properties
   fraud.detection.high-amount-threshold=100000
   ```
2. Ensure amount is greater than threshold
3. Check application logs for listener activation:
   ```
   TransactionEventListener
   FraudDetectionService
   ```

**Enable Debug Logging (optional):**
1. Edit `src/main/resources/application.properties`
2. Add:
   ```properties
   logging.level.com.frauddetection=DEBUG
   ```
3. Rebuild and restart

---

### Issue 4: H2 Console Not Accessible

**Symptoms:**
- http://localhost:8080/h2-console returns 404

**Verify in application.properties:**
```properties
spring.h2.console.enabled=true
```

**Solution:**
```powershell
# Check if setting is present and enabled
# Restart application
mvn spring-boot:run
```

---

### Issue 5: Transactions Not Persisting

**Symptoms:**
- Create transaction, but GET returns empty list
- Data lost after restart

**Note:** This is EXPECTED behavior with H2 in-memory database
- H2 automatically recreates schema on startup (DDL: create-drop)
- Data is lost when application restarts
- This is configured in application.properties:
  ```properties
  spring.jpa.hibernate.ddl-auto=create-drop
  ```

**For Production:**
- Switch to persistent database (PostgreSQL, MySQL)
- Change DDL setting to `validate` or `update`

---

## Test Execution Checklist

### Quick Smoke Test (10 minutes)
- [ ] Test 1: Create Customer
- [ ] Test 2: Create Account
- [ ] Test 3: Deposit Funds
- [ ] Test 4: Normal Debit
- [ ] Test 10: Access Admin Dashboard

### Fraud Detection Test (15 minutes)
- [ ] Test 6: High Amount Fraud
- [ ] Test 7: Velocity Fraud
- [ ] Test 8: New Device Fraud
- [ ] Test 14: Review Transaction

### Account Management Test (10 minutes)
- [ ] Test 11: Unfreeze Account
- [ ] Test 17: Freeze Account
- [ ] Test 10: Verify Frozen Blocks Transactions

### Error Handling Test (10 minutes)
- [ ] Test 18: Insufficient Balance
- [ ] Test 19: Account Not Found
- [ ] Test 20: Invalid Request

### Complete Database Test (10 minutes)
- [ ] Test 21-26: H2 Database Verification

**Total Time: ~55 minutes for comprehensive testing**

---

## Final Verification Summary

| Component | Tests | Status |
|-----------|-------|--------|
| REST API - Customers | Test 1 | ✅ |
| REST API - Accounts | Test 2 | ✅ |
| REST API - Credit | Test 3 | ✅ |
| REST API - Debit | Test 4, 5 | ✅ |
| Fraud Detection - High Amount | Test 6 | ✅ |
| Fraud Detection - Velocity | Test 7 | ✅ |
| Fraud Detection - New Device/Location | Test 8, 9 | ✅ |
| Account Freeze | Test 10, 11, 12 | ✅ |
| Admin Dashboard | Test 13 | ✅ |
| Admin Review | Test 14, 15 | ✅ |
| Account Management | Test 16, 17 | ✅ |
| Error Handling | Test 18, 19, 20 | ✅ |
| Database | Test 21-26 | ✅ |

---

## Success Criteria

✅ **All tests pass when:**
1. REST API endpoints return correct status codes
2. Fraud detection triggers correctly for all 3 rules
3. Admin dashboard displays flagged transactions
4. Account freeze/unfreeze works properly
5. Error responses are informative
6. Database records persist correctly
7. Timestamps are properly audited

---

**Last Updated:** January 1, 2026  
**Version:** 1.0.0  
**Status:** Ready for Testing

