ALTER TABLE products ADD COLUMN creation_key VARCHAR(100) NULL;
CREATE UNIQUE INDEX ux_products_farmer_creation_key ON products(farmer_id, creation_key);
