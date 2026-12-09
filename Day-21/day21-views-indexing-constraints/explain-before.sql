-- =============================================================================
-- Day 21: Views, Indexing & Constraints (MySQL 8.0+ / InnoDB)
-- File: explain-before.sql
--
-- Purpose: Inspect existing indexes and capture EXPLAIN execution plans
--          BEFORE adding the two Day 21 composite B-tree indexes.
--
-- Execution Order:
--   1. Run `constraints.sql`
--   2. Run `explain-before.sql`   <-- (THIS FILE)
--   3. Run `indexes.sql`
--   4. Run `explain-after.sql`
-- =============================================================================

USE hcl_day19_auction_test;

-- Inspect baseline indexes automatically created by PK, UNIQUE, and FK rules
SHOW INDEX FROM auctions;
SHOW INDEX FROM bids;

-- -----------------------------------------------------------------------------
-- Query 1 BEFORE Index (`idx_auctions_status_endtime` does NOT exist yet)
-- Business Query: Retrieve active/approved auctions closing soonest
-- Expected BEFORE observation: `key` is NULL (`type: ALL` full table scan +
--   `Extra: Using where; Using filesort` on larger datasets).
-- -----------------------------------------------------------------------------
EXPLAIN
SELECT id, product_name, current_bid, start_time, end_time, status
FROM auctions
WHERE status = 'APPROVED'
  AND end_time >= '2026-12-07 00:00:00'
ORDER BY end_time ASC;

-- Optional MySQL 8.0.18+ runtime cost/timing plan (uncomment when executing live):
-- EXPLAIN ANALYZE
-- SELECT id, product_name, current_bid, start_time, end_time, status
-- FROM auctions
-- WHERE status = 'APPROVED'
--   AND end_time >= '2026-12-07 00:00:00'
-- ORDER BY end_time ASC;

-- -----------------------------------------------------------------------------
-- Query 2 BEFORE Index (`idx_bids_auction_amount` does NOT exist yet)
-- Business Query: Retrieve bid history for an auction sorted highest bid first
-- Note: Only FK index `fk_bids_auction (auction_id)` exists, which can filter by
--   `auction_id` (`type: ref`) but still needs `Using filesort` for `ORDER BY amount DESC`.
-- -----------------------------------------------------------------------------
EXPLAIN
SELECT id, auction_id, bidder_id, amount, is_proxy, bid_time
FROM bids
WHERE auction_id = 1001
ORDER BY amount DESC;

-- Optional MySQL 8.0.18+ runtime cost/timing plan:
-- EXPLAIN ANALYZE
-- SELECT id, auction_id, bidder_id, amount, is_proxy, bid_time
-- FROM bids
-- WHERE auction_id = 1001
-- ORDER BY amount DESC;
