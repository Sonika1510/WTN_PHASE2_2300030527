CREATE TABLE notifications (
    id BINARY(16) NOT NULL PRIMARY KEY,
    event_id BINARY(16) NOT NULL,
    recipient_id BINARY(16) NOT NULL,
    recipient_role VARCHAR(20) NOT NULL,
    order_id BINARY(16) NOT NULL,
    type VARCHAR(40) NOT NULL,
    message VARCHAR(240) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    read_at TIMESTAMP(6),
    CONSTRAINT uq_notifications_event_recipient UNIQUE (event_id, recipient_id),
    INDEX ix_notifications_recipient_created (recipient_id, created_at),
    INDEX ix_notifications_unread (recipient_id, read_at)
);

CREATE TABLE notification_event_receipts (
    event_id BINARY(16) NOT NULL PRIMARY KEY,
    topic VARCHAR(40) NOT NULL,
    processed_at TIMESTAMP(6) NOT NULL
);
