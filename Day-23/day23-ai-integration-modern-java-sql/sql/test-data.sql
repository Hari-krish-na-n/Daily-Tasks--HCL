-- =============================================================================
-- Day 23: AI Integration (Modern Java + SQL) — Deterministic Test Dataset
-- File: sql/test-data.sql
-- Target RDBMS: MySQL 8.0+ (InnoDB)
--
-- Schema strictly mirrors verified Day 18 ER & Day 19/20 Online Auction entities:
--   users, sellers, bidders, auctions, bids
-- Isolated in `hcl_day23_ai_test` so existing databases stay untouched.
--
-- Dataset Guarantees (Section 4 Checklist):
--   - 3 sellers (101 Ravi, 102 Priya, 103 Karthik) with multiple auctions
--   - 3 statuses: ACTIVE (1001, 1002, 1003, 1004), CLOSED (1005), PENDING (1006)
--   - Expired ACTIVE auction: 1002 (end_time 2026-12-11 11:00:00 < 12:00:00 ref)
--   - 0 bids: 1002, 1006 | 1 bid: 1004 | multiple bids: 1001 (2), 1003 (3), 1005 (2)
--   - Multiple bids from same bidder: 202 Meera (2 bids), 203 Arjun (2 bids)
--   - 6 bidders (201..206) with distinct total bid amounts
-- =============================================================================

DROP DATABASE IF EXISTS hcl_day23_ai_test;
CREATE DATABASE hcl_day23_ai_test
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hcl_day23_ai_test;

CREATE TABLE users (
    id       INT          PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE,
    role     VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'SELLER', 'BIDDER'))
) ENGINE=InnoDB;

CREATE TABLE sellers (
    user_id    INT          PRIMARY KEY,
    store_name VARCHAR(120) NOT NULL,
    CONSTRAINT fk_d23_sellers_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE bidders (
    user_id    INT            PRIMARY KEY,
    max_budget DECIMAL(12, 2) NOT NULL CHECK (max_budget >= 0),
    CONSTRAINT fk_d23_bidders_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE auctions (
    id             INT            PRIMARY KEY,
    seller_id      INT            NOT NULL,
    product_name   VARCHAR(150)   NOT NULL,
    status         VARCHAR(20)    NOT NULL CHECK (status IN ('ACTIVE', 'PENDING', 'CLOSED')),
    starting_price DECIMAL(12, 2) NOT NULL CHECK (starting_price > 0),
    current_bid    DECIMAL(12, 2) NOT NULL CHECK (current_bid > 0),
    start_time     DATETIME       NOT NULL,
    end_time       DATETIME       NOT NULL,
    CONSTRAINT chk_d23_auction_times CHECK (end_time > start_time),
    CONSTRAINT fk_d23_auction_seller FOREIGN KEY (seller_id) REFERENCES sellers (user_id)
) ENGINE=InnoDB;

CREATE TABLE bids (
    id         INT            PRIMARY KEY,
    auction_id INT            NOT NULL,
    bidder_id  INT            NOT NULL,
    amount     DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    bid_time   DATETIME       NOT NULL,
    CONSTRAINT fk_d23_bid_auction FOREIGN KEY (auction_id) REFERENCES auctions (id),
    CONSTRAINT fk_d23_bid_bidder  FOREIGN KEY (bidder_id)  REFERENCES bidders (user_id)
) ENGINE=InnoDB;

-- 3 Sellers + 6 Bidders = 9 Users
INSERT INTO users (id, username, name, email, role) VALUES
    (101, 'ravi',    'Ravi Kumar',  'ravi@auction.com',    'SELLER'),
    (102, 'priya',   'Priya Nair',  'priya@auction.com',   'SELLER'),
    (103, 'karthik', 'Karthik Rao', 'karthik@auction.com', 'SELLER'),
    (201, 'krishna', 'Krishna',     'krishna@auction.com', 'BIDDER'),
    (202, 'meera',   'Meera',       'meera@auction.com',   'BIDDER'),
    (203, 'arjun',   'Arjun',       'arjun@auction.com',   'BIDDER'),
    (204, 'sneha',   'Sneha',       'sneha@auction.com',   'BIDDER'),
    (205, 'vikram',  'Vikram',      'vikram@auction.com',  'BIDDER'),
    (206, 'ananya',  'Ananya',      'ananya@auction.com',  'BIDDER');

INSERT INTO sellers (user_id, store_name) VALUES
    (101, 'Ravi Electronics'),
    (102, 'Priya Collectibles'),
    (103, 'Karthik Vintage');

INSERT INTO bidders (user_id, max_budget) VALUES
    (201, 150000.00),
    (202, 400000.00),
    (203, 500000.00),
    (204,  50000.00),
    (205,  80000.00),
    (206,  90000.00);

-- 6 Auctions across 3 sellers and 3 statuses (reference evaluation time: 2026-12-11 12:00:00)
INSERT INTO auctions (id, seller_id, product_name, status, starting_price, current_bid, start_time, end_time) VALUES
    (1001, 101, 'MacBook Pro M3',               'ACTIVE',  100000.00, 135000.00, '2026-12-11 10:00:00', '2026-12-12 12:00:00'),
    (1002, 101, 'Sony WH-1000XM5',              'ACTIVE',   15000.00,  15000.00, '2026-12-11 10:00:00', '2026-12-11 11:00:00'), -- Expired!
    (1003, 102, 'Rolex Oyster Watch',           'ACTIVE',  200000.00, 240000.00, '2026-12-11 09:00:00', '2026-12-13 18:00:00'),
    (1004, 102, 'Antique Brass Compass',        'ACTIVE',    8000.00,   8500.00, '2026-12-11 11:00:00', '2026-12-14 15:00:00'),
    (1005, 101, 'Vintage Film Camera',          'CLOSED',   40000.00,  46000.00, '2026-12-08 09:00:00', '2026-12-10 18:00:00'),
    (1006, 103, 'Collector Mechanical Keyboard','PENDING',  12000.00,  12000.00, '2026-12-12 09:00:00', '2026-12-15 09:00:00');

-- 8 Bids (0 on 1002 & 1006; 1 on 1004; 2 on 1001 & 1005; 3 on 1003)
INSERT INTO bids (id, auction_id, bidder_id, amount, bid_time) VALUES
    (5001, 1001, 201, 120000.00, '2026-12-11 10:15:00'),
    (5002, 1001, 202, 135000.00, '2026-12-11 10:30:00'),
    (5003, 1003, 203, 210000.00, '2026-12-11 09:20:00'),
    (5004, 1003, 202, 225000.00, '2026-12-11 09:45:00'),
    (5005, 1003, 203, 240000.00, '2026-12-11 10:10:00'),
    (5006, 1004, 204,   8500.00, '2026-12-11 11:15:00'),
    (5007, 1005, 205,  42000.00, '2026-12-10 16:00:00'),
    (5008, 1005, 206,  46000.00, '2026-12-10 17:30:00');
