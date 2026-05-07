# Fraud Detection System - Testing Quick Reference

## 🚀 Quick Start (Copy-Paste Ready)

### 1. Start Application
```powershell
cd c:\Pramod_workspace\Jan2026_fullstack\fraudDetection
mvn spring-boot:run
```

### 2. Access URLs
- Home: http://localhost:8080/
- Admin Dashboard: http://localhost:8080/admin/dashboard
- H2 Console: http://localhost:8080/h2-console
- API Base: http://localhost:8080/api

---

## 📍 API Endpoints Reference

### Customer Management
| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/customers` | Create customer |
| GET | `/api/customers/{id}` | Get customer |
| GET | `/api/customers/by-id/{customerId}` | Get by customerId |

### Account Management
| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/accounts` | Create account |
| GET | `/api/accounts/{accountNumber}` | Get account |
| POST | `/admin/account/{accountNumber}/freeze` | Freeze account |
| POST | `/admin/account/{accountNumber}/unfreeze` | Unfreeze account |

### Transactions
| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/transactions/{accountNumber}/debit` | Withdraw funds |
| POST | `/api/transactions/{accountNumber}/credit` | Deposit funds |
| GET | `/api/transactions/{accountNumber}` | Get account transactions |
| GET | `/api/transactions/id/{id}` | Get transaction by ID |
| GET | `/api/transactions/txn/{transactionId}` | Get by transactionId |

### Admin Operations
| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/admin/dashboard` | View flagged transactions |
| GET | `/admin/flagged/{id}` | View transaction details |
| POST | `/admin/flagged/{id}/review` | Mark as reviewed |
| GET | `/admin/account/{accountNumber}` | View account details |
| GET | `/admin/account/{accountNumber}/flags` | View account flags |

---

## 🧪 Test Scenarios (Copy-Paste JSON)

### Test Scenario 1: Create Customer
```
POST http://localhost:8080/api/customers
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "555-1234-5678"
}
```

### Test Scenario 2: Create Account
```
POST http://localhost:8080/api/accounts
Content-Type: application/json

{
  "customerId": "CUST-XXXX-XXXX-XXXX",
  "initialBalance": 50000
}
```

### Test Scenario 3: Normal Debit (Should Pass)
```
POST http://localhost:8080/api/transactions/ACC-XXXX-XXXX-XXXX/debit
Content-Type: application/json

{
  "amount": 5000,
  "deviceId": "device-001",
  "location": "New York, USA"
}
```

### Test Scenario 4: High Amount Fraud (Should Fail - 403)
```
POST http://localhost:8080/api/transactions/ACC-XXXX-XXXX-XXXX/debit
Content-Type: application/json

{
  "amount": 150000,
  "deviceId": "device-001",
  "location": "New York, USA"
}
```

### Test Scenario 5: Rapid Transactions (Velocity - Should Fail on 4th)
```
POST http://localhost:8080/api/transactions/ACC-XXXX-XXXX-XXXX/debit
Content-Type: application/json

{
  "amount": 1000,
  "deviceId": "device-001",
  "location": "New York, USA"
}
```
Repeat 4 times within 60 seconds. 4th should fail with 403.

### Test Scenario 6: New Device Fraud (Should Fail - 403)
```
POST http://localhost:8080/api/transactions/ACC-XXXX-XXXX-XXXX/debit
Content-Type: application/json

{
  "amount": 5000,
  "deviceId": "device-new-unknown",
  "location": "New York, USA"
}
```

### Test Scenario 7: New Location Fraud (Should Fail - 403)
```
POST http://localhost:8080/api/transactions/ACC-XXXX-XXXX-XXXX/debit
Content-Type: application/json

{
  "amount": 5000,
  "deviceId": "device-001",
  "location": "Unknown Location, ZZ"
}
```

### Test Scenario 8: Insufficient Balance (Should Fail - 400)
```
POST http://localhost:8080/api/transactions/ACC-XXXX-XXXX-XXXX/debit
Content-Type: application/json

{
  "amount": 999999,
  "deviceId": "device-001",
  "location": "New York, USA"
}
```

---

## 🔐 Admin Credentials
```
Username: admin
Password: admin123
```

---

## 📊 Expected Status Codes

| Scenario | Status | Notes |
|----------|--------|-------|
| Normal Transaction | 200 | Success |
| Fraud Detected | 403 | Transaction blocked |
| Insufficient Balance | 400 | Balance error |
| Account Frozen | 400 | Cannot transact |
| Account Not Found | 404 | Invalid account |
| Invalid Request | 400 | Missing fields |

---

## 🐛 Fraud Rules Thresholds

| Rule | Threshold | Config Property |
|------|-----------|-----------------|
| High Amount | $100,000 | `fraud.detection.high-amount-threshold` |
| Velocity | 3 tx in 1 min | `fraud.detection.velocity-limit` |
| Velocity Window | 60 seconds | `fraud.detection.velocity-window-minutes` |

---

## 🛢️ H2 Database Queries

