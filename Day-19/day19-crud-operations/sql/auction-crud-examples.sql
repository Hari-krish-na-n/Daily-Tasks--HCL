-- =============================================================================
-- Day 19: Online Auction System — Isolated CRUD Examples (MySQL 8.0+ / InnoDB)
-- File: auction-crud-examples.sql
--
-- Grounding & Assumptions:
--   - Through Day 17, the Java Online Auction System uses in-memory storage
--     (InMemoryRepository, InMemoryBidRepository, ArrayList, HashMap).
--   - Tables and columns below strictly reflect the verified Java domain classes
--     (User, Admin, Seller, Bidder, Auction, Bid, Settlement, and
--     BiddingService.proxyBidMap) documented in Day 18's ER diagram.
--   - Uses an isolated sandbox database (hcl_day19_auction_test) so real data
--     is never touched and existing FR1-FR8 Java logic remains unchanged.
-- =============================================================================

DROP DATABASE IF EXISTS hcl_day19_auction_test;
CREATE DATABASE hcl_day19_auction_test
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hcl_day19_auction_test;

-- =============================================================================
-- 1. CREATE (DDL): Verified Core Auction Tables
-- =============================================================================

CREATE TABLE users (
    id         INT          AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL,
    role       VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'MANAGER', 'SELLER', 'BIDDER', 'GUEST')),
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE admins (
    user_id    INT          PRIMARY KEY,
    department VARCHAR(100) NOT NULL DEFAULT 'Operations',
    CONSTRAINT fk_admins_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE sellers (
    user_id                  INT           PRIMARY KEY,
    store_name               VARCHAR(120)  NOT NULL,
    seller_rating            DECIMAL(3, 2) NOT NULL DEFAULT 5.00 CHECK (seller_rating BETWEEN 0.00 AND 5.00),
    subscription_expiry_date DATE          NOT NULL,
    CONSTRAINT fk_sellers_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE bidders (
    user_id           INT            PRIMARY KEY,
    max_budget        DECIMAL(12, 2) NOT NULL DEFAULT 100000.00 CHECK (max_budget >= 0),
    total_bids_placed INT            NOT NULL DEFAULT 0 CHECK (total_bids_placed >= 0),
    CONSTRAINT fk_bidders_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE auctions (
    id              INT            AUTO_INCREMENT PRIMARY KEY,
    seller_id       INT            NOT NULL,
    product_name    VARCHAR(150)   NOT NULL,
    category        VARCHAR(50)    NOT NULL DEFAULT 'General',
    description     TEXT           NULL,
    starting_price  DECIMAL(12, 2) NOT NULL CHECK (starting_price > 0),
    reserve_price   DECIMAL(12, 2) NOT NULL,
    current_bid     DECIMAL(12, 2) NOT NULL,
    start_time      DATETIME       NOT NULL,
    end_time        DATETIME       NOT NULL,
    status          VARCHAR(20)    NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CLOSED')),
    moderation_note VARCHAR(255)   NULL DEFAULT 'Awaiting review',
    moderated_by    VARCHAR(50)    NULL DEFAULT 'Unmoderated',
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_auction_reserve CHECK (reserve_price >= starting_price),
    CONSTRAINT chk_auction_times   CHECK (end_time > start_time),
    CONSTRAINT fk_auctions_seller  FOREIGN KEY (seller_id) REFERENCES sellers (user_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE bids (
    id         INT            AUTO_INCREMENT PRIMARY KEY,
    auction_id INT            NOT NULL,
    bidder_id  INT            NOT NULL,
    amount     DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    bid_time   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_proxy   BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bids_auction FOREIGN KEY (auction_id) REFERENCES auctions (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bids_bidder  FOREIGN KEY (bidder_id)  REFERENCES bidders (user_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Derived from BiddingService.proxyBidMap (M:N junction between auctions & bidders)
CREATE TABLE proxy_bids (
    auction_id       INT            NOT NULL,
    bidder_id        INT            NOT NULL,
    max_proxy_amount DECIMAL(12, 2) NOT NULL CHECK (max_proxy_amount > 0),
    PRIMARY KEY (auction_id, bidder_id),
    CONSTRAINT fk_proxy_auction FOREIGN KEY (auction_id) REFERENCES auctions (id) ON DELETE RESTRICT,
    CONSTRAINT fk_proxy_bidder  FOREIGN KEY (bidder_id)  REFERENCES bidders (user_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE settlements (
    id                INT            AUTO_INCREMENT PRIMARY KEY,
    auction_id        INT            NOT NULL UNIQUE,
    buyer_id          INT            NOT NULL,
    seller_id         INT            NOT NULL,
    gross_amount      DECIMAL(12, 2) NOT NULL CHECK (gross_amount > 0),
    platform_fee      DECIMAL(12, 2) NOT NULL CHECK (platform_fee >= 0),
    net_seller_payout DECIMAL(12, 2) NOT NULL CHECK (net_seller_payout >= 0),
    paid              BOOLEAN        NOT NULL DEFAULT FALSE,
    paid_at           DATETIME       NULL,
    shipped           BOOLEAN        NOT NULL DEFAULT FALSE,
    courier_name      VARCHAR(100)   NULL,
    tracking_number   VARCHAR(100)   NULL,
    shipped_at        DATETIME       NULL,
    payout_released   BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_settlement_auction FOREIGN KEY (auction_id) REFERENCES auctions (id) ON DELETE RESTRICT,
    CONSTRAINT fk_settlement_buyer   FOREIGN KEY (buyer_id)   REFERENCES bidders (user_id) ON DELETE RESTRICT,
    CONSTRAINT fk_settlement_seller  FOREIGN KEY (seller_id)  REFERENCES sellers (user_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =============================================================================
-- 2. INSERT (FR1 & FR2): Register Test Users and Create Sample Auctions
-- =============================================================================

INSERT INTO users (id, username, password, name, email, role) VALUES
    (101, 'admin',   'hashed_admin123',   'System Admin', 'admin@auction.com',   'ADMIN'),
    (102, 'ravi',    'hashed_ravi123',    'Ravi Kumar',   'ravi@auction.com',    'SELLER'),
    (103, 'krishna', 'hashed_krishna123', 'Krishna',      'krishna@auction.com', 'BIDDER'),
    (104, 'meera',   'hashed_meera123',   'Meera Nair',   'meera@auction.com',   'BIDDER');

INSERT INTO admins (user_id, department) VALUES
    (101, 'Operations');

INSERT INTO sellers (user_id, store_name, seller_rating, subscription_expiry_date) VALUES
    (102, 'Ravi Electronics', 4.90, '2027-12-01');

INSERT INTO bidders (user_id, max_budget, total_bids_placed) VALUES
    (103, 150000.00, 0),
    (104, 200000.00, 0);

-- FR2: Create two PENDING listings (1001 for full lifecycle, 1002 as removable test draft)
INSERT INTO auctions
    (id, seller_id, product_name, category, description, starting_price, reserve_price, current_bid, start_time, end_time, status)
VALUES
    (1001, 102, 'MacBook Pro M3', 'Electronics', '16GB RAM, 512GB SSD Space Gray', 120000.00, 140000.00, 120000.00, '2026-12-07 10:00:00', '2026-12-12 10:00:00', 'PENDING'),
    (1002, 102, 'Draft Test Accessory', 'General', 'Temporary unapproved draft listing', 1500.00, 2000.00, 1500.00, '2026-12-07 10:00:00', '2026-12-10 10:00:00', 'PENDING');

-- =============================================================================
-- 3. UPDATE (FR3): Admin Approves Auction Listing 1001
-- =============================================================================

UPDATE auctions
SET status          = 'APPROVED',
    moderated_by    = 'admin',
    moderation_note = 'Verified genuine electronics listing.'
WHERE id = 1001
  AND status = 'PENDING';

-- =============================================================================
-- 4. INSERT + UPDATE IN TRANSACTION (FR4 & FR5): Place Valid Bid & Proxy Limit
-- =============================================================================
-- Preserves FR4 rule: bid must meet current_bid + 500 min increment (120000 + 500 <= 125000)

START TRANSACTION;

INSERT INTO bids (id, auction_id, bidder_id, amount, bid_time, is_proxy)
VALUES (5001, 1001, 103, 125000.00, '2026-12-07 11:15:00', FALSE);

UPDATE auctions
SET current_bid = 125000.00
WHERE id = 1001;

UPDATE bidders
SET total_bids_placed = total_bids_placed + 1
WHERE user_id = 103;

-- FR5: Second bidder sets proxy auto-bid limit and counters at 142000.00 (meets reserve)
INSERT INTO proxy_bids (auction_id, bidder_id, max_proxy_amount)
VALUES (1001, 104, 160000.00);

INSERT INTO bids (id, auction_id, bidder_id, amount, bid_time, is_proxy)
VALUES (5002, 1001, 104, 142000.00, '2026-12-07 11:20:00', TRUE);

UPDATE auctions
SET current_bid = 142000.00
WHERE id = 1001;

UPDATE bidders
SET total_bids_placed = total_bids_placed + 1
WHERE user_id = 104;

COMMIT;

-- =============================================================================
-- 5. READ (SELECT + JOIN): Inspect Auctions, Seller Info, and Bid History
-- =============================================================================

SELECT
    a.id AS auction_id,
    a.product_name,
    a.category,
    a.status,
    a.starting_price,
    a.reserve_price,
    a.current_bid,
    s.store_name,
    u.name AS seller_name
FROM auctions a
INNER JOIN sellers s ON a.seller_id = s.user_id
INNER JOIN users u   ON s.user_id = u.id
ORDER BY a.id;

SELECT
    b.id AS bid_id,
    a.product_name,
    u.name AS bidder_name,
    b.amount,
    b.is_proxy,
    b.bid_time
FROM bids b
INNER JOIN auctions a ON b.auction_id = a.id
INNER JOIN users u    ON b.bidder_id = u.id
WHERE b.auction_id = 1001
ORDER BY b.amount DESC;

-- =============================================================================
-- 6. UPDATE + INSERT (FR7 & FR8): Auction Close & Escrow Settlement (5% Fee)
-- =============================================================================

START TRANSACTION;

-- FR7: Close auction 1001 (winning bid 142000.00 >= reserve 140000.00)
UPDATE auctions
SET status = 'CLOSED'
WHERE id = 1001
  AND status = 'APPROVED';

-- FR8: Create escrow settlement (5% of 142000.00 = 7100.00; net payout = 134900.00)
INSERT INTO settlements
    (id, auction_id, buyer_id, seller_id, gross_amount, platform_fee, net_seller_payout)
VALUES
    (8001, 1001, 104, 102, 142000.00, 7100.00, 134900.00);

-- Buyer completes payment
UPDATE settlements
SET paid    = TRUE,
    paid_at = '2026-12-07 12:00:00'
WHERE id = 8001
  AND paid = FALSE;

-- Seller ships item (allowed only when paid = TRUE) & net payout is released
UPDATE settlements
SET courier_name    = 'BlueDart Express',
    tracking_number = 'BD-99887766',
    shipped         = TRUE,
    shipped_at      = '2026-12-07 14:30:00',
    payout_released = TRUE
WHERE id = 8001
  AND paid = TRUE;

COMMIT;

-- Verify final settlement record
SELECT
    st.id AS settlement_id,
    a.product_name,
    buyer.name AS winner_name,
    seller_user.name AS seller_name,
    st.gross_amount,
    st.platform_fee,
    st.net_seller_payout,
    st.paid,
    st.shipped,
    st.courier_name,
    st.tracking_number,
    st.payout_released
FROM settlements st
INNER JOIN auctions a        ON st.auction_id = a.id
INNER JOIN users buyer       ON st.buyer_id = buyer.id
INNER JOIN users seller_user ON st.seller_id = seller_user.id;

-- =============================================================================
-- 7. DELETE: Safely Remove Only Un-bid Draft Test Auction (1002)
-- Note: Attempting to delete Auction 1001 would be blocked by ON DELETE RESTRICT
--       because bids and settlements reference it!
-- =============================================================================

DELETE FROM auctions
WHERE id = 1002
  AND status = 'PENDING';

-- Confirm draft auction 1002 is deleted while auction 1001 remains intact
SELECT id, product_name, status, current_bid
FROM auctions
ORDER BY id;
