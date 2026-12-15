-- Run once on an existing PharmaStock database after making a backup.
USE pharmastock;

ALTER TABLE users MODIFY COLUMN role VARCHAR(20) NOT NULL DEFAULT 'STAFF';

-- The previous first-time Admin was stored as PHARMACIST. Promote the earliest
-- legacy Pharmacist only when no ADMIN exists; all other legacy accounts become Staff.
UPDATE users SET role='ADMIN'
WHERE role='PHARMACIST'
  AND NOT EXISTS (SELECT 1 FROM users WHERE role='ADMIN')
  AND user_id=(SELECT owner_id FROM (SELECT MIN(user_id) owner_id
      FROM users WHERE role='PHARMACIST') AS legacy_owner);

UPDATE users SET role='STAFF' WHERE role IN ('PHARMACIST','CASHIER');

-- Enforce one Admin account at database level.
ALTER TABLE users
  ADD COLUMN admin_slot TINYINT
    GENERATED ALWAYS AS (CASE WHEN role='ADMIN' THEN 1 ELSE NULL END) STORED,
  ADD UNIQUE KEY uq_single_admin (admin_slot);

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
