# FinSight

> Personal finance analysis backend: categorize expenses, plan monthly budgets and analyze your financial health.

🚧 **Status:** Work in progress. The database layer for authentication and user management is complete; the API is under active development.

---

## About

FinSight is a backend application that helps users:

- categorize their income and expenses,
- set and track monthly budgets per category,
- analyze their financial situation over time.

The project is built as a **learning-driven portfolio project** with a focus on real-world backend practices: clean architecture, database design, migrations, security and testing.

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4 (Web MVC, Data JPA, Validation) |
| Database | PostgreSQL |
| Migrations | Flyway |
| Build | Maven |
| Testing | JUnit 5 *(planned: Mockito, AssertJ, MockMvc, Testcontainers, ArchUnit)* |
| Planned | Spring Security + JWT, Google OAuth, email verification |

## Architecture

**Modular monolith** with a layered architecture inside each module (feature-based packages):

```
com.finsight
├── auth          # registration, login, login providers, JWT, email verification
├── user          # user profile
├── transaction   # income & expense records
├── category      # categories (shared defaults + user-defined)
├── budget        # monthly budgets
├── analytics     # financial reports
├── config        # application configuration
└── exception     # global exception handling
```

Module rules:

- Modules communicate through **services**, never through each other's repositories.
- Only the `auth` module touches login data; other modules only know a `user_id`.
- Entities are never exposed by the API; **DTOs** are used instead.
- Money is always `BigDecimal` in Java and `NUMERIC` in the database.

## Database Design Highlights

The schema is managed entirely by **Flyway** migrations (`src/main/resources/db/migration`).

- **Identity ≠ Profile:** `users` holds the profile, `user_identities` holds login methods (`LOCAL`, `GOOGLE`, `APPLE`) in a 1:N relationship. One person can sign in multiple ways.
- **Email verification tokens** are stored as **SHA-256 hashes**, are **time-limited** and **single-use**.
- A **partial unique index** guarantees at most one active verification token per user, even under concurrent requests.
- Business rules are enforced with named `CHECK` constraints (e.g. *a local identity must have a password hash*).
- **Soft delete with a grace period** for user accounts (`deleted_at`), followed by a scheduled hard delete.

## Getting Started

### Prerequisites

- Java 21
- PostgreSQL (with an empty database named `finsight`)

### Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/Ashley3422/finsight.git
   cd finsight
   ```

2. Create your local environment file from the template and fill in your own values:
   ```bash
   cp .env.example .env
   ```
   On Windows (PowerShell): `Copy-Item .env.example .env`

   > `.env` is git-ignored. Never commit real credentials.

3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   Flyway creates the database schema automatically on startup.

4. Check that it is running:
   ```
   GET http://localhost:8080/api/health
   ```

### Running Tests

```bash
./mvnw test
```

> Currently the tests need a running local PostgreSQL. Testcontainers support is planned.

## Roadmap

- [x] Project setup
- [x] Database design for authentication & users
- [x] Flyway migrations
- [x] Externalized configuration (`.env`)
- [ ] User registration & login (BCrypt)
- [ ] Spring Security + JWT
- [ ] Email verification
- [ ] Google sign-in & account linking
- [ ] Profile management & account deletion
- [ ] Category, transaction & budget management
- [ ] Financial analytics
- [ ] Testcontainers & CI with GitHub Actions