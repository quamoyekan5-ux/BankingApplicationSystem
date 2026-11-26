# OLY BANK - Banking Management System

A Java Swing desktop application for an academic banking simulation. It uses JDBC to persist data in MySQL and demonstrates the layered architecture and OOP design described in the Group 1 PRD and system-architecture documents.

> This is a simulation. It does not move real money or connect to a real bank.

## Current status

The MVP is built in feature-by-feature commits. See `git log --oneline` for the implementation history.

## Technology stack

- Java 27 (JDK 27)
- Java AWT/Swing for the desktop UI
- JDBC with MySQL Connector/J 26.10.0
- MySQL 8+ / MySQL 26.7 (the installed server)
- Maven (NetBeans can use its bundled Maven)

## Quick start

1. Start MySQL and, on a fresh machine, run `database/00_create_database.sql` as a MySQL account with `CREATE DATABASE` permission. Then run `database/banking_app_db.sql` and `database/seed.sql` as the application database user. If your database was created before the admin audit feature, also run `database/migrations/001_status_audit.sql`.
2. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set your local database user/password.
3. Build and run:
   - NetBeans: open the folder as a Maven project and press Run.
   - Command line: `mvn clean package` then `java -jar target/BankingManagementSystem-1.0-SNAPSHOT.jar`.
   - Development: `mvn exec:java`.

## Configuration and secrets

`db.properties` is ignored by Git. Environment variables can be used instead of the file:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

## Project layout

```
src/main/java/com/groupone/bankingmanagementsystem/
  model/      domain objects and enums
  dao/        DAO interfaces
  dao/jdbc/   JDBC implementations using PreparedStatement
  service/    business rules, validation and transactions
  ui/         Swing frames and dialogs
  util/       database config, hashing, validation, generators
database/     SQL schema and demo seed data
src/test/     JUnit tests for core utilities
```

## Documentation note

The implementation follows the PRD (`JAVA BANKING APPLICATION.docx`) and the architecture document (`OLY_BANK_System_Architecture.pdf`). The diagram boxes in the PDF are images and could not be machine-read in the build environment, so the detailed class/package and ERD notes from the same documents were used as the source of truth.
