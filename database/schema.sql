-- Blood Bank Management System — MySQL Schema
-- Matches the JPA entities in src/main/java/com/hapms/bloodbank/model/

CREATE TABLE donors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    blood_type VARCHAR(3) NOT NULL,
    date_of_birth DATE NOT NULL,
    last_donation_date DATE NULL,
    eligible BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_blood_type CHECK (blood_type IN ('A+','A-','B+','B-','AB+','AB-','O+','O-'))
);

CREATE TABLE blood_inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    blood_type VARCHAR(3) NOT NULL,
    collection_date DATE NOT NULL,
    expiration_date DATE NOT NULL,
    donor_id BIGINT NOT NULL,
    status ENUM('AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED') NOT NULL DEFAULT 'AVAILABLE',
    CONSTRAINT chk_inv_blood_type CHECK (blood_type IN ('A+','A-','B+','B-','AB+','AB-','O+','O-')),
    FOREIGN KEY (donor_id) REFERENCES donors(id)
);

-- Indexes supporting the app's most frequent queries (available-unit
-- lookups by blood type, and eligible-donor lookups by blood type) —
-- both hit on every inventory-count and donor-matching request.
CREATE INDEX idx_inventory_bloodtype_status ON blood_inventory(blood_type, status);
CREATE INDEX idx_donors_bloodtype_eligible ON donors(blood_type, eligible);
CREATE INDEX idx_inventory_expiration ON blood_inventory(expiration_date);

-- Application-level DB user with least-privilege access (used by the
-- backend's connection pool) rather than connecting as root — narrows
-- the blast radius if application credentials were ever compromised.
-- CREATE USER 'bloodbank_app'@'%' IDENTIFIED BY '<use a secrets manager, not a literal password here>';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON bloodbank.* TO 'bloodbank_app'@'%';
