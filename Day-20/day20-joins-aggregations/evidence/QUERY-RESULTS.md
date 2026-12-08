# Day 20 — Execution & Screenshot Capture Guide

**Checked Date:** 2026-12-08  
**Target RDBMS:** MySQL 8.0+ (`InnoDB`)

---

## 1. Environment Status (Honest Disclosure)
As checked on this workstation (`Get-Command mysql`, `Get-Command mysqld`, `Get-Service *mysql*`, `C:\Program Files\MySQL`), **MySQL Server / MySQL CLI is not installed** and background command sessions do not attach a desktop window for GUI screen capture. Therefore:
- The Day 20 SQL scripts (`schema.sql`, `seed.sql`, `joins.sql`, `project-reports.sql`) have **not** been executed against a live MySQL instance yet.
- No query output tables or PNG screenshots have been fabricated.

---

## 2. Static Validation Completed
- Verified MySQL 8.0+ `InnoDB` DDL order (`schema.sql`), foreign keys, `CHECK` constraints, nullable `products.supplier_id` (for Question 5), and nullable `employees.manager_id` (for Question 4).
- Verified `seed.sql` inserts **10** customers (2 without orders), **5** categories, **8** suppliers (1 without products), **20** products (1 without supplier, 3 without order items), **20** orders, **32** `order_items`, and **8** employees (2 top-level managers).
- Verified `joins.sql` uses `COUNT(o.order_id)` / `COUNT(p.product_id)` instead of `COUNT(*)` on `LEFT JOIN` queries, historical `oi.unit_price` for revenue, and `LEFT JOIN ... UNION ... RIGHT JOIN` for MySQL `FULL OUTER JOIN` emulation.
- Verified `project-reports.sql` strictly references existing Day 19 `hcl_day19_auction_test` tables (`users`, `sellers`, `bidders`, `auctions`, `bids`, `settlements`) and uses derived-table pre-aggregation in Report 4.

---

## 3. Manual Execution & Screenshot Capture Steps

Once MySQL 8.0+ is running locally:

```bash
# 1. Create and seed the Day 20 E-Commerce database
cd Day-20/day20-joins-aggregations/sql
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql

# 2. Run the 10 e-commerce reporting queries with bordered table output
mysql -u root -p -t < joins.sql

# 3. Prerequisite for Online Auction reports, then run the 5 business reports
mysql -u root -p < ../../Day-19/day19-crud-operations/sql/auction-crud-examples.sql
mysql -u root -p -t < project-reports.sql
```

### Saving Genuine Screenshots
Capture readable terminal / MySQL Workbench result grids (cropping unrelated desktop space and excluding passwords):
- Main screenshot: `Day-20/day20-joins-aggregations/sample-output.png`
- Optional query screenshots under `Day-20/day20-joins-aggregations/evidence/`:
  - `inner-left-join-output.png`
  - `right-full-join-output.png`
  - `self-join-output.png`
  - `aggregation-report-output.png`
  - `auction-business-reports.png`
