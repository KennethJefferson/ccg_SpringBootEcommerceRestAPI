-- V3: Add Role Column to Users Table
-- Adds role-based access control support

ALTER TABLE users
ADD COLUMN role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER' AFTER password;

-- Add index for role-based queries
CREATE INDEX idx_users_role ON users(role);
