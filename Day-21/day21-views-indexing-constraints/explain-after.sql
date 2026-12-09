-- =============================================================================
-- Day 21: Views, Indexing & Constraints (MySQL 8.0+ / InnoDB)
-- File: explain-after.sql
--
-- Purpose: Re-run the exact same EXPLAIN queries AFTER `indexes.sql` and compare
--          possible_keys, key, rows, and Extra against `explain-before.sql`.
-- =============================================================================

USE hcl_day19_auction_test;

-- -----------------------------------------------------------------------------
-- Query 1 AFTER Index (`idx_auctions_status_endtime` created)
-- Expected Optimizer Behavior:
--   - `possible_keys`: shows `idx_auctions_status_endtime`
--   - On larger tables: `type: range`, `key: idx_auctions_status_endtime`,
--     `Extra: Using index condition` (no `Using filesort`).
--   - Important Optimizer Note on Tiny Tables: If `auctions` currently has
--     only 1-2 seed rows, MySQL's cost-based optimizer may intentionally keep
--     `type: ALL` (`key: NULL`) because scanning 1 tiny clustered page is faster
--     than traversing a secondary B-tree + clustered PK lookup!
-- -----------------------------------------------------------------------------
EXPLAIN
SELECT id, product_name, current_bid, start_time, end_time, status
FROM auctions
WHERE status = 'APPROVED'
  AND end_time >= '2026-12-07 00:00:00'
ORDER BY end_time ASC;

-- Optional MySQL 8.0.18+ runtime cost/timing plan:
-- EXPLAIN ANALYZE
-- SELECT id, product_name, current_bid, start_time, end_time, status
-- FROM auctions
-- WHERE status = 'APPROVED'
--   AND end_time >= '2026-12-07 00:00:00'
-- ORDER BY end_time ASC;

-- -----------------------------------------------------------------------------
-- Query 2 AFTER Index (`idx_bids_auction_amount` created)
-- Expected Optimizer Behavior:
--   - `possible_keys`: shows `fk_bids_auction,idx_bids_auction_amount`
--   - On multi-row auction bid histories: `type: ref`,
--     `key: idx_bids_auction_amount` (avoids `Using filesort` for `ORDER BY amount DESC`).
--   - Same tiny-table caveat applies if `bids` has only 2 rows.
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
