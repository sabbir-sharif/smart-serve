-- V1 baseline schema matching the existing SmartServe MySQL 8 database.
-- Existing environments use spring.flyway.baseline-on-migrate=true and baseline-version=1,
-- so Flyway records version 1 without re-executing this script over existing tables.

CREATE TABLE IF NOT EXISTS restaurants (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    active BIT(1) NOT NULL,
    address VARCHAR(255) NULL,
    name VARCHAR(150) NOT NULL,
    queue_prefix VARCHAR(10) NOT NULL,
    timezone VARCHAR(50) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    name VARCHAR(30) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_role_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    email VARCHAR(150) NOT NULL,
    name VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NULL,
    status ENUM('ACTIVE', 'BLOCKED', 'INACTIVE') NOT NULL,
    restaurant_id BIGINT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_email UNIQUE (email),
    CONSTRAINT fk_user_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (id),
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES roles (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS dining_tables (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    capacity INT NULL,
    qr_token VARCHAR(100) NOT NULL,
    status ENUM('AVAILABLE', 'INACTIVE', 'OCCUPIED', 'RESERVED') NOT NULL,
    table_number VARCHAR(20) NOT NULL,
    restaurant_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_dining_table_qr_token UNIQUE (qr_token),
    CONSTRAINT uk_restaurant_table_number UNIQUE (restaurant_id, table_number),
    CONSTRAINT fk_dining_table_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS menu_categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    active BIT(1) NOT NULL,
    description VARCHAR(500) NULL,
    name VARCHAR(100) NOT NULL,
    restaurant_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_menu_category_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS menu_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    available BIT(1) NOT NULL,
    description VARCHAR(1000) NULL,
    image_url VARCHAR(500) NULL,
    name VARCHAR(150) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_menu_item_category FOREIGN KEY (category_id) REFERENCES menu_categories (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS carts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    order_type ENUM('DINE_IN', 'TAKEAWAY') NOT NULL,
    status ENUM('ABANDONED', 'ACTIVE', 'CHECKED_OUT') NOT NULL,
    dining_table_id BIGINT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_cart_dining_table FOREIGN KEY (dining_table_id) REFERENCES dining_tables (id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    quantity INT NOT NULL,
    cart_id BIGINT NOT NULL,
    menu_item_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_cart_item_cart_menu_item UNIQUE (cart_id, menu_item_id),
    CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id) REFERENCES carts (id),
    CONSTRAINT fk_cart_item_menu_item FOREIGN KEY (menu_item_id) REFERENCES menu_items (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    notes VARCHAR(500) NULL,
    order_number VARCHAR(30) NOT NULL,
    order_type ENUM('DINE_IN', 'TAKEAWAY') NOT NULL,
    queue_business_date DATE NULL,
    queue_serial VARCHAR(20) NULL,
    status ENUM('CANCELLED', 'COMPLETED', 'PLACED', 'PREPARING', 'READY', 'REJECTED', 'WAITING') NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,
    customer_id BIGINT NULL,
    dining_table_id BIGINT NULL,
    restaurant_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_order_number UNIQUE (order_number),
    CONSTRAINT uk_order_restaurant_date_serial UNIQUE (restaurant_id, queue_business_date, queue_serial),
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES users (id),
    CONSTRAINT fk_order_dining_table FOREIGN KEY (dining_table_id) REFERENCES dining_tables (id),
    CONSTRAINT fk_order_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    item_name VARCHAR(150) NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    menu_item_id BIGINT NULL,
    order_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_item_menu_item FOREIGN KEY (menu_item_id) REFERENCES menu_items (id),
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES orders (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_status_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    changed_at DATETIME(6) NOT NULL,
    new_status ENUM('CANCELLED', 'COMPLETED', 'PLACED', 'PREPARING', 'READY', 'REJECTED', 'WAITING') NOT NULL,
    note VARCHAR(500) NULL,
    old_status ENUM('CANCELLED', 'COMPLETED', 'PLACED', 'PREPARING', 'READY', 'REJECTED', 'WAITING') NULL,
    changed_by_user_id BIGINT NULL,
    order_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_status_history_changed_by FOREIGN KEY (changed_by_user_id) REFERENCES users (id),
    CONSTRAINT fk_order_status_history_order FOREIGN KEY (order_id) REFERENCES orders (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS queue_daily_counters (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    business_date DATE NOT NULL,
    last_serial INT NOT NULL,
    restaurant_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_queue_counter_restaurant_date UNIQUE (restaurant_id, business_date),
    CONSTRAINT fk_queue_counter_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL,
    payment_method ENUM('CASH', 'ONLINE') NOT NULL,
    payment_status ENUM('FAILED', 'PENDING', 'REFUNDED', 'SUCCEEDED') NOT NULL,
    transaction_reference VARCHAR(100) NULL,
    order_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_payment_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders (id)
) ENGINE=InnoDB;
