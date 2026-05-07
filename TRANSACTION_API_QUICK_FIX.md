# Transaction API - Required Fields Reference

## ❌ What NOT to do (Will cause errors)

### Error 1: Missing deviceId and location
```json
{
  "accountId": "ACC001",
  "amount": 50000,
  "description": "Payment"
}
```

**Error:** `DataIntegrityViolationException: not-null property references a null or transient value : com.frauddetection.entity.Transaction.deviceId`

**Why:** The Transaction entity requires `deviceId` and `location` fields for fraud detection purposes.

---

### Error 2: Wrong field names
```json
{
  "accountNumber": "ACC-123",
  "txnAmount": 5000,
  "device": "IPHONE",
  "desc": "Payment"
}
```

**Error:** Fields don't match the expected field names.

---

### Error 3: Using @RequestParam instead of JSON body
```
POST /api/accounts/ACC-123/credit?amount=5000&deviceId=DEVICE-001
```

**Error:** `MissingServletRequestParameterException: Required request parameter 'amount' for method parameter type BigDecimal is not present`

**Why:** The endpoint expects a JSON body, not query parameters.

---

## ✅ What TO do (Correct format)

### Credit Transaction (Deposit)
```bash
curl -X POST 'http://localhost:8080/api/accounts/ACC-1767465037794-96343eb6/credit' \
  --header 'Content-Type: application/json' \
  --data-raw '{
    "amount": 5000.00,
    "deviceId": "DEVICE-001-IPHONE",
    "location": "New York, USA",
    "description": "Direct Deposit"
  }'
```

**Required Fields:**
- ✅ `amount` - Transaction amount (BigDecimal)
- ✅ `deviceId` - Device making transaction (String)
- ✅ `location` - Geographic location (String)
- ℹ️ `description` - Optional but recommended (String)

**Example deviceId values:**
- `DEVICE-001-IPHONE`
- `DEVICE-MOBILE-ANDROID`
- `DEVICE-WEB-BROWSER`
- `DEVICE-ATM-001`
- `ATM-5TH-AVE-01`

**Example location values:**
- `New York, USA`
- `Los Angeles, CA`
- `123 Main St, Chicago, IL`
- `ATM-5th Avenue`
- `Online Banking`

---

### Debit Transaction (Withdrawal)
```bash
curl -X POST 'http://localhost:8080/api/accounts/ACC-1767465037794-96343eb6/debit' \
  --header 'Content-Type: application/json' \
  --data-raw '{
    "amount": 1000.00,
    "deviceId": "DEVICE-001-IPHONE",
    "location": "New York, USA",
    "description": "ATM Withdrawal"
  }'
```

**Same required fields as credit:**
- ✅ `amount`
- ✅ `deviceId`
- ✅ `location`

---

## 📝 Postman Setup

### Step 1: Create new POST request
- **URL:** `http://localhost:8080/api/accounts/ACC-xxxxx/credit`
- **Method:** POST

### Step 2: Set Headers
- **Key:** `Content-Type`
- **Value:** `application/json`

### Step 3: Set Body to raw JSON
1. Click "Body" tab
2. Select "raw" radio button
3. Select "JSON" from dropdown
4. Paste:
```json
{
  "amount": 5000.00,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Direct Deposit"
}
```

### Step 4: Click Send

**Expected Response (200 OK):**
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

## 🔍 Troubleshooting

### Issue: "not-null property references a null or transient value"
**Cause:** Missing required field (`deviceId`, `location`, or `amount`)
**Solution:** Check all 3 required fields are in your JSON body

### Issue: "MissingServletRequestParameterException"
**Cause:** Using query parameters instead of JSON body
**Solution:** Move parameters to Body tab, set format to raw JSON

### Issue: "Invalid JSON"
**Cause:** JSON syntax error
**Solution:** 
- Check for missing commas between fields
- Check for proper quotes around strings
- Use a JSON validator

### Issue: "Required request parameter 'deviceId' for method parameter type String is not present"
**Cause:** Field names don't match (e.g., using `device` instead of `deviceId`)
**Solution:** Use exact field names:
- `amount` (not `txnAmount`, `value`, `amt`)
- `deviceId` (not `device`, `deviceid`, `device_id`)
- `location` (not `loc`, `address`, `place`)
- `description` (optional)

---

## 📊 Complete Transaction Request/Response

### Request Format

| Field | Type | Required | Example |
|-------|------|----------|---------|
| `amount` | BigDecimal | ✅ Yes | `5000.00` |
| `deviceId` | String | ✅ Yes | `"DEVICE-001-IPHONE"` |
| `location` | String | ✅ Yes | `"New York, USA"` |
| `description` | String | ℹ️ Optional | `"Direct Deposit"` |

### Response Fields

| Field | Description |
|-------|-------------|
| `transactionId` | Auto-generated transaction ID |
| `accountNumber` | Account number from URL |
| `amount` | Transaction amount |
| `transactionType` | CREDIT or DEBIT |
| `status` | COMPLETED, PENDING, or FAILED |
| `deviceId` | Device from request |
| `location` | Location from request |
| `balanceAfter` | Account balance after transaction |
| `createdAt` | Timestamp of transaction |

---

## 🚀 Quick Copy-Paste Examples

### Credit Transaction
```json
{
  "amount": 5000.00,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Direct Deposit"
}
```

### Debit Transaction
```json
{
  "amount": 1000.00,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "ATM Withdrawal"
}
```

### Fraud Test - High Amount
```json
{
  "amount": 150000.00,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Large withdrawal - FRAUD TEST"
}
```

### Fraud Test - Velocity (rapid transactions)
```json
{
  "amount": 1000.00,
  "deviceId": "DEVICE-001-IPHONE",
  "location": "New York, USA",
  "description": "Velocity Test 1"
}
```

### Fraud Test - New Device
```json
{
  "amount": 2000.00,
  "deviceId": "DEVICE-UNKNOWN-ANDROID",
  "location": "New York, USA",
  "description": "Unknown device test"
}
```

---

## ✅ Verification Checklist

Before sending a transaction request, verify:

- [ ] URL includes account number: `/api/accounts/ACC-xxxxx/credit`
- [ ] Method is POST
- [ ] Content-Type header is `application/json`
- [ ] Body is set to `raw` JSON format
- [ ] `amount` field is present and > 0
- [ ] `deviceId` field is present and not empty
- [ ] `location` field is present and not empty
- [ ] JSON syntax is valid (no missing commas or quotes)
- [ ] Account exists in system
- [ ] Account is not frozen (unless testing frozen account behavior)
- [ ] Balance is sufficient for debit transactions

---

**Last Updated:** January 4, 2026  
**Version:** 1.0.0
