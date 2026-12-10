-- =============================================================================
-- Day 22: Online Auction System — Critical Transaction Workflow (MySQL 8.0+ / InnoDB)
-- File: auction-transactions.sql
--
-- Grounding & Assumptions:
--   - Uses verified Day 18 ER & Day 19/20 Online Auction entities:
--     `users`, `sellers`, `bidders`, `auctions`, `bids` (no Day 21 assumptions).
--   - Preserves FR1-FR6 rules from `BiddingService.java`:
--       * Active status: `APPROVED`
--       * Bid window: `start_time <= bid_time <= end_time`
--       * Minimum increment: `DEFAULT_MIN_INCREMENT = 500.00` after first bid
--       * Anti-sniping (`ANTI_SNIPING_WINDOW_SECONDS = 120`): bid within final
--         2 minutes extends `end_time` by `EXTENSION_MINUTES = 5`
--       * Seller cannot bid on own auction (`bidder_id <> seller_id`)
--   - Runs inside an isolated sandbox database (`hcl_day22_auction_tx`) so real
--     data and previous daily task databases remain untouched.
--
-- Selected Critical Operation: BID PLACEMENT (`BiddingService.placeBid`)
-- Why Critical?
--   Multiple concurrent bidders read `auctions.current_bid` and submit bids at
--   the same time. Without `SELECT ... FOR UPDATE` inside a transaction, two
--   bidders could both pass the `+500` check against the same stale `current_bid`
--   (lost update), OR insert into `bids` without updating `auctions.current_bid`,
--   `auctions.end_time` (anti-sniping), and `bidders.total_bids_placed`.
-- =============================================================================

DROP DATABASE IF EXISTS hcl_day22_auction_tx;
CREATE DATABASE hcl_day22_auction_tx
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hcl_day22_auction_tx;

-- =============================================================================
-- 1. ISOLATED SANDBOX SCHEMA (Matches Verified Day 18/19 Core Entities)
-- =============================================================================

CREATE TABLE users (
    id       INT          PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE,
    role     VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'MANAGER', 'SELLER', 'BIDDER', 'GUEST'))
) ENGINE=InnoDB;

