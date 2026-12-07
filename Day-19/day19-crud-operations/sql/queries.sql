-- =============================================================================
-- Day 19: CRUD Operations (MySQL 8.0+ / InnoDB)
-- File: queries.sql
-- Description:
--   Part 1: Practice INSERT (single-row, multi-row, default values)
--   Part 2: Practice UPDATE (single-row, department update, conditional batch)
--   Part 3: Practice DELETE (single-row, conditional cleanup of test rows)
--   Part 4: 12 Numbered Filtering & Sorting Questions (WHERE, IN, BETWEEN,
--           LIKE, IS NULL, ORDER BY, LIMIT, JOIN, AND/OR/NOT)
--   Part 5: Safe Transaction Handling (START TRANSACTION, COMMIT, ROLLBACK)
-- =============================================================================

USE hcl_day19_crud;

-- Verify clean seed counts before starting (expected: 6 departments, 32 employees)
SELECT COUNT(*) AS department_count FROM departments;
SELECT COUNT(*) AS employee_count FROM employees;

-- =============================================================================
-- PART 1: PRACTICE INSERT OPERATIONS (Test records IDs 1033..1036)
-- =============================================================================

-- 1A. Single-row INSERT
INSERT INTO employees
    (employee_id, employee_name, email, phone_number, salary, hire_date, department_id, employment_status, is_remote)
VALUES
    (1033, 'Riya Chatterjee', 'riya.chatterjee@hcldemo.com', '+91-9876543233', 72000.00, '2026-01-15', 101, 'ACTIVE', FALSE);

-- 1B. Multi-row INSERT in one statement
INSERT INTO employees
    (employee_id, employee_name, email, phone_number, salary, hire_date, department_id, employment_status, is_remote)
VALUES
    (1034, 'Kunal Joshi',  'kunal.joshi@hcldemo.com',  '+91-9876543234', 65000.00, '2026-01-20', 103, 'PROBATION', FALSE),
    (1035, 'Maya Pillai',  'maya.pillai@hcldemo.com',  NULL,             68000.00, '2026-01-25', 106, 'PROBATION', TRUE);

-- 1C. INSERT relying on schema DEFAULT values (employment_status='ACTIVE', is_remote=FALSE, created_at=CURRENT_TIMESTAMP)
INSERT INTO employees
    (employee_id, employee_name, email, salary, hire_date, department_id)
VALUES
    (1036, 'Devika Menon', 'devika.menon@hcldemo.com', 59000.00, '2026-02-01', 104);

-- Verify all 4 newly inserted records
SELECT employee_id, employee_name, salary, department_id, employment_status, is_remote, created_at
FROM employees
WHERE employee_id BETWEEN 1033 AND 1036
ORDER BY employee_id;

-- =============================================================================
-- PART 2: PRACTICE UPDATE OPERATIONS
-- Safety Note: Always use a WHERE condition on UPDATE! Omitting WHERE updates
--              EVERY row in the table.
-- =============================================================================

-- 2A. Update a single employee's salary using Primary Key
UPDATE employees
SET salary = 78000.00
WHERE employee_id = 1033;

-- 2B. Update department information using Primary Key
UPDATE departments
SET location = 'Chennai - SIPCOT IT Park'
WHERE department_id = 106;

-- 2C. Update multiple test records using a condition
UPDATE employees
SET employment_status = 'INACTIVE'
WHERE employee_id IN (1034, 1035)
  AND employment_status = 'PROBATION';

-- Verify updated rows
SELECT employee_id, employee_name, salary, employment_status
FROM employees
WHERE employee_id IN (1033, 1034, 1035)
ORDER BY employee_id;

SELECT department_id, department_name, location
FROM departments
WHERE department_id = 106;

-- =============================================================================
-- PART 3: PRACTICE DELETE OPERATIONS
-- Safety Note: Always use a WHERE condition on DELETE! Omitting WHERE removes
--              EVERY row in the table. Here we remove only test IDs 1033..1036
--              so the 32 seeded employees (1001..1032) stay intact for Part 4.
-- =============================================================================

-- 3A. Delete a specific employee using employee_id (Primary Key)
DELETE FROM employees
WHERE employee_id = 1036;

-- 3B. Delete multiple test records matching a condition
DELETE FROM employees
WHERE employee_id BETWEEN 1033 AND 1035
  AND employment_status IN ('ACTIVE', 'INACTIVE');

-- Verify deleted test records are no longer present (expected: 0 rows)
SELECT employee_id, employee_name
FROM employees
WHERE employee_id >= 1033;

-- =============================================================================
-- PART 4: 12 NUMBERED FILTERING & SORTING QUESTIONS (Run on 32 Seeded Rows)
-- =============================================================================

-- Question 1 (WHERE): Find employees whose salary is greater than 85,000.00.
SELECT employee_id, employee_name, salary, department_id
FROM employees
WHERE salary > 85000.00
ORDER BY salary DESC, employee_id;

-- Question 2 (IN): Find employees belonging to Engineering (101), Product Management (102), or DevOps & Cloud (106).
SELECT employee_id, employee_name, department_id, salary
FROM employees
WHERE department_id IN (101, 102, 106)
ORDER BY department_id, employee_id;

