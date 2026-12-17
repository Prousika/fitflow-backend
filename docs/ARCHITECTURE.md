# FitFlow Architecture

FitFlow is a single Spring Boot REST application organized by business domain. It uses a layered design within the domain packages and persists relational data through Spring Data JPA to MySQL.

## High-Level Architecture

```text
HTTP client (web app, mobile app, or API tool)
                    |
                    v
          Spring MVC REST controllers
                    |
                    v
           Domain service components
                    |
                    v
       Spring Data JPA repository interfaces
                    |
                    v
                  MySQL
```

Cross-cutting components support this flow: Spring Security and the JWT filter authenticate requests; Bean Validation checks request DTOs; mappers convert between DTOs and entities; and global exception handling maps application errors to HTTP responses.

## Layered Architecture

```text
Client
  ↓
Controller
  ↓
Service
  ↓
Repository
  ↓
Database
```

| Layer | Responsibility in FitFlow |
|---|---|
| Client | Sends HTTP requests and consumes JSON responses. Clients include the Postman collection/environment in `postman/` and any application integrating with the API. |
| Controller | Defines routes and HTTP methods, binds path/query/body values, applies request validation with `@Valid`, delegates work, and returns HTTP status and response DTOs. Controllers are organized under domain packages such as `member`, `attendance`, and `workout`. |
| Service | Implements domain operations and business rules, coordinates repositories and mappers, and defines transaction boundaries. Services may use read-only transactions for read paths. `ReportService` aggregates data across several domains. |
| Repository | Provides persistence operations through Spring Data JPA repository interfaces and selected custom queries. It isolates service code from database access details. |
| Database | MySQL stores accounts, profiles, memberships, payments, workout and nutrition data, attendance, progress, and other schema-defined records. The schema is described by `src/main/resources/db/migration/V1__initial_schema.sql`. |

### Why Layered Architecture

The separation keeps HTTP concerns, business rules, persistence, and database representation from being concentrated in one class. It makes domain operations easier to test and change independently, supports reuse of service operations, and makes dependencies and responsibilities easier to review. The domain-oriented package structure keeps related controllers, services, repositories, entities, and DTOs together.

## Request Lifecycle

1. A client sends an HTTP request to a mapped route.
2. Spring Security processes the request. For protected routes, the JWT filter validates a bearer token and establishes the authenticated principal before the request reaches the controller.
3. Spring MVC converts path variables, query parameters, and JSON request bodies into Java values/DTOs. Bean Validation checks DTO constraints where the controller uses `@Valid`.
4. The controller delegates the operation to its service rather than implementing persistence rules itself.
5. The service applies domain rules, calls repository interfaces as needed, and uses mappers to translate between DTO and entity representations. Transactional service methods coordinate database work.
6. Spring Data JPA executes persistence operations against MySQL.
7. The service returns a result; the controller maps it to a response DTO and the project's `ApiResponse` success envelope, then Spring serializes it as JSON with the chosen HTTP status.
8. If an application exception or validation failure occurs, global exception handling converts it into an error response. Security failures are handled by the security entry point/filter chain.

## DTO Flow

Request DTOs define the shape of client input and carry validation constraints. Controllers accept these DTOs, services receive the requested values, and mapper classes convert between DTOs and JPA entities. Response DTOs expose API-facing data without requiring controllers to serialize database entities directly. The common `ApiResponse<T>` wraps successful responses with `success`, `message`, and `data`; paginated results use the shared `PaginationResponse<T>` shape.

## Validation Flow

Request DTO fields declare Jakarta Bean Validation constraints. Controllers trigger those checks using `@Valid` when binding a request body. Invalid fields raise a validation exception that is handled centrally and returned as a client error (400). The pagination support also checks pagination values, sort direction, and allowed sort fields before a page query is performed. Validation is separate from service business rules; both may reject unsuitable input at their respective boundaries.

## Exception Handling Flow

Application exceptions are raised by services or request binding/validation. `GlobalExceptionHandler` maps known cases to error responses, including not found (404), bad request/validation (400), unauthorized (401), forbidden (403), and business/duplicate conflicts (409). Unexpected failures are mapped to 500. The security filter chain has its own unauthorized entry point, so unauthenticated access can be rejected before controller-level exception handling.

## Pagination Flow

Collection endpoints that support paging accept query parameters such as `page`, `size`, `sortBy`, and `direction`; common defaults are page `0`, size `10`, sort field `id`, and ascending order. Domain endpoints can add optional search or filter parameters. `PaginationSupport` validates page and size bounds, restricts sort fields to service-provided allowlists, and checks direction values. Services pass the resulting page/sort request to Spring Data JPA, and paged results are mapped into a response containing content and page metadata such as totals, first/last flags, and sort information. Not every collection-like endpoint, including report endpoints, is paginated.

## Loose Coupling

Controllers depend on service components instead of directly issuing database queries. Services depend on repository interfaces and mapper collaborators injected by Spring. Repository interfaces abstract persistence operations, while DTOs isolate the external API contract from entity structure. Constructor-based dependency injection (commonly generated with Lombok) makes collaborators explicit and replaceable in tests. This reduces direct knowledge between layers; it does not mean every component can be changed without coordination.
