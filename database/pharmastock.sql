-- PharmaStock database. Import once in phpMyAdmin (Import tab).
CREATE DATABASE IF NOT EXISTS pharmastock;
USE pharmastock;

CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20) NOT NULL DEFAULT 'STAFF',
    admin_slot    TINYINT GENERATED ALWAYS AS (CASE WHEN role = 'ADMIN' THEN 1 ELSE NULL END) STORED,
    UNIQUE KEY uq_single_admin (admin_slot),
    active        TINYINT      NOT NULL DEFAULT 1,
    must_change_password TINYINT NOT NULL DEFAULT 0,
    recovery_hash VARCHAR(255) NULL,
    failed_logins     INT      NOT NULL DEFAULT 0,
    locked_until      DATETIME NULL,
    pin_failures      INT      NOT NULL DEFAULT 0,
    pin_locked_until  DATETIME NULL
);

CREATE TABLE suppliers (
    supplier_id    INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL UNIQUE,
    contact_person VARCHAR(100) NOT NULL,
    phone          VARCHAR(30)  NOT NULL,
    address        VARCHAR(200) NOT NULL
);

CREATE TABLE products (
    product_id    INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)  NOT NULL UNIQUE,
    category      VARCHAR(50)   NOT NULL,
    price         DECIMAL(10,2) NOT NULL,
    reorder_level INT           NOT NULL,
    active        TINYINT       NOT NULL DEFAULT 1,
    rack          CHAR(1)       NULL,      -- shelf map: rack A-D
    shelf_level   TINYINT       NULL       -- shelf map: level 1-4
);

