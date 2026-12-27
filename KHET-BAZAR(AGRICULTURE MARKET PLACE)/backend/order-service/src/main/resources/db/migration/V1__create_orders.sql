CREATE TABLE cart_items (
    id BINARY(16) NOT NULL PRIMARY KEY,
    buyer_id BINARY(16) NOT NULL,
    product_id BINARY(16) NOT NULL,
    quantity_kg DECIMAL(12,3) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT uq_cart_buyer_product UNIQUE (buyer_id, product_id),
    INDEX ix_cart_buyer (buyer_id)
);

CREATE TABLE marketplace_orders (
    id BINARY(16) NOT NULL PRIMARY KEY,
    buyer_id BINARY(16) NOT NULL,
    buyer_role VARCHAR(20) NOT NULL,
    farmer_id BINARY(16) NOT NULL,
    total DECIMAL(14,2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    INDEX ix_orders_buyer (buyer_id, created_at),
    INDEX ix_orders_farmer (farmer_id, created_at),
    INDEX ix_orders_status (status)
);

CREATE TABLE order_lines (
    id BINARY(16) NOT NULL PRIMARY KEY,
    order_id BINARY(16) NOT NULL,
    product_id BINARY(16) NOT NULL,
    product_name VARCHAR(160) NOT NULL,
    quantity_kg DECIMAL(12,3) NOT NULL,
    price_per_kg DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(14,2) NOT NULL,
    CONSTRAINT fk_order_lines_order FOREIGN KEY (order_id) REFERENCES marketplace_orders(id),
    INDEX ix_order_lines_order (order_id),
    INDEX ix_order_lines_product (product_id)
);

CREATE TABLE order_timeline (
    id BINARY(16) NOT NULL PRIMARY KEY,
    order_id BINARY(16) NOT NULL,
    status VARCHAR(30) NOT NULL,
    occurred_at TIMESTAMP(6) NOT NULL,
    note VARCHAR(300),
    CONSTRAINT fk_timeline_order FOREIGN KEY (order_id) REFERENCES marketplace_orders(id),
    INDEX ix_timeline_order (order_id, occurred_at)
);

CREATE TABLE processed_events (
    event_id BINARY(16) NOT NULL PRIMARY KEY,
    topic VARCHAR(40) NOT NULL,
    processed_at TIMESTAMP(6) NOT NULL
);

CREATE TABLE order_outbox (
    id BINARY(16) NOT NULL PRIMARY KEY,
    topic VARCHAR(40) NOT NULL,
    payload JSON NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    published_at TIMESTAMP(6),
    INDEX ix_order_outbox_pending (published_at, created_at)
);
