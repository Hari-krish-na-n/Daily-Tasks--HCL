-- =============================================================================
-- Day 21: Views, Indexing & Constraints (MySQL 8.0+ / InnoDB)
-- File: constraints.sql
--
-- Target Schema: `hcl_day19_auction_test` (created in Day 19
--   `Day-19/day19-crud-operations/sql/auction-crud-examples.sql` and reused
--   in Day 20 `Day-20/day20-joins-aggregations/sql/project-reports.sql`).
--
-- Prerequisite: Run `Day-19/day19-crud-operations/sql/auction-crud-examples.sql`
--   first so `hcl_day19_auction_test` exists with its base tables and seed rows.
--
-- Execution Tip: Because Sections 2-7 intentionally trigger database constraint
--   errors to prove rejection behavior, run with `--force` (`mysql -f`) or run
--   statement-by-statement in MySQL Workbench:
--     mysql -u root -p -f < constraints.sql
-- =============================================================================

USE hcl_day19_auction_test;

-- =============================================================================
-- PART A: REVIEW & APPLY MISSING BUSINESS-RULE CONSTRAINTS (WITHOUT DROPPING TABLES)
-- =============================================================================
-- Already present from Day 19:
--   users:       PK(id), UNIQUE(username), NOT NULL(username, password, name, email, role),
--                CHECK(role IN ('ADMIN','MANAGER','SELLER','BIDDER','GUEST')), DEFAULT created_at/updated_at
--   sellers:     PK/FK(user_id -> users.id), CHECK(seller_rating BETWEEN 0.00 AND 5.00), DEFAULT 5.00
--   bidders:     PK/FK(user_id -> users.id), CHECK(max_budget >= 0), CHECK(total_bids_placed >= 0)
--   auctions:    PK(id), FK(seller_id -> sellers.user_id), NOT NULL(product_name, starting_price, ...),
--                CHECK(starting_price > 0), CHECK(reserve_price >= starting_price),
--                CHECK(end_time > start_time), CHECK(status IN ('PENDING','APPROVED','REJECTED','CLOSED')),
--                DEFAULT category='General', status='PENDING', moderation_note, moderated_by
--   bids:        PK(id), FK(auction_id -> auctions.id), FK(bidder_id -> bidders.user_id),
--                CHECK(amount > 0), NOT NULL(bid_time), DEFAULT CURRENT_TIMESTAMP, is_proxy=FALSE
--   proxy_bids:  Composite PK(auction_id, bidder_id), FKs, CHECK(max_proxy_amount > 0)
--   settlements: PK(id), UNIQUE FK(auction_id), FKs(buyer_id, seller_id), CHECK(gross_amount > 0),
--                CHECK(platform_fee >= 0), CHECK(net_seller_payout >= 0), DEFAULT paid/shipped/payout_released=FALSE

-- Add remaining business-rule constraints safely via ALTER TABLE:

-- 1. Users: Email must be unique across all platform accounts
ALTER TABLE users
    ADD CONSTRAINT uq_users_email UNIQUE (email);

-- 2. Auctions: current_bid must never drop below starting_price
ALTER TABLE auctions
    ADD CONSTRAINT chk_auctions_current_bid CHECK (current_bid >= starting_price);

-- 3. Settlements: Seller cannot ship before buyer escrow payment is recorded,
--    and net payout + platform fee must match gross_amount
ALTER TABLE settlements
    ADD CONSTRAINT chk_settlements_ship_requires_paid CHECK (NOT shipped OR paid),
    ADD CONSTRAINT chk_settlements_payout_balance CHECK (
        ROUND(gross_amount - platform_fee, 2) = ROUND(net_seller_payout, 2)
    );

-- =============================================================================
-- Business Rules That Cannot Be Enforced by Standard SQL CHECK Constraints:
--   1. Minimum Bid Increment (new bid >= current_bid + 500):
--      MySQL CHECK constraints only inspect columns in the single row being
--      inserted/updated (`bids`) and cannot query `auctions.current_bid`.
--      Enforced in Java `BiddingService` / `BidValidationStrategy` (or trigger).
--   2. Seller Cannot Bid on Own Auction (`bid.bidder_id != auction.seller_id`):
--      Requires cross-table comparison between `bids` and `auctions`.
--   3. Anti-Sniping 5-Minute Extension Window:
--      Time-based conditional deadline extension is application workflow logic.
-- =============================================================================

-- =============================================================================
-- PART B: PROVE CONSTRAINTS WORK (VALID INSERT + INTENTIONAL INVALID TESTS)
-- Note: Test IDs 901..999 are cleaned up at the end so original seed data
--       (users 101..104, auction 1001, bids 5001..5002, settlement 8001) stays intact.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Test 1: VALID INSERT & DEFAULT VALUE Verification
-- -----------------------------------------------------------------------------
INSERT INTO users (id, username, password, name, email, role)
VALUES (901, 'test_seller_901', 'hashed_pw_901', 'Test Seller', 'seller901@auction.com', 'SELLER');

INSERT INTO sellers (user_id, store_name, subscription_expiry_date)
VALUES (901, 'Test Store 901', '2027-12-31');

-- Omit category, status, moderation_note, moderated_by to prove DEFAULT values apply
INSERT INTO auctions (id, seller_id, product_name, starting_price, reserve_price, current_bid, start_time, end_time)
VALUES (9001, 901, 'Day21 Test Camera', 10000.00, 12000.00, 10000.00, '2026-12-09 10:00:00', '2026-12-15 10:00:00');

