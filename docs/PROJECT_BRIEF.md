# SmartServe — Project Brief

## Product
SmartServe is a single-restaurant Smart Restaurant Ordering & Live Queue Management System.

## Goal
Provide a backend that coordinates customer ordering, kitchen processing, queue serial allocation, payment simulation, and real-time status updates for dine-in and takeaway orders.

## Initial user roles
- CUSTOMER
- ADMIN
- STAFF
- KITCHEN

## In-scope workflows
- Customer registration/login and role-based access.
- Browse menu categories and available menu items.
- Dine-in ordering associated with a restaurant table/QR identity.
- Takeaway ordering.
- Cart management.
- Place an order and allocate a permanent order number plus a daily queue serial.
- Kitchen staff view and progress orders through valid states.
- Customers retrieve order status.
- WebSocket notifications for live status/queue changes.
- Simulated cash and online payment flows with idempotency.
- Administrative menu, table, and operational management.
- Basic operational reporting.

## Out of scope for initial release
- Multiple restaurant branches / marketplace.
- Delivery rider assignment or GPS tracking.
- Real payment gateway integration.
- AI recommendations.
- Accounting, payroll, and inventory procurement.
- Microservices and Kafka unless a later requirement justifies them.

## Core quality attributes
Security, transactional consistency, concurrency safety, maintainability, testability, clear API contracts, observability, and recoverable real-time updates.
