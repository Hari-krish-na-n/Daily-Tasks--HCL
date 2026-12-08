# Day 20 Concepts: SQL Joins and Aggregations (MySQL 8.0+)

This reference explains SQL `JOIN` types and aggregation functions with beginner-friendly examples for HCL placement evaluation.

---

## 1. SQL JOIN Concepts

Tables in a normalized database store related entities separately and connect them using **Primary Keys (PK)** and **Foreign Keys (FK)**. A `JOIN` recombines rows from two or more tables based on a matching key condition.

### 1.1 `INNER JOIN`
- **What it does:** Returns **only** the rows that have matching key values in **both** tables.
- **How keys connect:** Typically `child.foreign_key = parent.primary_key`.
- **Example (`customers` + `orders`):**
  ```sql
  SELECT c.customer_name, o.order_id, o.order_date
  FROM customers c
  INNER JOIN orders o ON c.customer_id = o.customer_id;
  ```
  Customers who have never placed an order are excluded because they have no matching `order.customer_id`.

### 1.2 `LEFT JOIN`
- **What it does:** Returns **all** rows from the left table, plus matching rows from the right table.
- **Unmatched rows:** When a left-table row has no match on the right, all right-table columns appear as `NULL`.
- **Finding unmatched rows with `IS NULL`:**
  ```sql
  -- Find customers who have never placed an order
  SELECT c.customer_id, c.customer_name, c.city
  FROM customers c
  LEFT JOIN orders o ON c.customer_id = o.customer_id
  WHERE o.order_id IS NULL;
  ```

### 1.3 `RIGHT JOIN`
- **What it does:** Returns **all** rows from the right table, plus matching rows from the left table (`NULL` when no left match exists).
- **Difference from `LEFT JOIN`:** `LEFT JOIN` preserves unmatched rows from the **left** table; `RIGHT JOIN` preserves unmatched rows from the **right** table.
- **Equivalent `LEFT JOIN` example:** Any `RIGHT JOIN` can be rewritten as a `LEFT JOIN` by swapping table order:
  ```sql
  -- RIGHT JOIN
  SELECT p.product_name, s.supplier_name
  FROM products p
  RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id;

  -- Equivalent LEFT JOIN (more commonly preferred for readability)
  SELECT p.product_name, s.supplier_name
  FROM suppliers s
  LEFT JOIN products p ON s.supplier_id = p.supplier_id;
  ```

### 1.4 `FULL OUTER JOIN` (Emulated in MySQL)
- **What it means:** Returns all matching rows plus all unmatched rows from **both** the left and right tables.
- **Why MySQL needs emulation:** MySQL does **not** support the `FULL OUTER JOIN` keyword natively.
- **MySQL-compatible emulation (`LEFT JOIN` + `UNION` + `RIGHT JOIN`):**
  ```sql
  SELECT p.product_id, p.product_name, s.supplier_id, s.supplier_name
  FROM products p
  LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id
  UNION
  SELECT p.product_id, p.product_name, s.supplier_id, s.supplier_name
  FROM products p
  RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id;
  ```
- **`UNION` vs `UNION ALL`:**
  - `UNION` automatically removes duplicate rows (including matching `(product, supplier)` pairs produced by both sides), preventing double-counting.
  - `UNION ALL` keeps all rows including duplicates and is faster when you know both halves are strictly disjoint (for example, adding `WHERE p.product_id IS NULL` to the second `SELECT`).

### 1.5 `SELF JOIN`
- **What it is:** Joining a table to **itself** to model hierarchical relationships stored in one table (such as employee → manager).
- **Why aliases are mandatory:** Without distinct table aliases (e.g., `e` for employee and `m` for manager), column names like `employee_name` and `employee_id` would be ambiguous.
- **Example (`employees`):**
  ```sql
  SELECT e.employee_name AS employee,
         COALESCE(m.employee_name, 'Top-Level / No Manager') AS manager
  FROM employees e
  LEFT JOIN employees m ON e.manager_id = m.employee_id;
  ```

