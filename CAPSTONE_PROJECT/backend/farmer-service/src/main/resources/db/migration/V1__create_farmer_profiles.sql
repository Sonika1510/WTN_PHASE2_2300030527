CREATE TABLE farmer_profiles (
    id BINARY(16) NOT NULL,
    farm_name VARCHAR(120) NOT NULL,
    village VARCHAR(100) NOT NULL,
    district VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    bank_name VARCHAR(120) NOT NULL,
    bank_ifsc VARCHAR(20) NOT NULL,
    bank_account_number VARCHAR(40) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE farmer_crops (
    farmer_id BINARY(16) NOT NULL,
    crop VARCHAR(80) NOT NULL,
    CONSTRAINT fk_farmer_crops_profile FOREIGN KEY (farmer_id) REFERENCES farmer_profiles (id)
);
