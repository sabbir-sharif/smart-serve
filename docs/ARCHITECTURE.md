# SmartServe — Architecture Baseline

## Architecture style
Feature-based modular monolith. One Spring Boot deployable application, one MySQL source of truth, clear internal module boundaries. Do not split into microservices.

## High-level flow
Client (web/mobile/Postman)
  -> REST API / WebSocket
  -> Spring Boot feature modules
  -> MySQL
  -> Redis where justified for cache/coordination
  -> WebSocket notification after successful transaction commit

## Planned modules
- auth: authentication, token lifecycle, security integration
- user: user profile and role association
- restaurant: restaurant settings and timezone
- diningtable: physical tables and QR identity
- menu: categories, items, availability
- cart: active cart and cart items
- order: order creation, lifecycle, history, snapshots
- queue: daily queue counter and serial allocation
- kitchen: kitchen-facing order queries and transition requests
- payment: payment attempts, simulation, idempotency
- notification: WebSocket events and delivery
- reporting: administrative summaries
- common: configuration, exceptions, response envelope, validation, shared enums/utilities

## Layer responsibilities
- Controller: HTTP mapping, request/response DTOs, status codes.
- Service: business rules, authorization checks, transaction boundaries, module orchestration.
- Repository: database access and locking queries.
- Entity: persistence mapping and simple domain state; avoid embedding multi-step workflows.
- DTO/Mapper: API boundary and entity conversion.

## Transaction and event rule
Order creation, order items, queue allocation, and initial status history must be consistent in a transaction. Persist authoritative state first. Publish WebSocket notifications only after commit. REST endpoints remain the recovery mechanism if a client misses a WebSocket message.

## Persistence
MySQL is the source of truth. Use foreign keys, unique constraints, and transactions. Redis is optional supporting infrastructure, never the sole store for orders or queue serials.

## Queue concurrency
Lock the daily counter row during allocation. The `(restaurant_id, business_date)` row must be unique. Handle concurrent creation of the first row for a date safely (for example, database-supported insert/upsert followed by row lock). Increment and order creation must be in a transaction. Enforce unique `(restaurant_id, queue_business_date, queue_serial)` on orders as a final safeguard.

## Security
Use JWT-based authentication and role-based authorization in the planned security phase. Validate ownership of customer orders and restrict kitchen/admin actions by role. Never trust a customer-supplied price, role, status, queue serial, or order number.

## Package structure
Use the existing root package discovered in the repository. Expected feature-based structure:

```text
com.smartserve
├── auth
├── user
├── restaurant
├── diningtable
├── menu
├── cart
├── order
├── queue
├── kitchen
├── payment
├── notification
├── reporting
└── common
```

Within features, use focused subpackages such as `controller`, `service`, `repository`, `entity`, `dto`, and `mapper` where needed. Do not create empty packages for every future module unless the current task requires them.
