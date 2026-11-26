# OLY BANK - Banking Management System

A Java Swing desktop application for an academic banking simulation. It uses JDBC to persist data in MySQL and demonstrates the layered architecture and OOP design described in the Group 1 PRD and system-architecture documents.

> This is a simulation. It does not move real money, connect to a real bank, or store real customer data.

## Current status

The MVP is complete. See `git log --oneline` for the feature-by-feature implementation history.

### Implemented features

- Customer registration with a generated unique 10-digit account number (Savings or Current).
- Customer login by account number + 4-digit PIN; administrator login by username + password.
- Customer dashboard with balance inquiry, simulated deposit, PIN-confirmed withdrawal, internal transfer, transaction history, profile update, PIN change and logout.
- Admin dashboard with customer list/search, account enable/disable (with an audit trail), customer profile editing and system-wide transaction review.
- Role-based access: a customer session can only touch its own account; admin methods require an admin session.
- Money handled with `BigDecimal` in Java and `DECIMAL(15,2)` in MySQL.
- PINs/passwords stored as salted PBKDF2-HMAC-SHA256 hashes - never in plain text.
- Deposits, withdrawals, transfers and admin status changes run in single JDBC transactions. Transfers lock both account rows in account-number order to avoid deadlocks.

## Technology stack

- Java 27 (JDK 27)
- Java AWT/Swing for the desktop UI
- JDBC with MySQL Connector/J 26.10.0
- MySQL 8+ / MySQL 26.7 (the installed server)
- Maven (NetBeans can use its bundled Maven)
- JUnit 5 for unit tests

## Quick start

1. Start MySQL and, on a fresh machine, run `database/00_create_database.sql` as a MySQL account with `CREATE DATABASE` permission. Then run `database/banking_app_db.sql` and `database/seed.sql` as the application database user. If your database was created before the admin audit feature, also run `database/migrations/001_status_audit.sql`.
2. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set your local database user/password.
3. Build and run:
   - NetBeans: open the folder as a Maven project and press Run.
   - Command line: `mvn clean package` then `java -jar target/BankingManagementSystem-1.0-SNAPSHOT.jar`.
   - Development: `mvn exec:java`.
4. Run the unit tests with `mvn test`.

### Demo administrator

The seed script creates one administrator:

- Username: `admin`
- Password: `Admin@123`

Customer accounts are created through the *Create Account* screen. The generated account number and the chosen PIN are the customer's login credentials.

## Configuration and secrets

`db.properties` is ignored by Git. Environment variables can be used instead of the file:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

Do not commit real credentials. Only `db.properties.example` is tracked. The shaded runnable jar also embeds `db.properties`, so rebuild the jar from a clean checkout before sharing it with someone else.

## Project layout

```
src/main/java/com/groupone/bankingmanagementsystem/
  model/      domain objects, enums and in-memory sessions
  dao/        DAO interfaces
  dao/jdbc/   JDBC implementations using PreparedStatement
  service/    business rules, validation and transactions
  service/dto/    data passed between services and the UI
  service/exception/  user-safe checked exceptions
  ui/         Swing frames, dashboards and dialogs
  util/       database config, hashing, validation, generators
database/     SQL schema, seed data and migrations
src/test/     JUnit tests for core rules and utilities
```

## How the design maps to the coursework

- **Encapsulation:** private fields with controlled accessors; `Account` balance changes go through `credit`/`debit` methods.
- **Inheritance:** abstract `Account` with concrete `SavingsAccount` and `CurrentAccount`.
- **Polymorphism:** `AccountFactory` returns the correct subclass; the UI calls shared methods such as `getProductDescription()` without knowing the concrete type.
- **Abstraction:** UI talks to service interfaces/classes; services talk to DAO interfaces; only `dao/jdbc` knows SQL.
- **Layered architecture:** Model → DAO → Service → UI, so business rules are never written inside event handlers.

## Verification

- `mvn test`: 19 unit tests pass (validation, hashing, generators, account hierarchy).
- End-to-end check against MySQL: 25 checks pass covering registration, login, deposit, withdrawal, transfer, history, admin list/search/status/profile, PIN change and negative cases (wrong PIN, overdraft, self-transfer, duplicate e-mail, disabled account).

## Documentation note

The implementation follows the PRD (`JAVA BANKING APPLICATION.docx`) and the architecture document (`OLY_BANK_System_Architecture.pdf`). The diagram boxes in the PDF are images and could not be machine-read in the build environment, so the detailed class/package and ERD notes from the same documents were used as the source of truth.