### 1.6 JOIN Comparison Table

| Join Type | Result |
|---|---|
| `INNER JOIN` | Only matching rows |
| `LEFT JOIN` | All left rows and matching right rows |
| `RIGHT JOIN` | All right rows and matching left rows |
| `FULL OUTER JOIN` | All matching and unmatched rows from both sides |
| `SELF JOIN` | A table joined with itself |

```mermaid
flowchart LR
    A["Left Table (A)"] --- I["INNER: A ∩ B"]
    B["Right Table (B)"] --- I
    L["LEFT: All A + matching B"]
    R["RIGHT: All B + matching A"]
    F["FULL OUTER: All A ∪ All B"]
```

---

## 2. SQL Aggregation Concepts

### 2.1 `COUNT()`
- `COUNT(*)`: Counts **every row** in the group, even if columns contain `NULL` (including `LEFT JOIN` rows with no child match!).
- `COUNT(column_name)`: Counts only rows where `column_name IS NOT NULL`. Always use `COUNT(o.order_id)` instead of `COUNT(*)` after a `LEFT JOIN` so unmatched rows count as `0` rather than `1`.
- `COUNT(DISTINCT column_name)`: Counts unique non-null values (e.g., how many distinct auctions a bidder participated in).

### 2.2 `SUM()`
Adds numeric values across a group or table:
```sql
-- Total value of a specific order, total revenue, and total sales per category
SELECT c.category_name,
       SUM(oi.quantity * oi.unit_price) AS total_category_revenue
FROM categories c
INNER JOIN products p     ON c.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
GROUP BY c.category_id, c.category_name;
```

### 2.3 `AVG()`
Computes the arithmetic mean of non-null numeric values:
```sql
-- Average product catalog price vs average line-item revenue per category
SELECT c.category_name,
       ROUND(AVG(p.unit_price), 2)               AS avg_product_price,
       ROUND(AVG(oi.quantity * oi.unit_price), 2) AS avg_item_revenue
FROM categories c
INNER JOIN products p     ON c.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
GROUP BY c.category_id, c.category_name;
```
*(Note: If you need average **order** value across whole orders, compute order totals first in a subquery before calling `AVG()` so multi-item orders are not counted multiple times.)*

### 2.4 `GROUP BY`
- Collapses multiple rows that share the same key value (such as `category_id` or `customer_id`) into one summary row per group.
- Aggregate functions (`COUNT`, `SUM`, `AVG`, `MAX`, `MIN`) then calculate one result per group.
- **SQL rule:** Non-aggregated columns in the `SELECT` list should appear in `GROUP BY` because MySQL `ONLY_FULL_GROUP_BY` requires each non-aggregated column to be functionally dependent on the grouping keys.

### 2.5 `HAVING`
- Filters **grouped** rows **after** `GROUP BY` and aggregate functions (`COUNT`, `SUM`, `AVG`) have been calculated.
- Example: `HAVING SUM(oi.quantity * oi.unit_price) > 10000`.

### 2.6 `WHERE` vs `HAVING`

| `WHERE` | `HAVING` |
|---|---|
| Filters individual rows | Filters grouped results |
| Applied before grouping | Applied after grouping |
| Normally does not filter aggregate results directly | Can filter `COUNT`, `SUM`, `AVG` results |

**Combined example (`WHERE` + `HAVING` in one query):**
```sql
SELECT c.category_name,
       COUNT(oi.order_item_id)          AS delivered_item_count,
       SUM(oi.quantity * oi.unit_price) AS delivered_revenue
FROM categories c
INNER JOIN products p     ON c.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o       ON oi.order_id = o.order_id
WHERE o.order_status = 'DELIVERED'       -- Filters individual order rows BEFORE grouping
GROUP BY c.category_id, c.category_name
HAVING SUM(oi.quantity * oi.unit_price) > 5000.00; -- Filters category groups AFTER SUM()
```
