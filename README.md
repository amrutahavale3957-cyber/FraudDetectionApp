# Fraud Detection System

A Spring Boot application for fraud detection built with a layered architecture pattern.

## Project Overview

This project demonstrates a modern Spring Boot application with the following characteristics:

- **Java Version**: 17
- **Spring Boot**: 3.2.1
- **Build Tool**: Maven
- **Architecture**: Layered Architecture (Controller → Service → Repository)
- **Database**: H2 (In-Memory)

## Technologies Used

### Core Dependencies
- **Spring Web**: RESTful API development
- **Spring Data JPA**: Object-Relational Mapping and database operations
- **Spring Security**: Authentication and authorization
- **Thymeleaf**: Server-side template engine
- **H2 Database**: Embedded relational database
- **Lombok**: Boilerplate code reduction
- **Spring Boot DevTools**: Hot reload during development

### Project Structure

```
fraudDetection/
├── src/
│   ├── main/
│   │   ├── java/com/frauddetection/
│   │   │   ├── FraudDetectionApplication.java       (Main entry point)
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java              (Spring Security configuration)
│   │   │   │   └── WebConfig.java                   (Web MVC configuration)
│   │   │   ├── controller/
│   │   │   │   └── TransactionController.java       (REST endpoints)
│   │   │   ├── service/
│   │   │   │   └── TransactionService.java          (Business logic)
│   │   │   ├── repository/
│   │   │   │   └── TransactionRepository.java       (Data access layer)
│   │   │   ├── entity/
│   │   │   │   └── Transaction.java                 (JPA Entity)
│   │   │   └── dto/
│   │   │       └── TransactionDTO.java              (Data Transfer Object)
│   │   └── resources/
│   │       ├── application.properties               (Application configuration)
│   │       └── templates/
│   │           └── index.html                       (Welcome page)
│   └── test/
│       └── java/com/frauddetection/
│           └── FraudDetectionApplicationTests.java  (Unit tests)
└── pom.xml                                          (Maven configuration)
```

## Layered Architecture

### Presentation Layer (Controller)
- `TransactionController`: Handles HTTP requests and responses
- Provides RESTful endpoints for transaction management

### Service Layer
- `TransactionService`: Contains business logic
- Handles transaction operations and fraud detection logic
- Manages data transformations between DTOs and entities

### Data Access Layer (Repository)
- `TransactionRepository`: Extends `JpaRepository`
- Handles database operations using Spring Data JPA
- Custom query methods for transaction retrieval

### Entity Layer
- `Transaction`: JPA entity mapped to the `transactions` table
- Uses Lombok annotations for reducing boilerplate code

## API Endpoints

### Transaction Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/transactions` | Get all transactions |
| POST | `/api/transactions` | Create a new transaction |
| GET | `/api/transactions/{id}` | Get transaction by ID |
| GET | `/api/transactions/txn/{transactionId}` | Get transaction by transaction ID |
| PUT | `/api/transactions/{id}` | Update transaction |
| DELETE | `/api/transactions/{id}` | Delete transaction |
| GET | `/api/transactions/user/{userId}` | Get transactions for a user |
| GET | `/api/transactions/fraud/list` | Get all fraudulent transactions |
| PUT | `/api/transactions/{id}/mark-fraud` | Mark transaction as fraud |

## Getting Started

### Prerequisites
- Java 17 or later
- Maven 3.6+
- Git

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd fraudDetection
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access the Application

- **Home Page**: [http://localhost:8080](http://localhost:8080)
- **H2 Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
  - JDBC URL: `jdbc:h2:mem:frauddb`
  - Username: `sa`
  - Password: (leave empty)

## Configuration

Application configuration is managed in `src/main/resources/application.properties`:

- **Server Port**: 8080
- **Database**: H2 (In-Memory)
- **JPA DDL Auto**: create-drop (recreates database on startup)
- **Logging Level**: DEBUG for application, INFO for others

## Building and Running

### Build the project
```bash
mvn clean package
```

### Run the application
```bash
mvn spring-boot:run
```

### Run tests
```bash
mvn test
```

### View test reports
```bash
mvn surefire-report:report
```

## Security Configuration

Spring Security is configured to:
- Allow all API endpoints (`/api/**`) without authentication
- Allow H2 console access (`/h2-console/**`)
- Disable CSRF for API testing
- Disable frame options for H2 console

## Database

The application uses H2, an in-memory relational database:
- Data is lost when the application stops
- Perfect for development and testing
- Web console available for database inspection

### Transaction Table Schema

```sql
CREATE TABLE transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    merchant_id VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    is_fraud BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

## Development Tips

- Use H2 Console to view and query the database directly
- Enable debug logging in `application.properties` for troubleshooting
- Use Spring Boot DevTools for automatic restart on code changes
- Follow the layered architecture pattern when adding new features

## Testing

The project includes unit tests using:
- JUnit 5
- Spring Boot Test
- AssertJ

Run tests with:
```bash
mvn test
```

## Contributing

1. Create a feature branch (`git checkout -b feature/AmazingFeature`)
2. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
3. Push to the branch (`git push origin feature/AmazingFeature`)
4. Open a Pull Request

## License

This project is licensed under the MIT License.

## Version History

- **v1.0.0** (January 1, 2026) - Initial release with core fraud detection features

## Support

For questions or issues, please open an issue on the repository.

---

**Built with ❤️ using Spring Boot 3.2.1 and Java 17**
