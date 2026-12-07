# CRUD Operations, DDL vs DML, MySQL Data Types & SQL Safety

**Module:** Day 19 — CRUD Operations (MySQL)  
**Author:** Hari Krishnan  
**Program:** HCL Java Training (Online Auction System Track)

---

## 1. CRUD Operations vs SQL Commands

**CRUD** stands for the four fundamental lifecycle actions performed on persistent data in any software application:

| CRUD Operation | Meaning | Primary MySQL Command | Example |
|---|---|---|---|
| **C — Create** | Add new database objects **or** add new data records | `CREATE` (structure) / `INSERT` (rows) | `CREATE TABLE employees ...;` / `INSERT INTO employees ...;` |
| **R — Read** | Retrieve and filter stored records | `SELECT` | `SELECT * FROM employees WHERE salary > 80000;` |
| **U — Update** | Modify existing records in place | `UPDATE` | `UPDATE employees SET salary = 90000.00 WHERE employee_id = 1001;` |
| **D — Delete** | Remove existing records (or drop objects) | `DELETE` | `DELETE FROM employees WHERE employee_id = 1036;` |

### Database CRUD vs SQL Commands (Key Distinction)
- **CRUD** is an **application-level / architectural concept** describing what operations users and services perform on entities (`UserService.register()`, `AuctionManager.createListing()`, `BiddingService.placeBid()`).
- **SQL Commands** are the **database language statements** executed by MySQL (`CREATE DATABASE`, `CREATE TABLE`, `INSERT`, `SELECT`, `UPDATE`, `DELETE`) to implement both schema setup and CRUD data access.

---

## 2. DDL vs DML (and DQL)

SQL statements are grouped by what they modify: **table structure** vs **table data**.

### DDL — Data Definition Language
Defines, alters, or removes database structures (databases, tables, columns, constraints).
- **`CREATE`**: Creates a new database, table, or index (`CREATE TABLE departments ...`).
- **`ALTER`**: Modifies an existing table structure (`ALTER TABLE employees ADD COLUMN bonus DECIMAL(10,2)`).
- **`DROP`**: Permanently deletes a table or database **and all its data** (`DROP TABLE employees`).
- **`TRUNCATE`**: Removes **all rows** from a table quickly by resetting storage pages while keeping the table structure intact.

> **Important Transaction Note:** In MySQL, DDL statements (`CREATE`, `ALTER`, `DROP`, `TRUNCATE`) cause an **implicit `COMMIT`**. Never place DDL statements inside a `START TRANSACTION` block expecting `ROLLBACK` to undo them!

### DML — Data Manipulation Language
Adds, modifies, or deletes rows **inside** existing tables:
- **`INSERT`**: Adds one or more new rows.
- **`UPDATE`**: Modifies column values in existing rows.
- **`DELETE`**: Removes specific rows (or all rows if `WHERE` is omitted).

### DQL — Data Query Language (`SELECT`)
- **`SELECT`** reads and joins data without changing stored rows. Many textbooks group `SELECT` separately as **DQL** rather than DML because it retrieves data rather than mutating state.

| Feature | DDL (`CREATE`, `ALTER`, `DROP`, `TRUNCATE`) | DML (`INSERT`, `UPDATE`, `DELETE`) | DQL (`SELECT`) |
|---|---|---|---|
| **Operates on** | Schema / Table structure | Data rows | Result sets (read-only) |
| **Rollback support in InnoDB** | No (implicit commit in MySQL) | Yes (`COMMIT` / `ROLLBACK`) | N/A (read-only) |
| **`WHERE` clause support** | No | `UPDATE` and `DELETE` use `WHERE` | Uses `WHERE`, `HAVING`, `ORDER BY`, `LIMIT` |

---

## 3. Essential MySQL Data Types

| MySQL Type | Purpose | Example Column | Notes |
|---|---|---|---|
| **`INT`** | Exact 32-bit signed whole numbers | `employee_id INT`, `department_id INT` | Ideal for integer IDs and counters |
| **`VARCHAR(n)`** | Variable-length text up to `n` characters | `employee_name VARCHAR(100)`, `email VARCHAR(150)` | Allocates only the space needed for each string |
| **`DECIMAL(p, s)`** | Exact fixed-point decimal numbers (`p` total digits, `s` after decimal) | `salary DECIMAL(10, 2)`, `amount DECIMAL(12, 2)` | Stores exact cents/paise with zero binary rounding error |
| **`DATE`** | Calendar date only (`YYYY-MM-DD`) | `hire_date DATE` (`'2024-06-15'`) | Matches Java `java.time.LocalDate` |
| **`DATETIME`** | Date + time (`YYYY-MM-DD HH:MM:SS`) | `created_at DATETIME`, `bid_time DATETIME` | Matches Java `java.time.LocalDateTime` |
| **`BOOLEAN`** | Logical true/false (alias for `TINYINT(1)` in MySQL) | `is_remote BOOLEAN DEFAULT FALSE` | Stores `1` (`TRUE`) or `0` (`FALSE`) |

### Why `DECIMAL` Is Preferred Over `FLOAT` / `DOUBLE` for Money
`FLOAT` and `DOUBLE` use IEEE-754 **binary floating-point approximations**. Numbers like `0.1` or `5000.35` cannot be represented exactly in binary, causing tiny rounding errors during sums, tax deductions, or 5% auction escrow fee calculations (`gross_amount - platform_fee`).

`DECIMAL(10, 2)` stores **exact base-10 digits** (`99999999.99` down to exact `.01`), making it mandatory for salaries, bids, reserve prices, and settlements.

---

## 4. SQL Safety & Transaction Handling

### Why `UPDATE` Without `WHERE` Is Dangerous
```sql
-- DANGEROUS: Every single employee in the table gets salary = 50000.00!
UPDATE employees SET salary = 50000.00;
```
Without a `WHERE` filter, MySQL applies the change to **100% of rows**. Always inspect target rows with `SELECT ... WHERE ...` first, and include a Primary Key (`WHERE employee_id = 1001`) or explicit condition.

### Why `DELETE` Without `WHERE` Is Dangerous
```sql
-- DANGEROUS: Removes EVERY row from the table!
DELETE FROM employees;
```
Omitting `WHERE` deletes the entire table's contents. Always test your condition with `SELECT` first, and wrap risky updates/deletes inside a transaction.

### How Transactions Protect Data (`InnoDB`)
A **transaction** groups one or more DML statements into a single atomic unit of work (**ACID**):
- **`START TRANSACTION;`** begins an isolated change session using the **InnoDB** storage engine.
- **`COMMIT;`** permanently saves all changes made since `START TRANSACTION`.
- **`ROLLBACK;`** cancels and undoes every change since `START TRANSACTION`, restoring the exact previous state.

### Why Primary Keys & Foreign Keys Matter
- **Primary Key (`PRIMARY KEY`):** Guarantees every row has a non-null unique ID so `UPDATE` and `DELETE` target one exact record.
- **Foreign Key (`FOREIGN KEY`):** Enforces referential integrity across tables (for example, `employees.department_id -> departments.department_id`) so an employee cannot be assigned to a nonexistent department and a department with active employees cannot be accidentally deleted (`ON DELETE RESTRICT`).
