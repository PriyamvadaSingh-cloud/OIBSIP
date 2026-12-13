# The Reading Room – Digital Library Management System

A web-based Digital Library Management System developed using Java, Spring Boot, MySQL, Thymeleaf, HTML, CSS and JavaScript.

## Features

### Authentication and Security
- User registration and login
- Password encryption using BCrypt
- Role-based access control for Admin and User
- Protected admin and user routes

### Admin Module
- Admin dashboard
- Add, view, edit and deactivate books
- Manage book categories
- Manage book reservations
- Manage fines
- View and update contact messages

### User Module
- Browse the book catalogue
- Issue and return books
- View issued books and due dates
- View reservation records
- View fine records
- Submit contact messages

### Library Management
- Book availability tracking
- Issue and return management
- Reservation management
- Fine calculation
- Contact message management

## Technology Stack

- Backend: Java 17, Spring Boot 3.5.7
- Frontend: HTML, CSS, JavaScript, Thymeleaf
- Database: MySQL 8
- ORM: Spring Data JPA, Hibernate
- Security: Spring Security, BCrypt
- Build Tool: Maven

## Prerequisites

Install the following before running the project:

- Java JDK 17
- Maven 3.6.3 or later
- MySQL Server 8.0 or later
- Git

## Database Configuration

1. Start your MySQL server.
2. Create the database:

```sql
CREATE DATABASE digital_library;
```

3. Configure the database password as a Windows environment variable named `DB_PASSWORD`.

In PowerShell, for the current terminal session:

```powershell
$env:DB_PASSWORD = "your_mysql_password"
```

Replace the sample value with your own local MySQL password.

The application uses the local MySQL database `digital_library` and username `root`.

The database schema must be prepared before starting the application.
Import the provided `digital_library_schema.sql` file into MySQL Workbench to create the required database tables.


### Application Configuration

1. Navigate to `src/main/resources/`.
2. Copy `application.properties.example` and rename the copied file to `application.properties`.
3. Set the `DB_PASSWORD` environment variable to your local MySQL password.
4. Do not commit `application.properties` or expose database credentials on GitHub.

The `application.properties` file is intentionally excluded from version control.


## Run the Application

Clone the repository:

```bash
git clone https://github.com/PriyamvadaSingh-cloud/OIBSIP.git
```

Open the project directory:

```bash
cd OIBSIP
```

Run the application:

```bash
mvn spring-boot:run
```

Open your browser:

http://localhost:8080/

## Project Structure

```text
src/
├── main/
│   ├── java/com/library/digital/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── repository/
│   │   └── service/
│   └── resources/
│       ├── static/
│       │   ├── css/
│       │   └── js/
│       └── templates/
│           ├── admin/
│           ├── auth/
│           ├── books/
│           ├── layouts/
│           └── user/
└── test/
```

## Testing

Run the automated tests:

```bash
mvn test
```

The application has also been manually tested for authentication, role-based access, book management, issue management, user pages, admin pages and contact messages.

## Security Note

- Never commit database passwords or secret credentials.
- Keep local configuration files out of version control.
- Do not publish private account credentials.

## Author

Priyamvada Singh

## Project

The Reading Room – Digital Library Management System
