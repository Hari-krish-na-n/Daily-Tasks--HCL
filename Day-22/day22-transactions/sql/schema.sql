-- =============================================================================
-- Day 22: Database Transactions — Bank Transfer Lab Schema (MySQL 8.0+ / InnoDB)
-- File: schema.sql
--
-- Purpose: Creates `hcl_day22_transactions` with `accounts` and `transfer_logs`
--          using InnoDB (required for COMMIT, ROLLBACK, SAVEPOINT, and row locks)
--          and DECIMAL(12, 2) for exact financial precision.
-- =============================================================================

DROP DATABASE IF EXISTS hcl_day22_transactions;
CREATE DATABASE hcl_day22_transactions
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hcl_day22_transactions;

-- 1. Bank Accounts Table (InnoDB supports ACID transactions & row-level locks)
CREATE TABLE accounts (
    account_id     INT            PRIMARY KEY,
    account_holder VARCHAR(100)   NOT NULL,
    balance        DECIMAL(12, 2) NOT NULL CHECK (balance >= 0),
    created_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Transfer Audit Log Table (Verifies transfer rules and historical trail)
CREATE TABLE transfer_logs (
    transfer_id         INT            AUTO_INCREMENT PRIMARY KEY,
    sender_account_id   INT            NOT NULL,
    receiver_account_id INT            NOT NULL,
    amount              DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    transfer_status     VARCHAR(20)    NOT NULL CHECK (transfer_status IN ('COMMITTED', 'FAILED')),
    remarks             VARCHAR(255)   NULL,
    transferred_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_different_accounts CHECK (sender_account_id <> receiver_account_id),
    CONSTRAINT fk_transfer_sender   FOREIGN KEY (sender_account_id)   REFERENCES accounts (account_id),
    CONSTRAINT fk_transfer_receiver FOREIGN KEY (receiver_account_id) REFERENCES accounts (account_id)
) ENGINE=InnoDB;
