# Two-Session Lost Update Demonstration & `SELECT ... FOR UPDATE` Fix

**Module:** Day 22 — Transactions (`MySQL 8.0+ / InnoDB`)  
**Execution Status in This Environment:** **NOT RUN** locally (no MySQL Server / two live interactive client terminals available on this workstation). Commands below are exact, reproducible scripts for running in **two independent `mysql>` terminals** (`Session 1` and `Session 2`).

---

## What Is a Lost Update?
A **Lost Update** happens when two concurrent transactions both read the same initial value (e.g., `balance = 1000.00`), calculate new values in application memory or separate variables (`1000 - 200 = 800` and `1000 - 300 = 700`), and write them back without locking — causing the second commit to **silently overwrite** the first commit's change!

---

## Disposable Test Setup (Run Once Before Part A & Part B)
```sql
CREATE DATABASE IF NOT EXISTS hcl_day22_concurrency_lab;
USE hcl_day22_concurrency_lab;

DROP TABLE IF EXISTS lock_test_accounts;
CREATE TABLE lock_test_accounts (
    account_id     INT            PRIMARY KEY,
    account_holder VARCHAR(100)   NOT NULL,
    balance        DECIMAL(12, 2) NOT NULL CHECK (balance >= 0)
) ENGINE=InnoDB;

INSERT INTO lock_test_accounts (account_id, account_holder, balance)
VALUES (1, 'Concurrency Test User', 1000.00);
```

---

## Part A — Reproducing the Lost Update (Unsafe Read-Modify-Write Without Locking)

Notice how this simulates typical Java/backend code that reads `balance` with a normal `SELECT`, computes the new balance in Java, and writes `UPDATE ... SET balance = <computed_value>`:

| Step | Session 1 (Withdraw ₹200) | Session 2 (Withdraw ₹300) | Actual DB State |
|---|---|---|---|
| **1** | `USE hcl_day22_concurrency_lab;` | `USE hcl_day22_concurrency_lab;` | `balance = 1000.00` |
| **2** | `START TRANSACTION;`<br>`SELECT balance FROM lock_test_accounts WHERE account_id = 1;`<br>*(App reads `1000.00`, computes `1000 - 200 = 800.00`)* | — | `1000.00` |
| **3** | — | `START TRANSACTION;`<br>`SELECT balance FROM lock_test_accounts WHERE account_id = 1;`<br>*(Snapshot read sees `1000.00`, computes `1000 - 300 = 700.00`)* | `1000.00` |
| **4** | `UPDATE lock_test_accounts SET balance = 800.00 WHERE account_id = 1;`<br>`COMMIT;` | — | `800.00` |
| **5** | — | `UPDATE lock_test_accounts SET balance = 700.00 WHERE account_id = 1;`<br>`COMMIT;` | **`700.00` (₹200 withdrawal LOST!)** |

### Why This Happens in MySQL InnoDB (`REPEATABLE READ` / `READ COMMITTED`)
Under InnoDB, a plain `SELECT` does **not** acquire a row lock — it performs a non-blocking MVCC snapshot read. Both Session 1 and Session 2 read `1000.00`. Session 1 commits `800.00` and releases its update lock; Session 2 then acquires the write lock and overwrites `800.00` with `700.00`. Expected balance after withdrawing ₹200 and ₹300 from ₹1000 was **`500.00`**, NOT `700.00`!

---

## Part B — Fixing Lost Updates with `SELECT ... FOR UPDATE` (Pessimistic Row Lock)

Reset the balance first:
```sql
UPDATE lock_test_accounts SET balance = 1000.00 WHERE account_id = 1;
```

Now repeat with **`SELECT ... FOR UPDATE`** inside **two independent MySQL sessions**:

| Step | Session 1 (Withdraw ₹200) | Session 2 (Withdraw ₹300) | Lock & DB State |
|---|---|---|---|
| **1** | `START TRANSACTION;`<br>`SELECT balance FROM lock_test_accounts WHERE account_id = 1 FOR UPDATE;`<br>*(Acquires **exclusive X row lock** on `account_id = 1`; reads `1000.00`)* | — | Row `1` locked by Session 1 |
| **2** | `UPDATE lock_test_accounts SET balance = 800.00 WHERE account_id = 1;`<br>*(Keep transaction OPEN temporarily — do NOT commit yet)* | — | `800.00` uncommitted; lock held |
| **3** | — | `START TRANSACTION;`<br>`SELECT balance FROM lock_test_accounts WHERE account_id = 1 FOR UPDATE;` | **Session 2 BLOCKS / WAITS** (cannot read-lock row `1` until Session 1 finishes) |
| **4** | `COMMIT;` | *(Session 2 immediately wakes up and reads **`800.00`**!)* | Session 1 lock released; `800.00` committed; Session 2 now holds lock |
| **5** | — | *(App computes `800 - 300 = 500.00`)*<br>`UPDATE lock_test_accounts SET balance = 500.00 WHERE account_id = 1;`<br>`COMMIT;` | **`500.00` (Both ₹200 and ₹300 preserved!)** |

### Verify Final Preserved Result
```sql
SELECT account_id, account_holder, balance FROM lock_test_accounts WHERE account_id = 1;
-- Expected: 500.00 (1000.00 - 200.00 - 300.00)
```

### Key Takeaways
1. **Row-Level Exclusive Lock:** `SELECT ... FOR UPDATE` places an exclusive (`X`) lock only on the matched row (`account_id = 1`), leaving other accounts free for concurrent users.
2. **Must Run Inside a Transaction:** Outside a transaction (`autocommit = 1`), a lock acquired by `FOR UPDATE` releases immediately at the semicolon before your `UPDATE` runs! Always wrap `SELECT ... FOR UPDATE` inside `START TRANSACTION ... COMMIT`.
3. **Why Session 2 Waits:** InnoDB forces Session 2 to wait (up to `innodb_lock_wait_timeout`, default 50s) instead of reading a stale pre-update balance, serializing competing updates cleanly.
