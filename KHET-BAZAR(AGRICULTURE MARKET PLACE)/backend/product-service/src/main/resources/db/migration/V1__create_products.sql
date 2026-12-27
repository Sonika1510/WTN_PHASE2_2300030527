CREATE TABLE products (
    id BINARY(16) NOT NULL,
    farmer_id BINARY(16) NOT NULL,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(20) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    price_per_kg DECIMAL(12, 2) NOT NULL,
    minimum_order_quantity_kg DECIMAL(10, 3) NOT NULL,
    organic BOOLEAN NOT NULL,
    harvest_date DATE NOT NULL,
    image VARCHAR(2048),
    farmer_district VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    INDEX idx_products_search (active, category, organic, price_per_kg, farmer_district)
);
