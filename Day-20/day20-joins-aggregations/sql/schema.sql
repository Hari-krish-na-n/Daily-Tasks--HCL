-- =============================================================================
-- Day 20: Joins & Aggregations — E-Commerce Sample Database Schema (MySQL 8.0+)
-- File: schema.sql
-- Storage Engine: InnoDB
-- =============================================================================

DROP DATABASE IF EXISTS hcl_day20_ecommerce;
CREATE DATABASE hcl_day20_ecommerce
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hcl_day20_ecommerce;

-- 1. Customers Table
CREATE TABLE customers (
    customer_id       INT          NOT NULL,
    customer_name     VARCHAR(100) NOT NULL,
    email             VARCHAR(150) NOT NULL,
    city              VARCHAR(80)  NOT NULL,
    registration_date DATE         NOT NULL,
    CONSTRAINT pk_customers PRIMARY KEY (customer_id),
    CONSTRAINT uq_customers_email UNIQUE (email)
) ENGINE=InnoDB;

-- 2. Categories Table
CREATE TABLE categories (
    category_id   INT          NOT NULL,
    category_name VARCHAR(100) NOT NULL,
    CONSTRAINT pk_categories PRIMARY KEY (category_id),
    CONSTRAINT uq_categories_name UNIQUE (category_name)
) ENGINE=InnoDB;

-- 3. Suppliers Table
CREATE TABLE suppliers (
    supplier_id   INT          NOT NULL,
    supplier_name VARCHAR(120) NOT NULL,
    city          VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_suppliers PRIMARY KEY (supplier_id)
) ENGINE=InnoDB;

-- 4. Products Table (supplier_id is nullable to allow unmatched products for FULL OUTER JOIN demo)
CREATE TABLE products (
    product_id   INT            NOT NULL,
    product_name VARCHAR(120)   NOT NULL,
    category_id  INT            NOT NULL,
    supplier_id  INT            NULL,
    unit_price   DECIMAL(10, 2) NOT NULL CHECK (unit_price > 0),
    CONSTRAINT pk_products PRIMARY KEY (product_id),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id)
        REFERENCES categories (category_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_products_supplier FOREIGN KEY (supplier_id)
        REFERENCES suppliers (supplier_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 5. Orders Table
CREATE TABLE orders (
    order_id     INT         NOT NULL,
    customer_id  INT         NOT NULL,
    order_date   DATE        NOT NULL,
    order_status VARCHAR(30) NOT NULL CHECK (order_status IN ('DELIVERED', 'SHIPPED', 'PROCESSING', 'CANCELLED')),
    CONSTRAINT pk_orders PRIMARY KEY (order_id),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id)
        REFERENCES customers (customer_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 6. Order Items Table (stores historical unit_price at time of purchase)
CREATE TABLE order_items (
    order_item_id INT            NOT NULL,
    order_id      INT            NOT NULL,
    product_id    INT            NOT NULL,
    quantity      INT            NOT NULL CHECK (quantity > 0),
    unit_price    DECIMAL(10, 2) NOT NULL CHECK (unit_price >= 0),
    CONSTRAINT pk_order_items PRIMARY KEY (order_item_id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id)
        REFERENCES orders (order_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_order_items_product FOREIGN KEY (product_id)
        REFERENCES products (product_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT uq_order_product UNIQUE (order_id, product_id)
) ENGINE=InnoDB;

-- 7. Employees Table (self-referencing manager_id FK; NULL for top-level managers)
CREATE TABLE employees (
    employee_id   INT            NOT NULL,
    employee_name VARCHAR(100)   NOT NULL,
    manager_id    INT            NULL,
    department    VARCHAR(80)    NOT NULL,
    salary        DECIMAL(10, 2) NOT NULL CHECK (salary > 0),
    CONSTRAINT pk_employees PRIMARY KEY (employee_id),
    CONSTRAINT fk_employees_manager FOREIGN KEY (manager_id)
        REFERENCES employees (employee_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;
