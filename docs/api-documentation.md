# Banking Transaction System – API Documentation

## 1. Base URL

```text
http://localhost:8080
```

All APIs use JSON request and response formats.

## 2. Transaction APIs

### 2.1 Deposit Money

**Endpoint:** `POST /api/transactions/deposit`

**Request Body:**

```json
{
  "accountId": 1,
  "amount": 5000.00,
  "transactionId": "550e8400-e29b-41d4-a716-446655440001"
}
```

**Success Status:** `201 Created`

### 2.2 Withdraw Money

**Endpoint:** `POST /api/transactions/withdraw`

**Request Body:**

```json
{
  "accountId": 1,
  "amount": 1000.00,
  "transactionId": "550e8400-e29b-41d4-a716-446655440002"
}
```

**Success Status:** `201 Created`

An insufficient-balance withdrawal is recorded as a failed transaction by the controller.

### 2.3 Transfer Money

**Endpoint:** `POST /api/transactions/transfer`

**Request Body:**

```json
{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 2000.00,
  "transactionId": "550e8400-e29b-41d4-a716-446655440003"
}
```

**Success Status:** `201 Created`

An insufficient-balance transfer is recorded as a failed transaction by the controller.

### 2.4 Get Account Transaction History

**Endpoint:** `GET /api/transactions/account/{accountId}`

**Example:**

```http
GET /api/transactions/account/1
```

**Success Status:** `200 OK`

Returns successful and recorded failed transactions associated with the account.

### 2.5 Bulk Transaction Processing

**Endpoint:** `POST /api/transactions/bulk`

Processes multiple transactions concurrently.

**Request Body:**

```json
[
  {
    "transactionType": "DEPOSIT",
    "accountId": 1,
    "amount": 500.00,
    "transactionId": "550e8400-e29b-41d4-a716-446655440004"
  },
  {
    "transactionType": "WITHDRAWAL",
    "accountId": 2,
    "amount": 200.00,
    "transactionId": "550e8400-e29b-41d4-a716-446655440005"
  },
  {
    "transactionType": "TRANSFER",
    "fromAccountId": 1,
    "toAccountId": 2,
    "amount": 100.00,
    "transactionId": "550e8400-e29b-41d4-a716-446655440006"
  }
]
```

**Success Status:** `200 OK`

Each transaction is processed independently. The response contains individual transaction results.

Maximum transactions per request: **1,000**.

Supported transaction types:
- DEPOSIT
- WITHDRAWAL
- TRANSFER

## 3. Request Validation

| Field | Validation |
|---|---|
| accountId | Required and positive for deposit/withdrawal |
| fromAccountId | Required and positive for transfer |
| toAccountId | Required and positive for transfer |
| amount | Required and minimum 0.01 |
| transactionId | Required UUID |
| transactionType | Required and non-blank for bulk processing |

Transfer operations also reject identical sender and receiver account IDs.

## 4. Transaction Error Handling

The application uses centralized exception handling through `GlobalExceptionHandler`.

Examples of transaction errors include:

- Account not found.
- Insufficient balance.
- Invalid transaction amount.
- Duplicate transaction ID.
- Inactive account.
- Invalid account IDs.

The duplicate transaction ID error is mapped to HTTP `409 Conflict`; other `IllegalArgumentException` errors are mapped to HTTP `400 Bad Request`.

## 5. Other API Groups

Customer, account and health endpoints are also available:

### Customer

- `POST /api/customers`
- `GET /api/customers/{id}`

### Account

- `POST /api/accounts`
- `GET /api/accounts/customer/{customerId}`

### Health

- `GET /api/health`
- `GET /api/db-check`

## 6. Important Notes

- Every transaction request requires a unique UUID.
- Previously recorded successful or failed transaction IDs are rejected for reuse.
- Monetary values use `BigDecimal`.
- PostgreSQL handles transactional consistency and row-level locking.
- Bulk processing uses asynchronous execution with a configurable thread pool.

## 5. Customer APIs

### 5.1 Register a Customer

**Endpoint:** `POST /api/customers`

**Description:** Registers a new customer.

**Request Body:**
```json
{
  "fullName": "Rahul Sharma",
  "email": "rahul@example.com",
  "phone": "9876543210"
}
```

**Success Response:** `201 Created`

Returns the saved customer object, including its generated customer ID and creation timestamp.

### 5.2 Get Customer by ID

**Endpoint:** `GET /api/customers/{id}`

**Description:** Retrieves customer details using the customer ID.

**Example:**
```http
GET /api/customers/1
```

**Success Response:** `200 OK`

Returns the customer object.

**Not Found Response:** `404 Not Found`

```json
{
  "message": "Customer not found"
}
```

---

## 6. Account APIs

### 6.1 Create an Account

**Endpoint:** `POST /api/accounts`

**Description:** Creates a bank account for a customer.

**Request Body:**
```json
{
  "customerId": 1,
  "accountNumber": "ACC100001",
  "accountType": "SAVINGS",
  "balance": 10000.00,
  "status": "ACTIVE"
}
```

**Success Response:** `201 Created`

Returns the saved account object, including its generated account ID and creation timestamp.

**Database Constraints:**
- Customer ID must reference an existing customer.
- Account number must be unique and non-null.
- Account type must be `SAVINGS` or `CURRENT`.
- Balance cannot be negative.
- Status must be `ACTIVE`, `INACTIVE`, `BLOCKED`, or `CLOSED`.

### 6.2 Get Customer Accounts

**Endpoint:** `GET /api/accounts/customer/{customerId}`

**Description:** Retrieves all accounts associated with a customer.

**Example:**
```http
GET /api/accounts/customer/1
```

**Success Response:** `200 OK`

Returns a list of account objects. If no accounts exist, the endpoint returns an empty list.

---

## 7. Health and Database Monitoring APIs

### 7.1 Application Health Check

**Endpoint:** `GET /api/health`

**Description:** Checks whether the application is running.

**Success Response:** `200 OK`

```json
{
  "status": "UP",
  "application": "Banking Transaction System"
}
```

### 7.2 Database Connectivity Check

**Endpoint:** `GET /api/db-check`

**Description:** Checks database connectivity and returns the current database name and PostgreSQL server timestamp.

**Success Response:** `200 OK`

The response contains:
- `database`: Current database name.
- `server_time`: Current database server timestamp.

---

## 8. API Notes

- Base URL: `http://localhost:8080`
- All request and response bodies use JSON where applicable.
- Customer and account IDs are generated by the database.
- Database-level constraints enforce uniqueness, valid account types, valid account statuses, and non-negative account balances.
- The health endpoint checks application availability, while the database check executes a query against PostgreSQL.