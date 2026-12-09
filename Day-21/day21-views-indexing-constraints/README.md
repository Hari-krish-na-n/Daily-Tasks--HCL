# Day 21: Views, Indexing & Constraints (MySQL)

**Author:** Hari Krishnan  
**Training Program:** HCL Java Training — Online Auction System Track  
**Module:** `Day-21/day21-views-indexing-constraints`  
**Database Engine:** **MySQL 8.0+ (`InnoDB`)**  
**Target Schema Reused:** `hcl_day19_auction_test` (created in [`Day-19/day19-crud-operations/sql/auction-crud-examples.sql`](../../Day-19/day19-crud-operations/sql/auction-crud-examples.sql) and reused in [`Day-20/day20-joins-aggregations/sql/project-reports.sql`](../../Day-20/day20-joins-aggregations/sql/project-reports.sql))

> **Verification Status — NOT RUN Locally:**  
> Checked the workstation environment (`mysql`, `mysqld`, `mysqlsh`, `docker`, and Windows MySQL/MariaDB services are **not installed**). Therefore, all Day 21 SQL scripts are statically verified and ready to execute, while live query plans, constraint rejection outputs, and screenshots are honestly marked **NOT RUN** (no execution results or screenshots were fabricated).

---

## 1. Core Concepts Explained in Simple Words

### 1. Primary Key vs Foreign Key
- **Primary Key (`PRIMARY KEY`):** The unique, non-null ID badge of every row in its own table (e.g., `users.id`, `auctions.id`, `bids.id`).
- **Foreign Key (`FOREIGN KEY`):** A column in a child table that points to a Primary Key (or `UNIQUE` key) in a parent table (e.g., `bids.auction_id -> auctions.id`), preventing orphaned child rows.

### 2. `UNIQUE` vs `PRIMARY KEY`
| Feature | `PRIMARY KEY` | `UNIQUE` |
|---|---|---|
| **How many per table?** | Only **1** | **Many** allowed (e.g., `username` and `email`) |
| **Allows `NULL`?** | **Never** (`NOT NULL` required) | Allowed (in MySQL, multiple `NULL`s are permitted unless column is `NOT NULL`) |
| **Role** | Main identity of the row & InnoDB clustered index | Enforces uniqueness on alternate business keys |

### 3. `CHECK`, `NOT NULL`, and `DEFAULT`
- **`CHECK`:** Enforces a row-level business condition before saving (e.g., `amount > 0`, `end_time > start_time`, `NOT shipped OR paid`).
- **`NOT NULL`:** Rejects missing values (`NULL`) for mandatory fields such as `auctions.product_name` and `bids.bid_time`.
- **`DEFAULT`:** Automatically supplies a fallback value when an `INSERT` omits that column (e.g., `auctions.status DEFAULT 'PENDING'`, `created_at DEFAULT CURRENT_TIMESTAMP`).

### 4. `CASCADE` vs `SET NULL` vs `RESTRICT`
These rules define what MySQL does when someone deletes a **parent row** while **child rows** still point to it:
- **`ON DELETE CASCADE`:** Deletes matching child rows automatically with the parent. *Use only for non-financial dependent records* (e.g., user watchlist bookmarks when a disposable draft auction is deleted).
- **`ON DELETE SET NULL`:** Keeps child rows intact and sets their nullable FK column to `NULL` (e.g., `auctions_lab.moderated_by_admin` becomes `NULL` if an admin account is removed).
- **`ON DELETE RESTRICT`:** **Blocks** parent deletion whenever child records exist (`ERROR 1451`). Mandatory for `bids`, `auctions`, and `settlements` so financial and audit history cannot be wiped out accidentally.

### 5. B-Tree Index and Composite Index
- **B-Tree Index:** A balanced sorted search tree storing indexed column values alongside pointers to rows, turning slow full table scans (`O(N)`) into fast logarithmic lookups (`O(log N)`).
- **Composite Index:** A single B-tree index built across **multiple columns** together, such as `(status, end_time)` or `(auction_id, amount DESC)`.

### 6. Why Composite Index Column Order Matters (Leftmost-Prefix Rule)
MySQL sorts a composite B-tree by the **first column first**, then breaks ties using the **second column**:
- An index on `(status, end_time)` speeds up queries on `(status)` alone OR `(status, end_time)` together.
- It **cannot** efficiently serve a query filtering on `(end_time)` alone because `end_time` values are scattered across every `status` bucket!
- Best practice: Put **equality (`=`) columns first** (`status = 'APPROVED'`, `auction_id = 1001`) and **range/sort columns second** (`end_time >= ... ORDER BY end_time`, `ORDER BY amount DESC`).

