-- =============================================================================
-- Day 22: Bank Transfer Transaction Lab (MySQL 8.0+ / InnoDB)
-- File: bank-transfer.sql
--
-- Execution Order:
--   1. mysql -u root -p < schema.sql
--   2. mysql -u root -p < seed.sql
--   3. mysql -u root -p -t < bank-transfer.sql
--
-- Covers:
--   - Session autocommit & isolation level inspection (non-global)
--   - Part A: Successful Bank Transfer using START TRANSACTION + COMMIT
--   - Part B: Controlled Failure & ROLLBACK (atomicity proof)
--   - Part C: Partial undo using SAVEPOINT + ROLLBACK TO SAVEPOINT + COMMIT
-- =============================================================================

USE hcl_day22_transactions;

-- Inspect current session autocommit and isolation level (never alter GLOBAL)
SELECT @@autocommit AS current_autocommit,
       @@transaction_isolation AS current_isolation_level;

-- =============================================================================
-- PART A: SUCCESSFUL BANK TRANSFER USING COMMIT
-- Goal: Transfer INR 10,000.00 from Account 101 (Aarav) to Account 102 (Meera)
-- Preconditions verified:
--   - Amount 10000.00 > 0
--   - Accounts 101 and 102 both exist and are distinct (101 <> 102)
--   - Sender 101 has sufficient funds (50000.00 >= 10000.00)
-- =============================================================================

START TRANSACTION;

-- Lock both rows in deterministic ascending PK order to prevent deadlocks
SELECT account_id, account_holder, balance
FROM accounts
WHERE account_id IN (101, 102)
ORDER BY account_id
FOR UPDATE;

-- Step 1: Debit sender only if balance covers transfer (50000.00 -> 40000.00)
UPDATE accounts
SET balance = balance - 10000.00
WHERE account_id = 101
  AND balance >= 10000.00;

-- Step 2: Credit receiver (25000.00 -> 35000.00)
UPDATE accounts
SET balance = balance + 10000.00
WHERE account_id = 102;

-- Step 3: Record audit trail inside the same atomic transaction
INSERT INTO transfer_logs (sender_account_id, receiver_account_id, amount, transfer_status, remarks)
VALUES (101, 102, 10000.00, 'COMMITTED', 'Part A valid transfer from 101 to 102');

-- Verify balances inside transaction before committing
SELECT account_id, account_holder, balance AS balance_before_commit
FROM accounts
WHERE account_id IN (101, 102)
ORDER BY account_id;

COMMIT;

-- Verify committed balances persist (101: 40000.00, 102: 35000.00; sum = 92000.00)
SELECT account_id, account_holder, balance AS balance_after_commit
FROM accounts
WHERE account_id IN (101, 102)
ORDER BY account_id;

-- =============================================================================
-- PART B: FORCED FAILURE USING ROLLBACK (ATOMICITY DEMONSTRATION)
-- Goal: Debit Account 101 by INR 5,000.00, trigger a controlled failure before
--       crediting Account 103, and execute ROLLBACK so no partial debit remains.
-- =============================================================================

-- Record initial balances before Part B (expected: 101 = 40000.00, 103 = 12000.00)
SELECT account_id, account_holder, balance AS balance_before_failure_demo
FROM accounts
WHERE account_id IN (101, 103)
ORDER BY account_id;

START TRANSACTION;

-- Step 1: Deduct INR 5,000.00 from sender 101 (temporary uncommitted balance: 35000.00)
UPDATE accounts
SET balance = balance - 5000.00
WHERE account_id = 101
  AND balance >= 5000.00;

-- Step 2: Show inconsistent intermediate state (sender debited, receiver NOT yet credited!)
SELECT account_id, account_holder, balance AS uncommitted_partial_state
FROM accounts
WHERE account_id IN (101, 103)
ORDER BY account_id;

-- Step 3: Controlled failure occurs before crediting receiver (e.g., invalid
-- target check / network abort). Notice if an invalid negative debit or bad FK
-- were attempted (run with `mysql -f`), MySQL rejects that statement AND we
-- roll back the entire transaction so the earlier Step 1 debit is also undone:
-- Example failing statement:
--   INSERT INTO transfer_logs (sender_account_id, receiver_account_id, amount, transfer_status)
--   VALUES (101, 9999, 5000.00, 'COMMITTED'); -- ERROR 1452 FK violation

ROLLBACK;

-- Step 4: Verify both balances match their exact pre-transaction values (40000.00 and 12000.00)
SELECT account_id, account_holder, balance AS balance_after_rollback
FROM accounts
WHERE account_id IN (101, 103)
ORDER BY account_id;

-- =============================================================================
-- PART C: SAVEPOINT & ROLLBACK TO SAVEPOINT
-- Goal: Keep a valid transfer (101 -> 104 for INR 2,000.00), create a SAVEPOINT,
--       apply an unwanted extra adjustment, roll back ONLY to the savepoint,
--       and COMMIT the valid portion.
-- =============================================================================

START TRANSACTION;

-- Valid Step 1: Transfer INR 2,000.00 from Account 101 (40000 -> 38000) to Account 104 (5000 -> 7000)
UPDATE accounts SET balance = balance - 2000.00 WHERE account_id = 101 AND balance >= 2000.00;
UPDATE accounts SET balance = balance + 2000.00 WHERE account_id = 104;
INSERT INTO transfer_logs (sender_account_id, receiver_account_id, amount, transfer_status, remarks)
VALUES (101, 104, 2000.00, 'COMMITTED', 'Part C base transfer before savepoint');

-- Create SAVEPOINT after the valid transfer
SAVEPOINT after_valid_transfer;

-- Extra experimental step (unwanted service-fee deduction on receiver 104: 7000 -> 6500)
UPDATE accounts SET balance = balance - 500.00 WHERE account_id = 104;

-- Inspect temporary balance (104 shows 6500.00)
SELECT account_id, account_holder, balance AS balance_after_extra_step
FROM accounts
WHERE account_id IN (101, 104)
ORDER BY account_id;

-- Undo ONLY the extra step after SAVEPOINT (keeps the INR 2,000.00 transfer!)
ROLLBACK TO SAVEPOINT after_valid_transfer;
RELEASE SAVEPOINT after_valid_transfer;

-- Verify valid transfer remains (101 = 38000.00, 104 = 7000.00)
SELECT account_id, account_holder, balance AS balance_after_rollback_to_savepoint
FROM accounts
WHERE account_id IN (101, 104)
ORDER BY account_id;

-- Permanently save the valid transfer
COMMIT;

-- Final Consistency Verification across all 4 accounts (total must STILL equal 92000.00!)
SELECT account_id, account_holder, balance
FROM accounts
ORDER BY account_id;

SELECT SUM(balance) AS final_total_bank_balance
FROM accounts;

SELECT * FROM transfer_logs ORDER BY transfer_id;