-- Verify DEFAULT columns populated automatically ('General', 'PENDING', 'Awaiting review', 'Unmoderated')
SELECT id, product_name, category, status, moderation_note, moderated_by
FROM auctions
WHERE id = 9001;

-- -----------------------------------------------------------------------------
-- Test 2: Duplicate PRIMARY KEY Rejection
-- Constraint: PRIMARY KEY on `users(id)`
-- Expected Error: ERROR 1062 (23000): Duplicate entry '901' for key 'users.PRIMARY'
-- -----------------------------------------------------------------------------
INSERT INTO users (id, username, password, name, email, role)
VALUES (901, 'dup_pk_user', 'hashed_pw', 'Duplicate PK', 'duppk@auction.com', 'BIDDER');

-- -----------------------------------------------------------------------------
-- Test 3: Duplicate UNIQUE Field Rejection (Email & Username)
-- Constraint: UNIQUE `uq_users_email` on `users(email)`
-- Expected Error: ERROR 1062 (23000): Duplicate entry 'seller901@auction.com' for key 'users.uq_users_email'
-- -----------------------------------------------------------------------------
INSERT INTO users (id, username, password, name, email, role)
VALUES (902, 'unique_user_902', 'hashed_pw', 'Duplicate Email', 'seller901@auction.com', 'BIDDER');

-- -----------------------------------------------------------------------------
-- Test 4: NULL Value in NOT NULL Column Rejection
-- Constraint: NOT NULL on `auctions(product_name)`
-- Expected Error: ERROR 1048 (23000): Column 'product_name' cannot be null
-- -----------------------------------------------------------------------------
INSERT INTO auctions (id, seller_id, product_name, starting_price, reserve_price, current_bid, start_time, end_time)
VALUES (9002, 901, NULL, 5000.00, 6000.00, 5000.00, '2026-12-09 10:00:00', '2026-12-12 10:00:00');

-- -----------------------------------------------------------------------------
-- Test 5: Invalid FOREIGN KEY Rejection
-- Constraint: `fk_auctions_seller` referencing `sellers(user_id)`
-- Expected Error: ERROR 1452 (23000): Cannot add or update a child row: a foreign key constraint fails
-- -----------------------------------------------------------------------------
INSERT INTO auctions (id, seller_id, product_name, starting_price, reserve_price, current_bid, start_time, end_time)
VALUES (9003, 9999, 'Orphaned Auction', 5000.00, 6000.00, 5000.00, '2026-12-09 10:00:00', '2026-12-12 10:00:00');

-- -----------------------------------------------------------------------------
-- Test 6: Negative Auction Price & Negative Bid Amount Rejection
-- Constraints: CHECK(starting_price > 0) and CHECK(amount > 0)
-- Expected Error: ERROR 3819 (HY000): Check constraint '...' is violated
-- -----------------------------------------------------------------------------
INSERT INTO auctions (id, seller_id, product_name, starting_price, reserve_price, current_bid, start_time, end_time)
VALUES (9004, 901, 'Negative Price Item', -500.00, 1000.00, 1000.00, '2026-12-09 10:00:00', '2026-12-12 10:00:00');

INSERT INTO bids (id, auction_id, bidder_id, amount, bid_time)
VALUES (9501, 9001, 103, -250.00, '2026-12-09 11:00:00');

-- -----------------------------------------------------------------------------
-- Test 7: Invalid CHECK Constraint Values (Role, Status, Time Order, Escrow)
-- Expected Error (for each): ERROR 3819 (HY000): Check constraint '...' is violated
-- -----------------------------------------------------------------------------
-- 7a. Invalid role 'SUPERUSER'
INSERT INTO users (id, username, password, name, email, role)
VALUES (903, 'bad_role', 'hashed_pw', 'Invalid Role', 'badrole@auction.com', 'SUPERUSER');

-- 7b. Invalid status 'ARCHIVED'
UPDATE auctions
SET status = 'ARCHIVED'
WHERE id = 9001;

-- 7c. Invalid time order: end_time earlier than start_time
INSERT INTO auctions (id, seller_id, product_name, starting_price, reserve_price, current_bid, start_time, end_time)
VALUES (9005, 901, 'Expired Before Start', 1000.00, 1500.00, 1000.00, '2026-12-15 10:00:00', '2026-12-10 10:00:00');

-- 7d. Shipping before payment on settlements (`chk_settlements_ship_requires_paid`)
INSERT INTO settlements (id, auction_id, buyer_id, seller_id, gross_amount, platform_fee, net_seller_payout, paid, shipped)
VALUES (9801, 9001, 103, 901, 12000.00, 600.00, 11400.00, FALSE, TRUE);

-- -----------------------------------------------------------------------------
-- PART C: CLEAN UP TEST ROWS 901 / 9001 SO ORIGINAL SEED STATE STAYS UNCHANGED
-- -----------------------------------------------------------------------------
DELETE FROM auctions WHERE id = 9001;
DELETE FROM sellers  WHERE user_id = 901;
DELETE FROM users    WHERE id = 901;

-- Confirm only original project rows remain
SELECT id, product_name, status, current_bid FROM auctions ORDER BY id;
