ALTER TABLE payments
    ADD COLUMN settlement_status VARCHAR(20) NOT NULL DEFAULT 'CAPTURED',
    ADD COLUMN settlement_at TIMESTAMP(6);
