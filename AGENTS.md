# SmartServe — Coding Agent Instructions

## Project identity
SmartServe is a learning-focused, production-style **single-restaurant ordering and live queue management backend**. It supports dine-in (QR/table-based) and takeaway workflows. The architecture is a **modular monolith**, not microservices.

## Current technology direction
- Java 21
- Spring Boot (use the version already selected in `pom.xml`; do not upgrade without approval)
- Maven
- Spring Web / Spring Data JPA / MySQL Driver
- Spring Security + JWT (implement in its planned phase)
- Bean Validation
- Lombok
- Spring WebSocket
- Spring Data Redis (introduce usage only when justified)
- JUnit 5, Mockito, Spring Boot Test
- Springdoc OpenAPI (add in the planned phase)
- Docker (later project phase)

Use dependencies already present in `pom.xml`. Do not add or remove dependencies without explaining why and asking first.

## Non-negotiable working rules
1. Work **one explicitly requested phase/task at a time**. Do not implement the entire backend in one run.
2. Before editing, inspect the repository, `pom.xml`, existing configuration, package structure, Git status, and relevant code. Do not assume files or package names.
3. If a requirement or business rule is unresolved, ask one focused question or clearly state the assumption. Do not silently decide it.
4. Present a short implementation plan and list the files to create/change before substantial edits. Wait for approval when the task is architectural, destructive, or expands scope.
5. Make focused changes. Do not rewrite unrelated code, rename packages, upgrade frameworks, or delete user data.
6. Never run destructive database commands, reset/drop schemas, or modify real data without explicit approval.
7. Never put real passwords, JWT secrets, API keys, or personal credentials in source control. Use environment variables and safe examples.
8. Never claim a task is complete unless the relevant build/tests actually ran and passed. Report exact commands and results; distinguish unrun tests from passing tests.
9. Do not create Git commits, branches, or push changes unless explicitly asked.
10. Explain important implementation decisions in beginner-friendly language. This is an educational project: the owner must be able to understand and defend every change in an interview.

## Architecture rules
- Keep a **feature-based modular monolith** under the root Java package discovered in the repository (expected to be `com.smartserve`, but verify).
- Modules currently planned: `auth`, `user`, `restaurant`, `diningtable`, `menu`, `cart`, `order`, `queue`, `kitchen`, `payment`, `notification`, `reporting`, and `common`.
- Keep responsibilities separated: Controller -> Service -> Repository -> Entity.
- Controllers handle HTTP concerns; services own business rules and transaction boundaries; repositories handle persistence.
- Use DTOs for API input/output. Never expose JPA entities directly from controllers.
- Use `BigDecimal` for monetary values. Avoid floating-point money.
- Use `Long` IDs unless the existing project has already consistently established another type.
- Use regular Java classes, not Java records, for DTOs/entities.
- Prefer constructor injection. Follow the existing Lombok conventions consistently.
- Use `FetchType.LAZY` for entity associations unless a specific reason is documented.
- Avoid bidirectional relationships unless required. Do not add `CascadeType.ALL` or `orphanRemoval` casually.
- Use `EnumType.STRING` for persisted enums.
- Use meaningful database constraint names and enforce important uniqueness at database level.
- Do not put business workflows in entity callbacks.

## SmartServe business context
- Single restaurant scope for the initial release.
- Both dine-in and takeaway ordering are in scope.
- The restaurant timezone should be configurable; `Asia/Dhaka` is the current proposed default, not a hard-coded universal assumption.
- Permanent order number and daily queue serial are separate concepts.
- Example permanent order number: `ORD-2026-000001`.
- Example daily queue serial: `A-015`.
- Queue serial resets for each restaurant business date. Historical orders retain their original serial and business date.
- Queue counter uniqueness: `(restaurant_id, business_date)`.
- Order queue uniqueness: `(restaurant_id, queue_business_date, queue_serial)`.
- Queue allocation must be concurrency-safe, transactional, and protected by database constraints. Handle the race when the first counter row for a new business date is created.
- MySQL is the source of truth. Redis is not the authoritative order/queue database.
- WebSocket is intended for live order/queue updates. Persist the state first; publish notifications after transaction commit.
- Do not add Kafka or microservices without a documented requirement and explicit approval.
- Order items should preserve historical item-name and unit-price snapshots.
- Payment attempts should be idempotent; do not assume one payment row per order unless the requirements are changed.
- Order status changes should be validated in the service layer and recorded in status history.

## Business decisions that are still OPEN
Do not silently settle these:
1. Whether dine-in and takeaway share one queue or use separate queues.
2. Whether guests can order without registering.
3. Whether cancelled/rejected orders consume their assigned queue serial (recommended default: serials are never reused).
4. Whether payment happens before or after kitchen acceptance, and exact cash-payment handling.
5. Whether the business date resets at midnight or at a configured restaurant closing boundary.
6. Whether one cart can contain only one order type/table context at a time.
Ask only the decision needed for the task currently being implemented.

## Data and schema safety
- The user already has a working local MySQL connection and the Spring Boot application starts successfully.
- Do not replace their datasource URL, username, password, schema name, or database setup without inspecting current files and confirming with the user.
- Do not assume MySQL is containerized. The current setup uses MySQL directly on the user's machine.
- `ddl-auto: update` may be used temporarily in local development only if that is already the agreed setup. Do not use it as a production migration strategy.
- Plan to introduce Flyway migrations before production-style deployment.
- Never use `create-drop` against the user's development database.

## Coding and testing expectations
- Follow the Java and Spring versions in the repository, not guessed versions.
- Keep code compilable after each focused task.
- Add unit tests for service business rules and edge cases.
- Add integration tests for database constraints/transactions when the project reaches that phase.
- Use the repository's Maven wrapper where available:
  - Windows: `.\mvnw.cmd clean test`
  - Unix-like: `./mvnw clean test`
- If tests fail, diagnose the cause. Do not delete or weaken tests just to obtain a green build.
- For queue/payment/idempotency/concurrency code, test duplicate requests, race conditions, invalid transitions, and rollback behavior where feasible.

## Definition of done for each task
Report:
1. What changed and why.
2. Files created/modified.
3. Important design decisions and assumptions.
4. Build/test commands actually executed and their results.
5. Manual Postman verification steps when an API is involved.
6. Remaining risks or unresolved business decisions.
7. A short explanation the learner can use in an interview.

## Do not
- Generate the entire application without a phase-specific request.
- invent API requirements or business rules.
- expose entities directly in API responses.
- hardcode secrets.
- add Kafka, microservices, payment gateways, delivery tracking, or multi-branch support without approval.
- claim that WebSocket delivery is durable; clients should be able to recover current state through REST APIs.
