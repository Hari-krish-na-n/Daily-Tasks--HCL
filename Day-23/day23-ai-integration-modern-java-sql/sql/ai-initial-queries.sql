-- =============================================================================
-- Day 23: Initial AI-Generated SQL Queries (BEFORE Human Validation)
-- File: sql/ai-initial-queries.sql
--
-- Purpose: Preserves the initial AI-generated queries verbatim so validation
--          defects can be tested, compared, and logged in AI-USAGE.md.
-- Note: Report 2 & Report 3 below contain deliberate SQL/logic mistakes from
--       the unreviewed AI output (run with `mysql -f` if inspecting errors).
-- =============================================================================

USE hcl_day23_ai_test;

-- -----------------------------------------------------------------------------
-- AI Report 1 (Initial): Active Auctions and Seller Report
-- Defect: Joins `bids` with INNER JOIN even though bids are not aggregated or
--         needed here! Drops zero-bid active auction 1002 and duplicates 1001 (2x)
--         and 1003 (3x). Also forgets `end_time > '2026-12-11 12:00:00'` if live-unexpired
--         is desired (or duplicates rows).
-- -----------------------------------------------------------------------------
SELECT
    a.id AS auction_id,
    a.product_name AS title,
    u.name AS seller_name,
    a.status,
    a.starting_price
FROM auctions a
INNER JOIN sellers s ON a.seller_id = s.user_id
INNER JOIN users u   ON s.user_id = u.id
INNER JOIN bids b    ON a.id = b.auction_id
WHERE a.status = 'ACTIVE'
ORDER BY a.id;

-- -----------------------------------------------------------------------------
-- AI Report 2 (Initial): Bid Statistics per Auction
-- Defects:
--   1. Uses INNER JOIN bids -> silently drops zero-bid auctions (1002 and 1006)!
--   2. Missing `a.product_name` in GROUP BY -> fails in MySQL 8.0 ONLY_FULL_GROUP_BY
--      with ERROR 1055!
-- -----------------------------------------------------------------------------
SELECT
    a.id AS auction_id,
    a.product_name AS title,
    COUNT(*) AS total_bids,
    MAX(b.amount) AS highest_bid
FROM auctions a
INNER JOIN bids b ON a.id = b.auction_id
GROUP BY a.id
ORDER BY a.id;

-- -----------------------------------------------------------------------------
-- AI Report 3 (Initial): Seller Performance (Auctions + Bid Volume >= 50,000)
-- Defects:
--   1. Joins `auctions` AND `bids` directly in one query -> `SUM(a.current_bid)`
--      and `COUNT(a.id)` are multiplied by the number of bids on each auction!
--      (Ravi's 1001 135k counted 2x; Priya's 1003 240k counted 3x!)
--   2. Uses `WHERE SUM(a.current_bid) >= 50000.00` instead of HAVING -> ERROR 1111!
-- -----------------------------------------------------------------------------
SELECT
    s.user_id AS seller_id,
    u.name AS seller_name,
    COUNT(a.id) AS auction_count,
    SUM(a.current_bid) AS total_auction_value,
    SUM(b.amount) AS total_bid_volume
FROM sellers s
INNER JOIN users u    ON s.user_id = u.id
INNER JOIN auctions a ON s.user_id = a.seller_id
LEFT JOIN bids b      ON a.id = b.auction_id
WHERE SUM(a.current_bid) >= 50000.00
GROUP BY s.user_id, u.name;
