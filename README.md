# Banking Transaction System

A Java-based Banking Transaction System built using Spring Boot and PostgreSQL. This application provides REST APIs for customer registration, account management, deposits, withdrawals, money transfers, transaction history, and concurrent bulk transaction processing.

## Tech Stack

- Java 21
- Spring Boot 4.2.0
- Spring WebMVC
- Spring JDBC
- PostgreSQL
- Maven
- JUnit 5
- Spring Boot Test
- JaCoCo 0.8.14

## Features

- Customer registration and retrieval
- Bank account creation and customer-wise account retrieval
- Deposit and withdrawal operations
- Money transfers between accounts
- Account-wise transaction history
- Concurrent bulk transaction processing
- Failed transaction recording
- Transaction audit logging
- Global exception handling
- Request validation
- Configurable thread pool for asynchronous processing
- Application health and database connectivity checks

## Project Architecture

```text
src/main/java/com/banking/system/
├── config/
│   └── AsyncConfig.java
├── controller/
│   ├── AccountController.java
│   ├── CustomerController.java
│   ├── HealthController.java
│   └── TransactionController.java
├── exception/
│   └── GlobalExceptionHandler.java
├── model/
├── repository/
├── service/
└── BankingSystemApplication.java
```

## Database Design

The application uses PostgreSQL with five tables:

| Table | Description |
|---|---|
| customer | Customer information |
| account | Bank account details and balances |
| bank_transaction | Banking transaction records |
| transaction_audit | Transaction audit events |
| failed_transaction | Failed transaction records |

The database schema includes foreign keys, unique constraints, check constraints, and indexes.

## REST API Endpoints

### Customer APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/customers` | Register a customer |
| GET | `/api/customers/{id}` | Retrieve customer details |

### Account APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/accounts` | Create an account |
| GET | `/api/accounts/customer/{customerId}` | Retrieve customer accounts |

### Transaction APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/transactions/deposit` | Deposit money |
| POST | `/api/transactions/withdraw` | Withdraw money |
| POST | `/api/transactions/transfer` | Transfer money |
| GET | `/api/transactions/account/{accountId}` | Retrieve account transaction history |
| POST | `/api/transactions/bulk` | Process bulk transactions concurrently |

### Health APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Check application health |
| GET | `/api/db-check` | Check database connectivity |

## Concurrent Processing

The application uses Spring's `ThreadPoolTaskExecutor` for concurrent transaction processing.

Default configuration:

| Setting | Value |
|---|---:|
| Core pool size | 5 |
| Maximum pool size | 5 |
| Queue capacity | 100 |
| Thread name prefix | `bank-worker-` |
| Rejected execution policy | `CallerRunsPolicy` |

Bulk transaction requests support a maximum of 1,000 transactions per request.

## Getting Started

### Prerequisites

- Java 21
- PostgreSQL
- Git

### 1. Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd BankingTransactionSystem
```

Replace `YOUR_GITHUB_REPOSITORY_URL` with your actual GitHub repository URL.

### 2. Create the PostgreSQL database

```sql
CREATE DATABASE banking_system;
```

### 3. Configure database credentials

Update `src/main/resources/application.properties` with your PostgreSQL username and password.

**Security:** Never commit real database passwords or credentials to GitHub.

### 4. Create database tables

Execute the SQL script:

`src/main/resources/schema.sql`

Note: SQL initialization is disabled in the current application configuration, so the schema must be applied manually.

### 5. Build the project

On Windows:

```powershell
.\mvnw.cmd clean package
```

### 6. Run the application

```powershell
.\mvnw.cmd spring-boot:run
```

The default Spring Boot port is 8080 unless overridden.

## Running Tests

Run the complete test suite:

```powershell
.\mvnw.cmd clean test
```

Generate the JaCoCo coverage report:

```powershell
.\mvnw.cmd jacoco:report
```

Coverage report location:

`target/site/jacoco/index.html`

Open the HTML report in a browser to inspect package-wise and class-wise coverage.

## Test Results

Latest verified project results:

| Metric | Result |
|---|---:|
| Total tests | 136 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Instruction coverage | 100% |
| Branch coverage | 100% |
| Line coverage | 100% |
| Classes covered | 22 |

All 136 automated tests passed successfully in the latest verified clean test run.

## Author

Developed as a Java Spring Boot backend project.