CREATE TABLE sellers (
    user_id    INT          PRIMARY KEY,
    store_name VARCHAR(120) NOT NULL,
    CONSTRAINT fk_tx_seller_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE bidders (
    user_id           INT            PRIMARY KEY,
    max_budget        DECIMAL(12, 2) NOT NULL CHECK (max_budget >= 0),
    total_bids_placed INT            NOT NULL DEFAULT 0 CHECK (total_bids_placed >= 0),
    CONSTRAINT fk_tx_bidder_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE auctions (
    id             INT            PRIMARY KEY,
    seller_id      INT            NOT NULL,
    product_name   VARCHAR(150)   NOT NULL,
    starting_price DECIMAL(12, 2) NOT NULL CHECK (starting_price > 0),
    reserve_price  DECIMAL(12, 2) NOT NULL,
    current_bid    DECIMAL(12, 2) NOT NULL,
    start_time     DATETIME       NOT NULL,
    end_time       DATETIME       NOT NULL,
    status         VARCHAR(20)    NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CLOSED')),
    CONSTRAINT chk_tx_reserve CHECK (reserve_price >= starting_price),
    CONSTRAINT chk_tx_times   CHECK (end_time > start_time),
    CONSTRAINT fk_tx_auction_seller FOREIGN KEY (seller_id) REFERENCES sellers (user_id)
) ENGINE=InnoDB;

CREATE TABLE bids (
    id         INT            PRIMARY KEY,
    auction_id INT            NOT NULL,
    bidder_id  INT            NOT NULL,
    amount     DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    bid_time   DATETIME       NOT NULL,
    is_proxy   BOOLEAN        NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_tx_bid_auction FOREIGN KEY (auction_id) REFERENCES auctions (id),
    CONSTRAINT fk_tx_bid_bidder  FOREIGN KEY (bidder_id)  REFERENCES bidders (user_id)
) ENGINE=InnoDB;

-- Seed isolated test records
INSERT INTO users (id, username, name, email, role) VALUES
    (102, 'ravi',    'Ravi Kumar', 'ravi@auction.com',    'SELLER'),
    (103, 'krishna', 'Krishna',    'krishna@auction.com', 'BIDDER'),
    (104, 'meera',   'Meera Nair', 'meera@auction.com',   'BIDDER');

INSERT INTO sellers (user_id, store_name) VALUES
    (102, 'Ravi Electronics');

INSERT INTO bidders (user_id, max_budget, total_bids_placed) VALUES
    (103, 150000.00, 0),
    (104, 200000.00, 0);

-- Active auction closing at 2026-12-10 12:00:00 (used to show anti-sniping too)
INSERT INTO auctions
    (id, seller_id, product_name, starting_price, reserve_price, current_bid, start_time, end_time, status)
VALUES
    (1001, 102, 'MacBook Pro M3', 120000.00, 140000.00, 120000.00, '2026-12-10 10:00:00', '2026-12-10 12:00:00', 'APPROVED');

-- =============================================================================
-- 2. TRANSACTION A: VALID BID PLACEMENT WITH ROW LOCK & ANTI-SNIPING + COMMIT
-- Scenario: Bidder 103 (`Krishna`) places INR 125,000.00 at `2026-12-10 11:59:00`
--   - First bid on auction 1001 >= starting_price (120000.00) -> VALID
--   - Bid is 60s before `12:00:00` (within 120s anti-sniping window) -> end_time extends +5 min!
-- =============================================================================

START TRANSACTION;

-- Step 1: Lock auction row exclusively so no concurrent bidder reads stale current_bid
SELECT id, seller_id, starting_price, current_bid, start_time, end_time, status
FROM auctions
WHERE id = 1001
FOR UPDATE;

-- Step 2: Lock bidder row to serialize budget/counter validation
SELECT user_id, max_budget, total_bids_placed
FROM bidders
WHERE user_id = 103
FOR UPDATE;

-- Step 3: Validate rules explicitly (status='APPROVED', time in window, seller<>bidder, amount >= starting_price)
SELECT
    id,
    status = 'APPROVED' AS is_approved,
    ('2026-12-10 11:59:00' BETWEEN start_time AND end_time) AS within_time_window,
    (seller_id <> 103) AS bidder_is_not_seller,
    (125000.00 >= starting_price) AS meets_opening_price,
    (TIMESTAMPDIFF(SECOND, '2026-12-10 11:59:00', end_time) BETWEEN 0 AND 120) AS triggers_anti_sniping
FROM auctions
WHERE id = 1001;

-- Step 4: Insert the valid bid
INSERT INTO bids (id, auction_id, bidder_id, amount, bid_time, is_proxy)
VALUES (5001, 1001, 103, 125000.00, '2026-12-10 11:59:00', FALSE);

-- Step 5: Update current_bid AND extend end_time by 5 minutes (12:00:00 -> 12:05:00)
UPDATE auctions
SET current_bid = 125000.00,
    end_time    = CASE
                      WHEN TIMESTAMPDIFF(SECOND, '2026-12-10 11:59:00', end_time) BETWEEN 0 AND 120
                      THEN DATE_ADD(end_time, INTERVAL 5 MINUTE)
                      ELSE end_time
                  END
WHERE id = 1001;

-- Step 6: Increment bidder counter inside the same transaction
UPDATE bidders
SET total_bids_placed = total_bids_placed + 1
WHERE user_id = 103;

-- Verify uncommitted state before committing
SELECT a.id, a.current_bid, a.end_time, b.id AS bid_id, b.amount, bd.total_bids_placed
FROM auctions a
INNER JOIN bids b    ON a.id = b.auction_id
INNER JOIN bidders bd ON b.bidder_id = bd.user_id
WHERE a.id = 1001;

COMMIT;

-- =============================================================================
-- 3. TRANSACTION B: CONTROLLED VALIDATION FAILURE & ROLLBACK
-- Scenario: Bidder 104 (`Meera`) attempts to place INR 125,200.00 at `12:01:00`.
--   - Since Bid 5001 already exists at `125000.00`, FR4 requires at least:
--       `current_bid + 500.00 = 125500.00`!
--   - Initial update increments bidder counter temporarily, validation check
--     fails (`125200.00 < 125500.00`), and ROLLBACK restores exact clean state.
-- =============================================================================

-- Check initial consistent state before Transaction B
SELECT a.id, a.current_bid, bd.user_id, bd.total_bids_placed
FROM auctions a
CROSS JOIN bidders bd
WHERE a.id = 1001 AND bd.user_id = 104;

START TRANSACTION;

-- Step 1: Lock target auction and bidder
SELECT id, current_bid, end_time, status
FROM auctions
WHERE id = 1001
FOR UPDATE;

SELECT user_id, max_budget, total_bids_placed
FROM bidders
WHERE user_id = 104
FOR UPDATE;

-- Step 2: Simulate an initial partial update (e.g., pre-incrementing bidder activity)
UPDATE bidders
SET total_bids_placed = total_bids_placed + 1
WHERE user_id = 104;

-- Step 3: Validate FR4 minimum increment (125200.00 vs required 125500.00) -> FAILS (`meets_min_increment = 0`)
SELECT
    a.current_bid,
    a.current_bid + 500.00 AS min_required_bid,
    125200.00              AS attempted_bid,
    (125200.00 >= a.current_bid + 500.00) AS meets_min_increment
FROM auctions a
WHERE a.id = 1001;

-- Step 4: Because validation failed, ROLLBACK immediately!
ROLLBACK;

-- Step 5: Confirm zero partial updates remain:
--   - Bidder 104 total_bids_placed is back to 0
--   - Auction 1001 current_bid remains 125000.00 and end_time stays 12:05:00
--   - `bids` table still contains ONLY Bid 5001
SELECT a.id, a.current_bid, a.end_time, COUNT(b.id) AS total_bids,
       (SELECT total_bids_placed FROM bidders WHERE user_id = 104) AS bidder_104_count
FROM auctions a
LEFT JOIN bids b ON a.id = b.auction_id
WHERE a.id = 1001
GROUP BY a.id, a.current_bid, a.end_time;
