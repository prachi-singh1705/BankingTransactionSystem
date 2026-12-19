# Banking Transaction System – Database Design

## 1. Overview

The application uses PostgreSQL as its relational database management system.

The database consists of five primary tables:

1. customer
2. account
3. bank_transaction
4. transaction_audit
5. failed_transaction

The complete SQL definition is maintained in `src/main/resources/schema.sql`.

## 2. Entity Relationship Diagram

```mermaid
erDiagram
    CUSTOMER ||--o{ ACCOUNT : owns
    ACCOUNT ||--o{ BANK_TRANSACTION : sends
    ACCOUNT ||--o{ BANK_TRANSACTION : receives

    CUSTOMER {
        BIGINT customer_id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR phone UK
        TIMESTAMPTZ created_at
    }

    ACCOUNT {
        BIGINT account_id PK
        BIGINT customer_id FK
        VARCHAR account_number UK
        VARCHAR account_type
        NUMERIC balance
        VARCHAR status
        TIMESTAMPTZ created_at
    }

    BANK_TRANSACTION {
        BIGINT id PK
        UUID transaction_id UK
        BIGINT from_account_id FK
        BIGINT to_account_id FK
        VARCHAR transaction_type
        NUMERIC amount
        VARCHAR status
        VARCHAR description
        TIMESTAMPTZ created_at
    }

    TRANSACTION_AUDIT {
        BIGINT audit_id PK
        UUID transaction_id
        VARCHAR event_type
        VARCHAR status
        TEXT reason
        VARCHAR thread_name
        TIMESTAMPTZ created_at
    }

    FAILED_TRANSACTION {
        BIGINT failed_id PK
        UUID transaction_id UK
        BIGINT from_account_id
        BIGINT to_account_id
        VARCHAR transaction_type
        NUMERIC amount
        TEXT failure_reason
        TIMESTAMPTZ created_at
    }
```

Note: The diagram shows enforced foreign-key relationships. The audit and failed transaction tables contain transaction/account identifiers but do not declare foreign-key constraints.

## 3. Table Descriptions

### 3.1 Customer

Stores customer registration information.

| Column | Data Type | Constraint |
|---|---|---|
| customer_id | BIGINT | Primary Key, Identity |
| full_name | VARCHAR(150) | NOT NULL |
| email | VARCHAR(150) | UNIQUE |
| phone | VARCHAR(15) | UNIQUE |
| created_at | TIMESTAMPTZ | NOT NULL, Default Current Timestamp |

### 3.2 Account

Stores bank account details and current balances.

| Column | Data Type | Constraint |
|---|---|---|
| account_id | BIGINT | Primary Key, Identity |
| customer_id | BIGINT | Foreign Key |
| account_number | VARCHAR(30) | UNIQUE, NOT NULL |
| account_type | VARCHAR(20) | NOT NULL |
| balance | NUMERIC(19,2) | NOT NULL, Default 0 |
| status | VARCHAR(20) | NOT NULL, Default ACTIVE |
| created_at | TIMESTAMPTZ | NOT NULL |

Allowed account types:
- SAVINGS
- CURRENT

Allowed account statuses:
- ACTIVE
- INACTIVE
- BLOCKED
- CLOSED

Balance must be greater than or equal to zero.

### 3.3 Bank Transaction

Stores banking transaction records.

| Column | Data Type | Constraint |
|---|---|---|
| id | BIGINT | Primary Key, Identity |
| transaction_id | UUID | UNIQUE, NOT NULL |
| from_account_id | BIGINT | Foreign Key |
| to_account_id | BIGINT | Foreign Key |
| transaction_type | VARCHAR(20) | NOT NULL |
| amount | NUMERIC(19,2) | NOT NULL |
| status | VARCHAR(20) | NOT NULL |
| description | VARCHAR(255) | Optional |
| created_at | TIMESTAMPTZ | NOT NULL |

Allowed transaction types:
- DEPOSIT
- WITHDRAWAL
- TRANSFER

Allowed transaction statuses:
- PENDING
- SUCCESS
- FAILED
- REJECTED

Transaction amount must be greater than zero.

### 3.4 Transaction Audit

Stores transaction audit events, including event type, status, reason, thread name and timestamp.

| Column | Data Type | Constraint |
|---|---|---|
| audit_id | BIGINT | Primary Key, Identity |
| transaction_id | UUID | NOT NULL |
| event_type | VARCHAR(50) | NOT NULL |
| status | VARCHAR(20) | NOT NULL |
| reason | TEXT | Optional |
| thread_name | VARCHAR(100) | Optional |
| created_at | TIMESTAMPTZ | NOT NULL |

### 3.5 Failed Transaction

Stores recorded failed transaction details.

| Column | Data Type | Constraint |
|---|---|---|
| failed_id | BIGINT | Primary Key, Identity |
| transaction_id | UUID | UNIQUE, NOT NULL |
| from_account_id | BIGINT | Optional |
| to_account_id | BIGINT | Optional |
| transaction_type | VARCHAR(20) | NOT NULL |
| amount | NUMERIC(19,2) | NOT NULL |
| failure_reason | TEXT | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |

## 4. Database Indexes

| Index | Table | Column |
|---|---|---|
| idx_account_customer | account | customer_id |
| idx_transaction_from_account | bank_transaction | from_account_id |
| idx_transaction_to_account | bank_transaction | to_account_id |
| idx_transaction_created_at | bank_transaction | created_at |
| idx_transaction_status | bank_transaction | status |
| idx_audit_transaction_id | transaction_audit | transaction_id |
| idx_failed_created_at | failed_transaction | created_at |

## 5. Data Integrity

The database uses:

- Primary key constraints.
- Foreign key constraints.
- Unique constraints.
- Check constraints.
- Default timestamp values.
- Identity columns for automatic ID generation.

These constraints help maintain database consistency and prevent invalid records.

## 6. Source SQL File

The complete database schema is available at:

`src/main/resources/schema.sql`