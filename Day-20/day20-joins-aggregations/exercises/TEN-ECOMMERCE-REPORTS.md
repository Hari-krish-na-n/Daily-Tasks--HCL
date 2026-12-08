# Day 20 Exercises: 10 E-Commerce & 5 Auction Reports (Validation Guide)

All 10 e-commerce queries live in [`../sql/joins.sql`](../sql/joins.sql) and all 5 Online Auction System reports live in [`../sql/project-reports.sql`](../sql/project-reports.sql).

---

## 1. Ten E-Commerce Questions (Expected Row Counts & Join Logic)

| # | Question | Join & Aggregation Used | Expected Rows (from `seed.sql`) | Key Validation Check |
|---|---|---|---|---|
| 1 | Customers without orders | `LEFT JOIN orders` + `WHERE o.order_id IS NULL` | `2` (`customer_id` 9, 10) | Unmatched customers preserved with `NULL` order fields |
| 2 | Revenue per category | `LEFT JOIN products` + `LEFT JOIN order_items`, `SUM(oi.quantity * oi.unit_price)` | `5` categories | Uses historical `oi.unit_price`, not catalog `p.unit_price` |
| 3 | Categories with avg item value > `2500.00` | `INNER JOIN`, `AVG(oi.quantity * oi.unit_price)`, `HAVING` | `4` categories | Excludes Books & Stationery (`avg = 1226.67`) |
| 4 | Employee–manager pairs | `SELF JOIN` (`employees e LEFT JOIN employees m`) | `8` employees | Preserves employees `1` and `2` (`manager_id IS NULL`) |
| 5 | Complete product & supplier listing | `LEFT JOIN` `UNION` `RIGHT JOIN` | `21` rows | Product `20` (`NULL` supplier) + Supplier `8` (`NULL` product); `UNION` removes duplicates |
| 6 | Total orders per customer | `LEFT JOIN orders`, `COUNT(o.order_id)` | `10` customers | Uses `COUNT(o.order_id)` so customers `9` and `10` return `0` (not `1`) |
| 7 | Top 5 highest-revenue products | `INNER JOIN`, `SUM(oi.quantity)`, `SUM(oi.quantity * oi.unit_price)`, `LIMIT 5` | `5` products | Ranks products by historical revenue descending |
| 8 | Suppliers and product counts | `LEFT JOIN products`, `COUNT(p.product_id)` | `8` suppliers | Supplier `8` returns `product_count = 0` |
| 9 | Orders with customer info | `INNER JOIN customers`, `ORDER BY o.order_date DESC` | `20` orders | All 20 orders matched and sorted newest first |
| 10 | Category-wise order summary | Multi-join + `COUNT`, `SUM`, `AVG`, `HAVING` | `5` categories | Item counts sum to `32`; total revenue across all 5 categories = `129,860.00` |

---

## 2. Five Online Auction System Reports (Verified Day 18/19 Schema)

| Report | Tables Joined (`hcl_day19_auction_test`) | Duplicate-Row Prevention |
|---|---|---|
| 1. Seller Auction Summary | `sellers` → `users` → `LEFT JOIN auctions` | Does **not** join `bids`, so auction counts are never multiplied by bid count |
| 2. Auction Bid Summary | `auctions` → `LEFT JOIN bids` | Aggregates `bids` directly per `auction_id`; `LEFT JOIN` keeps 0-bid draft listings |
| 3. Bidder Activity Report | `bidders` → `users` → `LEFT JOIN bids` | Uses `COUNT(DISTINCT b.auction_id)` for unique auctions participated vs `COUNT(b.id)` for total bids |
| 4. Auction Performance Report | `auctions` + `sellers` + `users` + `LEFT JOIN (bid_stats subquery)` | Pre-aggregates `bids` by `auction_id` before joining so `reserve_price` and `total_bids` stay exact |
| 5. Settlement & Shipment Report | `settlements` → `auctions` → `users` (`seller_u`, `buyer_u`) | Joins `users` twice with distinct aliases (`seller_u` and `buyer_u`) |

---

## 3. Why Row-Multiplication Checks Matter
If you join a `1:N` parent (`orders`) to a child (`order_items`) and also join another `1:N` child (e.g., `bids` + `settlements` or `auctions` + `bids`), parent columns repeat once per child row—causing `SUM()` or `COUNT()` on parent attributes to inflate. Keeping joins strictly along one grain (`categories -> products -> order_items`) or pre-aggregating child tables in derived subqueries (Report 4) prevents inflated totals.
