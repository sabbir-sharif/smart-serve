# SmartServe — Decisions and Open Questions

## Confirmed
- Product name: SmartServe.
- Scope: one restaurant.
- Both dine-in and takeaway workflows.
- Architecture: modular monolith.
- MySQL is used directly on the developer machine; no MySQL container migration is planned now.
- Spring Boot app already starts successfully and connects to MySQL.
- Daily queue serial resets per restaurant business date.
- Permanent order number is separate from the daily queue serial.
- Example queue serial: `A-001`, `A-002`, ...
- Historical orders retain their original queue serial and business date.
- Proposed restaurant timezone default: `Asia/Dhaka`, configurable.
- Java 21 and Maven.

## Still unresolved — ask before implementing relevant behavior
1. One shared queue for dine-in and takeaway, or separate queues?
2. Can customers order as guests, or must they register/login?
3. Do cancelled/rejected orders consume serials? Recommended: never reuse serials.
4. When is payment taken: before kitchen acceptance, after acceptance, or at completion? How does cash work?
5. Does the business date roll over at midnight or at a configured closing time?
6. Can a customer have multiple active carts, or only one active cart per order type/table context?

## Working recommendations (not confirmed decisions)
- Never reuse an allocated queue serial; gaps are safer than reassigning a number customers may already have seen.
- Use one active cart per customer and order context, unless a concrete use case requires more.
- Keep payment attempts as separate records with idempotency keys.
- Let REST endpoints return current authoritative state even when WebSocket updates are missed.
