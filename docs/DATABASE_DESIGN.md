# SmartServe — Initial Database Design

This is a baseline, not permission to generate every table immediately. Inspect the current database and reconcile before schema changes.

## Initial core tables
1. `restaurants`
2. `roles`
3. `users`
4. `dining_tables`
5. `menu_categories`
6. `menu_items`
7. `carts`
8. `cart_items`
9. `orders`
10. `order_items`
11. `order_status_history`
12. `queue_daily_counters`
13. `payments`

## Important constraints and data rules
- `roles.name` unique.
- `users.email` unique (normalize email in the service).
- `dining_tables`: unique `(restaurant_id, table_number)`; QR token unique.
- `menu_items.price`: DECIMAL, never FLOAT/DOUBLE.
- `cart_items`: unique `(cart_id, menu_item_id)` unless the final cart design requires otherwise.
- `orders.order_number` unique and permanent.
- `orders`: unique `(restaurant_id, queue_business_date, queue_serial)`.
- `queue_daily_counters`: unique `(restaurant_id, business_date)`.
- `payments.idempotency_key` unique.
- Order item snapshots (`item_name`, `unit_price`) preserve historical purchase details.
- Store business date using the restaurant's configured timezone policy.

## Initial entity inventory
- Restaurant
- Role
- User
- DiningTable
- MenuCategory
- MenuItem
- Cart
- CartItem
- Order
- OrderItem
- OrderStatusHistory
- QueueDailyCounter
- Payment

## Schema design cautions
- Decide whether `users.restaurant_id` is nullable based on the guest/customer account model; do not infer guest ordering from a nullable FK alone.
- Decide whether `orders.customer_id` is nullable based on guest ordering.
- Decide if payments are one-to-many attempts per order; current direction is to preserve multiple attempts.
- Decide whether `order_status_history.changed_by` can be null for system-generated transitions.
- Avoid `columnDefinition` unless necessary; prefer portable JPA mappings where practical.
- Review whether `BaseEntity` timestamps should use `Instant`/UTC rather than local server time. Business date is a separate restaurant-timezone concept.
- Ensure table/column names and packages match the existing codebase before creating files.