### 7. What `EXPLAIN` Shows
`EXPLAIN <SELECT ...>` prints MySQL's query execution plan without guessing performance:
- **`type`:** Access path (`ALL` = full table scan, `range` = index range scan, `ref` = non-unique index lookup, `const` = PK/unique lookup).
- **`possible_keys`:** Indexes MySQL considered using.
- **`key`:** The index MySQL actually chose (`NULL` if no index used).
- **`rows`:** Estimated number of rows MySQL expects to inspect.
- **`Extra`:** Important work indicators such as `Using filesort` (extra sorting step) or `Using index condition`.

### 8. What a Database View Is
A **View (`CREATE VIEW`)** is a saved virtual table backed by a `SELECT` query. It stores **only the query definition**, not a duplicate copy of rows, so querying the view always reflects live data from the underlying base tables.

### 9. How Views Help with Reporting and Security
1. **Reporting Simplification:** Dashboards run `SELECT * FROM auction_summary_view` instead of repeating multi-table `INNER JOIN` + `LEFT JOIN` subqueries everywhere.
2. **Column/Row Security:** Views expose only approved public columns (`auction_title`, `seller_name`, `total_bids`, `current_highest_bid`) while hiding sensitive fields (`users.password`, `users.email`, `bidders.max_budget`, admin logs).

### 10. Why Too Many Indexes Reduce Write Performance
Every `INSERT`, `UPDATE` (on indexed columns), or `DELETE` must update the table's clustered B-tree **plus every secondary B-tree index** on that table, consuming extra disk storage, buffer pool RAM, and write I/O. Only create indexes that actively support real queries!

---

## 2. Tables & Constraints Modified ([`constraints.sql`](constraints.sql))

Reused `hcl_day19_auction_test` (`users`, `admins`, `sellers`, `bidders`, `auctions`, `bids`, `proxy_bids`, `settlements`) and safely added missing rules via `ALTER TABLE`:

| Table | Constraints Already Present (Day 19) | Constraints Added in Day 21 (`ALTER TABLE`) |
|---|---|---|
| `users` | `PRIMARY KEY (id)`, `UNIQUE (username)`, `NOT NULL` columns, `CHECK (role IN (...))`, `DEFAULT` timestamps | `uq_users_email`: `UNIQUE (email)` |
| `auctions` | `PRIMARY KEY (id)`, `FK (seller_id)`, `CHECK (starting_price > 0)`, `CHECK (reserve_price >= starting_price)`, `CHECK (end_time > start_time)`, `CHECK (status IN (...))`, `DEFAULT` fields | `chk_auctions_current_bid`: `CHECK (current_bid >= starting_price)` |
| `settlements` | `PRIMARY KEY (id)`, `UNIQUE FK (auction_id)`, `FK` buyer/seller, `CHECK (gross_amount > 0)`, `DEFAULT` boolean flags | `chk_settlements_ship_requires_paid`: `CHECK (NOT shipped OR paid)`<br>`chk_settlements_payout_balance`: `CHECK (ROUND(gross_amount - platform_fee, 2) = ROUND(net_seller_payout, 2))` |

### Rules Enforced in Java Application Logic (Cannot Use Standard SQL `CHECK`)
1. **Minimum bid increment (`new bid >= current_bid + 500`):** MySQL `CHECK` cannot read another table (`auctions.current_bid`) from inside a `bids` row check.
2. **Self-bidding prevention (`bidder_id != seller_id`):** Requires cross-table lookup from `bids` to `auctions`.
3. **Anti-sniping 5-minute deadline extension:** Time-window workflow handled in Java `BiddingService`.

---

## 3. Constraint Test Cases ([`constraints.sql`](constraints.sql))

| Test Case | Operation | Expected Database Result | Execution Status |
|---|---|---|---|
| **Test 1 — Valid + `DEFAULT`** | Insert seller `901` + auction `9001` omitting `category`, `status`, `moderation_note`, `moderated_by` | Accepted; defaults fill `'General'`, `'PENDING'`, `'Awaiting review'`, `'Unmoderated'` | **NOT RUN** locally |
| **Test 2 — Duplicate `PRIMARY KEY`** | Insert `users.id = 901` twice | `ERROR 1062 (23000): Duplicate entry '901' for key 'users.PRIMARY'` | **NOT RUN** locally |
| **Test 3 — Duplicate `UNIQUE` Email** | Insert `users.id = 902` with `'seller901@auction.com'` | `ERROR 1062 (23000): Duplicate entry ... for key 'users.uq_users_email'` | **NOT RUN** locally |
| **Test 4 — `NULL` in `NOT NULL`** | Insert auction `9002` with `product_name = NULL` | `ERROR 1048 (23000): Column 'product_name' cannot be null` | **NOT RUN** locally |
| **Test 5 — Invalid `FOREIGN KEY`** | Insert auction `9003` with `seller_id = 9999` | `ERROR 1452 (23000): Cannot add or update a child row: a foreign key constraint fails` | **NOT RUN** locally |
| **Test 6 — Negative Price / Bid** | Insert `starting_price = -500.00` / `bids.amount = -250.00` | `ERROR 3819 (HY000): Check constraint '...' is violated` | **NOT RUN** locally |
| **Test 7 — Invalid `CHECK` Rules** | `role = 'SUPERUSER'`, `status = 'ARCHIVED'`, `end_time < start_time`, `shipped = TRUE` with `paid = FALSE` | `ERROR 3819 (HY000): Check constraint '...' is violated` | **NOT RUN** locally |

