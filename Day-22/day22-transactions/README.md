# Day 22: Database Transactions (MySQL / InnoDB)

**Author:** Hari Krishnan  
**Training Program:** HCL Java Training — Online Auction System Track  
**Module:** `Day-22/day22-transactions`  
**Database Engine:** **MySQL 8.0+ (`InnoDB`)**

> **Environment Status Disclosure — NOT RUN Locally:**  
> Checked the workstation environment (`mysql`, `mysqld`, `mysqlsh`, `docker`, and Windows MySQL/MariaDB services are **not installed**). Live SQL runs, two-session concurrency locking tests, and PNG screenshot captures are therefore honestly marked **NOT RUN** (no outputs or screenshots were fabricated). All SQL scripts were validated statically and are ready for local execution.

---

## 1. Day 22 Objectives

- Understand **database transactions**, **ACID** properties, and **autocommit** behavior in MySQL.
- Practice `START TRANSACTION`, `BEGIN`, `COMMIT`, `ROLLBACK`, `SAVEPOINT`, `ROLLBACK TO SAVEPOINT`, and `RELEASE SAVEPOINT`.
- Build an **InnoDB Bank Transfer Lab** (`hcl_day22_transactions`) using `DECIMAL(12, 2)` for monetary precision.
- Understand MySQL's four **isolation levels** (`READ UNCOMMITTED`, `READ COMMITTED`, `REPEATABLE READ`, `SERIALIZABLE`) and concurrency anomalies (**Dirty Read**, **Non-Repeatable Read**, **Phantom Read**).
- Understand and prevent **Lost Updates** using **`SELECT ... FOR UPDATE`** row-level locking across two sessions.
- Apply locking transactions (`SELECT ... FOR UPDATE`, `COMMIT`, `ROLLBACK`) to the **Online Auction System** bid-placement workflow (`BiddingService.placeBid`).

---

## 2–6. Transactions, ACID, Commands, Autocommit & `SAVEPOINT`

Detailed conceptual explanations and examples are in [`concepts/TRANSACTIONS-CONCEPTS.md`](concepts/TRANSACTIONS-CONCEPTS.md).

- **What Is a Transaction?** A single atomic unit of SQL work that either completes every step (`COMMIT`) or undoes every step (`ROLLBACK`) so partial states (e.g., debited without credit) never survive.
- **ACID Properties:**
  - **Atomicity:** All steps succeed or fail together.
  - **Consistency:** Constraints (`CHECK`, `PK`, `FK`) and total bank money stay valid before and after transactions.
  - **Isolation:** Concurrent transactions do not corrupt intermediate state.
  - **Durability:** Committed changes survive restarts/crashes in InnoDB redo logs.
- **Commands Covered:** `START TRANSACTION`, `BEGIN`, `COMMIT`, `ROLLBACK`, `SAVEPOINT`, `ROLLBACK TO SAVEPOINT`, `RELEASE SAVEPOINT`.
- **Autocommit (`SELECT @@autocommit;`):** Default `1` commits each single SQL statement immediately; `START TRANSACTION` temporarily suspends autocommit only for the current unit of work without altering global server configuration.
- **`SAVEPOINT` vs `ROLLBACK`:** `ROLLBACK` cancels the **entire** transaction; `ROLLBACK TO SAVEPOINT` undoes only statements executed *after* that savepoint while keeping earlier valid updates ready to `COMMIT`.

---

## 7–9. Bank Transfer Lab (`hcl_day22_transactions`)

Defined in [`sql/schema.sql`](sql/schema.sql), [`sql/seed.sql`](sql/seed.sql), and [`sql/bank-transfer.sql`](sql/bank-transfer.sql):
- **Accounts Seeded:** `101 Aarav Sharma` (`50,000.00`), `102 Meera Nair` (`25,000.00`), `103 Vikram Menon` (`12,000.00`), `104 Priya Iyer` (`5,000.00`) — total bank funds = **`92,000.00`**.
- **Part A (`COMMIT`):** Transfers `10,000.00` (`101 -> 102`: `50,000 -> 40,000`, `25,000 -> 35,000`), logs into `transfer_logs`, and commits permanently.
- **Part B (Forced Failure + `ROLLBACK`):** Deducts `5,000.00` from `101` (`40,000 -> 35,000`), displays the inconsistent pre-credit state, encounters a controlled failure before crediting `103`, and runs `ROLLBACK` to restore exact initial balances (`40,000.00` and `12,000.00`).
- **Part C (`SAVEPOINT`):** Transfers `2,000.00` (`101 -> 104`: `40,000 -> 38,000`, `5,000 -> 7,000`), sets `SAVEPOINT after_valid_transfer`, applies an unwanted `500.00` deduction on `104`, rolls back to the savepoint (`104` returns to `7,000.00`), releases the savepoint, and commits (total bank balance across all 4 accounts remains **`92,000.00`**).

