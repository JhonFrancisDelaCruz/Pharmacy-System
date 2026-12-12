-- Run this ONCE in phpMyAdmin (SQL tab) if you imported an older pharmastock.sql.
-- It adds the shelf map columns and the tables for missed sales, interaction
-- warnings, bundles, purchase orders and stock actions.
USE pharmastock;
ALTER TABLE products ADD COLUMN rack CHAR(1) NULL, ADD COLUMN shelf_level TINYINT NULL;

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

-- SAMPLE interaction data for the demo. Have a pharmacist confirm and extend this list.
INSERT INTO drug_interactions (drug_a, drug_b, warning) VALUES
('Ibuprofen', 'Aspirin',  'Together they can raise the risk of stomach bleeding.'),
('Ibuprofen', 'Losartan', 'Ibuprofen can weaken the blood pressure medicine and strain the kidneys.'),
('Mefenamic', 'Aspirin',  'Together they can raise the risk of stomach bleeding.'),
('Warfarin',  'Aspirin',  'Together they can cause serious bleeding.');
