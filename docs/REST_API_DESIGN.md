# REST API Design

FitFlow exposes HTTP endpoints through Spring MVC controllers. The API is organized around gym-management resources and uses JSON request/response bodies for resource operations.

## REST Principles and Resource Naming

Routes generally name the resource rather than an action, using plural nouns such as `/api/members`, `/api/memberships`, `/api/payments`, `/api/attendance`, `/api/progress`, `/api/workout-templates`, and `/api/nutrition-plans`. Identifiers appear as path segments, for example `/api/members/{id}`. Nested routes represent related resources or operations, such as `/api/members/{memberId}/assigned-workouts` and `/api/workout-templates/{templateId}/exercises`.

There are implementation-specific route exceptions: user and trainer controllers use `/users` and `/trainers` rather than `/api/...`, and some workout controller methods declare full `/api/...` paths directly. Consult the controllers or generated API documentation for the exact route of each operation; the `/api` prefix is not universal.

## HTTP Methods

| Method | Typical use in FitFlow |
|---|---|
| `GET` | Retrieve an individual resource, a resource collection, or a report. |
| `POST` | Create a resource or submit a new assignment/record, such as a membership or attendance record. |
| `PUT` | Replace/update a resource representation. |
| `PATCH` | Apply a targeted state/action change, such as attendance check-out or completing an assigned workout. |
| `DELETE` | Remove or deactivate a resource according to the particular service's behavior. Several delete handlers return the changed resource rather than an empty body. |

## HTTP Status Codes

The API uses status codes to signal request outcomes. Observed controller conventions include `201 Created` for creation and `200 OK` for reads and updates. Delete operations in the inspected controllers return `200 OK` with a response payload, rather than universally returning `204 No Content`.

| Status | Meaning in the API |
|---|---|
| `200 OK` | Successful retrieval, update, or action; also used by observed delete endpoints. |
| `201 Created` | Successful resource creation. |
| `400 Bad Request` | Invalid request fields, pagination/filter values, or malformed input. |
| `401 Unauthorized` | Missing, invalid, expired, or otherwise unusable authentication. |
| `403 Forbidden` | Authenticated request rejected as forbidden where the application raises this condition. The configured route rules primarily require authentication and do not define role-based route restrictions. |
| `404 Not Found` | Requested resource does not exist. |
| `409 Conflict` | Duplicate resource or business/data-integrity conflict. |
| `500 Internal Server Error` | Unexpected server-side failure. |

## URI Design

Routes use resource names and path variables for identifiers, while query parameters are used for collection controls and filters. Examples of domain-specific action suffixes include `/api/attendance/{id}/check-out` and `/api/assigned-workouts/{id}/complete`. These targeted state-changing actions are explicit routes rather than being represented as a generic resource update.

## Request Validation

Controllers use request DTOs and trigger Jakarta Bean Validation with `@Valid` where defined. Constraint failures are converted to a 400 response through centralized exception handling. Services also enforce domain-specific conditions, such as referenced resources existing or operations being allowed. Pagination support validates requested page, size, sort field, and direction.

## Response Format

Successful resource operations generally use the common generic envelope:

| Field | Purpose |
|---|---|
| `success` | Indicates successful completion. |
| `message` | Human-readable operation result. |
| `data` | A resource DTO, collection, or pagination response. |

A paginated `data` value includes content and paging/sorting metadata. Errors use a separate `ErrorResponse` shape produced by the global exception handler; error responses are not wrapped as successful `ApiResponse` values.

## Error Responses

The global exception handler maps recognized application and binding errors to suitable client statuses. Typical cases include validation and bad requests (400), unauthorized (401), forbidden (403), missing resources (404), and duplicate/business conflicts (409). Unexpected exceptions are returned as 500 errors. Security's authentication entry point independently returns an unauthorized response when a request lacks valid authentication.

## Pagination and Sorting

Paged collection routes commonly accept:

| Parameter | Common default | Purpose |
|---|---:|---|
| `page` | `0` | Zero-based page index. |
| `size` | `10` | Number of results requested; supported values are bounded by the shared validation. |
| `sortBy` | `id` | Sort field, checked against a per-service allowlist. |
| `direction` | `asc` | Sort direction (`asc` or `desc`). |

Routes may also expose optional domain filters, such as member, trainer, status, or search values. The shared pagination helper validates pagination and sorting inputs before Spring Data queries. Pagination is supported by many collection endpoints, but not every collection-like result, particularly some report outputs.

## JWT Authentication Flow

1. A client registers or signs in using the public `/api/auth/**` endpoints.
2. Successful authentication returns a JWT generated by the project's JWT service.
3. For a protected request, the client sends `Authorization: Bearer <token>`.
4. The custom JWT filter validates the token, loads the associated account, checks that the account is enabled/active, and places its authentication in the security context.
5. The configured filter chain permits the request to continue to the controller only if authentication is established; otherwise, it rejects access.

The API follows REST-oriented practices through stateless HTTP requests, resource-based URIs, standard methods/statuses, JSON representations, validation at the boundary, and consistent success/error response handling. There are practical exceptions in route prefixes and action-style PATCH routes, which are documented above rather than concealed.
