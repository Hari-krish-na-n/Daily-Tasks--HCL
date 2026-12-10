# Day 22 — Verification Status, ACID Matrix & Manual Capture Guide

**Checked Date:** 2026-12-10  
**Target Database Engine:** MySQL 8.0+ (`InnoDB` storage engine)

---

## 1. Local Environment & Execution Disclosure

The workstation environment was inspected before finalizing Day 22:
- `mysql` CLI: **NOT FOUND**
- `mysqld` Server: **NOT FOUND**
- `mysqlsh`: **NOT FOUND**
- `docker`: **NOT FOUND**
- Windows MySQL / MariaDB services: **None found**

Because no MySQL server or two live independent MySQL client terminals exist in this environment:
- **Live SQL Execution Status:** **NOT RUN**
- **Two-Session Concurrency Test (`LOST-UPDATE-DEMO.md`):** **NOT EXECUTED** (requires two separate running MySQL client connections `Session 1` and `Session 2` against a live InnoDB server)
- **Screenshots (`sample-output.png` and `evidence/*.png`):** **NOT CAPTURED** (no fabricated terminal outputs or synthetic PNGs were created)

---

## 2. Static Script Validation Completed

1. **`sql/schema.sql` & `sql/seed.sql`:**
   - Repeatable setup (`DROP DATABASE IF EXISTS hcl_day22_transactions; CREATE DATABASE ...`).
   - Uses `ENGINE=InnoDB`, `DECIMAL(12, 2)` for balances/transfers, `CHECK (balance >= 0)`, `CHECK (amount > 0)`, `CHECK (sender_account_id <> receiver_account_id)`, and valid FKs (`accounts` 101..104 totaling ₹92,000.00).
2. **`sql/bank-transfer.sql`:**
   - Checks `@@autocommit` and `@@transaction_isolation` cleanly without touching `GLOBAL` settings.
   - Zero DDL statements inside any `START TRANSACTION` block.
   - **Part A (`COMMIT`):** Transfers ₹10,000.00 (`101 -> 102`: `50000 -> 40000`, `25000 -> 35000`), logs transfer, commits.
   - **Part B (`ROLLBACK`):** Debits `101` by ₹5,000.00 (`40000 -> 35000`), shows partial state, rolls back to exact pre-failure balances (`101 = 40000`, `103 = 12000`).
   - **Part C (`SAVEPOINT`):** Transfers ₹2,000.00 (`101 -> 104`: `40000 -> 38000`, `5000 -> 7000`), sets `SAVEPOINT after_valid_transfer`, deducts ₹500.00 from `104`, runs `ROLLBACK TO SAVEPOINT after_valid_transfer`, releases savepoint, commits (`101 = 38000`, `104 = 7000`, total conserved across 4 accounts = `92000.00`).
3. **`sql/auction-transactions.sql`:**
   - Completely isolated database (`hcl_day22_auction_tx`) preserving Days 1–20 and assuming no Day 21 changes.
   - Applies `SELECT ... FOR UPDATE` on `auctions` and `bidders`, places bid `5001` (`125000.00`) + FR6 5-minute anti-sniping extension (`12:00:00 -> 12:05:00`) + `COMMIT`, then tests controlled FR4 failure (`125200.00 < 125500.00`) + `ROLLBACK`.

---

## 3. ACID Verification Matrix (Bank Transfer Lab)

| ACID Property | How the Bank Transfer Lab Demonstrates It | Verification Scope |
|---|---|---|
| **Atomicity** | Part A executes sender debit, receiver credit, and `transfer_logs` insert together; Part B rolls back an incomplete debit so ₹5,000 never vanishes. | Scripted & statically verified (**NOT RUN** live yet) |
| **Consistency** | `CHECK (balance >= 0)`, `CHECK (amount > 0)`, `CHECK (sender_account_id <> receiver_account_id)`, and `SUM(balance) = 92000.00` before and after Parts A–C. | Scripted & statically verified (**NOT RUN** live yet) |
| **Isolation** | `SELECT ... FOR UPDATE` in `bank-transfer.sql` & `LOST-UPDATE-DEMO.md` locks target account rows until `COMMIT`/`ROLLBACK`. | Full two-session conflict test requires manual Session 1 + Session 2 execution |
| **Durability** | Committed balances remain persisted in InnoDB storage after `COMMIT` in Part A and Part C across fresh queries/connections. | Requires live MySQL server execution |

---

## 4. Manual Execution & Screenshot Capture Commands

Once MySQL 8.0+ is installed locally:

```bash
cd Day-22/day22-transactions/sql

# 1. Run Bank Transfer Lab (COMMIT, ROLLBACK, SAVEPOINT)
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -u root -p -t < bank-transfer.sql

# 2. Run Isolated Online Auction System Transaction Lab
mysql -u root -p -t < auction-transactions.sql
```

### Two-Session Manual Commands (`LOST-UPDATE-DEMO.md`)
Open **two separate terminal windows** (`Terminal A = Session 1`, `Terminal B = Session 2`), run the setup block from [`../concepts/LOST-UPDATE-DEMO.md`](../concepts/LOST-UPDATE-DEMO.md), and step through **Part A** (unsafe read-modify-write causing `700.00`) and **Part B** (`SELECT ... FOR UPDATE` blocking Session 2 until Session 1 `COMMIT`s, preserving `500.00`).

### Screenshots to Capture Locally (No Passwords Visible)
- Main summary screenshot: `Day-22/day22-transactions/sample-output.png`
- Optional detailed captures in `evidence/`:
  - `evidence/commit-output.png`
  - `evidence/rollback-output.png`
  - `evidence/savepoint-output.png`
  - `evidence/session-1-lock.png`
  - `evidence/session-2-wait.png`
  - `evidence/auction-transaction-output.png`
