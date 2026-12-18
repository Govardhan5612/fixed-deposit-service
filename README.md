# Fixed Deposit Service

Spring Boot application for Fixed Deposit creation with idempotency,
safe retries, timeout recovery and circuit breaker protection.

## Technology Stack

- Java 17
- Spring Boot 4.2.0
- Maven
- Spring RestClient
- Jakarta Validation
- Resilience4j
- JUnit Jupiter and Mockito

## Run the Application

### Windows

| Command (Windows) | Description |
|---|---|
| `.\mvnw.cmd clean compile` | Compile the application |
| `.\mvnw.cmd spring-boot:run` | Start the application |
| `.\mvnw.cmd clean test` | Execute all 11 test cases |


Base URL: `http://localhost:5612`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /v1/deposits | Create Fixed Deposit |
| GET | /v1/transaction/{transactionRef} | Get transaction status |
| POST | /fake-bank/fd | Create fake bank transaction |
| GET | /fake-bank/transactions/{transactionRef} | Get bank transaction status |

## How to Use the APIs

1. Extract the project ZIP and open the project directory.
2. Start the Spring Boot application using the Maven Wrapper.
3. Open another terminal using Git Bash, Linux or macOS.
4. Execute the following cURL commands.


Use a new idempotency key for every new FD request.
Use the same idempotency key when retrying an existing request.

## API Test Scenarios

### Scenario 1: Successful FD Creation

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 25000,
    "tenureMonths": 12
}'
```

Expected: HTTP 200 with SUCCESS status, an FD account number
and masked source account.

### Scenario 2: Same Idempotency Key

Repeat the successful request using the same idempotency key.

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 25000,
    "tenureMonths": 12
}'
```

Expected: HTTP 200 with the same transaction reference and
FD account number. No duplicate FD is created.

### Scenario 3: Insufficient Funds

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440001" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 13,
    "tenureMonths": 12
}'
```

Expected: HTTP 200, FAILED status and INSUFFICIENT_FUNDS
reason code.

Repeat the same command to verify that the existing FAILED
result is returned.

### Scenario 4: Bank Timeout

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440002" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 999,
    "tenureMonths": 12
}'
```

Expected: HTTP 202 with PENDING status and a transaction reference.

The bank records the transaction before delaying its response.

### Scenario 5: Retry After Timeout

Retry scenario 4 using the same idempotency key.

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440002" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 999,
    "tenureMonths": 12
}'
```

Expected: HTTP 200 with SUCCESS status and the same transaction
reference. No duplicate Fixed Deposit is created.

### Scenario 6: Bank Unavailable

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440003" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 500,
    "tenureMonths": 12
}'
```

Expected: HTTP 503, BANK_UNAVAILABLE and SOFT rejection.

### Scenario 7: Circuit Breaker

Restart the application before executing this scenario to ensure the circuit breaker starts in the CLOSED state.
Execute the following request five times consecutively.

Execute five failing requests:

```bash

curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440004" \
    --data '{
        "customerRef": "CUST-1001",
        "sourceAccount": "501234567890",
        "amount": 500,
        "tenureMonths": 12
    }'

```

Immediately execute a normally successful request:

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440005" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 25000,
    "tenureMonths": 12
}'
```

Expected: HTTP 503 without calling the bank while the
circuit breaker is OPEN.

Restart the application before continuing with the remaining
scenarios to reset the circuit breaker state.

### Scenario 8: Invalid Input

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440006" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 25000,
    "tenureMonths": 3
}'
```

Expected: HTTP 400, VALIDATION_ERROR, HARD rejection
and a tenureMonths field error.

### Scenario 9: Missing Idempotency Key

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 25000,
    "tenureMonths": 12
}'
```

Expected: HTTP 400 with a validation error.

### Scenario 10: Unknown Transaction Reference

```bash
curl -i --location \
"http://localhost:5612/v1/transaction/FD2f6e54baac8d3f3492"
```

Expected: HTTP 404, NOT_FOUND.

### Scenario 11: Secure Logging

```bash
curl -i --location "http://localhost:5612/v1/deposits" \
--header "Content-Type: application/json" \
--header "X-Client-Id: unisure" \
--header "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440007" \
--data '{
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 25000,
    "tenureMonths": 12
}'
```

Expected: HTTP 200 with masked source account.

Verify the application console logs:

- Transaction reference is logged.
- Request outcome is logged.
- Execution duration is logged.
- Full source account number is not logged.
- Request body is not logged.

Example masked account:

```text
XXXXXXXX7890
```

## Get Existing Transaction Status

Replace `<transactionRef>` with the reference received
from a successful FD creation request since the last restart.

```bash
curl -i --location \
"http://localhost:5612/v1/transaction/<transactionRef>"
```

Expected: HTTP 200 with existing transaction details.

## Fake Bank APIs

The Fake Bank exposes separate APIs for simulating
bank creation and transaction status retrieval.

### Create Fake Bank Transaction

```bash
curl -i --location "http://localhost:5612/fake-bank/fd" \
--header "Content-Type: application/json" \
--data '{
    "transactionRef": "FD000000000000000001",
    "customerRef": "CUST-1001",
    "sourceAccount": "501234567890",
    "amount": 25000,
    "tenureMonths": 12
}'
```

### Get Fake Bank Transaction

```bash
curl -i --location \
"http://localhost:5612/fake-bank/transactions/FD000000000000000001"
```

## Bank Configuration

| Configuration | Value |
|---|---:|
| Connection Timeout | 2000 ms |
| Read Timeout | 2000 ms |
| Minimum Deposit Amount | 10 |
| Circuit Breaker Failure Threshold | 5 |
| Circuit Breaker Wait Duration | 30 seconds |

Configuration is maintained in `application.yaml`.

## Test Execution

All 11 mandatory integration test scenarios are implemented
in `FixedDepositServiceApplicationTests.java`.

Integration tests run on port 5613.

Debugging and verification are performed using JUnit Jupiter,
Mockito and actual HTTP requests.

### Test Results

| Total Tests | Passed | Failed | Errors | Skipped |
|---:|---:|---:|---:|---:|
| 11 | 11 | 0 | 0 | 0 |

Pass Rate: 100%

## Assumptions

- The Fake Bank stores transaction records in memory.
- Transaction records are cleared on application restart.
- The Fake Bank is the source of truth for transactions.
- Transaction references are generated deterministically using X-Client-Id and Idempotency-Key.
- The client must reuse the same idempotency key when retrying the same logical request.
- FD creation requests are never automatically retried.
- Concurrent requests using the same idempotency key are protected against duplicate creation by the Fake Bank's atomic transaction storage.
- This application is intended for the assignment and is not a production banking system.

## Author

- Muni Govardhan Reddy
- gmail : munigovardhan1998@gmail.com
- mobile : 8555850406