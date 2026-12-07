# Day 19 — Execution Status & Verification Report

**Checked Timestamp:** 2026-12-07  
**Target RDBMS:** MySQL 8.0+ (`InnoDB` storage engine)

---

## 1. Local Environment Check

The following commands and paths were checked on the Windows workstation during implementation:

| Tool / Service | Command / Path Checked | Result |
|---|---|---|
| `mysql` CLI | `Get-Command mysql` | **NOT FOUND** |
| `mysqld` Server | `Get-Command mysqld` | **NOT FOUND** |
| `mysqlsh` Shell | `Get-Command mysqlsh` | **NOT FOUND** |
| `docker` | `Get-Command docker` | **NOT FOUND** |
| Windows MySQL / MariaDB Services | `Get-Service *mysql*`, `Get-Service *maria*` | **None found** |
| Standard Installation Folders | `C:\Program Files`, `C:\xampp\mysql\bin`, `C:\wamp64\bin\mysql`, `C:\laragon\bin\mysql` | **No MySQL installation found** |

> **Honest Execution Disclosure:** Because MySQL Server / MySQL CLI is **not installed** on this machine, none of the Day 19 `.sql` scripts have been executed live yet. No fabricated terminal outputs are included here.

---

## 2. Static Validation Completed

Every SQL script was validated by inspection for strict MySQL 8.0+ compatibility:

1. **`sql/schema.sql`:**
   - Clean repeatable database setup (`DROP DATABASE IF EXISTS hcl_day19_crud; CREATE DATABASE ...; USE hcl_day19_crud;`).
   - Uses `ENGINE=InnoDB` on both `departments` and `employees` so `COMMIT`/`ROLLBACK` work reliably.
   - Verified `PRIMARY KEY`, `FOREIGN KEY (department_id) REFERENCES departments(department_id)`, `UNIQUE`, `NOT NULL`, `DEFAULT`, `DECIMAL(10, 2)`, `DATE`, `DATETIME`, `BOOLEAN`, and `CHECK` syntax.
2. **`sql/seed.sql`:**
   - Verified **6 unique departments** (`101`–`106`) and **32 unique employees** (`1001`–`1032`).
   - Verified zero duplicate emails, zero orphaned `department_id` values, valid `YYYY-MM-DD` dates, positive `DECIMAL(10, 2)` salaries (`39000.00`–`145000.00`), and **5 intentional `NULL` phone numbers** (`1011, 1019, 1024, 1028, 1032`).
3. **`sql/queries.sql`:**
   - Verified test rows `1033`–`1036` are inserted, updated, verified, and cleanly deleted before Part 4 (`12` numbered questions) so question row counts stay deterministic against the 32 seeded rows.
   - Verified zero DDL statements appear inside `START TRANSACTION` blocks (`COMMIT` on `1001` raises salary `115000.00 -> 120000.00`; `ROLLBACK` on `1002` reverts temporary `999999.00 -> 132000.00`).
4. **`sql/auction-crud-examples.sql`:**
   - Verified completely isolated test database `hcl_day19_auction_test` matching the verified Day 17 Java classes (`User`, `Admin`, `Seller`, `Bidder`, `Auction`, `Bid`, `PROXY_BID`, `Settlement`).
   - Verified FR2 (`reserve_price >= starting_price`, `end_time > start_time`), FR4–FR5 (`+500` increment and `proxy_bids`), FR7–FR8 (5% platform fee calculation `7100.00` on `142000.00` = `134900.00` net payout), and safe draft `DELETE` (`WHERE id = 1002 AND status = 'PENDING'`).

---

## 3. Manual Execution Steps Required Locally

Once MySQL 8.0+ is installed and running locally, execute the scripts from `Day-19/day19-crud-operations/sql/`:

```bash
# 1. Create database and tables from a clean state
mysql -u root -p < schema.sql

# 2. Seed 6 departments and 32 employees
mysql -u root -p < seed.sql

# 3. Run CRUD practice, 12 filtering/sorting questions, and transaction demos
mysql -u root -p < queries.sql

# 4. Run isolated Online Auction System CRUD examples
mysql -u root -p < auction-crud-examples.sql
```

### Manual Verification Checklist After Running
- [ ] `SELECT COUNT(*) FROM departments;` returns `6`
- [ ] `SELECT COUNT(*) FROM employees;` returns `32` (after Part 3 cleanup; `32` stays intact)
- [ ] `Q1`–`Q12` return expected row counts (`15`, `17`, `12`, `5`, `8`, `10`, `5`, `32`, `5`, `32`, `8`, `19`)
- [ ] `COMMIT` leaves employee `1001` salary at `120000.00`
- [ ] `ROLLBACK` restores employee `1002` salary to `132000.00`
- [ ] `hcl_day19_auction_test` creates `8` tables, settles auction `1001`, and deletes only draft `1002`
