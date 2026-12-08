# Digital Library Management System

Phase 1 establishes the Spring Boot application foundation. The database schema and library features will be added in later phases.

## Requirements

- Java 17
- Maven 3.6.3 or later
- MySQL Server 8.0.46

Spring Boot 3.5.7 supports Java 17. Its managed MySQL Connector/J 9.x driver supports MySQL Server 8.0, including 8.0.46.

## Configure MySQL

Create the development database in MySQL:

```sql
CREATE DATABASE digital_library CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

In the VS Code PowerShell terminal, set the connection values before starting the application. Replace the sample username and password with your MySQL credentials:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/digital_library?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"
```

These environment variables apply to that terminal session. The application defaults to the local `digital_library` database and `root` with an empty password when variables are not set.

## Run from VS Code

Open this project folder in VS Code, open **Terminal > New Terminal**, and run:

```powershell
java -version
mvn -version
mvn test
mvn spring-boot:run
```

When startup completes, open <http://localhost:8080/>. Spring Boot's startup log should include a successful Hikari connection-pool initialization and a `Started DigitalLibraryApplication` message. If MySQL is not running or the credentials/database are incorrect, startup fails with a database connection error; check the MySQL service, database name, and environment variables.

Flyway is enabled, but Phase 1 intentionally contains no database migration because no domain schema is introduced yet. JPA schema generation is disabled.

## Phase 1 security note

The public landing page and static assets are accessible without authentication. Other routes require authentication. Until Phase 2 adds persisted accounts and the custom login flow, Spring Security supplies its temporary generated development account and prints the generated password in the application startup log. Do not use that temporary account setup in production.
