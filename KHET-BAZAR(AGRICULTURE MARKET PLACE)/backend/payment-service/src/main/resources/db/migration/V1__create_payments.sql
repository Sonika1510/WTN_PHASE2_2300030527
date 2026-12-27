CREATE TABLE payments (
    id BINARY(16) NOT NULL PRIMARY KEY,
    order_id BINARY(16) NOT NULL,
    buyer_id BINARY(16) NOT NULL,
    amount DECIMAL(14,2) NOT NULL,
    method VARCHAR(20) NOT NULL,
    outcome VARCHAR(20) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT uq_payments_order UNIQUE (order_id),
    INDEX ix_payments_buyer (buyer_id, created_at)
);

CREATE TABLE payment_outbox (
    id BINARY(16) NOT NULL PRIMARY KEY,
    topic VARCHAR(40) NOT NULL,
    payload JSON NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    published_at TIMESTAMP(6),
    INDEX ix_payment_outbox_pending (published_at, created_at)
);
