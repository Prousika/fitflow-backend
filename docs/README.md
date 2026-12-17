# FitFlow — Gym Management System

FitFlow is a Spring Boot backend for managing gym accounts and member/trainer profiles, memberships and payments, workout and nutrition plans, attendance, progress tracking, and operational reports. It exposes a JSON REST API backed by MySQL.

## Project Overview

The application is a Java 21, Spring Boot REST service. Its code is grouped by domain and separates controllers, services, repositories, DTOs, mappers, and entities. Spring Security protects non-public routes with stateless JWT authentication.

## Features

- Public account registration and login with JWT authentication.
- User, member, and trainer management.
- Membership plan and membership management, with payment records.
- Exercise catalog, reusable workout templates, workout exercises, and assigned workouts.
- Nutrition plans, meals, and assigned nutrition plans.
- Attendance check-in/check-out and member progress records.
- Dashboard, revenue, membership, attendance, and member progress reports.
- Request validation, common success responses, centralized API error mapping, and paginated collection endpoints where implemented.

The database schema also contains `fitness_class` and `class_booking` tables. A corresponding Java controller/API implementation was not found in the inspected source; they are therefore not listed as implemented API features.

## Technology Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Application framework | Spring Boot 4.2.0 |
| Web | Spring MVC / WebMVC |
| Persistence | Spring Data JPA and Hibernate |
| Database | MySQL 8+ schema |
| Security | Spring Security, custom JWT filter/service using Java HMAC-SHA256 |
| Password hashing | BCrypt |
| Validation | Jakarta Bean Validation / Spring Boot validation starter |
| API documentation | springdoc OpenAPI / Swagger UI |
| Build | Maven and Maven Wrapper |
| Boilerplate reduction | Lombok |

## Folder Structure

```text
fitflow-backend/
├── docs/                         # Project and technical documentation
├── postman/                      # API collection and local environment
├── src/main/java/com/fitflow/
│   ├── attendance/               # Attendance endpoints and domain code
│   ├── auth/                     # Registration and login
│   ├── common/                   # Shared response, pagination, and base types
│   ├── config/                   # Spring configuration
│   ├── exception/                # Application exceptions and global handler
│   ├── member/                   # Member management
│   ├── membership/               # Membership management
│   ├── membershipplan/           # Membership plans
│   ├── nutrition/                # Nutrition plans, meals, assignments
│   ├── payment/                  # Payments
│   ├── progress/                 # Member progress tracking
│   ├── report/                   # Aggregated reports
│   ├── security/                 # JWT filter/service and user details
│   ├── trainer/                  # Trainer management
│   ├── user/                     # User management
│   └── workout/                  # Exercise, templates, and assignments
└── src/main/resources/
    ├── application.properties
    └── db/migration/              # SQL schema script
```

## Project Architecture

FitFlow uses a domain-oriented package structure and a layered request path:

```text
Client → Controller → Service → Repository → MySQL
```

Controllers handle HTTP binding, validation boundaries, and responses. Services implement use cases and transaction boundaries. Spring Data repositories abstract persistence. DTOs and mapper classes separate API models from JPA entities. Cross-cutting concerns such as security, validation, pagination, and exception mapping are shared across domains.

See [Architecture](./ARCHITECTURE.md) for request lifecycle and layer responsibilities, and [OOP and Design Principles](./OOP_AND_DESIGN_PRINCIPLES.md) for implementation examples.

## API Documentation

The controllers expose resource-based REST routes. Most domain endpoints use an `/api/...` prefix, but some user/trainer and workout routes are exceptions. Use the running application's generated OpenAPI specification as the definitive route listing.

### Swagger UI and OpenAPI

With the application running locally:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Swagger/OpenAPI routes are permitted without authentication by the current security configuration. Protected API calls require a bearer token. See [REST API Design](./REST_API_DESIGN.md) and [Security](./SECURITY.md).

## Database Design

The MySQL schema script defines 17 tables, primary/foreign-key relationships, uniqueness constraints, and explicit indexes. Hibernate is configured to validate the schema, not create it. Flyway is disabled in the current properties, so the schema must be provisioned separately before the application starts.

See [Database Design](./DATABASE_DESIGN.md) for relationships, normalization discussion, index inventory, and the ER diagram placeholder.

## Security

The API uses stateless Spring Security and a custom JWT filter/service. Registration and login routes under `/api/auth/**` are public; all other routes require authentication. JWT signing configuration and database credentials are supplied through environment properties. No role-specific route restrictions were found in the configured request rules.

Refer to [Security](./SECURITY.md) for token flow, protected routes, and configuration details.

## Swagger

The project includes `springdoc-openapi-starter-webmvc-ui`; controller documentation uses OpenAPI tags and operation summaries. Swagger UI and the OpenAPI endpoints are exposed at the local URLs above. API access rules may be changed by deployment configuration; the paths listed here reflect the current source configuration.

## Postman Collection

The repository includes:

- [`FitFlow_Backend_API.postman_collection.json`](../postman/FitFlow_Backend_API.postman_collection.json)
- [`Fitflow_Local.postman_environment.json`](../postman/Fitflow_Local.postman_environment.json)

Import these into Postman and configure the local environment for the server and credentials used in your setup. Do not include real credentials or tokens when sharing exported environments.

## Setup Instructions

### Prerequisites

- JDK 21
- MySQL 8 or compatible server
- Git (to clone the repository)

### 1. Configure the database

Create a local database/user with privileges appropriate for the application. Review and provision the schema described in [`V1__initial_schema.sql`](../src/main/resources/db/migration/V1__initial_schema.sql) using your database provisioning workflow. The application is configured with Hibernate `ddl-auto=validate` and Flyway disabled, so it expects the schema to exist at startup.

### 2. Configure environment variables

Copy `.env.example` to `.env` at the project root and set values appropriate for your local database. The application imports this optional file. Required properties are:

| Variable | Description |
|---|---|
| `DB_URL` | JDBC URL for the local MySQL database (the example targets `fitflow_db`). |
| `DB_USERNAME` | MySQL username. |
| `DB_PASSWORD` | MySQL password. |
| `JWT_SECRET` | Random signing secret of at least 32 bytes. Keep it private. |
| `JWT_EXPIRATION_MS` | Optional token lifetime in milliseconds; defaults to `86400000` (24 hours). |

Do not commit `.env` or use example credentials outside a local development environment.

### 3. Build and test

From the repository root:

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

### 4. Run the application

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The configured default port is `8080`. Open Swagger UI at `http://localhost:8080/swagger-ui/index.html` after startup.

## Future Enhancements

Potential next steps (not claims about existing functionality) include:

- Add an implemented API/controller layer for fitness classes and class bookings if those schema tables are intended to be user-facing.
- Add role-specific authorization rules if access should differ between administrators, trainers, and members.
- Enable a controlled schema migration workflow for deployment environments.
- Add integration and API contract tests for the domain endpoints and error cases.
- Add and maintain an ER diagram image in `docs/images/`.

## Documentation Index

- [Architecture](./ARCHITECTURE.md)
- [OOP and Design Principles](./OOP_AND_DESIGN_PRINCIPLES.md)
- [REST API Design](./REST_API_DESIGN.md)
- [Security](./SECURITY.md)
- [Database Design](./DATABASE_DESIGN.md)