---

## 10–13. Isolation Levels & Concurrency Anomalies

Full guide in [`concepts/ISOLATION-LEVELS.md`](concepts/ISOLATION-LEVELS.md):
- Inspect / set session level safely: `SELECT @@transaction_isolation;` (`SET SESSION TRANSACTION ISOLATION LEVEL ...;` / `SET TRANSACTION ISOLATION LEVEL ...;`).
- **`READ UNCOMMITTED`:** Allows **Dirty Reads**, **Non-Repeatable Reads**, and **Phantom Reads**.
- **`READ COMMITTED`:** Prevents Dirty Reads; allows **Non-Repeatable Reads** and **Phantom Reads**.
- **`REPEATABLE READ` (InnoDB Default):** Prevents Dirty & Non-Repeatable Reads via MVCC transaction-start snapshots, and prevents most Phantom Reads via MVCC + Next-Key Locks.
- **`SERIALIZABLE`:** Strictest level converting plain reads into locking reads; prevents all three anomalies at the cost of lower concurrency.

---

## 14–16. Lost Update & Two-Session `SELECT ... FOR UPDATE` Guide

Full two-terminal walkthrough in [`concepts/LOST-UPDATE-DEMO.md`](concepts/LOST-UPDATE-DEMO.md):
- **Lost Update Problem (Part A):** Two sessions simultaneously read `balance = 1000.00` using MVCC snapshot reads; Session 1 commits `1000 - 200 = 800.00`, then Session 2 writes `1000 - 300 = 700.00` — silently losing Session 1's `200.00` withdrawal!
- **`SELECT ... FOR UPDATE` Fix (Part B):** Session 1 acquires an exclusive row lock inside `START TRANSACTION` (`SELECT ... FOR UPDATE`) and updates `1000 -> 800`. When Session 2 attempts `SELECT ... FOR UPDATE` on the same `account_id = 1`, InnoDB makes Session 2 **wait** until Session 1 `COMMIT`s, then Session 2 reads `800.00` and writes `500.00` — preserving both withdrawals!
- **Two-Session Execution Status:** **NOT EXECUTED** in this environment; run Terminal A and Terminal B step-by-step using [`concepts/LOST-UPDATE-DEMO.md`](concepts/LOST-UPDATE-DEMO.md).

---

## 17. Online Auction System Transaction ([`sql/auction-transactions.sql`](sql/auction-transactions.sql))

Built inside an isolated sandbox database (`hcl_day22_auction_tx`) using verified Day 18/19/20 entities (`users`, `sellers`, `bidders`, `auctions`, `bids`) without assuming Day 21 or touching Java code:
- **Critical Workflow Selected:** **Concurrent Bid Placement (`BiddingService.placeBid`)**.
- **Transaction A (`COMMIT`):** Uses `SELECT ... FOR UPDATE` on `auctions` and `bidders`, validates active status, time window, seller exclusion, and opening/minimum bid rules, inserts Bid `5001` (`125,000.00`), triggers **FR6 anti-sniping** (`11:59:00` within 120s of `12:00:00` extends deadline +5 minutes to `12:05:00`), increments `total_bids_placed`, and commits atomically.
- **Transaction B (Controlled Failure + `ROLLBACK`):** Stages a bidder counter increment on `104`, validates attempted bid `125,200.00` against required `current_bid + 500.00 = 125,500.00` (**FR4 fails**), runs `ROLLBACK`, and verifies zero partial updates remain.

---

## 18–19. Execution Instructions & Screenshot Status

```bash
cd Day-22/day22-transactions/sql

mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -u root -p -t < bank-transfer.sql
mysql -u root -p -t < auction-transactions.sql
```

- **Execution & Screenshot Status:** **NOT RUN** locally (see [`evidence/EXECUTION-RESULTS.md`](evidence/EXECUTION-RESULTS.md) for the ACID matrix and manual screenshot capture checklist for `sample-output.png` and `evidence/*.png`).
- **Captured Output:** [evidence/sample-output.png](evidence/sample-output.png) (`seed.sql` + `bank-transfer.sql` execution)

---

## 20. Learning Reflection

1. Using `InnoDB`, `DECIMAL(12, 2)`, and explicit `START TRANSACTION ... COMMIT / ROLLBACK` guarantees all-or-nothing financial updates across both bank transfers and multi-table auction bidding.
2. `REPEATABLE READ` snapshots prevent dirty and non-repeatable reads, **but application read-modify-write logic still needs pessimistic row locks (`SELECT ... FOR UPDATE`)** to eliminate lost updates under concurrent writes.
3. Wrapping bid validation, bid insertion, `current_bid` update, and FR6 anti-sniping extension inside one transaction ensures an auction can never record a bid without updating its current highest price and deadline.
