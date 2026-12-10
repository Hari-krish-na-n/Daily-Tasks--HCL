# MySQL Isolation Levels & Concurrency Anomalies

**Module:** Day 22 — Transactions (`MySQL 8.0+ / InnoDB`)

---

## 1. Checking and Setting Isolation Levels Safely

Inspect the current session isolation level (without modifying `GLOBAL` configuration):
```sql
SELECT @@transaction_isolation;
-- MySQL 8.0 InnoDB default: REPEATABLE-READ
```

Set isolation level **for your current session or next transaction only**:
```sql
-- Affects only your current connection/session:
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;

-- Or affects ONLY the single next transaction in your session:
SET TRANSACTION ISOLATION LEVEL REPEATABLE READ;
```
*(Never run `SET GLOBAL TRANSACTION ISOLATION LEVEL ...` during shared lab exercises.)*

---

## 2. The Four Standard Isolation Levels in MySQL InnoDB

| Isolation Level | Dirty Read | Non-Repeatable Read | Phantom Read | Performance / Locking Trade-off |
|---|---|---|---|---|
| **`READ UNCOMMITTED`** | **Possible** | **Possible** | **Possible** | Lowest locking overhead, unsafe for financial data (reads uncommitted dirty rows). |
| **`READ COMMITTED`** | Prevented | **Possible** | **Possible** | Fresh consistent snapshot **per `SELECT`** statement; higher concurrency, less gap locking. |
| **`REPEATABLE READ`** *(MySQL InnoDB Default)* | Prevented | Prevented | Prevented for standard consistent reads & locked reads (`Next-Key Locks`), though edge cases exist if mixing snapshot + locking reads | Uses **MVCC snapshot** fixed at first read + **Next-Key Locks** on locking reads (`FOR UPDATE`); balanced default. |
| **`SERIALIZABLE`** | Prevented | Prevented | Prevented | Strictest isolation; InnoDB implicitly converts plain `SELECT` into `LOCK IN SHARE MODE` (`FOR SHARE`), greatly reducing concurrency. |

> **Engine Nuance:** Standard SQL-92 defines Phantom Reads as theoretically possible under `REPEATABLE READ`, and **MySQL InnoDB** specifically reduces most phantom reads using **MVCC snapshots** and **Next-Key (Gap + Record) Locks**. Behavior differs in engines without gap locks (such as PostgreSQL's `REPEATABLE READ` vs `SERIALIZABLE` SSI).

---

## 3. Three Concurrency Problems Explained (With Two-Session Examples)

### 3.1 Dirty Read
**Definition:** Transaction B reads data modified by Transaction A **before Transaction A commits**, and Transaction A later calls `ROLLBACK`. Transaction B acted on data that never officially existed!

```sql
-- Session 1 (READ UNCOMMITTED)              -- Session 2 (READ UNCOMMITTED)
SET SESSION TRANSACTION ISOLATION LEVEL READ UNCOMMITTED;
                                             SET SESSION TRANSACTION ISOLATION LEVEL READ UNCOMMITTED;
START TRANSACTION;
UPDATE accounts SET balance = 500.00
WHERE account_id = 1; -- Not committed yet!
                                             START TRANSACTION;
                                             SELECT balance FROM accounts WHERE account_id = 1;
                                             -- Dirty read: sees 500.00!
ROLLBACK; -- Reverts back to 10000.00!
                                             COMMIT; -- Used fake 500.00!
```

---

### 3.2 Non-Repeatable Read
**Definition:** Transaction A reads the **same row twice** inside one transaction, and gets **different values** because Transaction B committed an `UPDATE` on that row in between (occurs under `READ COMMITTED`, prevented under `REPEATABLE READ`).

```sql
-- Session 1 (READ COMMITTED)                -- Session 2
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT balance FROM accounts
WHERE account_id = 1; -- Reads 10000.00
                                             START TRANSACTION;
                                             UPDATE accounts SET balance = 8000.00
                                             WHERE account_id = 1;
                                             COMMIT;
SELECT balance FROM accounts
WHERE account_id = 1; -- Now reads 8000.00!
COMMIT;
```

---

### 3.3 Phantom Read
**Definition:** Transaction A executes the **same range query twice** (`WHERE balance > 15000`), and the second run returns extra newly inserted (or fewer deleted) rows committed by Transaction B in between.

```sql
-- Session 1 (READ COMMITTED)                -- Session 2
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT account_id, balance FROM accounts
WHERE balance >= 20000.00; -- Returns 1 row
                                             START TRANSACTION;
                                             INSERT INTO accounts (account_id, account_holder, balance)
                                             VALUES (99, 'New VIP', 50000.00);
                                             COMMIT;
SELECT account_id, balance FROM accounts
WHERE balance >= 20000.00; -- Now returns 2 rows (phantom row 99)!
COMMIT;
```
*(Under InnoDB's default `REPEATABLE READ`, a plain `SELECT` reads from the same transaction-start MVCC snapshot so it continues seeing 1 row, and a locking `SELECT ... FOR UPDATE` places Next-Key gap locks blocking concurrent inserts into the range.)*
