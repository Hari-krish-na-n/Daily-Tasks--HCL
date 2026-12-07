-- =============================================================================
-- Day 19: CRUD Operations (MySQL 8.0+ / InnoDB)
-- File: schema.sql
-- Description: Creates the hcl_day19_crud database, departments table, and
--              employees table from a clean state with PK, FK, UNIQUE, NOT NULL,
--              DEFAULT, and CHECK constraints.
-- =============================================================================

-- Make script repeatable from a clean database state
DROP DATABASE IF EXISTS hcl_day19_crud;
CREATE DATABASE hcl_day19_crud
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hcl_day19_crud;

-- 1. DEPARTMENTS TABLE (Parent side of 1:N relationship)
CREATE TABLE departments (
    department_id   INT          AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL,
    location        VARCHAR(100) NOT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_department_name UNIQUE (department_name)
) ENGINE=InnoDB;

-- 2. EMPLOYEES TABLE (Child side referencing departments)
-- Uses DECIMAL(10, 2) for exact currency precision and InnoDB for transactions.
-- phone_number is intentionally nullable to support IS NULL demonstrations.
CREATE TABLE employees (
    employee_id       INT            AUTO_INCREMENT PRIMARY KEY,
    employee_name     VARCHAR(100)   NOT NULL,
    email             VARCHAR(150)   NOT NULL,
    phone_number      VARCHAR(20)    NULL,
    salary            DECIMAL(10, 2) NOT NULL,
    hire_date         DATE           NOT NULL,
    department_id     INT            NOT NULL,
    employment_status VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    is_remote         BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_employee_email UNIQUE (email),
    CONSTRAINT chk_employee_salary CHECK (salary > 0),
    CONSTRAINT chk_employment_status CHECK (
        employment_status IN ('ACTIVE', 'ON_LEAVE', 'PROBATION', 'INACTIVE')
    ),
    CONSTRAINT fk_employees_department
        FOREIGN KEY (department_id)
        REFERENCES departments (department_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;
