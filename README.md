# Banking Transaction System

A Java-based Banking Transaction System built using Spring Boot and PostgreSQL. The application provides REST APIs for customer registration, account management, deposits, withdrawals, money transfers, transaction history, and concurrent bulk transaction processing.

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 4.2.0
- **Web:** Spring WebMVC
- **Database Access:** Spring JDBC
- **Database:** PostgreSQL
- **Build Tool:** Maven
- **Testing:** JUnit 5, Spring Boot Test
- **Code Coverage:** JaCoCo 0.8.14
- **Frontend:** React, TypeScript, Vite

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
- Duplicate transaction detection

## Project Architecture

### Backend Structure

```text
src/main/java/com/banking/system/
|-- config/
|   `-- AsyncConfig.java
|-- controller/
|   |-- AccountController.java
|   |-- CustomerController.java
|   |-- HealthController.java
|   `-- TransactionController.java
|-- exception/
|   `-- GlobalExceptionHandler.java
|-- model/
|-- repository/
|-- service/
`-- BankingSystemApplication.java
```

### Additional Project Directories

```text
BankingTransactionSystem/
|-- docs/
|   |-- architecture.md
|   |-- database-design.md
|   `-- api-documentation.md
|-- frontend/
|-- src/
|   |-- main/
|   |   |-- java/
|   |   `-- resources/
|   |       `-- schema.sql
|   `-- test/
|-- .gitignore
|-- README.md
`-- pom.xml
```

## Database Design

The application uses PostgreSQL with five tables.

| Table | Description |
|---|---|
| `customer` | Stores customer information |
| `account` | Stores bank account details and balances |
| `bank_transaction` | Stores banking transaction records |
| `transaction_audit` | Stores transaction audit events |
| `failed_transaction` | Stores failed transaction records |

The database schema includes:

- Primary keys and foreign keys
- Unique constraints
- Check constraints
- Indexes for frequently queried columns
- Balance validation at database level
- Transaction ID uniqueness

The database schema is available at:

`src/main/resources/schema.sql`

## REST API Endpoints

### Customer APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/customers` | Register a customer |
| GET | `/api/customers/{id}` | Retrieve customer details |

### Account APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/accounts` | Create a bank account |
| GET | `/api/accounts/customer/{customerId}` | Retrieve customer accounts |

### Transaction APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/transactions/deposit` | Deposit money |
| POST | `/api/transactions/withdraw` | Withdraw money |
| POST | `/api/transactions/transfer` | Transfer money between accounts |
| GET | `/api/transactions/account/{accountId}` | Retrieve account transaction history |
| POST | `/api/transactions/bulk` | Process bulk transactions concurrently |

### Health APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Check application health |
| GET | `/api/db-check` | Check database connectivity |

The default backend URL is:

`http://localhost:8080`

Detailed API documentation is available in `docs/api-documentation.md`.

## Concurrent Processing

The application uses Spring's `ThreadPoolTaskExecutor` for concurrent transaction processing.

### Default Thread Pool Configuration

| Setting | Value |
|---|---:|
| Core pool size | 5 |
| Maximum pool size | 5 |
| Queue capacity | 100 |
| Thread name prefix | `bank-worker-` |
| Rejected execution policy | `CallerRunsPolicy` |

Bulk transaction requests support a maximum of 1,000 transactions per request.

The configured executor manages concurrent task execution and applies the rejection policy when its capacity is reached.

## Transaction Safety and Idempotency

The application implements transaction safety mechanisms to maintain data consistency and prevent invalid transaction processing.

- Database transactions using Spring's `@Transactional` annotation.
- Row-level locking using PostgreSQL `SELECT FOR UPDATE`.
- Consistent account locking order during transfers to reduce deadlock risk.
- Balance validation before withdrawal and transfer operations.
- Database constraints to protect data integrity.
- Unique transaction IDs to prevent reuse of previously recorded transaction IDs.
- Duplicate transaction detection across successful and recorded failed transactions.
- Failed transaction recording and audit event persistence.

## Application Logging

The application uses SLF4J logging to monitor important transaction events.

Logged events include:

- Successful deposits, withdrawals, and transfers.
- Rejected duplicate transaction IDs.
- Bulk transaction batch submissions.
- Individual bulk transaction successes and failures.
- Errors encountered while recording failed bulk transactions.

