# Fraud Detection System - cURL Testing Commands

## 📋 Complete cURL Command Reference

### Prerequisites
- cURL installed (comes with most systems)
- Application running on `http://localhost:8080`
- JSON response formatting: Use `| jq` if available (Windows: use online JSON formatter)

---

## 1️⃣ Customer Management

### Create Customer
```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com",
    "phone": "555-1234-5678"
  }'
```

**Save the customerId from response for next steps**

---

## 2️⃣ Account Management

### Create Bank Account
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-1704131400000-a1b2c3d4",
    "initialBalance": 50000
  }'
```

**Replace customerId with value from Create Customer**
**Save the accountNumber from response for next steps**

### Get Account Details
```bash
curl -X GET "http://localhost:8080/api/accounts/ACC-1704131400000-e5f6g7h8"
```

**Replace accountNumber with your actual account number**

---

## 3️⃣ Valid Transactions

### Deposit Funds (Credit)
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/credit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 25000,
    "deviceId": "device-laptop-001",
    "location": "New York, USA"
  }'
```

**Expected: 200 OK**

### Normal Withdrawal (Debit)
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 5000,
    "deviceId": "device-laptop-001",
    "location": "New York, USA"
  }'
```

**Expected: 200 OK**

### Get All Transactions for Account
```bash
curl -X GET "http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8"
```

### Get Single Transaction by ID
```bash
curl -X GET "http://localhost:8080/api/transactions/id/1"
```

### Get Transaction by Transaction ID
```bash
curl -X GET "http://localhost:8080/api/transactions/txn/TXN-1704131415000-i1j2k3l4"
```

---

## 4️⃣ Fraud Detection Tests

### Rule 1: High Amount Fraud (150,000 - Exceeds $100,000 threshold)
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 150000,
    "deviceId": "device-laptop-001",
    "location": "New York, USA"
  }'
```

**Expected: 403 Forbidden (Fraud Detected)**
**Effect: Account will be frozen**

---

### Rule 2: Velocity Fraud (4 transactions in 60 seconds)

**Transaction 1 (Should Pass - 200 OK):**
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-VELOCITY-TEST/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1000,
    "deviceId": "device-phone-001",
    "location": "Los Angeles, USA"
  }'
```

**Transaction 2 (Should Pass - 200 OK):** (Run immediately after)
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-VELOCITY-TEST/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1000,
    "deviceId": "device-phone-001",
    "location": "Los Angeles, USA"
  }'
```

**Transaction 3 (Should Pass - 200 OK):** (Run immediately after)
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-VELOCITY-TEST/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1000,
    "deviceId": "device-phone-001",
    "location": "Los Angeles, USA"
  }'
```

**Transaction 4 (Should FAIL - 403 Forbidden):** (Run immediately after, within 60 seconds of first)
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-VELOCITY-TEST/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1000,
    "deviceId": "device-phone-001",
    "location": "Los Angeles, USA"
  }'
```

**Expected: 403 Forbidden (Velocity Check Triggered)**

---

### Rule 3: New Device Fraud (Unknown device-id)
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 5000,
    "deviceId": "device-new-unknown-tablet-002",
    "location": "New York, USA"
  }'
```

**Expected: 403 Forbidden (New Device Detected)**
**Note: Use account with previous transactions from different device**

---

### Rule 3: New Location Fraud (Unknown location)
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 5000,
    "deviceId": "device-laptop-001",
    "location": "Tokyo, Japan"
  }'
```

**Expected: 403 Forbidden (New Location Detected)**
**Note: Use account with previous transactions from different location**

---

## 5️⃣ Error Handling Tests

### Error: Insufficient Balance
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-1704131400000-e5f6g7h8/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 999999,
    "deviceId": "device-laptop-001",
    "location": "New York, USA"
  }'
```

**Expected: 400 Bad Request**
**Message: Insufficient Balance**

---

### Error: Account Not Found
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-INVALID-ACCOUNT/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100,
    "deviceId": "device-laptop-001",
    "location": "New York, USA"
  }'
```

**Expected: 404 Not Found**
**Message: BankAccount not found**

---

### Error: Account Frozen
```bash
curl -X POST "http://localhost:8080/api/transactions/ACC-FROZEN-ACCOUNT/debit" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100,
    "deviceId": "device-laptop-001",
    "location": "New York, USA"
  }'
```

