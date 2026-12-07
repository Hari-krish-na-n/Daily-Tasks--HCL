# Day 19: CRUD Operations (MySQL)

**Author:** Hari Krishnan  
**Training Program:** HCL Java Training — Online Auction System Track  
**Module:** `Day-19/day19-crud-operations`  
**RDBMS:** MySQL 8.0+ (`InnoDB` storage engine)

---

## 1. Day 19 Objectives

- Understand database **CRUD** operations (`CREATE`/`INSERT`, `SELECT`, `UPDATE`, `DELETE`) and distinguish **DDL**, **DML**, and **DQL**.
- Use core MySQL data types (`INT`, `VARCHAR`, `DECIMAL`, `DATE`, `DATETIME`, `BOOLEAN`) and explain why `DECIMAL` is mandatory for salaries and money.
- Build a clean relational schema (`hcl_day19_crud`) with `departments` and `employees`, Primary Keys, Foreign Keys, `UNIQUE`, `NOT NULL`, `DEFAULT`, and `CHECK` constraints.
- Practice safe `INSERT`, `UPDATE`, `DELETE`, 12 filtering/sorting/JOIN queries (`WHERE`, `IN`, `BETWEEN`, `LIKE`, `IS NULL`, `ORDER BY`, `LIMIT`, `JOIN`, `AND`/`OR`/`NOT`), and `InnoDB` transactions (`START TRANSACTION`, `COMMIT`, `ROLLBACK`).
- Apply CRUD operations safely to verified **Online Auction System** entities in an isolated sandbox database.

---

## 2. CRUD Operations

| CRUD Verb | Application Intent | MySQL Statement |
|---|---|---|
| **Create** | Create schema objects or insert new records | `CREATE TABLE ...`, `INSERT INTO ...` |
| **Read** | Query, filter, sort, and join data | `SELECT ... FROM ... WHERE ...` |
| **Update** | Modify existing rows safely with `WHERE` | `UPDATE ... SET ... WHERE ...` |
| **Delete** | Remove specific rows safely with `WHERE` | `DELETE FROM ... WHERE ...` |

---

## 3. DDL vs DML (and DQL)

- **DDL (`CREATE`, `ALTER`, `DROP`, `TRUNCATE`):** Defines or removes table/database structures. Causes an **implicit commit** in MySQL.
- **DML (`INSERT`, `UPDATE`, `DELETE`):** Manipulates row data inside tables. Supports `COMMIT` and `ROLLBACK` in `InnoDB`.
- **DQL (`SELECT`):** Read-only retrieval queries.

*Detailed guide:* [`concepts/CRUD-AND-SQL-CONCEPTS.md`](concepts/CRUD-AND-SQL-CONCEPTS.md)

---

## 4. MySQL Data Types

`schema.sql` uses:
- `INT` (`department_id`, `employee_id`)
- `VARCHAR(n)` (`employee_name`, `email`, `phone_number`, `location`, `employment_status`)
- `DECIMAL(10, 2)` (`salary` — exact base-10 arithmetic without IEEE-754 floating-point rounding drift)
- `DATE` (`hire_date`)
- `DATETIME` (`created_at`)
- `BOOLEAN` (`is_remote`)

---

## 5. Employees and Departments Database Design

Database: **`hcl_day19_crud`** ([`sql/schema.sql`](sql/schema.sql))
- **`departments`:** `department_id` (`PK`), `department_name` (`NOT NULL UNIQUE`), `location` (`NOT NULL`), `created_at` (`DATETIME DEFAULT CURRENT_TIMESTAMP`)
- **`employees`:** `employee_id` (`PK`), `employee_name` (`NOT NULL`), `email` (`NOT NULL UNIQUE`), `phone_number` (`NULL` allowed for `IS NULL` queries), `salary` (`DECIMAL(10,2) CHECK (salary > 0)`), `hire_date` (`DATE NOT NULL`), `department_id` (`FK -> departments.department_id`), `employment_status` (`DEFAULT 'ACTIVE'`), `is_remote` (`BOOLEAN DEFAULT FALSE`), `created_at` (`DATETIME`)

---

## 6. Table Relationships

- **`departments (1)` ─── `(N) employees` (`1:N`):** One department employs many employees; each employee belongs to one department via `fk_employees_department` (`ON UPDATE CASCADE ON DELETE RESTRICT`), preventing orphaned employee records or deleting a department that still has staff.

---

## 7. Sample Data Details

[`sql/seed.sql`](sql/seed.sql) inserts via multi-row `INSERT` statements:
- **6 departments** (`101` Engineering through `106` DevOps & Cloud across Bengaluru, Hyderabad, Chennai, Pune, Mumbai).
- **32 employees** (`1001`–`1032`) with unique emails, salaries from `39,000.00` to `145,000.00`, varied hire dates (`2019`–`2025`), multiple statuses (`ACTIVE`, `PROBATION`, `ON_LEAVE`, `INACTIVE`), remote/on-site flags, and **5 `NULL` phone numbers** (`1011, 1019, 1024, 1028, 1032`).

---

