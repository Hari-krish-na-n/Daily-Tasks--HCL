-- =============================================================================
-- Day 21: Views, Indexing & Constraints (MySQL 8.0+ / InnoDB)
-- File: indexes.sql
--
-- Purpose: Create TWO justified B-tree composite indexes tailored to actual
--          Online Auction System queries while avoiding redundant indexes.
-- =============================================================================

USE hcl_day19_auction_test;

-- -----------------------------------------------------------------------------
-- Index 1: Composite B-Tree Index on `auctions (status, end_time)`
--
-- Supported Query:
--   Retrieving auctions filtered by status and ordered/bounded by deadline:
--     WHERE status = 'APPROVED' AND end_time >= ... ORDER BY end_time ASC;
--
-- Why Column Order `(status, end_time)` Was Chosen:
--   1. Equality condition (`status = 'APPROVED'`) comes FIRST so the B-tree
--      narrows immediately to the 'APPROVED' slice.
--   2. Range/sort column (`end_time`) comes SECOND because within a fixed
--      `status`, B-tree keys are already sorted by `end_time`, eliminating
--      `Using filesort` and scanning only matching deadlines.
--   3. Leftmost-prefix rule: This single index ALSO speeds up queries filtering
--      by `status` alone (`WHERE status = 'PENDING'`), whereas flipping the
--      order to `(end_time, status)` would fail to prune non-approved statuses
--      before scanning ranges.
--
-- Redundancy Check: `auctions` previously had only `PRIMARY (id)` and
--   `fk_auctions_seller (seller_id)` — neither covers `(status, end_time)`.
-- -----------------------------------------------------------------------------
CREATE INDEX idx_auctions_status_endtime
    ON auctions (status, end_time);

-- -----------------------------------------------------------------------------
-- Index 2: Composite B-Tree Index on `bids (auction_id, amount DESC)`
--
-- Supported Query:
--   Retrieving bid history for a specific auction sorted highest-bid-first
--   (and computing `MAX(amount)` per `auction_id` in reporting queries/views):
--     WHERE auction_id = 1001 ORDER BY amount DESC;
--
-- Why Column Order `(auction_id, amount DESC)` Was Chosen:
--   1. High-selectivity equality predicate (`auction_id = ?`) comes FIRST.
--   2. Descending sort key (`amount DESC`) comes SECOND (MySQL 8.0+ native
--      descending key) so bids for that auction are stored already ordered
--      highest-to-lowest without an extra sort pass (`Backward index scan` or
--      `Using filesort` avoided).
--   3. Leftmost-prefix rule: Because `auction_id` is the leftmost column, this
--      index satisfies queries filtering by `auction_id` alone AND queries
--      filtering + sorting `(auction_id, amount DESC)`, so no separate
--      single-column `idx_bids_auction_id` index is created.
--
-- Write / Storage Trade-off:
--   Each `INSERT INTO bids` must maintain both `PRIMARY (id)` and
--   `idx_bids_auction_amount`, slightly increasing insert cost and disk usage.
--   On a bid-heavy marketplace table, keeping only justified indexes balances
--   fast reads against write throughput.
-- -----------------------------------------------------------------------------
CREATE INDEX idx_bids_auction_amount
    ON bids (auction_id, amount DESC);

-- Verify both indexes were created on the tables
SHOW INDEX FROM auctions;
SHOW INDEX FROM bids;
