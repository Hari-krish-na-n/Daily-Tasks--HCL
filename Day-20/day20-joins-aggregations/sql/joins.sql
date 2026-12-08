-- =============================================================================
-- Day 20: Joins & Aggregations — 10 E-Commerce Reporting Questions (MySQL 8.0+)
-- File: joins.sql
-- Database: hcl_day20_ecommerce
-- =============================================================================

USE hcl_day20_ecommerce;

-- -----------------------------------------------------------------------------
-- Verification Counts (Run after seed.sql)
-- -----------------------------------------------------------------------------
SELECT
    (SELECT COUNT(*) FROM customers)   AS total_customers,
    (SELECT COUNT(*) FROM categories)  AS total_categories,
    (SELECT COUNT(*) FROM suppliers)   AS total_suppliers,
    (SELECT COUNT(*) FROM products)    AS total_products,
    (SELECT COUNT(*) FROM orders)      AS total_orders,
    (SELECT COUNT(*) FROM order_items) AS total_order_items,
    (SELECT COUNT(*) FROM employees)   AS total_employees;

-- -----------------------------------------------------------------------------
-- Question 1: Customers without orders
-- Business Question: Which customers have never placed an order?
-- Uses LEFT JOIN + IS NULL so unmatched customers are isolated cleanly.
-- -----------------------------------------------------------------------------
SELECT c.customer_id,
       c.customer_name,
       c.email,
       c.city,
       c.registration_date
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- -----------------------------------------------------------------------------
-- Question 2: Revenue per category
-- Business Question: What is the total historical revenue earned per category?
-- Uses oi.quantity * oi.unit_price (historical order-item price, NOT catalog
-- products.unit_price) and LEFT JOIN so even categories with 0 sales appear.
-- -----------------------------------------------------------------------------
SELECT c.category_id,
       c.category_name,
       COALESCE(SUM(oi.quantity * oi.unit_price), 0.00) AS total_revenue
FROM categories c
LEFT JOIN products p     ON c.category_id = p.category_id
LEFT JOIN order_items oi ON p.product_id  = oi.product_id
GROUP BY c.category_id, c.category_name
ORDER BY total_revenue DESC;

-- -----------------------------------------------------------------------------
-- Question 3: Categories with average order-item value greater than 2500.00
-- Business Question: Which categories have an average order-item value above 2500?
-- Averages the extended line-item amount (oi.quantity * oi.unit_price) across
-- order_items belonging to each category, filtered after grouping via HAVING.
-- -----------------------------------------------------------------------------
SELECT c.category_id,
       c.category_name,
       COUNT(oi.order_item_id)                     AS item_line_count,
       ROUND(AVG(oi.quantity * oi.unit_price), 2)  AS avg_order_item_value
FROM categories c
INNER JOIN products p     ON c.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id  = oi.product_id
GROUP BY c.category_id, c.category_name
HAVING AVG(oi.quantity * oi.unit_price) > 2500.00
ORDER BY avg_order_item_value DESC;

-- -----------------------------------------------------------------------------
-- Question 4: Employee-manager pairs (SELF JOIN)
-- Business Question: Who reports to whom in the company?
-- Uses LEFT JOIN on employees (e -> m) so top-level employees with
-- manager_id IS NULL are also included in the output.
-- -----------------------------------------------------------------------------
SELECT e.employee_id,
       e.employee_name AS employee_name,
       e.department,
       COALESCE(m.employee_name, 'Top-Level / No Manager') AS manager_name
FROM employees e
LEFT JOIN employees m ON e.manager_id = m.employee_id
ORDER BY e.employee_id;

-- -----------------------------------------------------------------------------
-- Question 5: Complete product and supplier listing (FULL OUTER JOIN emulation)
-- Business Question: List all products and suppliers, including products with
-- no supplier (NULL supplier_id) and suppliers supplying zero products.
-- MySQL does not support FULL OUTER JOIN directly, so LEFT JOIN + UNION +
-- RIGHT JOIN combines both sides while UNION deduplicates matching rows.
-- -----------------------------------------------------------------------------
SELECT p.product_id,
       p.product_name,
       s.supplier_id,
       s.supplier_name,
       s.city AS supplier_city
