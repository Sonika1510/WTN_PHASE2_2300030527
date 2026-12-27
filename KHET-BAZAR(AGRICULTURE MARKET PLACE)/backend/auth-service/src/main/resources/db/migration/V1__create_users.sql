CREATE TABLE users (
    id BINARY(16) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(30),
    delivery_address VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);
