🚀 Banking System – Spring Boot Microservices + MongoDB

A complete banking backend built using Spring Boot Microservices, with features like account creation, deposit, withdrawal, transfer, transaction logs, notifications, service discovery, and API Gateway routing.

This project is hosted in the Microservies GitHub repository.

🏗️ Microservices Architecture

This project follows a clean microservices architecture with the following components:

🔹 1. Eureka Server

Centralized service registry

All services register themselves

Runs on 8761

🔹 2. API Gateway

Single entry point for all clients

Routes to Account, Transaction & Notification services

Runs on 8080

🔹 3. Account Service

Handles everything related to accounts:

Create account

Get account

Get all accounts

Update balance

Service Name: AccountService

Port: 8081

Database: MongoDB (accounts collection)

🔹 4. Transaction Service

Core banking operations:

Deposit

Withdraw

Transfer

Get transaction history

Uses:

✔ Feign Client to talk to Account Service

✔ Circuit Breaker (Resilience4j)

✔ MongoDB (transactions collection)

Port: 8082

🔹 5. Notification Service

Receives notifications for deposit/withdraw/transfer

Prints logs to console

Port: 8083

🗂️ Layers in Each Service

✔ Controller

Exposes REST APIs.

✔ Service

Business logic (deposit, withdraw, etc.).

✔ Repository

MongoDB access.

✔ Exceptions

AccountNotFoundException

InvalidAmountException

InsufficientBalanceException

InvalidTransferException

✔ Logging

Every transaction and account update is logged using SLF4J.

⚙️ Setup Instructions
Requirements

Java 17+

Maven

Spring Tool Suite / IntelliJ

MongoDB (default port 27017)

Docker Desktop

Postman

🛢️ MongoDB Configuration

Add to application.properties:

spring.data.mongodb.uri=mongodb://localhost:27017/banking_db

MongoDB auto-creates:

banking_db

accounts collection

transactions collection

▶️ Running the Services (Manually)

Start services in this order:

1️⃣ Eureka Server
2️⃣ Account Service
3️⃣ Transaction Service
4️⃣ Notification Service
5️⃣ API Gateway

Or:

mvn spring-boot:run

🌐 API Documentation (Through API Gateway)

Base URL → http://localhost:8080/api/

🔵 1. Create Account

POST api/accounts

Body:
{
"holderName": "Madiha"
}

Response

Auto-generates account number

Balance = 0

Status = ACTIVE

🔵 2. Get Account

GET api/accounts/{accountNumber}

🔵 3. Update Balance

PUT /api/accounts/{accountNumber}/balance

Request Body

{
"amount": 5000
}

🔵 4. Update Account Status

PUT /api/accounts/{accountNumber}/status

Request Body

{
"status": "INACTIVE"
}

🔵 5. Get All Accounts

GET /api/accounts

🔵 6. Deposit

POST /api/transactions/deposit

Request Body

{
"accountNumber": "MAD1234",
"amount": 2000
}

🔵 7. Withdraw

POST /api/transactions/withdraw

Request Body

{
"accountNumber": "MAD1234",
"amount": 500
}

🔵 8. Transfer

POST /transactions/transfer

Body:

{
"sourceAccount": "MAD1234",
"destinationAccount": "ANN5678",
"amount": 300
}

🔵 9. Get Transactions for Account

GET /transactions/account/{accountNumber}

🔵 10. Circuit Breaker Fallback (When Account Service is Down)

{
"status": "FAILED",
"type": "SERVICE_UNAVAILABLE"
}

🐳 Docker Support

Each microservice has a Dockerfile.

docker-compose.yml runs all containers together.

Commands:

docker-compose up --build

docker-compose down

Docker Features Working:

✔ Eureka service registry

✔ All microservices run in containers