FROM products p
LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id
UNION
SELECT p.product_id,
       p.product_name,
       s.supplier_id,
       s.supplier_name,
       s.city AS supplier_city
FROM products p
RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id
ORDER BY product_id, supplier_id;

-- -----------------------------------------------------------------------------
-- Question 6: Total orders per customer (including zero-order customers)
-- Business Question: How many orders has each customer placed?
-- Uses COUNT(o.order_id) instead of COUNT(*) because COUNT(*) counts NULL-padded
-- LEFT JOIN rows as 1, whereas COUNT(o.order_id) correctly returns 0.
-- -----------------------------------------------------------------------------
SELECT c.customer_id,
       c.customer_name,
       c.city,
       COUNT(o.order_id) AS total_orders
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.customer_name, c.city
ORDER BY total_orders DESC, c.customer_id;

-- -----------------------------------------------------------------------------
-- Question 7: Top 5 highest-revenue products
-- Business Question: Which 5 products generated the highest total revenue?
-- Uses INNER JOIN between products and order_items, SUM(quantity), and
-- SUM(quantity * unit_price), sorted descending with LIMIT 5.
-- -----------------------------------------------------------------------------
SELECT p.product_id,
       p.product_name,
       SUM(oi.quantity)                 AS total_quantity_sold,
       SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM products p
INNER JOIN order_items oi ON p.product_id = oi.product_id
GROUP BY p.product_id, p.product_name
ORDER BY total_revenue DESC, total_quantity_sold DESC
LIMIT 5;

-- -----------------------------------------------------------------------------
-- Question 8: Suppliers and their product counts
-- Business Question: How many products does each supplier supply (including 0)?
-- Uses LEFT JOIN + COUNT(p.product_id) so Supplier 8 appears with count 0.
-- -----------------------------------------------------------------------------
SELECT s.supplier_id,
       s.supplier_name,
       s.city,
       COUNT(p.product_id) AS product_count
FROM suppliers s
LEFT JOIN products p ON s.supplier_id = p.supplier_id
GROUP BY s.supplier_id, s.supplier_name, s.city
ORDER BY product_count DESC, s.supplier_id;

-- -----------------------------------------------------------------------------
-- Question 9: Orders with customer information
-- Business Question: List every order alongside its customer, newest first.
-- Uses INNER JOIN because every order belongs to a valid customer.
-- -----------------------------------------------------------------------------
SELECT o.order_id,
       c.customer_name,
       o.order_date,
       o.order_status
FROM orders o
INNER JOIN customers c ON o.customer_id = c.customer_id
ORDER BY o.order_date DESC, o.order_id DESC;

-- -----------------------------------------------------------------------------
-- Question 10: Category-wise order summary
-- Business Question: Summarize item count, quantity sold, total revenue, and
-- average line-item value per category for categories with >= 3 items and
-- total revenue > 5000.00.
-- Note: Joining categories (1) -> products (N) -> order_items (M) does not
-- duplicate order_items rows because each order_item belongs to 1 product and
-- 1 category.
-- -----------------------------------------------------------------------------
SELECT c.category_name,
       COUNT(oi.order_item_id)                    AS number_of_order_items,
       SUM(oi.quantity)                           AS total_quantity_sold,
       SUM(oi.quantity * oi.unit_price)           AS total_revenue,
       ROUND(AVG(oi.quantity * oi.unit_price), 2) AS avg_order_item_value
FROM categories c
INNER JOIN products p     ON c.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id  = oi.product_id
GROUP BY c.category_id, c.category_name
HAVING COUNT(oi.order_item_id) >= 3
   AND SUM(oi.quantity * oi.unit_price) > 5000.00
ORDER BY total_revenue DESC;
