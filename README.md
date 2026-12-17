# Fixed Deposit Service

Spring Boot service for fixed deposit creation with idempotency, safe retries, timeout recovery and fault tolerance.

## Technology Stack

- Java 17
- Spring Boot
- Maven
- Spring Web
- Jakarta Validation
- Spring Boot Actuator


## Run the Application

Windows:

.\mvnw.cmd spring-boot:run


## Health Check

http://localhost:5612/actuator/health

## Fake Bank APIs

The Fake Bank banking system for Fixed Deposit creation and transaction status retrieval.

Base URL: http://localhost:5612

### 1. Create Fixed Deposit - Success

```bash
curl --location 'http://localhost:5612/fake-bank/fd' \
--header 'Content-Type: application/json' \
--data '{
    "transactionRef": "TXN001",
    "customerRef": "CUST001",
    "sourceAccount": "123456789012",
    "amount": 25000,
    "tenureMonths": 12
}'
```

### 2. Get Transaction Status
```bash
curl --location 'http://localhost:5612/fake-bank/transactions/TXN001'
```

### 3. Simulated Bank Scenarios

| Scenario | Amount | HTTP Status | Result |
|---|---:|---:|---|
| Successful FD | 25000 | 200 | SUCCESS |
| Insufficient funds | 13 | 200 | FAILED |
| Bank unavailable | 500 | 503 | BANK_UNAVAILABLE |
| Slow bank response | 999 | 200 | SUCCESS after 5 seconds |
| Duplicate transactionRef | Any | 409 | DUPLICATE_TRANSACTION |
| Unknown transactionRef | N/A | 404 | NOT_FOUND |