CREATE TABLE order_finality (
    order_id BINARY(16) NOT NULL,
    status VARCHAR(16) NOT NULL,
    first_seen_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (order_id)
);