CREATE TABLE batches (
    batch_id     INT AUTO_INCREMENT PRIMARY KEY,
    product_id   INT         NOT NULL,
    supplier_id  INT         NOT NULL,
    batch_number VARCHAR(50) NOT NULL,
    quantity     INT         NOT NULL,
    expiry_date  DATE        NULL,
    UNIQUE (product_id, batch_number),
    FOREIGN KEY (product_id)  REFERENCES products(product_id),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE sales (
    sale_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id   INT           NOT NULL,
    sale_date DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total     DECIMAL(10,2) NOT NULL,
    cash      DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE sale_items (
    sale_item_id INT AUTO_INCREMENT PRIMARY KEY,
    sale_id      INT           NOT NULL,
    batch_id     INT           NOT NULL,
    quantity     INT           NOT NULL,
    price        DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (sale_id)  REFERENCES sales(sale_id),
    FOREIGN KEY (batch_id) REFERENCES batches(batch_id)
);

-- Expired stock that was removed from the shelf
CREATE TABLE disposals (
    disposal_id INT AUTO_INCREMENT PRIMARY KEY,
    batch_id    INT           NOT NULL,
    quantity    INT           NOT NULL,
    loss        DECIMAL(10,2) NOT NULL,
    disposed_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (batch_id) REFERENCES batches(batch_id)
);

-- Customer asked for a medicine that was out of stock
CREATE TABLE missed_sales (
    missed_id     INT AUTO_INCREMENT PRIMARY KEY,
    product_id    INT          NULL,
    medicine_name VARCHAR(100) NOT NULL,
    quantity      INT          NOT NULL DEFAULT 1,
    noted_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Pairs that should not be sold together without a pharmacist check.
-- drug_a / drug_b are matched against the medicine name (part of the name is enough).
CREATE TABLE drug_interactions (
    interaction_id INT AUTO_INCREMENT PRIMARY KEY,
    drug_a         VARCHAR(100) NOT NULL,
    drug_b         VARCHAR(100) NOT NULL,
    warning        VARCHAR(255) NOT NULL
);

CREATE TABLE bundles (
    bundle_id INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE bundle_items (
    bundle_item_id INT AUTO_INCREMENT PRIMARY KEY,
    bundle_id      INT NOT NULL,
    product_id     INT NOT NULL,
    quantity       INT NOT NULL,
    FOREIGN KEY (bundle_id)  REFERENCES bundles(bundle_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE purchase_orders (
    po_id       INT AUTO_INCREMENT PRIMARY KEY,
    supplier_id INT           NOT NULL,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total       DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE purchase_order_items (
    po_item_id INT AUTO_INCREMENT PRIMARY KEY,
    po_id      INT           NOT NULL,
    product_id INT           NOT NULL,
    quantity   INT           NOT NULL,
    unit_cost  DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (po_id)      REFERENCES purchase_orders(po_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- What the owner did about slow-moving stock (Alerts screen)
CREATE TABLE stock_actions (
    action_id INT AUTO_INCREMENT PRIMARY KEY,
    batch_id  INT          NOT NULL,
    action    VARCHAR(60)  NOT NULL,
    noted_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (batch_id) REFERENCES batches(batch_id)
);

-- Shelves of the shelf map. Each shelf is named rack letter + number (A1, A2, B3 ...).
-- Use the "Add shelf" button on the Shelf map screen to add more.
CREATE TABLE IF NOT EXISTS shelves (
    rack   CHAR(1) NOT NULL,
    number TINYINT NOT NULL,
    PRIMARY KEY (rack, number)
);
INSERT IGNORE INTO shelves (rack, number) VALUES
    ('A',1),('A',2),('A',3),('A',4),('B',1),('B',2),('B',3),('B',4),
    ('C',1),('C',2),('C',3),('C',4),('D',1),('D',2),('D',3),('D',4);

-- No public account registration. First launch opens the one-time Admin Setup screen.

-- Sample data for testing only. Replace with real data.
INSERT INTO suppliers (name, contact_person, phone, address) VALUES
('Sample Supplier A', 'Contact A', '09000000001', 'Sample Address A'),
('Sample Supplier B', 'Contact B', '09000000002', 'Sample Address B');

INSERT INTO products (name, category, price, reorder_level, rack, shelf_level) VALUES
('Paracetamol 500 mg', 'Pain reliever', 3.00, 50, 'A', 1),
('Amoxicillin 500 mg', 'Antibiotic', 9.50, 40, 'B', 1),
('Cetirizine 10 mg', 'Antihistamine', 6.00, 30, 'B', 2),
('Ascorbic Acid 500 mg', 'Vitamins', 2.50, 100, 'C', 1),
('Ibuprofen 400 mg', 'Pain reliever', 5.00, 30, 'A', 2),
('Aspirin 80 mg', 'Pain reliever', 2.00, 30, 'A', 2),
('Metformin 500 mg', 'Maintenance', 4.00, 40, 'C', 2);

INSERT INTO batches (product_id, supplier_id, batch_number, quantity, expiry_date) VALUES
(1, 1, 'PCM-031', 18,  DATE_ADD(CURDATE(), INTERVAL 250 DAY)),
(2, 1, 'AMX-014', 24,  DATE_SUB(CURDATE(), INTERVAL 11 DAY)),
(2, 1, 'AMX-015', 120, DATE_ADD(CURDATE(), INTERVAL 400 DAY)),
(3, 2, 'CTZ-007', 40,  DATE_ADD(CURDATE(), INTERVAL 35 DAY)),
(3, 2, 'CTZ-008', 60,  DATE_ADD(CURDATE(), INTERVAL 500 DAY)),
(4, 2, 'ASC-002', 350, DATE_ADD(CURDATE(), INTERVAL 600 DAY)),
(5, 1, 'IBU-012', 80,  DATE_ADD(CURDATE(), INTERVAL 450 DAY)),
(6, 1, 'ASP-006', 90,  DATE_ADD(CURDATE(), INTERVAL 420 DAY)),
(7, 2, 'MET-001', 0,   DATE_ADD(CURDATE(), INTERVAL 500 DAY));

INSERT INTO bundles (name) VALUES ('Fever kit'), ('Cough and cold');
INSERT INTO bundle_items (bundle_id, product_id, quantity) VALUES
(1, 1, 6), (1, 4, 2),
(2, 3, 3), (2, 4, 3);

-- SAMPLE interaction data for the demo. Have a pharmacist confirm and extend this list.
INSERT INTO drug_interactions (drug_a, drug_b, warning) VALUES
('Ibuprofen', 'Aspirin',  'Together they can raise the risk of stomach bleeding.'),
('Ibuprofen', 'Losartan', 'Ibuprofen can weaken the blood pressure medicine and strain the kidneys.'),
('Mefenamic', 'Aspirin',  'Together they can raise the risk of stomach bleeding.'),
('Warfarin',  'Aspirin',  'Together they can cause serious bleeding.');

