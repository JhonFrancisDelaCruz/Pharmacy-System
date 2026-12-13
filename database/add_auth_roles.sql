-- Run this ONCE in phpMyAdmin (SQL tab) if you already imported an older pharmastock.sql.
-- (If your users table has no recovery_hash column yet, run add_recovery_code.sql first.)
-- It adds roles, the single-Admin rule, temporary-password and lock-out columns.
USE pharmastock;

ALTER TABLE users
    MODIFY password_hash VARCHAR(255) NOT NULL,
    MODIFY recovery_hash VARCHAR(255) NULL,
    ADD COLUMN role                 ENUM('ADMIN','PHARMACIST','CASHIER') NOT NULL DEFAULT 'CASHIER',
    ADD COLUMN active               TINYINT  NOT NULL DEFAULT 1,
    ADD COLUMN must_change_password TINYINT  NOT NULL DEFAULT 0,
    ADD COLUMN failed_logins        INT      NOT NULL DEFAULT 0,
    ADD COLUMN locked_until         DATETIME NULL,
    ADD COLUMN pin_failures         INT      NOT NULL DEFAULT 0,
    ADD COLUMN pin_locked_until     DATETIME NULL;

-- 1 for the Admin row, NULL for everyone else. The UNIQUE key means the
-- database itself can never hold a second Admin.
ALTER TABLE users
    ADD COLUMN admin_slot TINYINT AS (CASE WHEN role = 'ADMIN' THEN 1 ELSE NULL END) STORED,
    ADD UNIQUE KEY uq_single_admin (admin_slot);

-- Old accounts (including the demo "admin / admin123") keep their name so past sales still
-- show who made them, but they are switched off and their old password hashes no longer
-- work. The first-time Admin Setup screen appears on the next launch; the new Admin can
-- re-activate an old account from User Management (a new temporary password is issued).
UPDATE users SET full_name = 'Old demo admin' WHERE username = 'admin' AND user_id > 0;
UPDATE users SET role = 'CASHIER', active = 0, must_change_password = 1 WHERE user_id > 0;
