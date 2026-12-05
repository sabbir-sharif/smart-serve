# SmartServe — Development Roadmap

This roadmap is staged. Complete and verify one phase before moving on.

## Phase 0 — Product requirements
- PRD, scope, actors, workflows, acceptance criteria.
- Status: completed in project planning.

## Phase 1 — Architecture and database design
- Modular monolith, module boundaries, ER design, constraints, queue strategy.
- Status: design baseline prepared; unresolved business decisions remain.

## Phase 2 — Project setup and foundation
- 2.1 Verify generated Spring Initializr project and Java/Maven setup.
- 2.2 Application configuration and profiles.
- 2.3 Standard API response envelope.
- 2.4 Global exception handling.
- 2.5 Request validation.
- 2.6 Persistence/schema migration foundation.
- 2.7 Smoke tests and foundation review.
- Current status: 2.1 passed; app starts and connects to existing MySQL. Continue with 2.2. Do not recreate or replace the user's datasource configuration without inspecting it.

## Phase 3 — Core domain foundations
- Entities and repositories, reviewed incrementally.
- Restaurant/role seed data.
- Menu and table management.
- Authentication and authorization.

## Phase 4 — Cart and ordering
- Cart workflows and ownership.
- Order placement transaction.
- Permanent order number and daily queue serial.
- Status history and order item snapshots.

## Phase 5 — Kitchen workflow and payments
- Valid order transitions.
- Payment simulation and idempotency.
- Cancellation and rejection behavior.

## Phase 6 — Real-time updates
- WebSocket events.
- Publish after transaction commit.
- REST recovery endpoints.

## Phase 7 — Redis
- Add only justified cache/coordination use cases.
- Define invalidation and consistency rules.

## Phase 8 — Testing and hardening
- Unit, integration, concurrency, authorization, and API tests.
- Postman collection and API documentation.

## Phase 9 — Docker and portfolio readiness
- Dockerize application and supporting services.
- Preserve direct local MySQL workflow if desired.
- README, architecture diagram, setup instructions, demo scenarios, interview preparation.

The exact phase order may be refined after reviewing the actual repository and dependencies.
