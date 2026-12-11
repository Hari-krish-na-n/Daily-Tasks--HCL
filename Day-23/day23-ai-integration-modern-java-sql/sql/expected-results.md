# Day 23 — Manually Calculated Expected SQL Results (`hcl_day23_ai_test`)

**Source Dataset:** [`test-data.sql`](test-data.sql)  
**Reference Timestamp Used:** `'2026-12-11 12:00:00'`

> **Execution Status Disclosure — NOT RUN Live:**  
> `MySQL80` (`mysql.exe Ver 8.0.46`) is installed and running on this workstation, **however** non-interactive login requires local `root` credentials that are not configured or exposed in this session (`ERROR 1045 (28000): Access denied for user 'root'@'localhost' (using password: NO)`). Therefore, the SQL scripts are **NOT RUN** against the live MySQL instance yet. The tables below record **independently computed expected answers** derived directly from the rows in `test-data.sql` before any SQL execution.

---

## Baseline Manual Checks on `test-data.sql`

- **Active & unexpired auctions (`status = 'ACTIVE'` and `end_time > '2026-12-11 12:00:00'`):** `3` (`1001`, `1003`, `1004`; `1002` is expired)
- **Auctions without bids:** `2` (`1002`, `1006`)
- **Highest bid per auction:** `1001 = 135,000.00`, `1002 = 0.00`, `1003 = 240,000.00`, `1004 = 8,500.00`, `1005 = 46,000.00`, `1006 = 0.00`
- **Total bids per auction:** `1001 = 2`, `1002 = 0`, `1003 = 3`, `1004 = 1`, `1005 = 2`, `1006 = 0`
- **Auction count per seller:** `101 Ravi = 3`, `102 Priya = 2`, `103 Karthik = 1`

---

## Expected Output: SQL Report 1 — Active Unexpired Auctions & Seller

**Why AI Initial Failed:** `INNER JOIN bids` returned `6` duplicated rows (`1001` twice, `1003` three times, `1004` once), omitted zero-bid `1002`, and included expired auctions whenever bids existed.  
**Corrected Expected Output (`3` rows):**

| auction_id | title | seller_name | status | starting_price |
|---:|---|---|---|---:|
| 1001 | MacBook Pro M3 | Ravi Kumar | ACTIVE | 100000.00 |
| 1003 | Rolex Oyster Watch | Priya Nair | ACTIVE | 200000.00 |
| 1004 | Antique Brass Compass | Priya Nair | ACTIVE | 8000.00 |

---

## Expected Output: SQL Report 2 — Bid Statistics per Auction

**Why AI Initial Failed:** `INNER JOIN bids` dropped `1002` and `1006`, and `GROUP BY a.id` without `a.product_name` violates MySQL 8.0 `ONLY_FULL_GROUP_BY` (`ERROR 1055`).  
**Corrected Expected Output (`6` rows):**

| auction_id | title | total_bids | highest_bid |
|---:|---|---:|---:|
| 1001 | MacBook Pro M3 | 2 | 135000.00 |
| 1002 | Sony WH-1000XM5 | 0 | 0.00 |
| 1003 | Rolex Oyster Watch | 3 | 240000.00 |
| 1004 | Antique Brass Compass | 1 | 8500.00 |
| 1005 | Vintage Film Camera | 2 | 46000.00 |
| 1006 | Collector Mechanical Keyboard | 0 | 0.00 |

---

## Expected Output: SQL Report 3 — Seller Performance (`HAVING total_auction_value >= 50000.00`)

**Why AI Initial Failed:**
1. Direct join `auctions -> bids` inflated `Ravi`'s `total_auction_value` from `196,000.00` to `377,000.00` (`135k*2 + 15k + 46k*2`) and `Priya`'s from `248,500.00` to `728,500.00` (`240k*3 + 8.5k`), plus inflated `auction_count` (`Ravi = 5`, `Priya = 4`).
2. `WHERE SUM(...)` fails with MySQL `ERROR 1111 (HY000): Invalid use of group function`.

**Corrected Expected Output (`2` rows — `103 Karthik Rao` has `12000.00` so `HAVING` filters him out):**

| seller_id | seller_name | auction_count | total_auction_value | total_bids_received | total_bid_volume |
|---:|---|---:|---:|---:|---:|
| 102 | Priya Nair | 2 | 248500.00 | 4 | 683500.00 |
| 101 | Ravi Kumar | 3 | 196000.00 | 4 | 543000.00 |

*(Arithmetic check on `total_bid_volume`: Priya = `210000 + 225000 + 240000 + 8500 = 683500.00`; Ravi = `120000 + 135000 + 42000 + 46000 = 543000.00`; Priya `total_auction_value` = `240000 + 8500 = 248500.00`; Ravi `total_auction_value` = `135000 + 15000 + 46000 = 196000.00`.)*