**Expected: 400 Bad Request**
**Message: Account is frozen**

---

## 6️⃣ Admin Operations

### Freeze Account
```bash
curl -X POST "http://localhost:8080/admin/account/ACC-1704131400000-e5f6g7h8/freeze" \
  -H "Content-Type: application/json"
```

**Note: Requires admin authentication (for UI testing)**

---

### Unfreeze Account
```bash
curl -X POST "http://localhost:8080/admin/account/ACC-1704131400000-e5f6g7h8/unfreeze" \
  -H "Content-Type: application/json"
```

**Note: Requires admin authentication (for UI testing)**

---

## 7️⃣ H2 Database Access (Browser Only)

### Access H2 Console
```
URL: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:testdb
Username: sa
Password: (blank)
```

---

## 🔧 PowerShell Versions (Windows)

### PowerShell: Create Customer
```powershell
$body = @{
    name = "John Doe"
    email = "john.doe@example.com"
    phone = "555-1234-5678"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/customers" `
  -Method Post `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

### PowerShell: Normal Debit
```powershell
$body = @{
    amount = 5000
    deviceId = "device-laptop-001"
    location = "New York, USA"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/transactions/ACC-XXXX/debit" `
  -Method Post `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

### PowerShell: High Amount Fraud
```powershell
$body = @{
    amount = 150000
    deviceId = "device-laptop-001"
    location = "New York, USA"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/transactions/ACC-XXXX/debit" `
  -Method Post `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

---

## 📊 Batch Testing Script (PowerShell)

### Complete Test Suite
```powershell
# Define base URL
$baseUrl = "http://localhost:8080/api"

# Test 1: Create Customer
Write-Host "=== Test 1: Create Customer ===" -ForegroundColor Green
$customerBody = @{
    name = "John Doe"
    email = "john.doe@example.com"
    phone = "555-1234-5678"
} | ConvertTo-Json

$customerResponse = Invoke-RestMethod -Uri "$baseUrl/customers" `
  -Method Post `
  -Headers @{"Content-Type"="application/json"} `
  -Body $customerBody

$customerId = $customerResponse.customerId
Write-Host "Customer ID: $customerId" -ForegroundColor Yellow

# Test 2: Create Account
Write-Host "`n=== Test 2: Create Account ===" -ForegroundColor Green
$accountBody = @{
    customerId = $customerId
    initialBalance = 50000
} | ConvertTo-Json

$accountResponse = Invoke-RestMethod -Uri "$baseUrl/accounts" `
  -Method Post `
  -Headers @{"Content-Type"="application/json"} `
  -Body $accountBody

$accountNumber = $accountResponse.accountNumber
Write-Host "Account Number: $accountNumber" -ForegroundColor Yellow

# Test 3: Deposit Funds
Write-Host "`n=== Test 3: Deposit Funds ===" -ForegroundColor Green
$creditBody = @{
    amount = 25000
    deviceId = "device-laptop-001"
    location = "New York, USA"
} | ConvertTo-Json

$creditResponse = Invoke-RestMethod -Uri "$baseUrl/transactions/$accountNumber/credit" `
  -Method Post `
  -Headers @{"Content-Type"="application/json"} `
  -Body $creditBody

Write-Host "Transaction ID: $($creditResponse.transactionId)" -ForegroundColor Yellow
Write-Host "Status: $($creditResponse.status)" -ForegroundColor Yellow

# Test 4: Normal Withdrawal
Write-Host "`n=== Test 4: Normal Withdrawal ===" -ForegroundColor Green
$debitBody = @{
    amount = 5000
    deviceId = "device-laptop-001"
    location = "New York, USA"
} | ConvertTo-Json

$debitResponse = Invoke-RestMethod -Uri "$baseUrl/transactions/$accountNumber/debit" `
  -Method Post `
  -Headers @{"Content-Type"="application/json"} `
  -Body $debitBody

Write-Host "Status: $($debitResponse.status)" -ForegroundColor Yellow

# Test 5: Get Account Transactions
Write-Host "`n=== Test 5: Get Account Transactions ===" -ForegroundColor Green
$transactionsResponse = Invoke-RestMethod -Uri "$baseUrl/transactions/$accountNumber" `
  -Method Get

Write-Host "Total Transactions: $($transactionsResponse.Count)" -ForegroundColor Yellow

# Test 6: High Amount Fraud (Expected to Fail)
Write-Host "`n=== Test 6: High Amount Fraud (Expected 403) ===" -ForegroundColor Green
$fraudBody = @{
    amount = 150000
    deviceId = "device-laptop-001"
    location = "New York, USA"
} | ConvertTo-Json

try {
    $fraudResponse = Invoke-RestMethod -Uri "$baseUrl/transactions/$accountNumber/debit" `
      -Method Post `
      -Headers @{"Content-Type"="application/json"} `
      -Body $fraudBody
} catch {
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.Value)" -ForegroundColor Yellow
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Yellow
}

Write-Host "`n=== All Tests Completed ===" -ForegroundColor Cyan
```

---

## 📝 Response Format Reference

### Success Response (200 OK)
```json
{
  "id": 1,
  "transactionId": "TXN-1704131415000-i1j2k3l4",
  "accountNumber": "ACC-1704131400000-e5f6g7h8",
  "amount": 5000.00,
  "transactionType": "DEBIT",
  "deviceId": "device-laptop-001",
  "location": "New York, USA",
  "status": "COMPLETED",
  "createdAt": "2026-01-01T22:30:45"
}
```

### Fraud Response (403 Forbidden)
```json
{
  "timestamp": "2026-01-01T22:31:00",
  "status": 403,
  "error": "Fraud Detected",
  "message": "Transaction flagged as fraudulent: High Amount Detected (Amount exceeds threshold of $100,000)",
  "path": "/api/transactions/ACC-XXXX/debit"
}
```

### Error Response (400 Bad Request)
```json
{
  "timestamp": "2026-01-01T22:32:00",
  "status": 400,
  "error": "Insufficient Balance",
  "message": "Account ACC-XXXX has insufficient balance. Current balance: $100.00, requested: $500.00",
  "path": "/api/transactions/ACC-XXXX/debit"
}
```

---

## 🎯 Quick Test Sequence (Copy-Paste Order)

### Sequence for Testing (Run in order):

1. **Create Customer**
   ```bash
   curl -X POST http://localhost:8080/api/customers \
     -H "Content-Type: application/json" \
     -d '{"name":"John Doe","email":"john@example.com","phone":"555-1234-5678"}'
   ```
   → Copy `customerId`

2. **Create Account**
   ```bash
   curl -X POST http://localhost:8080/api/accounts \
     -H "Content-Type: application/json" \
     -d '{"customerId":"PASTE_CUSTOMER_ID","initialBalance":50000}'
   ```
   → Copy `accountNumber`

3. **Deposit Funds**
   ```bash
   curl -X POST http://localhost:8080/api/transactions/PASTE_ACCOUNT_NUMBER/credit \
     -H "Content-Type: application/json" \
     -d '{"amount":25000,"deviceId":"device-001","location":"New York, USA"}'
   ```

4. **Test Normal Transaction**
   ```bash
   curl -X POST http://localhost:8080/api/transactions/PASTE_ACCOUNT_NUMBER/debit \
     -H "Content-Type: application/json" \
     -d '{"amount":5000,"deviceId":"device-001","location":"New York, USA"}'
   ```

5. **Test Fraud Detection**
   ```bash
   curl -X POST http://localhost:8080/api/transactions/PASTE_ACCOUNT_NUMBER/debit \
     -H "Content-Type: application/json" \
     -d '{"amount":150000,"deviceId":"device-001","location":"New York, USA"}'
   ```
   → Should return 403 Forbidden

---

## 🆘 Troubleshooting cURL

### Issue: Command not recognized
**Solution (Windows):**
```powershell
# curl comes with Windows 10/11 natively
# If not available, install via Chocolatey:
choco install curl

# Or use PowerShell Invoke-RestMethod instead (shown above)
```

### Issue: SSL Certificate Error
**Solution:**
```bash
# Add -k flag to ignore SSL (only for testing/localhost)
curl -k -X POST http://localhost:8080/api/...
```

### Issue: JSON formatting
**Solution:**
```bash
# Format output with jq (if available)
curl ... | jq '.'

# Or use online JSON formatter to paste response
```

---

**Version:** 1.0.0  
**Last Updated:** January 1, 2026  
**Status:** Ready to Use

