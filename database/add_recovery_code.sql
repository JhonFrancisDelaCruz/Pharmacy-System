-- Run this ONLY if you already imported the old pharmastock.sql.
-- It adds the recovery code column and keeps your data.
USE pharmastock;
ALTER TABLE users ADD COLUMN recovery_hash CHAR(64) NULL;
