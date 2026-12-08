# Day 20: Joins & Aggregations (MySQL)

**Author:** Hari Krishna  
**Training Program:** HCL Java Training — Online Auction System Track  
**Module:** `Day-20/day20-joins-aggregations`  
**RDBMS:** MySQL 8.0+ (`InnoDB`)

---

## 1. Day 20 Objectives
- Master SQL `JOIN` types (`INNER`, `LEFT`, `RIGHT`, `FULL OUTER` emulation, and `SELF JOIN`).
- Apply SQL aggregate functions (`COUNT`, `SUM`, `AVG`, `MAX`, `MIN`) with `GROUP BY` and `HAVING`.
- Distinguish row filtering (`WHERE`) from group filtering (`HAVING`) and `COUNT(*)` from `COUNT(column)`.
- Build a 7-table e-commerce MySQL lab (`hcl_day20_ecommerce`) and answer 10 reporting questions.
- Create 5 read-only Online Auction System business reports using verified Day 18/19 schema entities.

---

## 2–7. SQL JOIN Concepts Summary
Detailed examples and Venn explanations are in [`concepts/SQL-JOINS-AND-AGGREGATIONS.md`](concepts/SQL-JOINS-AND-AGGREGATIONS.md).

- **`INNER JOIN`:** Returns only matching rows where `parent.pk = child.fk`.
- **`LEFT JOIN`:** Returns all left-table rows plus matching right rows (`NULL` when unmatched; filter with `WHERE right_key IS NULL` to find unmatched items).
- **`RIGHT JOIN`:** Returns all right-table rows plus matching left rows (equivalent to reversing table order in a `LEFT JOIN`).
- **`FULL OUTER JOIN` Emulation in MySQL:** MySQL lacks native `FULL OUTER JOIN` syntax, so we combine `LEFT JOIN` and `RIGHT JOIN` using `UNION` (which removes duplicate matching rows; use `UNION ALL` only when halves are disjoint).
- **`SELF JOIN`:** Joins a table to itself using distinct aliases (`employees e LEFT JOIN employees m`) to map employee–manager pairs.

---

## 8–12. Aggregation, `GROUP BY`, `HAVING`, and `COUNT`
- **Functions:** `COUNT()` (row counts), `SUM()` (revenue `quantity * unit_price`), `AVG()` (averages), `MAX()`, `MIN()`.
- **`GROUP BY`:** Groups rows by non-aggregated `SELECT` keys so aggregates run once per group.
- **`HAVING` vs `WHERE`:** `WHERE` filters individual rows **before** grouping; `HAVING` filters grouped results **after** `GROUP BY` and aggregate calculations.
- **`COUNT(*)` vs `COUNT(column)`:** `COUNT(*)` counts `NULL`-padded `LEFT JOIN` rows as `1`, whereas `COUNT(order_id)` counts only non-null matches and correctly returns `0` for unmatched parents.

---

## 13. E-Commerce Database Structure (`hcl_day20_ecommerce`)
Defined in [`sql/schema.sql`](sql/schema.sql) and populated in [`sql/seed.sql`](sql/seed.sql):
- **7 InnoDB Tables:** `customers` (10), `categories` (5), `suppliers` (8), `products` (20), `orders` (20), `order_items` (32), `employees` (8).
- Edge cases included: 2 customers without orders, 1 supplier with 0 products, 1 product with `NULL` supplier, 3 products with 0 sales, historical `order_items.unit_price`, and 2 top-level employees with `NULL` `manager_id`.

---

## 14–16. Reports, Validation & Duplicate Prevention
- **10 E-Commerce Questions:** Implemented in [`sql/joins.sql`](sql/joins.sql) and summarized in [`exercises/TEN-ECOMMERCE-REPORTS.md`](exercises/TEN-ECOMMERCE-REPORTS.md).
- **5 Online Auction System Reports:** Implemented in [`sql/project-reports.sql`](sql/project-reports.sql) against verified Day 19 `hcl_day19_auction_test` tables (`users`, `sellers`, `bidders`, `auctions`, `bids`, `settlements`).
- **Duplicate-Row Validation:** Report 1 isolates `sellers -> auctions` (without `bids`), Report 3 uses `COUNT(DISTINCT b.auction_id)`, and Report 4 pre-aggregates `bids` in a derived subquery so row multiplication never inflates totals.

---

## 17–18. SQL Execution & Screenshot Note
```bash
cd Day-20/day20-joins-aggregations/sql
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -u root -p -t < joins.sql
mysql -u root -p < ../../Day-19/day19-crud-operations/sql/auction-crud-examples.sql
mysql -u root -p -t < project-reports.sql
```
*(Honest Note: MySQL Server is not installed in the build environment used to author these scripts, so live execution and PNG screenshot capture must be run locally—see [`evidence/QUERY-RESULTS.md`](evidence/QUERY-RESULTS.md) for instructions and target screenshot filenames.)*

---

## 19. Learning Reflection
Building both the e-commerce exercises and the auction reports reinforced why `LEFT JOIN` requires `COUNT(child_id)` instead of `COUNT(*)`, why historical revenue must multiply `order_items.quantity * order_items.unit_price`, and how derived subqueries protect `1:N` aggregations from duplicate-row inflation.
