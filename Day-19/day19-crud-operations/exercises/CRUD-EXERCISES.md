# Day 19 — 12 Practical Filtering, Sorting & JOIN Exercises

**Database:** `hcl_day19_crud` (`6` departments, `32` seeded employees `1001`–`1032`)  
**SQL Script:** [`../sql/queries.sql`](../sql/queries.sql)

> **Note:** Expected result descriptions below are calculated from [`../sql/seed.sql`](../sql/seed.sql) and [`../sql/queries.sql`](../sql/queries.sql) (Part 3 cleans up temporary test rows `1033`–`1036` before Part 4 begins). See [`../evidence/EXECUTION-RESULTS.md`](../evidence/EXECUTION-RESULTS.md) for local environment status.

---

### Question 1 — `WHERE` (Salary Threshold)
**Question:** Find all employees whose salary is strictly greater than ₹85,000.00, sorted highest to lowest.
```sql
SELECT employee_id, employee_name, salary, department_id
FROM employees
WHERE salary > 85000.00
ORDER BY salary DESC, employee_id;
```
- **Explanation:** `WHERE` filters rows before sorting; `>` excludes `85000.00` exact matches.
- **Expected Result Description:** Returns **15 rows**, starting with `1021 Suresh Narayanan (145000.00)` down to `1022 Shruti Bhat (86000.00)`.

---

### Question 2 — `IN` (Department Filter)
**Question:** Find employees working in Engineering (`101`), Product Management (`102`), or DevOps & Cloud (`106`).
```sql
SELECT employee_id, employee_name, department_id, salary
FROM employees
WHERE department_id IN (101, 102, 106)
ORDER BY department_id, employee_id;
```
- **Explanation:** `IN (...)` is cleaner and easier to maintain than chaining `department_id = 101 OR department_id = 102 OR department_id = 106`.
- **Expected Result Description:** Returns **17 rows** (7 in `101`, 5 in `102`, and 5 in `106`).

---

### Question 3 — `BETWEEN` (Salary Band)
**Question:** Find employees whose salaries fall between ₹55,000.00 and ₹85,000.00 (inclusive).
```sql
SELECT employee_id, employee_name, salary, hire_date
FROM employees
WHERE salary BETWEEN 55000.00 AND 85000.00
ORDER BY salary ASC, employee_id;
```
- **Explanation:** `BETWEEN a AND b` is inclusive (`salary >= 55000.00 AND salary <= 85000.00`).
- **Expected Result Description:** Returns **12 rows**, starting with `1027 Ishita Bose (55000.00)` through `1015 Nitin Rajan (83000.00)`.

---

### Question 4 — `LIKE` (Starts With `'A'`)
**Question:** Find all employees whose names start with `'A'`.
```sql
SELECT employee_id, employee_name, email, department_id
FROM employees
WHERE employee_name LIKE 'A%'
ORDER BY employee_name;
```
- **Explanation:** `%` matches zero or more trailing characters after leading `'A'`.
- **Expected Result Description:** Returns **5 rows**: `Aarav Sharma`, `Aditi Kulkarni`, `Akash Verma`, `Ananya Iyer`, and `Arjun Nair`.

---

### Question 5 — `LIKE` (Ends With `'n'`)
**Question:** Find all employees whose full names end with the letter `'n'`.
```sql
SELECT employee_id, employee_name, department_id, salary
FROM employees
WHERE employee_name LIKE '%n'
ORDER BY employee_name;
```
- **Explanation:** `%n` checks that the final character of `employee_name` is `'n'`.
- **Expected Result Description:** Returns **8 rows**: `Divya Krishnan`, `Harish Srinivasan`, `Karthik Subramanian`, `Nandini Sen`, `Nitin Rajan`, `Priya Menon`, `Suresh Narayanan`, and `Vikram Menon`.

---

### Question 6 — `LIKE` (Contains Substring `'ar'`)
**Question:** Find all employees whose names contain the substring `'ar'`.
```sql
SELECT employee_id, employee_name, email
FROM employees
WHERE employee_name LIKE '%ar%'
ORDER BY employee_id;
```
- **Explanation:** `%ar%` matches `'ar'` anywhere inside the string (case-insensitive under `utf8mb4_unicode_ci`).
- **Expected Result Description:** Returns **10 rows** (`1001 Aarav Sharma`, `1007 Karthik Subramanian`, `1011 Arjun Nair`, `1013 Varun Kapoor`, `1016 Aditi Kulkarni`, `1021 Suresh Narayanan`, `1028 Pranav Kulkarni`, `1029 Swati Agarwal`, `1030 Tarun Malhotra`, `1031 Harish Srinivasan`).