## 8. `INSERT` Examples

[`sql/queries.sql`](sql/queries.sql) (Part 1) demonstrates:
- Single-row `INSERT` (`1033`)
- Multi-row `INSERT` (`1034`, `1035`)
- `INSERT` using schema `DEFAULT` values (`1036` omits `employment_status`, `is_remote`, `created_at`)
- `SELECT` verification of all 4 test rows

---

## 9. `UPDATE` Examples

[`sql/queries.sql`](sql/queries.sql) (Part 2) demonstrates:
- Single-employee salary update using Primary Key (`WHERE employee_id = 1033`)
- Department location update (`WHERE department_id = 106`)
- Conditional batch update (`WHERE employee_id IN (1034, 1035) AND employment_status = 'PROBATION'`)
- Always includes explicit `WHERE` clauses because `UPDATE` without `WHERE` overwrites every row in a table.

---

## 10. `DELETE` Examples

[`sql/queries.sql`](sql/queries.sql) (Part 3) demonstrates:
- Single-row delete (`WHERE employee_id = 1036`)
- Conditional delete (`WHERE employee_id BETWEEN 1033 AND 1035 ...`) to clean up temporary test records so the 32 seeded records remain clean for exercises
- Explains why `DELETE` without `WHERE` empties an entire table.

---

## 11. Filtering and Sorting Queries (12 Numbered Questions)

[`sql/queries.sql`](sql/queries.sql) (Part 4) and [`exercises/CRUD-EXERCISES.md`](exercises/CRUD-EXERCISES.md) cover 12 numbered questions demonstrating `WHERE`, `IN`, `BETWEEN`, `LIKE 'A%'`, `LIKE '%n'`, `LIKE '%ar%'`, `IS NULL`, `ORDER BY` (`ASC`/`DESC`/name), `LIMIT 5`, `INNER JOIN`, `AND`/`OR`, and `NOT` / `NOT IN` / `IS NOT NULL`.

---

## 12. Transaction Safety (`COMMIT` & `ROLLBACK`)

[`sql/queries.sql`](sql/queries.sql) (Part 5) uses `ENGINE=InnoDB` with **zero DDL inside transactions**:
- **Demo A (`COMMIT`):** Raises employee `1001` salary (`115000.00 -> 120000.00`), verifies inside transaction, and `COMMIT`s permanently.
- **Demo B (`ROLLBACK`):** Temporarily sets employee `1002` salary to `999999.00`, verifies inside transaction, and runs `ROLLBACK` to restore `132000.00`.

---

## 13. Online Auction System CRUD Application

[`sql/auction-crud-examples.sql`](sql/auction-crud-examples.sql) maps CRUD operations strictly onto verified Day 17 Java entities / Day 18 ER diagram (`users`, `admins`, `sellers`, `bidders`, `auctions`, `bids`, `proxy_bids`, `settlements`) inside an **isolated sandbox DB (`hcl_day19_auction_test`)**:
- **CREATE/INSERT (`FR1`–`FR2`):** Seed users, sellers, bidders, and `PENDING` auctions (`1001`, draft `1002`).
- **UPDATE (`FR3`):** Admin approves listing `1001`.
- **INSERT + UPDATE Transaction (`FR4`–`FR5`):** Place bid (`5001`) + proxy auto-bid (`5002`) updating `current_bid` and `total_bids_placed`.
- **READ (`JOIN`):** Query auction listings with seller store info and sorted bid history.
- **UPDATE + INSERT (`FR7`–`FR8`):** Close auction `1001`, create 5%-fee `Settlement` (`8001`), record escrow payment, shipment, and seller payout release.
- **DELETE:** Remove only un-bid draft auction `1002` (`WHERE id = 1002 AND status = 'PENDING'`).

---

## 14. How to Execute the SQL Files (From Clean State)

From `Day-19/day19-crud-operations/sql/`:

```bash
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -u root -p < queries.sql
mysql -u root -p < auction-crud-examples.sql
```

*(No database passwords are stored in scripts or docs; MySQL prompts interactively via `-p`.)*

---

## 15. Actual Verification Results

> **Environment Note:** MySQL (`mysql`, `mysqld`, `mysqlsh`, `docker`) is **not installed** on this workstation, so scripts were **validated statically** rather than executed live.  
> See [`evidence/EXECUTION-RESULTS.md`](evidence/EXECUTION-RESULTS.md) for the exact environment check, static verification summary, and manual verification checklist.

---

## 16. Learning Reflection

1. Using `DECIMAL(10, 2)` and `InnoDB` transactions prevents rounding errors and accidental mass updates during payroll or auction escrow processing.
2. Testing `WHERE` clauses with `SELECT` and isolating destructive changes inside `START TRANSACTION ... COMMIT / ROLLBACK` makes SQL modifications safe and reversible.
3. Mapping Java OOP domain entities (`User`, `Auction`, `Bid`, `Settlement`) directly to FK-constrained MySQL tables prepares the Online Auction System cleanly for future JDBC/Spring Data persistence without modifying Day 1–17 Core Java logic.
