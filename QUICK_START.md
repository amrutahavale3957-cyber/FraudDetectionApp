# Quick Start Guide - Fraud Detection System

## ✅ Issues Resolved

### Disk Space Problem
- **Issue**: C: drive had only 3.8 GB free space
- **Solution**: Cleared 18.23 GB from Recycle Bin
- **Result**: Now have 24 GB free space ✓

## 🚀 Running the Application

### Method 1: Using Windows Batch Script (Easiest)
```cmd
cd c:\Pramod_workspace\Jan2026_fullstack\fraudDetection
run.bat
```

### Method 2: Using Maven
```bash
cd c:\Pramod_workspace\Jan2026_fullstack\fraudDetection
mvn spring-boot:run
```

### Method 3: Using JAR File (After Build)
```bash
java -jar target\fraud-detection-1.0.0.jar
```

### Method 4: Using VS Code
1. Press `Ctrl+Shift+B` to build the project
2. Or go to `Terminal → Run Task → Run Spring Boot App`

## 📍 Access Points

Once the application is running:

| Service | URL | Description |
|---------|-----|-------------|
| **Home Page** | http://localhost:8080 | Welcome page with API documentation |
| **H2 Console** | http://localhost:8080/h2-console | Database management interface |
| **API Base** | http://localhost:8080/api/transactions | REST API endpoint |

## 🛠️ Available Commands

### Build the Project
```bash
mvn clean package -DskipTests
```

### Run Tests
```bash
mvn test
```

### Clean Build Artifacts
```bash
mvn clean
```

### View Dependencies
```bash
mvn dependency:tree
```

## 📊 H2 Console Configuration

When accessing H2 Console at http://localhost:8080/h2-console:

| Setting | Value |
|---------|-------|
| **JDBC URL** | `jdbc:h2:mem:frauddb` |
| **Username** | `sa` |
| **Password** | (leave empty) |
| **Driver Class** | `org.h2.Driver` |

## 🧪 Test the API

### Create a Transaction
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "TXN001",
    "userId": "USER123",
    "amount": 150.00,
    "merchantId": "MERCH456",
    "status": "COMPLETED"
  }'
```

### Get All Transactions
```bash
curl http://localhost:8080/api/transactions
```

### Get Fraud Transactions
```bash
curl http://localhost:8080/api/transactions/fraud/list
```

## 📁 Project Structure

```
fraudDetection/
├── src/main/java/com/frauddetection/
│   ├── controller/          # REST API endpoints
│   ├── service/             # Business logic
│   ├── repository/          # Data access
│   ├── entity/              # JPA entities
│   ├── dto/                 # Data transfer objects
│   └── config/              # Configuration classes
├── src/main/resources/
│   ├── application.properties
│   └── templates/index.html
├── target/                  # Compiled output (after build)
├── pom.xml                  # Maven configuration
├── run.bat                  # Windows batch runner
├── run.sh                   # Linux/Mac runner
└── README.md                # Full documentation
```

## ⚠️ Troubleshooting

### Issue: "Could not resolve dependencies"
**Solution**: This was your disk space issue - now fixed!

### Issue: Port 8080 already in use
**Solution**: Change the port in `application.properties`:
```properties
server.port=8081
```

### Issue: H2 Console doesn't show
**Solution**: Check your browser. Navigate to `http://localhost:8080/h2-console`

### Issue: No data in database after restart
**Solution**: This is expected! H2 is in-memory, so data is lost on restart. To persist data, change `application.properties`:
```properties
spring.datasource.url=jdbc:h2:file:~/frauddb
```

## 🎯 Next Steps

1. **Run the application** using the batch script or Maven
2. **Access** http://localhost:8080
3. **Test the API** using curl or Postman
4. **Check the database** via H2 Console
5. **Customize** the code for your requirements

## 📚 Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Spring Security](https://spring.io/projects/spring-security)
- [Thymeleaf](https://www.thymeleaf.org/)
- [H2 Database](https://www.h2database.com/)

## 🛑 Stop the Application

Press `Ctrl+C` in the terminal where the application is running.

---

**Everything is ready! Your Fraud Detection System is built and running.** 🎉