---

### Question 7 — `IS NULL` (Missing Optional Phone Number)
**Question:** Find employees who have not provided a phone number (`phone_number` is `NULL`).
```sql
SELECT employee_id, employee_name, email, phone_number, department_id
FROM employees
WHERE phone_number IS NULL
ORDER BY employee_id;
```
- **Explanation:** In SQL, `NULL` represents unknown/missing data, so `= NULL` never matches; you must use `IS NULL`.
- **Expected Result Description:** Returns **5 rows**: `1011 Arjun Nair`, `1019 Rahul Bansal`, `1024 Akash Verma`, `1028 Pranav Kulkarni`, and `1032 Nandini Sen`.

---

### Question 8 — `ORDER BY` (Ascending, Descending, Alphabetical)
**Question:** Sort employees by salary ascending, salary descending, and alphabetically by name.
```sql
-- Ascending
SELECT employee_id, employee_name, salary FROM employees ORDER BY salary ASC, employee_id ASC;
-- Descending
SELECT employee_id, employee_name, salary FROM employees ORDER BY salary DESC, employee_id ASC;
-- Alphabetical
SELECT employee_id, employee_name, department_id, salary FROM employees ORDER BY employee_name ASC;
```
- **Explanation:** `ASC` is the default sort order (`low -> high`, `A -> Z`); `DESC` reverses it (`high -> low`).
- **Expected Result Description:** Each returns all **32 rows** — lowest salary first (`1032 Nandini Sen`, `39000.00`), highest first (`1021 Suresh Narayanan`, `145000.00`), and alphabetical starting at `1001 Aarav Sharma`.

---

### Question 9 — `LIMIT` (Top 5 Highest-Paid Employees)
**Question:** Display only the top 5 highest-paid employees.
```sql
SELECT employee_id, employee_name, salary, department_id
FROM employees
ORDER BY salary DESC, employee_id ASC
LIMIT 5;
```
- **Explanation:** `ORDER BY salary DESC` ranks rows first, and `LIMIT 5` returns only the top 5.
- **Expected Result Description:** Returns **5 rows**: `1021 Suresh Narayanan (145000.00)`, `1006 Ananya Iyer (142000.00)`, `1002 Vikram Menon (132000.00)`, `1007 Karthik Subramanian (124000.00)`, and `1030 Tarun Malhotra (118000.00)`.

---

### Question 10 — `INNER JOIN` (Employees + Departments)
**Question:** Display employee names alongside their department names and office locations.
```sql
SELECT e.employee_id, e.employee_name, e.salary, e.employment_status, d.department_name, d.location
FROM employees e
INNER JOIN departments d ON e.department_id = d.department_id
ORDER BY d.department_name, e.employee_name;
```
- **Explanation:** Matches `employees.department_id` (FK) with `departments.department_id` (PK) to enrich employee rows with department details.
- **Expected Result Description:** Returns **32 rows** grouped by department name (with department `106` reflecting `'Chennai - SIPCOT IT Park'` after Part 2).

---

### Question 11 — `AND` + `OR` (Grouped Compound Filtering)
**Question:** Find `ACTIVE` employees in Engineering (`101`) OR DevOps & Cloud (`106`) earning at least ₹90,000.00.
```sql
SELECT employee_id, employee_name, department_id, salary, employment_status
FROM employees
WHERE employment_status = 'ACTIVE'
  AND (department_id = 101 OR department_id = 106)
  AND salary >= 90000.00
ORDER BY salary DESC;
```
- **Explanation:** `AND` has higher operator precedence than `OR`, so parentheses around `(department_id = 101 OR department_id = 106)` are essential.
- **Expected Result Description:** Returns **8 rows** (`1021, 1006, 1002, 1007, 1001, 1011, 1009, 1031`).

---

### Question 12 — `NOT` + `IS NOT NULL` (Exclusion Filtering)
**Question:** Find on-site employees (`NOT is_remote`) who have a phone number (`IS NOT NULL`) and are NOT `'INACTIVE'` or `'ON_LEAVE'`.
```sql
SELECT employee_id, employee_name, phone_number, employment_status, is_remote
FROM employees
WHERE employment_status NOT IN ('INACTIVE', 'ON_LEAVE')
  AND phone_number IS NOT NULL
  AND NOT is_remote
ORDER BY employee_id;
```
- **Explanation:** Combines `NOT IN`, `IS NOT NULL`, and boolean `NOT` to isolate reachable on-site active/probation staff.
- **Expected Result Description:** Returns **19 rows** (excludes 3 `INACTIVE`/`ON_LEAVE` employees, 5 `NULL` phone records, and 5 remaining remote workers).
