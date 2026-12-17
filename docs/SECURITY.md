# Security

FitFlow uses Spring Security with stateless JWT authentication. The implementation uses a custom JWT filter and service; although an OAuth2 resource-server starter is present as a dependency, the inspected security configuration authenticates requests through the project's custom JWT flow.

## Components

| Component | Responsibility |
|---|---|
| `SecurityConfig` | Defines the security filter chain, stateless session policy, public route matchers, required authentication for other requests, authentication provider, and unauthorized entry point. CSRF, form login, and HTTP Basic are disabled for this stateless API configuration. |
| `JwtFilter` | Reads bearer tokens from incoming requests, validates them through the JWT service, loads the account, checks account status, and establishes the authenticated principal for downstream authorization. |
| `JwtService` | Creates and validates JWTs. Tokens use HS256 and carry a subject plus issued-at and expiry information. Expiration is configurable and defaults to 86,400,000 ms (24 hours). |
| `CustomUserDetailsService` | Loads a user account for Spring Security and exposes the account's role as an authority and its account status to the authentication system. |
| `PasswordEncoderConfig` | Exposes a BCrypt `PasswordEncoder` bean used by authentication-related services. |

## Authentication Flow

1. A user sends credentials to `/api/auth/login`.
2. Spring Security's authentication manager uses the configured authentication provider and `CustomUserDetailsService` to load the account and verify the submitted password against the stored password hash.
3. On success, the authentication service creates a signed JWT and returns it in the login response.
4. The client includes the token in later protected requests using `Authorization: Bearer <token>`.

Registration is also under `/api/auth/**` and is public. The observed registration path creates a member-role **user account**; it should not be assumed to create a member profile as part of this flow.

## Authorization Flow

The security filter chain permits `/api/auth/**`, the error route, and Swagger/OpenAPI resources without authentication. All other requests require an authenticated principal. The configuration does not define role-based route matchers, and the inspected implementation does not use method-level `@PreAuthorize` restrictions; therefore, role authorities being available does not imply that individual routes enforce role-specific access.

## Token Validation

For bearer-token requests, `JwtFilter` delegates token parsing/validation to `JwtService`, including signature/expiry checks. It then uses the token subject to load the account. The filter only establishes authentication when the account can be loaded and is active/enabled. The JWT signing secret is provided by `JWT_SECRET` and must have at least 32 bytes. `JWT_EXPIRATION_MS` controls lifetime and defaults to one day.

Protect the secret and database credentials through environment configuration. Never commit real secrets or production credentials to source control.

## Protected and Public APIs

| Access | Routes |
|---|---|
| Public | `/api/auth/**`, `/error`, `/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**`, `/v3/api-docs`, `/swagger-resources/**`, and `/webjars/**` as configured in `SecurityConfig`. |
| Authenticated | All other routes, including user, trainer, member, membership, workout, nutrition, payment, attendance, progress, and report APIs, unless future configuration explicitly changes the rule. |

## Password Encoding

Passwords are stored as BCrypt hashes, not plaintext. Authentication compares submitted passwords using the configured encoder. The inspected `AuthService` uses the injected `PasswordEncoder`; `UserService` currently constructs a `BCryptPasswordEncoder` directly. This is a small implementation inconsistency, though both use BCrypt encoding.

## Unauthorized Access and Security Errors

The configured authentication entry point returns HTTP 401 when a request requires authentication and no valid authentication is available. Invalid or expired tokens do not establish an authenticated principal and consequently cannot pass the authenticated-route rule. Authorization failures raised within the application may be represented as 403 by the global exception handler. Public routes are not required to provide a bearer token.
