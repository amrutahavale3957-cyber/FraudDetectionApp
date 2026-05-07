# Quick Start Checklist - 5 Minute Setup & Testing

## ✅ Pre-Test Checklist (2 min)

- [ ] Application running: `mvn spring-boot:run`
- [ ] Wait for: "Tomcat started on port(s): 8080"
- [ ] Open browser: http://localhost:8080/
- [ ] See homepage loads ✅
- [ ] Postman open
- [ ] 3 browser tabs open:
  - Tab 1: http://localhost:8080/ (home page)
  - Tab 2: http://localhost:8080/admin/dashboard (admin)
  - Tab 3: http://localhost:8080/h2-console (database)

---

## 🚀 5-Minute End-to-End Test

### Minute 1: Create Test Data
**In Postman:**

1. **POST** `/api/customers`
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "555-1234"
}
```
✅ Get back `id: 1`

2. **POST** `/api/accounts?customerId=1&initialBalance=50000`
✅ Get back `accountNumber: ACC-xxxxx`

---

### Minute 2: Normal Transactions
**In Postman:**

3. **POST** `/api/accounts/ACC-xxxxx/credit`
```json
{
  "amount": 5000,
  "deviceId": "DEVICE-001",
  "location": "NYC",
  "description": "Deposit"
}
```
✅ Status 200, balance now 55000

4. **POST** `/api/accounts/ACC-xxxxx/debit`
```json
{
  "amount": 1000,
  "deviceId": "DEVICE-001",
  "location": "NYC",
  "description": "Withdrawal"
}
```
✅ Status 200, balance now 54000

---

### Minute 3: Trigger Fraud Detection
**In Postman:**

5. **POST** `/api/accounts/ACC-xxxxx/debit`
```json
{
  "amount": 150000,
  "deviceId": "DEVICE-001",
  "location": "NYC",
  "description": "Fraud Test"
}
```
❌ Status **403 Fraud Detected** ← Account FROZEN

6. **POST** `/api/accounts/ACC-xxxxx/debit` (same account, small amount)
```json
{
  "amount": 100,
  "deviceId": "DEVICE-001",
  "location": "NYC",
  "description": "Test"
}
```
❌ Status **400 Account Frozen**

---

### Minute 4: Admin Dashboard
**In Browser:**

7. Go to Tab 2: http://localhost:8080/admin/dashboard
   - Login: `admin` / `admin123`
   - See flagged transaction in table
   - Click "View" → See fraud details
   - Click "Account" → See account status = FROZEN
   - Click "Unfreeze Account" → Status = ACTIVE

---

### Minute 5: Verify Unfreeze
**In Postman:**

8. **POST** `/api/accounts/ACC-xxxxx/debit` (same account)
```json
{
  "amount": 100,
  "deviceId": "DEVICE-001",
  "location": "NYC",
  "description": "After Unfreeze"
}
```
✅ Status **200 OK** - Works again!

---

## H2 Database Verification (Optional)

**In Tab 3:** http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: (blank)

**Run queries:**
```sql
SELECT * FROM CUSTOMERS LIMIT 1;
SELECT * FROM BANK_ACCOUNTS LIMIT 1;
SELECT * FROM TRANSACTIONS LIMIT 5;
SELECT * FROM FLAGGED_TRANSACTIONS LIMIT 5;
```

---

## Summary of What Just Happened

| Action | Result | Status |
|--------|--------|--------|
| Create Customer | Auto-generated ID | ✅ 201 |
| Create Account | Initial balance 50000 | ✅ 201 |
| Deposit 5000 | Balance → 55000 | ✅ 200 |
| Withdraw 1000 | Balance → 54000 | ✅ 200 |
| Withdraw 150000 | **Fraud detected** | ❌ 403 |
| Account frozen | Blocks all transactions | ⛔ FROZEN |
| Attempt small withdrawal | **Account locked** | ❌ 400 |
| Admin unfreezes | Restores access | ✅ ACTIVE |
| Withdraw 100 | **Works again** | ✅ 200 |

---

## Key Demonstrations

✅ **Customer Creation:** Show auto-generated IDs  
✅ **Account Management:** Show balance tracking  
✅ **Normal Transactions:** Show credit/debit work  
✅ **Fraud Detection:** Show automatic flagging (HIGH_AMOUNT_RULE)  
✅ **Auto-Freezing:** Show account immediately locked  
✅ **Admin Workflow:** Show review & unfreeze  
✅ **Database Persistence:** Show all data saved  
✅ **Security:** Show role-based access (admin-only dashboard)  

---

## Troubleshooting (If Something Fails)

| Error | Solution |
|-------|----------|
| Port 8080 in use | `netstat -ano \| findstr :8080` then `taskkill /PID xxx /F` |
| 404 Not Found | Make sure app is running, check URL spelling |
| Customer not found on account create | Use `id` from customer response, not `customerId` |
| Account not found | Use exact `accountNumber` from account response |
| Admin login fails | Try `admin`/`admin123` in incognito mode |
| H2 console won't connect | Check JDBC URL: `jdbc:h2:mem:testdb`, User: `sa` |
| Fraud not detected | Make sure amount is **> 100000** (not =) |

---

## What to Mention in Interview

When you finish, tell the interviewer:

> "I've just demonstrated:
> 
> 1. **RESTful API Design** - Clean endpoints for customers, accounts, and transactions
> 2. **Fraud Detection** - Automatic rule evaluation with high amount, velocity, and new device detection
> 3. **Account Protection** - Automatic freezing when fraud detected
> 4. **Admin Operations** - Easy-to-use dashboard for reviewing and managing accounts
> 5. **Data Integrity** - Complete audit trail showing all actions and who performed them
> 6. **Security** - Role-based access control (only admins can access management functions)
> 7. **Database Persistence** - All data saved correctly in H2
> 8. **Error Handling** - Proper HTTP status codes and meaningful messages
>
> The entire flow is event-driven - when a transaction is created, it's immediately saved but fraud detection runs asynchronously in the background, so the API responds fast while still providing real-time protection."

---

## Files to Reference

- **END_TO_END_TESTING_GUIDE.md** - Detailed step-by-step with explanations
- **POSTMAN_API_FORMAT_REFERENCE.md** - Copy-paste ready API examples
- **DB_INITIALIZATION.sql** - Sample data if you want to start fresh
- **TESTING_GUIDE.md** - 26 different test cases
- **API_DATABASE_SCRIPTS.md** - All endpoints documented

---

**Time to Complete:** ~5-10 minutes  
**What You'll Show:** Complete fraud detection system working end-to-end  
**Interview Impact:** Demonstrates understanding of full stack - API, business logic, database, UI, and operations