-- Question 3 (BETWEEN): Find employees whose salary falls between 55,000.00 and 85,000.00 (inclusive).
SELECT employee_id, employee_name, salary, hire_date
FROM employees
WHERE salary BETWEEN 55000.00 AND 85000.00
ORDER BY salary ASC, employee_id;

-- Question 4 (LIKE - starts with 'A'): Find employees whose names start with 'A'.
SELECT employee_id, employee_name, email, department_id
FROM employees
WHERE employee_name LIKE 'A%'
ORDER BY employee_name;

-- Question 5 (LIKE - ends with 'n'): Find employees whose names end with the letter 'n'.
SELECT employee_id, employee_name, department_id, salary
FROM employees
WHERE employee_name LIKE '%n'
ORDER BY employee_name;

-- Question 6 (LIKE - substring 'ar'): Find employees whose names contain the substring 'ar'.
SELECT employee_id, employee_name, email
FROM employees
WHERE employee_name LIKE '%ar%'
ORDER BY employee_id;

-- Question 7 (IS NULL): Find employees whose optional phone_number is missing (NULL).
SELECT employee_id, employee_name, email, phone_number, department_id
FROM employees
WHERE phone_number IS NULL
ORDER BY employee_id;

-- Question 8 (ORDER BY): Sort employees by salary ascending, salary descending, and alphabetically by name.
-- 8a. Salary ascending
SELECT employee_id, employee_name, salary
FROM employees
ORDER BY salary ASC, employee_id ASC;

-- 8b. Salary descending
SELECT employee_id, employee_name, salary
FROM employees
ORDER BY salary DESC, employee_id ASC;

-- 8c. Alphabetical by employee_name
SELECT employee_id, employee_name, department_id, salary
FROM employees
ORDER BY employee_name ASC;

-- Question 9 (LIMIT): Display the top 5 highest-paid employees.
SELECT employee_id, employee_name, salary, department_id
FROM employees
ORDER BY salary DESC, employee_id ASC
LIMIT 5;

-- Question 10 (JOIN): Display employee names with their department names and office locations.
SELECT
    e.employee_id,
    e.employee_name,
    e.salary,
    e.employment_status,
    d.department_name,
    d.location
FROM employees e
INNER JOIN departments d
    ON e.department_id = d.department_id
ORDER BY d.department_name, e.employee_name;

-- Question 11 (AND + OR): Find ACTIVE employees in Engineering (101) OR DevOps & Cloud (106)
-- earning at least 90,000.00. Parentheses ensure AND binds cleanly to both OR departments.
SELECT employee_id, employee_name, department_id, salary, employment_status
FROM employees
WHERE employment_status = 'ACTIVE'
  AND (department_id = 101 OR department_id = 106)
  AND salary >= 90000.00
ORDER BY salary DESC;

-- Question 12 (NOT + IS NOT NULL): Find on-site employees (NOT remote) who have a phone number
-- and are NOT IN ('INACTIVE', 'ON_LEAVE') status.
SELECT employee_id, employee_name, phone_number, employment_status, is_remote
FROM employees
WHERE employment_status NOT IN ('INACTIVE', 'ON_LEAVE')
  AND phone_number IS NOT NULL
  AND NOT is_remote
ORDER BY employee_id;

-- =============================================================================
-- PART 5: SAFE TRANSACTION HANDLING (InnoDB — No DDL Inside Transactions)
-- =============================================================================

-- Demonstration A: Successful Transaction (COMMIT)
-- Step 1: Check original salary of employee 1001 (expected: 115000.00)
SELECT employee_id, employee_name, salary
FROM employees
WHERE employee_id = 1001;

-- Step 2: Start transaction, apply raise, inspect inside transaction, then COMMIT
START TRANSACTION;

UPDATE employees
SET salary = salary + 5000.00
WHERE employee_id = 1001;

-- Verify inside transaction (expected: 120000.00)
SELECT employee_id, employee_name, salary AS salary_inside_tx
FROM employees
WHERE employee_id = 1001;

COMMIT;

-- Verify after COMMIT (change is permanent: 120000.00)
SELECT employee_id, employee_name, salary AS salary_after_commit
FROM employees
WHERE employee_id = 1001;

-- Demonstration B: Rollback Transaction (ROLLBACK)
-- Step 1: Check original salary of employee 1002 (expected: 132000.00)
SELECT employee_id, employee_name, salary AS salary_before_rollback_tx
FROM employees
WHERE employee_id = 1002;

-- Step 2: Start transaction, apply mistaken salary update, verify, then ROLLBACK
START TRANSACTION;

UPDATE employees
SET salary = 999999.00
WHERE employee_id = 1002;

-- Verify temporary un-committed value (expected: 999999.00)
SELECT employee_id, employee_name, salary AS temporary_salary
FROM employees
WHERE employee_id = 1002;

ROLLBACK;

-- Verify after ROLLBACK (original salary 132000.00 is fully restored)
SELECT employee_id, employee_name, salary AS salary_after_rollback
FROM employees
WHERE employee_id = 1002;
