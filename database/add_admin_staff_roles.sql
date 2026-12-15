-- Migrate roles to ADMIN / STAFF and ensure audit_log exists.
-- Run once in phpMyAdmin after backing up.

USE pharmastock;

-- Widen role column so ADMIN / STAFF (and legacy values) all fit
ALTER TABLE users
    MODIFY COLUMN role VARCHAR(20) NOT NULL DEFAULT 'STAFF';

-- Map legacy values
UPDATE users SET role = 'ADMIN' WHERE role IN ('ADMIN', 'admin');
UPDATE users SET role = 'STAFF' WHERE role IN ('PHARMACIST', 'CASHIER', 'STAFF', 'pharmacist', 'cashier');

-- Keep at least one admin if none left (optional: first active user)
-- UPDATE users SET role = 'ADMIN' WHERE user_id = (
--   SELECT id FROM (SELECT MIN(user_id) AS id FROM users WHERE active = 1) t
-- ) AND NOT EXISTS (SELECT 1 FROM users WHERE role = 'ADMIN');

CREATE TABLE IF NOT EXISTS audit_log (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NULL,
  username VARCHAR(50) NULL,
  action VARCHAR(100) NOT NULL,
  details VARCHAR(500) NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX (created_at),
  INDEX (user_id)
);
