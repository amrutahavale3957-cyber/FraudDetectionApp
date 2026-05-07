# Postman Request Format Reference

## Customer API Endpoints

### POST /api/customers - Create Customer
**Type:** POST  
**URL:** http://localhost:8080/api/customers  
**Content-Type:** application/json  
**Body (raw JSON):**
```json
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "555-1234-5678"
}
```

**Response (201 Created):**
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

**⚠️ Save the `id` field for account creation**

---

### GET /api/customers/{customerId} - Get Customer
**Type:** GET  
**URL:** http://localhost:8080/api/customers/CUST-a1b2c3d4  
**Response (200 OK):** Returns customer details

---

## Bank Account API Endpoints

### POST /api/accounts - Create Account
**Type:** POST  
**URL:** http://localhost:8080/api/accounts?customerId=1&initialBalance=50000  
**Query Parameters:**
- `customerId`: 1 (the numeric id from customer creation)
- `initialBalance`: 50000 (initial balance amount)

**Response (201 Created):**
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

**⚠️ Save the `accountNumber` for all transaction tests**

---

### GET /api/accounts/{accountNumber} - Get Account
**Type:** GET  
**URL:** http://localhost:8080/api/accounts/ACC-e5f6g7h8  
**Response (200 OK):** Returns account details

---

## Transaction API Endpoints

### POST /api/accounts/{accountNumber}/credit - Deposit
**Type:** POST  
**URL:** http://localhost:8080/api/accounts/ACC-e5f6g7h8/credit  
**Content-Type:** application/json  
**Body (all fields required):**
```json
{
  "amount": 5000.00,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Direct Deposit"
}
```

**⚠️ REQUIRED FIELDS:**
- `amount` (BigDecimal) - Must be provided
- `deviceId` (String) - Device making the transaction (e.g., "DEVICE-001-IPHONE")
- `location` (String) - Geographic location (e.g., "New York, USA")
- `description` (String) - Optional but recommended

**Response (200 OK):**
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

---

### POST /api/accounts/{accountNumber}/debit - Withdrawal
**Type:** POST  
**URL:** http://localhost:8080/api/accounts/ACC-e5f6g7h8/debit  
**Content-Type:** application/json  
**Body (all fields required):**
```json
{
  "amount": 1000.00,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "ATM Withdrawal"
}
```

**⚠️ REQUIRED FIELDS:**
- `amount` (BigDecimal) - Must be provided and ≤ current balance
- `deviceId` (String) - Device making the transaction (e.g., "DEVICE-001-IPHONE")
- `location` (String) - Geographic location (e.g., "New York, USA")
- `description` (String) - Optional but recommended

**Response (200 OK):** Transaction succeeds if:
- Amount ≤ balance
- Account is ACTIVE (not frozen)
- Transaction doesn't trigger fraud rules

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

**Response (400 Bad Request):** If account is FROZEN
```json
{
  "status": 400,
  "error": "Frozen Account",
  "message": "Account is frozen due to fraud detection. Contact admin to unfreeze."
}
```

**Response (403 Forbidden):** If fraud detected
```json
{
  "status": 403,
  "error": "Fraud Detected",
  "message": "HIGH_AMOUNT_RULE: Transaction amount $150000.00 exceeds limit $100000.00"
}
```

---

### GET /api/accounts/{accountNumber}/transactions - Transaction History
**Type:** GET  
**URL:** http://localhost:8080/api/accounts/ACC-e5f6g7h8/transactions  
**Response (200 OK):** List of all transactions for account

---

### GET /api/transactions/{transactionId} - Get Transaction
**Type:** GET  
**URL:** http://localhost:8080/api/transactions/TXN-abc123def456  
**Response (200 OK):** Transaction details

---

## Admin API Endpoints

### GET /admin/flagged-transactions - View All Flagged Transactions
**Type:** GET  
**URL:** http://localhost:8080/admin/flagged-transactions  
**Authentication:** Requires ADMIN role  
**Response (200 OK):** JSON list of all flagged transactions

---

### POST /admin/flagged-transactions/{transactionId}/review - Mark as Reviewed
**Type:** POST  
**URL:** http://localhost:8080/admin/flagged-transactions/1/review  
**Content-Type:** application/json  
**Body:**
```json
{
  "reviewNotes": "Customer called to confirm. Legitimate transaction."
}
```

**Response (200 OK):** Transaction marked as reviewed

---

### POST /admin/account/{accountNumber}/freeze - Freeze Account
**Type:** POST  
**URL:** http://localhost:8080/admin/account/ACC-e5f6g7h8/freeze  
**Response (200 OK):**
```json
{
  "accountNumber": "ACC-e5f6g7h8",
  "status": "FROZEN"
}
```

---

### POST /admin/account/{accountNumber}/unfreeze - Unfreeze Account
**Type:** POST  
**URL:** http://localhost:8080/admin/account/ACC-e5f6g7h8/unfreeze  
**Response (200 OK):**
```json
{
  "accountNumber": "ACC-e5f6g7h8",
  "status": "ACTIVE"
}
```

---

## Testing Sequence (Copy-Paste Ready)

### 1. Create Customer
```
POST http://localhost:8080/api/customers
Content-Type: application/json

{
  "name": "Test User",
  "email": "test@example.com",
  "phone": "555-1234"
}
```
**→ Copy the `id` field**

---

### 2. Create Account
```
POST http://localhost:8080/api/accounts?customerId=1&initialBalance=50000
```
**→ Copy the `accountNumber` field**

---

### 3. Credit (Deposit)
```
POST http://localhost:8080/api/accounts/ACC-xxxxx/credit
Content-Type: application/json

{
  "amount": 5000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Test Deposit"
}
```

---

### 4. Debit (Normal)
```
POST http://localhost:8080/api/accounts/ACC-xxxxx/debit
Content-Type: application/json

{
  "amount": 1000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Test Withdrawal"
}
```

---

### 5. Trigger Fraud (High Amount)
```
POST http://localhost:8080/api/accounts/ACC-xxxxx/debit
Content-Type: application/json

{
  "amount": 150000,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Fraud Test"
}
```
**Expected:** 403 Fraud Detected + Account Frozen

---

### 6. Verify Frozen
```
POST http://localhost:8080/api/accounts/ACC-xxxxx/debit
Content-Type: application/json

{
  "amount": 100,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Test on Frozen"
}
```
**Expected:** 400 Frozen Account

---

### 7. Admin Unfreeze (via Dashboard)
- Navigate to: http://localhost:8080/admin/dashboard
- Login: admin / admin123
- Click "Account" button on flagged transaction
- Click "Unfreeze Account"

---

### 8. Verify Unfrozen
```
POST http://localhost:8080/api/accounts/ACC-xxxxx/debit
Content-Type: application/json

{
  "amount": 100,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "After Unfreeze"
}
```
**Expected:** 200 OK - Transaction succeeds

---

## Quick Debugging

**Q: Getting 404 for endpoints?**
A: Make sure application is running: `mvn spring-boot:run`

**Q: Getting validation errors?**
A: Check that all required fields are included and customer/account ids exist

**Q: Getting 500 Internal Server Error?**
A: Check application logs for detailed error messages

**Q: Getting 403 Forbidden?**
A: This is correct! It means fraud was detected. Check H2 console to verify flagged transaction was created.

**Q: Account doesn't exist?**
A: Verify accountNumber is correct (it's generated, not manual)

**Q: Balance not updating?**
A: Check H2 console - if fraud, balance shouldn't change (transaction rejected)

---

**Last Updated:** January 3, 2026
