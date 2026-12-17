# OOP and Design Principles

FitFlow uses object-oriented Java and Spring's component model to organize the gym-management domain. The examples below describe patterns visible in the implementation; they are not claims that every class follows every principle perfectly.

## Object-Oriented Programming

### Encapsulation

Entities and DTOs keep data and related behavior/metadata within class boundaries. Entity fields are mapped by JPA, and Lombok is used for common accessors and constructors in the project. For example, `User` encapsulates account attributes such as email, password hash, role, and status; `Member` encapsulates profile attributes and its mapped relationships. DTO constraints are declared alongside the input data they govern.

### Abstraction

Services and Spring Data repositories provide abstractions over implementation details. Controllers call domain operations through services, while services use repository interfaces such as `MemberRepository` without embedding SQL or JDBC access in controllers. Repository interfaces extend Spring Data JPA contracts; selected repository methods express domain queries behind an interface.

### Inheritance

`BaseEntity` centralizes shared audit fields, including creation and update timestamps, and domain entities such as `User` and `Member` extend it. This shares common persistence state instead of redeclaring it in each subclass. JPA relationships between entities are associations rather than inheritance.

### Polymorphism

The project uses interface-based polymorphism through repository contracts: services work with repository interfaces while Spring supplies runtime implementations/proxies. Those implementations can provide the declared persistence behavior without changing the service's dependency type. No elaborate domain class hierarchy or custom method-overriding framework is required to describe the implementation.

## SOLID Principles

SOLID is a useful lens for the codebase; the examples demonstrate the principle in the design, rather than asserting perfect or exhaustive compliance.

| Principle | Meaning | Example in FitFlow |
|---|---|---|
| **S — Single Responsibility** | A class should have one primary reason to change. | Controllers handle HTTP binding/response concerns; services such as `WorkoutTemplateService` handle use-case rules; repositories handle persistence. `GlobalExceptionHandler` centralizes error-to-HTTP mapping. |
| **O — Open/Closed** | Prefer extending behavior through abstractions and composition rather than repeatedly modifying unrelated consumers. | Services consume Spring Data repository interfaces. Persistence implementations can be supplied by Spring Data, and repository query methods can be added behind the same abstraction. This is a practical extension point, not a guarantee that every change avoids edits. |
| **L — Liskov Substitution** | Implementations of an abstraction should be usable wherever that abstraction is expected. | A service depending on a repository interface can use the Spring-generated repository implementation or a compatible test double. The service relies on the repository contract, not on a specific concrete repository class. |
| **I — Interface Segregation** | Consumers should not depend on operations they do not use. | Domain repositories are separated by entity/domain (for example, `MemberRepository`) rather than exposing one application-wide persistence interface. Services inject the specific collaborators they need. |
| **D — Dependency Inversion** | High-level policy should depend on abstractions, not low-level implementation details. | Services depend on repository interfaces, and controllers depend on service components. Spring injects collaborators through constructors (often generated with Lombok), rather than callers manually constructing database implementations. |

## Design Patterns and Spring Practices Used

| Pattern/practice | How it appears |
|---|---|
| **Dependency Injection** | Spring creates and injects controllers, services, repositories, and configured collaborators. Constructor injection is used, often with Lombok's `@RequiredArgsConstructor`. |
| **Repository Pattern** | Spring Data interfaces such as `MemberRepository` provide persistence operations and selected custom queries behind a domain-facing contract. |
| **DTO Pattern** | Request/response DTOs define API payloads independently of JPA entities. Mapper classes translate between API and persistence representations. |
| **Singleton-scoped Spring beans** | Spring beans use singleton scope by default unless configured otherwise. The application services/controllers are managed by Spring; this means one bean instance per application context, not a globally shared Java singleton implementation. |
| **Factory/container creation by Spring** | The Spring IoC container creates and wires beans from component scanning and `@Bean` factory methods, such as configured security and password-encoder beans. Application code generally receives these dependencies rather than constructing them manually. |
| **Transaction boundary practice** | Service methods use Spring's `@Transactional` support to coordinate persistence operations; read paths may be marked read-only. This is a framework-managed transaction practice. |

### Builder Pattern Note

Lombok is a project dependency and generates boilerplate in places, but the inspected source contains no `@Builder` or `@SuperBuilder` annotations. Therefore, a Lombok-generated Builder pattern is **not documented as used**. Lombok constructors/accessors should not be confused with the Builder pattern.
