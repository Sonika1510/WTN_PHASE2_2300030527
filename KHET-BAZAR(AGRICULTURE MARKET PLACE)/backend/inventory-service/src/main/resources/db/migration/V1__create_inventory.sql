CREATE TABLE product_stock (
    product_id BINARY(16) NOT NULL,
    farmer_id BINARY(16) NOT NULL,
    available_kg DECIMAL(12, 3) NOT NULL,
    reserved_kg DECIMAL(12, 3) NOT NULL,
    version BIGINT NOT NULL,
    PRIMARY KEY (product_id),
    INDEX idx_product_stock_farmer (farmer_id)
);

CREATE TABLE stock_reservations (
    order_id BINARY(16) NOT NULL,
    status VARCHAR(16) NOT NULL,
    reserved_at TIMESTAMP(6) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    version BIGINT NOT NULL,
    PRIMARY KEY (order_id),
    INDEX idx_stock_reservation_expiry (status, expires_at)
);

CREATE TABLE reservation_items (
    id BINARY(16) NOT NULL,
    order_id BINARY(16) NOT NULL,
    product_id BINARY(16) NOT NULL,
    quantity_kg DECIMAL(12, 3) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_reservation_items_order (order_id, product_id),
    CONSTRAINT fk_reservation_items_order FOREIGN KEY (order_id) REFERENCES stock_reservations (order_id),
    CONSTRAINT fk_reservation_items_stock FOREIGN KEY (product_id) REFERENCES product_stock (product_id)
);

CREATE TABLE processed_events (
    event_id BINARY(16) NOT NULL,
    type VARCHAR(40) NOT NULL,
    processed_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (event_id)
);

CREATE TABLE inventory_outbox (
    id BINARY(16) NOT NULL,
    topic VARCHAR(40) NOT NULL,
    payload JSON NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    published_at TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_inventory_outbox_pending (published_at, created_at)
);
