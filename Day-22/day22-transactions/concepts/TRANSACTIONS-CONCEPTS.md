# Database Transactions, ACID Properties & MySQL Transaction Commands

**Module:** Day 22 — Transactions (`MySQL 8.0+ / InnoDB`)  
**Author:** Hari Krishnan

---

## 2.1 What Is a Database Transaction?

A **transaction** is a single logical unit of work composed of one or more SQL statements that must **either succeed completely together or fail completely together**.

### Why Multiple SQL Operations Need to Succeed Together
Consider transferring ₹5,000.00 from Account A (`Aarav`) to Account B (`Meera`):
1. `UPDATE accounts SET balance = balance - 5000.00 WHERE account_id = 1;` (Debit sender)
2. `UPDATE accounts SET balance = balance + 5000.00 WHERE account_id = 2;` (Credit receiver)

If step 1 succeeds and a power failure, network drop, or validation error stops step 2, ₹5,000.00 vanishes unless the database undoes step 1 automatically. Wrapping both statements inside a transaction guarantees the database never remains stuck in a half-finished state.

---

## 2.2 ACID Properties (Bank Transfer Running Example)

| Property | Meaning | Bank Transfer Lab Example |
|---|---|---|
| **Atomicity** (*All-or-Nothing*) | Either all statements inside the transaction apply (`COMMIT`), or none apply (`ROLLBACK`). | Debit from Account `1` and credit to Account `2` succeed together; if credit fails mid-transfer, `ROLLBACK` restores Account `1`'s original balance. |
| **Consistency** | A transaction moves the database from one valid state to another valid state, obeying all constraints (`CHECK`, `PK`, `FK`, business totals). | `CHECK (balance >= 0)` forbids negative balances, sender != receiver is enforced, and the sum of balances across Account `1` + Account `2` stays conserved before and after transfer. |
| **Isolation** | Concurrent transactions do not corrupt each other's intermediate updates or cause lost updates. | While Session 1 locks an account row with `SELECT ... FOR UPDATE`, Session 2 waits before reading/updating that balance until Session 1 commits. |
| **Durability** | Once `COMMIT` succeeds, changes are saved to persistent InnoDB redo logs and data files even after a crash/restart. | After `COMMIT`, querying `accounts` in a new session still shows the transferred balances. |

---

## 2.3 MySQL Transaction Commands

| Command | Purpose | When to Use |
|---|---|---|
| **`START TRANSACTION;`** | Standard SQL command to begin an explicit InnoDB transaction (temporarily disables autocommit until commit/rollback). | Always use at the start of multi-step DML operations (recommended in MySQL). |
| **`BEGIN;`** | Alias in MySQL client sessions for starting a transaction (`START TRANSACTION` is preferred to avoid confusion with stored-program `BEGIN ... END` blocks). | Quick interactive `mysql>` terminal testing. |
| **`COMMIT;`** | Permanently saves all DML changes made since `START TRANSACTION`. | When all validations and steps succeed cleanly. |
| **`ROLLBACK;`** | Discards **all** uncommitted DML changes back to `START TRANSACTION` and releases row locks. | When a business rule, check constraint, or error occurs mid-transaction. |
| **`SAVEPOINT sp_name;`** | Places a named checkpoint inside an active transaction. | Multi-step workflows where you may want to undo only the *latest* step instead of the entire transaction. |
| **`ROLLBACK TO SAVEPOINT sp_name;`** | Undoes changes made **after** `sp_name`, keeping earlier updates active inside the same open transaction. | Rolling back an optional bonus/step while preserving the valid earlier debit/credit before calling `COMMIT`. |
| **`RELEASE SAVEPOINT sp_name;`** | Removes a savepoint name once it is no longer needed (does not commit or roll back data). | Cleaning up savepoints before continuing a long transaction. |

> **Critical Reminder:** DDL commands (`CREATE`, `ALTER`, `DROP`, `TRUNCATE`) trigger an **implicit commit** in MySQL, so never put DDL inside a transaction block.

---

## 2.4 Autocommit in MySQL

By default, MySQL enables **autocommit (`1`)**, meaning every standalone SQL statement runs as its own tiny 1-statement transaction and commits immediately upon finishing.

Inspecting without modifying global server configuration:
```sql
SELECT @@autocommit;
-- Typical default output: 1 (ON)
```

### Why Explicit Transactions Beat Relying on Autocommit Changes
- Leaving `@@autocommit = 1` globally is safe for normal single reads/writes.
- Whenever multiple DML steps must succeed atomically (`debit + credit`, or `insert bid + update auction`), issue **`START TRANSACTION;`**, which suspends autocommit strictly for that transaction until **`COMMIT;`** or **`ROLLBACK;`**.
