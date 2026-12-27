ALTER TABLE stock_reservations
    ADD COLUMN buyer_id BINARY(16),
    ADD COLUMN farmer_id BINARY(16);
