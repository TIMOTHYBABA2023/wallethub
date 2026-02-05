# Wallet Service - Interview Project

A robust REST API service for wallet operations including credit, debit, and transfers built with Spring Boot 3.2, Java 17, and H2 database.

---

## Features

✅ Wallet Management: Create and retrieve wallet information  
✅ Transactions: Credit and debit operations with idempotency support  
✅ Transfers: Atomic wallet-to-wallet fund transfers  
✅ Security: JWT-based authentication  
✅ Audit Trail: Comprehensive audit logging for all operations  
✅ Pagination: All collection endpoints support pagination  
✅ API Documentation: Interactive Swagger UI  
✅ SOLID Principles: Clean architecture with base entities and service layer separation  
✅ Database Indexing: Optimized queries with strategic indexes  
✅ Idempotency: Prevents duplicate transactions using unique keys  
✅ Concurrency Control: Pessimistic locking for wallet updates  
✅ BigDecimal: Precise currency calculations using BigDecimal (no floats)

---

## Technology Stack

- Java: 17  
- Spring Boot: 3.2.0  
- Database: H2 (in-memory)  
- Security: Spring Security + JWT  
- Documentation: Swagger/OpenAPI 3  
- Build Tool: Maven  
- Lombok: For boilerplate reduction  
- Logging: SLF4J with Lombok  

---

## Architecture

### SOLID Principles Implementation

- Single Responsibility: Each service handles a specific domain (WalletService, TransactionService, etc.)
- Open/Closed: Base entities allow extension without modification
- Liskov Substitution: All entities extend BaseEntity seamlessly
- Interface Segregation: Repository interfaces are focused and specific
- Dependency Inversion: Controllers depend on service abstractions

### DRY Principle

- BaseEntity: Common fields (id, createdAt, updatedAt) inherited by all entities
- ApiResponse<T>: Generic response wrapper
- PagedResponse<T>: Generic pagination wrapper

---

## Database Indexing

Strategic indexes on:

- users.email (unique)
- wallets.user_id
- transactions.wallet_id
- transactions.idempotency_key (unique)
- audit_logs.entity_type, entity_id

---

## Project Structure

---

## Setup Instructions

### Prerequisites

- Java 17 or higher  
- Maven 3.6+  

### Installation

Clone the repository:
```bash
git clone <repository-url>
cd wallet-service
Build the project:

mvn clean install
Run the application:

mvn spring-boot:run
The application will start on http://localhost:8080

Access Points
Swagger UI: http://localhost:8080/swagger-ui.html

API Docs: http://localhost:8080/api-docs

H2 Console: http://localhost:8080/h2-console

H2 Configuration

JDBC URL: jdbc:h2:mem:walletdb

Username: sa

Password: (empty)

Test Users
The application seeds two test users on startup:

User	Email	Password	Wallet ID	Initial Balance
Sender	sender@example.com	password123	1	10,000.00 NGN
Receiver	receiver@example.com	password123	2	5,000.00 NGN
API Endpoints
Authentication
Login
POST /api/auth/login

Request:

{
  "email": "sender@example.com",
  "password": "password123"
}
Response:

{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "userId": 1,
    "email": "sender@example.com",
    "name": "John Sender"
  },
  "timestamp": "2025-02-04T10:30:00"
}
cURL Example:

curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "sender@example.com",
    "password": "password123"
  }'
Wallets
Create Wallet
POST /api/wallets
Authorization: Bearer {token}

Request:

{
  "userId": 1
}
Response:

{
  "success": true,
  "message": "Wallet created successfully",
  "data": {
    "id": 3,
    "userId": 1,
    "ownerName": "John Sender",
    "balance": 0.00,
    "currency": "NGN",
    "createdAt": "2025-02-04T10:30:00",
    "updatedAt": "2025-02-04T10:30:00"
  },
  "timestamp": "2025-02-04T10:30:00"
}
cURL Example:

curl -X POST http://localhost:8080/api/wallets \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "userId": 1
  }'
Get Wallet Details
GET /api/wallets/{id}
Authorization: Bearer {token}

cURL Example:

curl -X GET http://localhost:8080/api/wallets/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
Get User Wallets (Paginated)
GET /api/wallets/user/{userId}?page=0&size=10
Authorization: Bearer {token}

cURL Example:

curl -X GET "http://localhost:8080/api/wallets/user/1?page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
Transactions
Create Transaction (Credit/Debit)
POST /api/transactions
Authorization: Bearer {token}

Credit Request:

{
  "walletId": 1,
  "amount": 1000.00,
  "type": "CREDIT",
  "idempotencyKey": "txn_12345",
  "description": "Salary payment"
}
Debit Request:

{
  "walletId": 1,
  "amount": 500.00,
  "type": "DEBIT",
  "idempotencyKey": "txn_67890",
  "description": "Bill payment"
}
License
This project is created for interview purposes.

Author
Interview Candidate - Wallet Service Team