### View All Customers
```sql
SELECT * FROM customers;
```

### View All Accounts
```sql
SELECT * FROM bank_accounts;
```

### View All Transactions
```sql
SELECT * FROM transactions;
```

### View Flagged Transactions
```sql
SELECT * FROM flagged_transactions;
```

### Accounts by Status
```sql
SELECT ACCOUNT_NUMBER, BALANCE, STATUS 
FROM bank_accounts 
WHERE STATUS = 'FROZEN';
```

### Transactions for Account
```sql
SELECT * FROM transactions 
WHERE BANK_ACCOUNT_ID = 1 
ORDER BY CREATED_DATE DESC;
```

### Pending Reviews
```sql
SELECT ft.FRAUD_REASON, t.TRANSACTION_ID, t.AMOUNT
FROM flagged_transactions ft
JOIN transactions t ON ft.TRANSACTION_ID = t.id
WHERE ft.REVIEWED = FALSE;
```

---

## ✅ Test Execution Times

| Test | Duration | Category |
|------|----------|----------|
| Test 1-5 | 5 min | API Basics |
| Test 6-9 | 10 min | Fraud Rules |
| Test 10-12 | 5 min | Freeze/Unfreeze |
| Test 13-17 | 10 min | Admin UI |
| Test 18-20 | 5 min | Error Handling |
| Test 21-26 | 5 min | Database |
| **Total** | **~55 min** | Complete Suite |

---

## 🎯 Critical Success Paths

### Path 1: Basic Transaction (5 min)
1. Create Customer → Get customerId
2. Create Account → Get accountNumber
3. Debit $5,000 → 200 OK ✓

### Path 2: Fraud Detection (10 min)
1. Create Account with $50k
2. Attempt $150k debit → 403 Fraud ✓
3. Verify account frozen ✓

### Path 3: Admin Review (10 min)
1. Access admin dashboard
2. View flagged transaction
3. Add review notes
4. Mark as reviewed ✓

### Path 4: Database Verification (5 min)
1. Access H2 console
2. Query transactions table
3. Verify record persistence ✓

---

## 🚨 Troubleshooting Checklist

### Application Won't Start
- [ ] Port 8080 available? (`netstat -ano | findstr :8080`)
- [ ] Java 17+ installed? (`java -version`)
- [ ] Maven working? (`mvn -version`)

### API Returning Errors
- [ ] URL spelled correctly?
- [ ] JSON syntax valid? (use online JSON validator)
- [ ] Content-Type header set? (`application/json`)
- [ ] Account exists? (check accountNumber)

### Fraud Not Detected
- [ ] Amount > $100,000 for high amount rule?
- [ ] 4+ transactions in 60 seconds for velocity?
- [ ] Truly new device/location for device rule?

### Admin Dashboard Not Working
- [ ] Logged in with admin/admin123?
- [ ] Account number in URL correct?
- [ ] Transaction exists and flagged?

### Database Issues
- [ ] H2 console enabled in application.properties?
- [ ] H2 URL: `jdbc:h2:mem:testdb`
- [ ] Username: `sa`, Password: (blank)

---

## 📝 Test Result Template

```
Test Name: ________________
Date: ________________
Executor: ________________

Test Steps:
1. [ ] 
2. [ ] 
3. [ ] 

Expected Result:
- Status Code: ____
- Response: ____

Actual Result:
- Status Code: ____
- Response: ____

Pass: [ ] Fail: [ ]
Notes: ________________
```

---

## 🔍 Common Issues & Fixes

### Issue: "Port already in use"
**Fix:**
```powershell
# Windows: Kill process on port 8080
FOR /F "tokens=5" %a in ('netstat -ano ^| findstr :8080') do taskkill /PID %a /F
```

### Issue: "Cannot find symbol: variable log"
**Fix:**
- Add `@Slf4j` annotation to class (from Lombok)
- Or add: `private static final Logger log = LoggerFactory.getLogger(ClassName.class);`

### Issue: "Transaction not persisting"
**Expected Behavior:** H2 in-memory database resets on restart
**Solution:** This is normal - restart application to clear

### Issue: "Login always fails"
**Fix:**
1. Clear browser cookies
2. Try incognito window
3. Check browser console (F12) for errors

---

## 💡 Pro Tips

1. **Save Account Numbers**: After creating an account, save the accountNumber for all tests
2. **Reuse Accounts**: Create 2-3 accounts for different test scenarios
3. **Check Logs**: Always watch the application console for error details
4. **Timing Matters**: For velocity test, ensure transactions within 60-second window
5. **State Matters**: After freeze test, unfreeze before other tests
6. **Database Clean**: H2 data cleared on restart - take notes of created IDs

---

## 📞 Support

**For detailed testing info, see:** `TESTING_GUIDE.md`
**For architecture info, see:** `IMPLEMENTATION_SUMMARY.md`
**For quick start, see:** `QUICK_START.md`

---

**Version:** 1.0.0  
**Last Updated:** January 1, 2026  
**Status:** Ready to Use