Sensitive database credentials are not included in application log messages.

## Getting Started

### Prerequisites

Install the following before running the application:

- Java 21
- PostgreSQL
- Git
- Maven Wrapper (included in the repository)

### 1. Clone the Repository

```bash
git clone https://github.com/prachi-singh1705/BankingTransactionSystem.git
cd BankingTransactionSystem
```

### 2. Create the PostgreSQL Database

Open PostgreSQL and execute:

```sql
CREATE DATABASE banking_system;
```

### 3. Configure Database Credentials

The application reads database configuration from environment variables.

Open:

`src/main/resources/application.properties`

The datasource configuration should be:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/banking_system}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}
```

Set the environment variables in Windows PowerShell:

```powershell
$env:DB_USERNAME = "postgres"

$securePassword = Read-Host "Enter PostgreSQL password" -AsSecureString

$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
```

The database URL is optional because the application uses the default URL when `DB_URL` is not set.

**Security:** Do not hardcode real database credentials in configuration files or commit them to GitHub.

### 4. Create Database Tables

Execute the SQL script:

`src/main/resources/schema.sql`

The SQL initialization mode is disabled in the application configuration. Therefore, the database schema must be applied manually before running the application.

### 5. Build the Project

On Windows:

```powershell
.\mvnw.cmd clean package
```

### 6. Run the Backend Application

```powershell
.\mvnw.cmd spring-boot:run
```

The backend application runs on:

`http://localhost:8080`

### 7. Verify Application Health

Open the following endpoint:

`http://localhost:8080/api/health`

Expected response:

```json
{
  "status": "UP",
  "application": "Banking Transaction System"
}
```

To verify database connectivity, open:

`http://localhost:8080/api/db-check`

## Frontend Setup

The frontend is located in the `frontend` directory.

### 1. Navigate to the Frontend Directory

```powershell
cd frontend
```

### 2. Install Dependencies

```powershell
npm install
```

### 3. Start the Development Server

```powershell
npm run dev
```

The Vite development server runs at:

`http://localhost:5173`

The frontend uses the Vite development proxy to communicate with the backend through the `/api` path.

### 4. Build the Frontend

```powershell
npm run build
```

The production build is generated in the `frontend/dist` directory.

## Running Tests

The project includes automated unit and integration tests.

The test configuration uses a separate PostgreSQL database:

`banking_system_test`

Create this database before running the test suite:

```sql
CREATE DATABASE banking_system_test;
```

Apply the schema from:

`src/main/resources/schema.sql`

The test configuration is located at:

`src/test/resources/application.properties`

It uses the `DB_USERNAME` and `DB_PASSWORD` environment variables for database authentication.

### Run the Complete Test Suite

From the project root, set the database credentials in PowerShell and run:

```powershell
$env:DB_USERNAME = "postgres"

$securePassword = Read-Host "Enter PostgreSQL password" -AsSecureString

$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password

try {
    .\mvnw.cmd clean test
}
finally {
    Remove-Item Env:DB_USERNAME -ErrorAction SilentlyContinue
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
}
```

### Generate JaCoCo Coverage Report

```powershell
.\mvnw.cmd jacoco:report
```

Coverage report location:

`target/site/jacoco/index.html`

Open the generated HTML file in a browser to inspect package-wise and class-wise coverage.

## Test Results

Latest verified clean test execution:

| Metric | Result |
|---|---:|
| Total tests | 140 |
| Passed | 140 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build status | SUCCESS |

### JaCoCo Code Coverage

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instructions | 2,370 | 2,370 | 100% |
| Branches | 97 | 97 | 100% |
| Lines | 669 | 669 | 100% |
| Complexity | 218 | 218 | 100% |
| Methods | 168 | 168 | 100% |
| Classes | 22 | 22 | 100% |

All 140 automated tests passed successfully in the latest verified clean test run.

The project achieved 100% instruction, branch, line, complexity, method, and class coverage in the generated JaCoCo report.

**Coverage report:** `target/site/jacoco/index.html`

## Project Documentation

Additional technical documentation is available in the `docs` directory.

| Document | Description |
|---|---|
| `docs/architecture.md` | Application architecture and processing flow |
| `docs/database-design.md` | Database tables, relationships, constraints, and indexes |
| `docs/api-documentation.md` | REST API details and request/response information |

## Author

Developed as a Java Spring Boot Banking Transaction System project.