---

## 4. Two Justified Indexes & `EXPLAIN` Comparison

Defined in [`indexes.sql`](indexes.sql) with before/after plan scripts in [`explain-before.sql`](explain-before.sql) and [`explain-after.sql`](explain-after.sql):

1. **`idx_auctions_status_endtime ON auctions (status, end_time)`**
   - **Query Supported:** Active listings sorted by closing time (`WHERE status = 'APPROVED' AND end_time >= ... ORDER BY end_time ASC`).
   - **Column Order:** Equality filter (`status`) first; range/sort column (`end_time`) second. Also covers `WHERE status = ?` via leftmost prefix.
2. **`idx_bids_auction_amount ON bids (auction_id, amount DESC)`**
   - **Query Supported:** Bid history for an auction sorted highest bid first (`WHERE auction_id = 1001 ORDER BY amount DESC`) and `MAX(amount)` per `auction_id`.
   - **Column Order:** High-selectivity equality key (`auction_id`) first; descending sort key (`amount DESC`) second. Avoids creating a redundant single-column index on `auction_id`.

> **EXPLAIN Before/After Status:** **NOT RUN** locally (no MySQL instance installed). Note that on tiny 1–2 row seed tables, MySQL's cost optimizer may still choose `type: ALL` (1 clustered page scan) even after creating an index, whereas on larger datasets it switches to `type: range` / `ref` and eliminates `Using filesort`.

---

## 5. Reporting View: `auction_summary_view` ([`views.sql`](views.sql))

- **Definition:** Joins `auctions -> sellers -> users` and a pre-aggregated `bids` subquery (`COUNT(id)` and `MAX(amount)` grouped by `auction_id`) so multiple bids never inflate counts or expose `password`, `email`, or `max_budget`.
- **Updatability Check:** Queries `INFORMATION_SCHEMA.VIEWS` (`IS_UPDATABLE = 'NO'`) and includes a test `UPDATE` demonstrating why aggregated/derived-table views are read-only (`ERROR 1288`).
- **Expected Output Status:** **NOT RUN** locally.

---

## 6. Cascading Deletes (`cascade-tests.sql`)

Demonstrated inside a disposable isolated database (`hcl_day21_cascade_lab`) so `hcl_day19_auction_test` records are preserved:

| Rule | Relationship Tested | Expected Behavior | Status |
|---|---|---|---|
| `ON DELETE CASCADE` | `watchlist_items_lab.auction_id -> auctions_lab(auction_id)` | Deleting draft auction `101` automatically removes watchlist items `201`, `202` | **NOT RUN** locally |
| `ON DELETE SET NULL` | `auctions_lab.moderated_by_admin -> admins_lab(admin_id)` | Deleting admin `1` keeps auction `102` and sets `moderated_by_admin = NULL` | **NOT RUN** locally |
| `ON DELETE RESTRICT` | `bids_lab.auction_id -> auctions_lab(auction_id)` | Deleting auction `102` (which has bid `301`) fails with `ERROR 1451` | **NOT RUN** locally |

---

## 7. Files & Execution Instructions

### Directory Layout
```text
Day-21/day21-views-indexing-constraints/
├── README.md
├── constraints.sql
├── explain-before.sql
├── indexes.sql
├── explain-after.sql
├── views.sql
├── cascade-tests.sql
└── screenshots/
    └── README.md
```

### Run Order in MySQL 8.0+
```bash
# 0. Prerequisite: ensure hcl_day19_auction_test exists
mysql -u root -p < Day-19/day19-crud-operations/sql/auction-crud-examples.sql

cd Day-21/day21-views-indexing-constraints

# 1. Constraints + intentional rejection tests (-f continues past expected negative test errors)
mysql -u root -p -f < constraints.sql

# 2. EXPLAIN before indexes -> create indexes -> EXPLAIN after indexes
mysql -u root -p -t < explain-before.sql
mysql -u root -p < indexes.sql
mysql -u root -p -t < explain-after.sql

# 3. Create and query auction_summary_view (-f shows read-only UPDATE error 1288)
mysql -u root -p -f -t < views.sql

# 4. Run isolated CASCADE / SET NULL / RESTRICT lab (-f continues past expected ERROR 1451)
mysql -u root -p -f -t < cascade-tests.sql
```
