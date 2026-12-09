-- =============================================================================
-- Day 21: Views, Indexing & Constraints (MySQL 8.0+ / InnoDB)
-- File: views.sql
--
-- Purpose:
--   1. Create `auction_summary_view` combining auctions, seller display info,
--      and pre-aggregated bid counts/max bids without exposing sensitive columns.
--   2. Query and verify the view output.
--   3. Demonstrate why this reporting view is READ-ONLY (`IS_UPDATABLE = 'NO'`).
-- =============================================================================

USE hcl_day19_auction_test;

-- -----------------------------------------------------------------------------
-- 1. Create Reporting & Security View: `auction_summary_view`
-- Security Design:
--   - Includes ONLY reporting columns needed by dashboards/analytics.
--   - Deliberately EXCLUDES `users.password`, `users.email`, `bidders.max_budget`,
--     and private settlement/tracking fields.
-- Aggregation Accuracy:
--   - Pre-aggregates `bids` inside derived table `bs` before joining `auctions`
--     and `sellers`/`users`, preventing duplicated counts if other tables are
--     joined alongside it.
-- -----------------------------------------------------------------------------
CREATE OR REPLACE VIEW auction_summary_view AS
SELECT
    a.id                                   AS auction_id,
    a.product_name                         AS auction_title,
    a.category,
    u.name                                 AS seller_name,
    s.store_name,
    a.starting_price,
    COALESCE(bs.highest_bid, a.current_bid) AS current_highest_bid,
    COALESCE(bs.total_bids, 0)             AS total_bids,
    a.status                               AS auction_status,
    a.start_time,
    a.end_time
FROM auctions a
INNER JOIN sellers s ON a.seller_id = s.user_id
INNER JOIN users u   ON s.user_id = u.id
LEFT JOIN (
    SELECT
        auction_id,
        COUNT(id)   AS total_bids,
        MAX(amount) AS highest_bid
    FROM bids
    GROUP BY auction_id
) bs ON a.id = bs.auction_id;

-- -----------------------------------------------------------------------------
-- 2. Query the View to Verify Reporting Output
-- -----------------------------------------------------------------------------
SELECT *
FROM auction_summary_view
ORDER BY auction_id;

-- Simplified reporting filter on top of the view (hides JOIN complexity)
SELECT auction_id, auction_title, seller_name, current_highest_bid, total_bids, auction_status
FROM auction_summary_view
WHERE total_bids > 0
ORDER BY current_highest_bid DESC;

-- -----------------------------------------------------------------------------
-- 3. Check & Demonstrate View Updatability (Read-Only vs Updatable)
-- -----------------------------------------------------------------------------
-- Check MySQL metadata dictionary (`IS_UPDATABLE` is expected to be 'NO' because
-- the view joins a derived subquery with GROUP BY / aggregate functions).
SELECT
    TABLE_SCHEMA,
    TABLE_NAME,
    IS_UPDATABLE
FROM INFORMATION_SCHEMA.VIEWS
WHERE TABLE_SCHEMA = 'hcl_day19_auction_test'
  AND TABLE_NAME = 'auction_summary_view';

-- Intentional read-only test (run with `mysql -f`):
-- Expected Error: ERROR 1288 (HY000): The target table auction_summary_view of the UPDATE is not updatable
UPDATE auction_summary_view
SET current_highest_bid = 999999.00
WHERE auction_id = 1001;
