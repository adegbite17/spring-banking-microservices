# BankingApp — Microservices Banking Platform

A production-ready banking backend built with Spring Boot microservices. Handles user authentication, account management, transactions, notifications and audit logging across independent services communicating via REST and RabbitMQ.

---

## Architecture

```
                        ┌─────────────────┐
                        │   API Gateway   │  :8080
                        │  (Spring Cloud) │
                        └────────┬────────┘
                                 │  JWT validation + header forwarding
          ┌──────────────────────┼──────────────────────┐
          │                      │                      │
  ┌───────▼──────┐    ┌──────────▼──────┐   ┌──────────▼──────┐
  │ UserService  │    │ AccountService  │   │TransactionSvc   │
  │    :8081     │    │    :8082        │   │    :8083        │
  └───────┬──────┘    └──────────┬──────┘   └──────────┬──────┘
          │                      │                      │
          └──────────────────────┴──────────────────────┘
                                 │  RabbitMQ events
                    ┌────────────┴────────────┐
                    │                         │
          ┌─────────▼────────┐    ┌───────────▼──────┐
          │NotificationSvc   │    │  AuditService    │
          │    :8084         │    │    :8085         │
          └──────────────────┘    └──────────────────┘

  ┌──────────────────┐
  │  Config Server   │  :8888  (serves config to all services)
  └──────────────────┘
```

### Services

| Service              | Port | Responsibility                                              |
|----------------------|------|-------------------------------------------------------------|
| Config Server        | 8888 | Centralised configuration for all services                  |
| API Gateway          | 8080 | JWT validation, routing, header forwarding                  |
| User Service         | 8081 | Registration, login, email verification, profile management |
| Account Service      | 8082 | Open/manage bank accounts, balance updates                  |
| Transaction Service  | 8083 | Deposits, withdrawals, transfers                            |
| Notification Service | 8084 | Email + SMS + in-app notifications via RabbitMQ events      |
| Audit Service        | 8085 | Immutable audit log of all system events                    |

### Technology Stack

- **Java 17** / Spring Boot 3.3.4
- **Spring Cloud Gateway** — API gateway with JWT filter
- **Spring Cloud Config** — centralised configuration
- **Spring Security** — stateless JWT auth in UserService, header-based auth in downstream services
- **Spring Data JPA** + **Flyway** — schema migrations per service
- **PostgreSQL** — separate database per service
- **RabbitMQ** (CloudAMQP) — async event bus between services
- **JavaMail** — SMTP email dispatch
- **Twilio** — SMS notifications
- **Docker Compose** — full stack orchestration

