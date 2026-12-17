# Database Design

## Database Overview

FitFlow's schema targets MySQL 8+ and is represented in `src/main/resources/db/migration/V1__initial_schema.sql`. The schema contains 17 domain tables for accounts, profiles, memberships, payments, workout/nutrition planning, classes, attendance, and progress. Reports are assembled by the service layer and do not have a dedicated report table.

The application configures Hibernate with `ddl-auto=validate`, so it checks mappings against an existing schema rather than generating/updating the schema. `spring.flyway.enabled=false` is set in the current properties. The migration SQL is present in the repository, but the inspected application configuration does not automatically apply it at startup; database setup must run the script through an appropriate provisioning process before launching the application.

## Entity Relationships

The relationships below reflect the SQL schema. They describe the relational design and do not imply that every schema table currently has a corresponding REST controller.

| Relationship | Cardinality | Description |
|---|---|---|
| `users` → `trainer` | One-to-one | A trainer profile references one user; `trainer.user_id` is unique. |
| `users` → `member` | One-to-one | A member profile references one user; `member.user_id` is unique. |
| `trainer` → `member` | One-to-many / many-to-one | A trainer may be assigned multiple members; each member may reference an optional trainer. |
| `member` → `membership` | One-to-many / many-to-one | A member can have multiple membership records; each membership belongs to one member. |
| `membership_plan` → `membership` | One-to-many / many-to-one | A plan can be referenced by multiple memberships; each membership selects one plan. |
| `member` → `payment` | One-to-many / many-to-one | Payments are associated with a member. |
| `membership` → `payment` | One-to-many / many-to-one | Payments reference the membership purchase/renewal they cover. |
| `trainer` → `workout_template` | One-to-many / many-to-one | A trainer creates workout templates. |
| `workout_template` ↔ `exercise` | Many-to-many through `workout_exercise` | The join/detail table stores sets, reps, rest, and day label for an exercise in a template. |
| `workout_template` → `assigned_workout` | One-to-many / many-to-one | A template can be assigned multiple times; assignments also reference a member and assigning trainer. |
| `trainer` → `nutrition_plan` | One-to-many / many-to-one | A trainer creates nutrition plans. |
| `nutrition_plan` → `nutrition_meal` | One-to-many / many-to-one | A plan contains meal records. The schema cascades deletes from a plan to its meals. |
| `nutrition_plan` → `assigned_nutrition` | One-to-many / many-to-one | A plan may be assigned to members; each assignment also references a member and trainer. |
| `trainer` → `fitness_class` | One-to-many / many-to-one | A trainer leads fitness classes. |
| `fitness_class` ↔ `member` | Many-to-many through `class_booking` | A member may book multiple classes and a class may be booked by multiple members. The pair is unique to prevent duplicate bookings. |
| `member` → `attendance` | One-to-many / many-to-one | Attendance records represent visits and check-in/check-out times. |
| `member` → `progress_log` | One-to-many / many-to-one | A member has measurements over time. An optional trainer reference records who captured the entry. |

## Keys and Constraints

Each table has a `BIGINT AUTO_INCREMENT` primary key. Foreign keys preserve references between profile, membership, payment, workout, nutrition, class, attendance, and progress records. Additional uniqueness constraints include user email, membership plan name, exercise name, one profile per user for trainer/member, and one booking per `(class_id, member_id)` pair.

## Normalization and Redundancy

The table structure separates distinct concepts into related relations: user credentials are stored in `users`, while trainer and member profile details live in their own tables; membership plan definitions are separate from each member's membership instances; reusable workout and nutrition plans are separate from their detail and assignment records; measurements that change over time are stored in `progress_log` rather than duplicated on the member profile. Foreign keys represent links to these records instead of repeating their descriptive data.

These choices are consistent with normalization goals and help reduce update anomalies. The schema separation supports a 3NF-oriented design where attributes are stored with the entity/key they describe. This documentation is not a formal dependency proof of every table; changes to the schema should continue to review functional dependencies and avoid storing derivable/repeated values unnecessarily. For example, member age can be derived from date of birth, and visit duration can be derived from check-out and check-in timestamps.

## Indexing

Primary keys and unique constraints support lookups and integrity for their indexed columns/keys. The migration explicitly defines these additional indexes:

| Index | Columns | Intended query support |
|---|---|---|
| `idx_membership_end_date` | `membership(end_date)` | Membership end-date/report queries. |
| `idx_membership_member` | `membership(member_id, status)` | Member membership and status filtering. |
| `idx_attendance_check_in` | `attendance(check_in)` | Attendance time-range/report queries. |
| `idx_payment_date` | `payment(transaction_date)` | Payment transaction date reports. |
| `idx_progress_member_date` | `progress_log(member_id, recorded_date)` | A member's progress history over time. |
| `idx_exercise_muscle` | `exercise(muscle_group)` | Exercise filtering by muscle group. |

The foreign-key and unique constraints also support referential integrity; database-managed index behavior can depend on MySQL and constraint definitions. Query plans should be checked before adding further indexes.

## ER Diagram

> **Placeholder:** Insert the FitFlow ER diagram image here.
>
> Example: `![FitFlow ER Diagram](./images/fitflow-er-diagram.png)`

No ER diagram image is included in this documentation set.
