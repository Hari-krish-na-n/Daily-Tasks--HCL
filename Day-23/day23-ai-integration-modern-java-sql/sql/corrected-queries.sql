-- =============================================================================
-- Day 23: Corrected & Validated SQL Reports (MySQL 8.0+ / ONLY_FULL_GROUP_BY Safe)
-- File: sql/corrected-queries.sql
-- Prerequisite: Run `sql/test-data.sql` first.
-- =============================================================================

USE hcl_day23_ai_test;

-- -----------------------------------------------------------------------------
-- SQL Report 1 (Corrected): Active Unexpired Auctions and Seller Report
-- Requirement:
--   Display auction_id, title, seller_name, status, and starting_price for
--   ACTIVE auctions whose end_time is after reference timestamp '2026-12-11 12:00:00'.
-- Fixes Applied:
--   - Removed unnecessary `INNER JOIN bids` (no duplicated rows, keeps 0-bid rows).
--   - Used LEFT JOIN on sellers/users so an auction row is never dropped if
--     seller metadata were incomplete.
--   - Added end_time filter to exclude expired auction 1002.
-- -----------------------------------------------------------------------------
SELECT
    a.id             AS auction_id,
    a.product_name   AS title,
    COALESCE(u.name, 'Unknown Seller') AS seller_name,
    a.status,
    a.starting_price
FROM auctions a
LEFT JOIN sellers s ON a.seller_id = s.user_id
LEFT JOIN users u   ON s.user_id = u.id
WHERE a.status = 'ACTIVE'
  AND a.end_time > '2026-12-11 12:00:00'
ORDER BY a.id;

-- -----------------------------------------------------------------------------
-- SQL Report 2 (Corrected): Bid Statistics Across All Auctions (Including 0 Bids)
-- Requirement:
--   Display auction_id, title, total_bids, and highest_bid for every auction,
--   showing 0 and 0.00 for auctions with zero bids.
-- Fixes Applied:
--   - Changed INNER JOIN -> LEFT JOIN so 0-bid auctions (1002, 1006) are retained.
--   - Changed COUNT(*) -> COUNT(b.id) so NULL-padded rows return 0 instead of 1.
--   - Wrapped MAX(b.amount) with COALESCE(..., 0.00).
--   - Included all non-aggregated SELECT columns in GROUP BY for MySQL 8.0 strictness.
-- -----------------------------------------------------------------------------
SELECT
    a.id                          AS auction_id,
    a.product_name                AS title,
    COUNT(b.id)                   AS total_bids,
    COALESCE(MAX(b.amount), 0.00) AS highest_bid
FROM auctions a
LEFT JOIN bids b ON a.id = b.auction_id
GROUP BY a.id, a.product_name
ORDER BY a.id;

-- -----------------------------------------------------------------------------
-- SQL Report 3 (Corrected): Seller Performance Report (HAVING >= 50,000)
-- Requirement:
--   Group auctions by seller, compute accurate distinct auction_count, sum of
--   current auction values (`SUM(a.current_bid)`), and total bid volume across
--   each seller's auctions, showing only sellers with total_auction_value >= 50,000.00.
-- Fixes Applied:
--   - Pre-aggregated `bids` per `auction_id` in derived table `bs` BEFORE joining
--     `auctions`, guaranteeing `SUM(a.current_bid)` and `COUNT(a.id)` are NEVER
--     multiplied by multiple bids per auction!
--   - Moved aggregate threshold from invalid `WHERE SUM(...)` to `HAVING`.
-- -----------------------------------------------------------------------------
SELECT
    s.user_id                             AS seller_id,
    u.name                                AS seller_name,
    COUNT(a.id)                           AS auction_count,
    COALESCE(SUM(a.current_bid), 0.00)    AS total_auction_value,
    COALESCE(SUM(bs.bid_count), 0)        AS total_bids_received,
    COALESCE(SUM(bs.bid_volume), 0.00)    AS total_bid_volume
FROM sellers s
INNER JOIN users u   ON s.user_id = u.id
LEFT JOIN auctions a ON s.user_id = a.seller_id
LEFT JOIN (
    SELECT
        auction_id,
        COUNT(id)   AS bid_count,
        SUM(amount) AS bid_volume
    FROM bids
    GROUP BY auction_id
) bs ON a.id = bs.auction_id
GROUP BY s.user_id, u.name
HAVING COALESCE(SUM(a.current_bid), 0.00) >= 50000.00
ORDER BY total_auction_value DESC, s.user_id;
