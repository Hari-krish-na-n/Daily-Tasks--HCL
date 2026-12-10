-- =============================================================================
-- Day 22: Database Transactions — Seed Data (MySQL 8.0+ / InnoDB)
-- File: seed.sql
-- Purpose: Inserts 4 sample accounts totaling INR 92,000.00 across the bank.
-- =============================================================================

USE hcl_day22_transactions;

INSERT INTO accounts (account_id, account_holder, balance) VALUES
    (101, 'Aarav Sharma',  50000.00),
    (102, 'Meera Nair',    25000.00),
    (103, 'Vikram Menon',  12000.00),
    (104, 'Priya Iyer',     5000.00);

-- Confirm initial balances and total bank funds (expected sum: 92000.00)
SELECT account_id, account_holder, balance, created_at
FROM accounts
ORDER BY account_id;

SELECT SUM(balance) AS initial_total_bank_balance
FROM accounts;
