# Banking Transaction System – Architecture

## 1. Overview

The Banking Transaction System is a Java-based backend application built using Spring Boot and PostgreSQL.

It follows a layered architecture that separates HTTP request handling, business logic, database operations and configuration.

## 2. High-Level Architecture

```text
              Client / API Consumer
                       |
                       v
                REST Controllers
                       |
                       v
                  Service Layer
                       |
              +--------+---------+
              |        |         |
              v        v         v
          Account   Customer  Transaction
          Service   Service    Service
                                 |
                                 v
                          Repository Layer
                                 |
                                 v
                             PostgreSQL

          ConcurrentTransactionService
                       |
                       v
               Transaction Executor
                       |
                       v
                TransactionService
```

## 3. Application Layers

### Controller Layer

Handles incoming REST API requests and returns HTTP responses.

- AccountController
- CustomerController
- TransactionController
- HealthController

### Service Layer

Contains the application's business logic.

- AccountService
- CustomerService
- TransactionService
- ConcurrentTransactionService
- FailedTransactionService

### Repository Layer

Responsible for database access using Spring JDBC.

- AccountRepository
- CustomerRepository
- TransactionRepository
- FailedTransactionRepository

### Configuration Layer

`AsyncConfig` configures the executor used for asynchronous transaction processing.

### Exception Handling

`GlobalExceptionHandler` provides centralized exception handling and HTTP error responses.

## 4. Transaction Processing

### Deposit

1. Validate transaction amount and transaction ID.
2. Check for duplicate transaction IDs.
3. Lock the account row.
4. Validate account status.
5. Calculate the updated balance.
6. Update the account balance.
7. Save the transaction record.
8. Record a successful audit event.

### Withdrawal

1. Validate transaction details.
2. Check for duplicate transaction IDs.
3. Lock the account row.
4. Validate account status and available balance.
5. Calculate and update the balance.
6. Save the transaction record.
7. Record a successful audit event.

### Money Transfer

1. Validate transaction details and account IDs.
2. Lock both accounts in ascending account ID order.
3. Validate both accounts.
4. Check the sender's available balance.
5. Calculate both updated balances.
6. Update both balances within one database transaction.
7. Save the transfer record.
8. Record a successful audit event.

## 5. Concurrency Management

The application uses Spring asynchronous execution and `CompletableFuture` for bulk transaction processing.

| Configuration | Value |
|---|---:|
| Core pool size | 5 |
| Maximum pool size | 5 |
| Queue capacity | 100 |
| Thread prefix | bank-worker- |
| Rejection policy | CallerRunsPolicy |

PostgreSQL row-level locking protects account balance updates from conflicting concurrent operations.

## 6. Transaction Safety

The application implements:

- Spring declarative transaction management.
- PostgreSQL row-level locking.
- Unique transaction ID constraints.
- Duplicate transaction detection.
- Account balance validation.
- Database integrity constraints.
- Transaction audit records.

## 7. Application Logging

SLF4J application logging captures:

- Successful deposits, withdrawals and transfers.
- Duplicate transaction rejection.
- Bulk transaction submissions.
- Bulk transaction success and failure.
- Failed transaction recording errors.

## 8. Testing

The latest verified clean test execution reported:

- 140 tests passed.
- 0 failures.
- 0 errors.
- 100% JaCoCo instruction, branch, line, complexity, method and class coverage.

Coverage report: `target/site/jacoco/index.html`