---

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.9+
- Docker & Docker Compose
- PostgreSQL 16 (for local dev without Docker)
- A [CloudAMQP](https://www.cloudamqp.com) free account (or local RabbitMQ)

### Local Development (without Docker)

Each service reads its own `.env` file via Spring's `optional:file:.env[.properties]` config import.

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/BankingApp.git
   cd BankingApp
   ```

2. **Create databases**
   ```sql
   CREATE DATABASE bankingapp_users;
   CREATE DATABASE bankingapp_account;
   CREATE DATABASE bankingapp_trans;
   CREATE DATABASE bankingapp_ntf;
   CREATE DATABASE bankingapp_audit;
   ```

3. **Configure each service** — copy and fill in the `.env` in each service directory:
   ```
   UserServices/.env
   AccountServices/.env
   TransactionServices/.env
   NotificationServices/.env
   AuditServices/.env
   ApiGateway/.env
   ```

4. **Start services in order**
   ```bash
   # Terminal 1
   cd ConfigServer && mvn spring-boot:run

   # Terminal 2 (after ConfigServer is up)
   cd ApiGateway && mvn spring-boot:run

   # Terminal 3
   cd UserServices && mvn spring-boot:run

   # Terminal 4
   cd AccountServices && mvn spring-boot:run

   # Terminal 5
   cd TransactionServices && mvn spring-boot:run

   # Terminal 6
   cd NotificationServices && mvn spring-boot:run

   # Terminal 7
   cd AuditServices && mvn spring-boot:run
   ```

### Docker Compose (recommended)

1. **Copy and fill in the root `.env`**
   ```bash
   cp .env.example .env
   # Edit .env with your real credentials
   ```

2. **Build and start everything**
   ```bash
   docker compose up --build
   ```

3. **Stop everything**
   ```bash
   docker compose down
   # To also remove the database volume:
   docker compose down -v
   ```

---

## Environment Variables

All secrets are managed via environment variables. The root `.env` is used by Docker Compose. Each service directory also has its own `.env` for local `mvn spring-boot:run` development.

| Variable              | Used By                        | Description                           |
|-----------------------|--------------------------------|---------------------------------------|
| `DB_USERNAME`         | All services                   | PostgreSQL username                   |
| `DB_PASSWORD`         | All services                   | PostgreSQL password                   |
| `JWT_SECRET`          | ApiGateway, UserService        | HS256 signing key (min 32 chars)      |
| `INTERNAL_SECRET`     | All services                   | Shared secret for internal HTTP calls |
| `RABBITMQ_HOST`       | All services                   | RabbitMQ broker hostname              |
| `RABBITMQ_PORT`       | All services                   | RabbitMQ port (default 5672)          |
| `RABBITMQ_USER`       | All services                   | RabbitMQ username                     |
| `RABBITMQ_PASS`       | All services                   | RabbitMQ password                     |
| `RABBITMQ_VHOST`      | All services                   | RabbitMQ virtual host                 |
| `MAIL_HOST`           | UserService                    | SMTP host for verification emails     |
| `MAIL_PORT`           | UserService                    | SMTP port                             |
| `MAIL_USERNAME`       | UserService                    | SMTP username                         |
| `MAIL_PASSWORD`       | UserService                    | SMTP password                         |
| `MAIL_FROM`           | UserService                    | From address for verification emails  |
| `SMTP_HOST`           | NotificationService            | SMTP host for notifications           |
| `SMTP_PORT`           | NotificationService            | SMTP port for notifications           |
| `SMTP_USER`           | NotificationService            | SMTP username                         |
| `SMTP_PASSWORD`       | NotificationService            | SMTP password                         |
| `FROM_EMAIL`          | NotificationService            | From address for notifications        |
| `TWILIO_ACCOUNT_SID`  | NotificationService            | Twilio account SID                    |
| `TWILIO_AUTH_TOKEN`   | NotificationService            | Twilio auth token                     |
| `TWILIO_PHONE_NUMBER` | NotificationService            | Twilio sender phone number            |

---

## API Reference

All requests go through the API Gateway on port `8080`.

### Authentication

| Method | Endpoint                          | Auth     | Description                  |
|--------|-----------------------------------|----------|------------------------------|
| POST   | `/api/v1/auth/register`           | Public   | Register a new user          |
| POST   | `/api/v1/auth/login`              | Public   | Login, returns JWT           |
| POST   | `/api/v1/auth/verify-email`       | Public   | Verify email with code       |
| POST   | `/api/v1/auth/resend-verification`| Public   | Resend verification code     |
| POST   | `/api/v1/auth/forgot-password`    | Public   | Request password reset code  |
| POST   | `/api/v1/auth/reset-password`     | Public   | Reset password with code     |
| POST   | `/api/v1/auth/update-profile`     | JWT      | Update profile details       |
| POST   | `/api/v1/auth/password-change`    | JWT      | Change password              |

### Accounts

| Method | Endpoint                          | Auth       | Description                  |
|--------|-----------------------------------|------------|------------------------------|
| POST   | `/api/v1/accounts`                | JWT        | Open a new account           |
| GET    | `/api/v1/accounts`                | JWT        | List my accounts             |
| GET    | `/api/v1/accounts/{id}`           | JWT        | Get a specific account       |

### Transactions

| Method | Endpoint                          | Auth       | Description                  |
|--------|-----------------------------------|------------|------------------------------|
| POST   | `/api/v1/transactions/deposit`    | JWT        | Deposit funds                |
| POST   | `/api/v1/transactions/withdraw`   | JWT        | Withdraw funds               |
| POST   | `/api/v1/transactions/transfer`   | JWT        | Transfer between accounts    |
| GET    | `/api/v1/transactions`            | JWT        | List my transactions         |
| GET    | `/api/v1/transactions/{id}`       | JWT        | Get a specific transaction   |

### Notifications

| Method | Endpoint                              | Auth       | Description                  |
|--------|---------------------------------------|------------|------------------------------|
| GET    | `/api/v1/notifications`               | JWT        | List my notifications        |
| PATCH  | `/api/v1/notifications/{id}/read`     | JWT        | Mark notification as read    |

### Admin Endpoints

All admin endpoints require `ROLE_ADMIN`.

| Method | Endpoint                                  | Description                    |
|--------|-------------------------------------------|--------------------------------|
| GET    | `/api/v1/admin/users`                     | List all users                 |
| PATCH  | `/api/v1/admin/users/{id}/lock`           | Lock a user account            |
| PATCH  | `/api/v1/admin/users/{id}/unlock`         | Unlock a user account          |
| PATCH  | `/api/v1/admin/users/{id}/role`           | Change user role               |
| DELETE | `/api/v1/admin/users/{id}`                | Delete a user                  |
| GET    | `/api/v1/admin/accounts`                  | List all accounts              |
| PATCH  | `/api/v1/admin/accounts/{id}/status`      | Update account status          |
| GET    | `/api/v1/admin/transactions`              | List all transactions          |
| GET    | `/api/v1/admin/audit`                     | List all audit logs            |
| GET    | `/api/v1/admin/audit/user/{userId}`       | Audit logs by user             |
| GET    | `/api/v1/admin/audit/event/{eventType}`   | Audit logs by event type       |

---

## Security Design

- **JWT** is validated only at the API Gateway. Downstream services trust `X-User-Id` and `X-User-Role` headers injected by the gateway — they never see raw JWTs.
- **Internal HTTP calls** between services are authenticated with a shared `X-Internal-Secret` header. These endpoints are never exposed through the gateway.
- **Passwords** are hashed with BCrypt (cost factor 12). Raw passwords are never logged.
- **SQL injection** is prevented by using Spring Data JPA derived queries and JPQL with bound parameters exclusively — no native query string concatenation anywhere.
- **Account lockout** triggers after 5 consecutive failed login attempts.
- **Email verification** is required before a user can log in.
- **Sensitive data** is never included in error responses — all errors return a generic message with a correlation ID for server-side log lookup.

---

## Event Flow

```
UserService  ──► user.events exchange ──► notification.user.queue  ──► NotificationService
                                      └──► audit.user.queue        ──► AuditService

AccountService ──► account.events exchange ──► notification.account.queue ──► NotificationService
                                          └──► audit.account.queue        ──► AuditService

TransactionService ──► transaction.events exchange ──► notification.transaction.queue ──► NotificationService
                                                   └──► audit.transaction.queue        ──► AuditService
```

---

## Deployment

> **Note on startup time**: Spring Boot services take 90–110 seconds to start inside Docker. The `restart: unless-stopped` policy handles race conditions automatically — all services will be healthy within ~3 minutes of `docker compose up`.

### Railway (recommended)

[Railway](https://railway.app) is the recommended deployment platform. It supports `docker-compose.yml` natively, keeps services always running, and provides **$5 free credit per month** that resets automatically — sufficient for a low-traffic demo or portfolio project. No credit card is required to start. If you exceed the monthly credit, services pause until the next reset; you are never charged beyond the free credit.

1. Push your repository to GitHub (ensure `.env` is in `.gitignore`)
2. Go to [railway.app](https://railway.app) → **New Project** → **Deploy from GitHub repo**
3. In your project settings, select **Docker Compose** as the deploy method
4. Add all environment variables from `.env.example` under the **Variables** tab in the Railway dashboard
5. Railway assigns a public URL to the `api-gateway` service — use that as your base URL for all API calls

> The internal `postgres` service in `docker-compose.yml` is used as-is. Alternatively, you can replace it with Railway's managed PostgreSQL plugin for automatic backups.

### Render

> ⚠️ Render **does not support Docker Compose**. Each service must be deployed individually as a separate Web Service. Additionally, free-tier web services **spin down after 15 minutes of inactivity** and take ~30 seconds to cold-start, making them unsuitable for a live demo.

1. Push your repository to GitHub
2. Create a **PostgreSQL** instance on [Render](https://render.com) — one instance, multiple databases
3. Create a **Web Service** for each service, pointing to its subdirectory, with Docker as the runtime
4. Set all environment variables in the Render dashboard under each service's **Environment** tab
5. Set `SPRING_CONFIG_IMPORT=configserver:http://<config-server-render-url>:8888` on each downstream service

### Fly.io

> ⚠️ Fly.io no longer offers a meaningful free tier for multiple services. Running 8 containers will incur charges.

```bash
# Install flyctl, then for each service:
fly launch --dockerfile Dockerfile --name bankingapp-user-service
fly secrets set JWT_SECRET=... INTERNAL_SECRET=... # etc
fly deploy
```

---

## Project Structure

```
BankingApp/
├── ConfigServer/          # Spring Cloud Config Server
├── ApiGateway/            # Spring Cloud Gateway + JWT filter
├── UserServices/          # Auth, registration, profile
├── AccountServices/       # Bank account management
├── TransactionServices/   # Deposits, withdrawals, transfers
├── NotificationServices/  # Email, SMS, in-app notifications
├── AuditServices/         # Immutable audit log
├── docker-compose.yml     # Full stack orchestration
├── init-db.sql            # Creates all PostgreSQL databases
├── .env                   # Root secrets for Docker Compose (not committed)
└── .gitignore
```

---

## License

MIT
