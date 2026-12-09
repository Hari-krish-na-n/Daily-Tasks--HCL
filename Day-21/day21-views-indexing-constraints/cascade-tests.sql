-- =============================================================================
-- Day 21: Views, Indexing & Constraints (MySQL 8.0+ / InnoDB)
-- File: cascade-tests.sql
--
-- Purpose: Safely demonstrate ON DELETE CASCADE, ON DELETE SET NULL, and
--          ON DELETE RESTRICT using an isolated disposable test database
--          (`hcl_day21_cascade_lab`) so `hcl_day19_auction_test` tables and
--          records are never altered or deleted.
--
-- Execution Tip: Run with `--force` (`mysql -f`) because Demo 3 intentionally
--   triggers ERROR 1451 on ON DELETE RESTRICT:
--     mysql -u root -p -f < cascade-tests.sql
-- =============================================================================

DROP DATABASE IF EXISTS hcl_day21_cascade_lab;
CREATE DATABASE hcl_day21_cascade_lab
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hcl_day21_cascade_lab;

-- -----------------------------------------------------------------------------
-- Isolated Disposable Tables Modeling the 3 Referential Delete Policies
-- -----------------------------------------------------------------------------

CREATE TABLE admins_lab (
    admin_id   INT          PRIMARY KEY,
    admin_name VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE auctions_lab (
    auction_id         INT            PRIMARY KEY,
    product_name       VARCHAR(150)   NOT NULL,
    starting_price     DECIMAL(12, 2) NOT NULL CHECK (starting_price > 0),
    moderated_by_admin INT            NULL,
    -- SET NULL: When an admin leaves, keep historical auction listings intact
    -- by clearing only the nullable moderator FK reference.
    CONSTRAINT fk_lab_auction_admin
        FOREIGN KEY (moderated_by_admin)
        REFERENCES admins_lab (admin_id)
        ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE watchlist_items_lab (
    watchlist_id INT         PRIMARY KEY,
    auction_id   INT         NOT NULL,
    watcher_name VARCHAR(80) NOT NULL,
    -- CASCADE: User watchlist bookmarks have no independent audit value if a
    -- disposable/un-bid listing is removed.
    CONSTRAINT fk_lab_watchlist_auction
        FOREIGN KEY (auction_id)
        REFERENCES auctions_lab (auction_id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE bids_lab (
    bid_id     INT            PRIMARY KEY,
    auction_id INT            NOT NULL,
    amount     DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    -- RESTRICT: Financial bid records MUST NEVER be silently wiped when someone
    -- attempts to delete a parent auction!
    CONSTRAINT fk_lab_bids_auction
        FOREIGN KEY (auction_id)
        REFERENCES auctions_lab (auction_id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Seed disposable test records
INSERT INTO admins_lab (admin_id, admin_name) VALUES
    (1, 'Operations Admin');

INSERT INTO auctions_lab (auction_id, product_name, starting_price, moderated_by_admin) VALUES
    (101, 'Disposable Watchlist Draft', 5000.00, 1),
    (102, 'Active Laptop With Bids',   50000.00, 1);

INSERT INTO watchlist_items_lab (watchlist_id, auction_id, watcher_name) VALUES
    (201, 101, 'Krishna'),
    (202, 101, 'Meera');

INSERT INTO bids_lab (bid_id, auction_id, amount) VALUES
    (301, 102, 52000.00);

-- =============================================================================
-- DEMO 1: ON DELETE CASCADE (Auction 101 deleted -> watchlist rows cascade)
-- =============================================================================
SELECT * FROM watchlist_items_lab WHERE auction_id = 101;

DELETE FROM auctions_lab WHERE auction_id = 101;

-- Expected Result: 0 rows remain in watchlist_items_lab for auction_id = 101
SELECT COUNT(*) AS remaining_watchlist_rows_for_101
FROM watchlist_items_lab
WHERE auction_id = 101;

-- =============================================================================
-- DEMO 2: ON DELETE SET NULL (Admin 1 deleted -> moderated_by_admin becomes NULL)
-- =============================================================================
SELECT auction_id, product_name, moderated_by_admin FROM auctions_lab WHERE auction_id = 102;

DELETE FROM admins_lab WHERE admin_id = 1;

-- Expected Result: auction 102 still exists with moderated_by_admin = NULL
SELECT auction_id, product_name, moderated_by_admin
FROM auctions_lab
WHERE auction_id = 102;

-- =============================================================================
-- DEMO 3: ON DELETE RESTRICT (Deleting Auction 102 with active bid is REJECTED)
-- Expected Error: ERROR 1451 (23000): Cannot delete or update a parent row:
--   a foreign key constraint fails (`hcl_day21_cascade_lab`.`bids_lab`, ...)
-- =============================================================================
DELETE FROM auctions_lab WHERE auction_id = 102;

-- Verify Auction 102 and Bid 301 remain fully protected
SELECT a.auction_id, a.product_name, b.bid_id, b.amount
FROM auctions_lab a
INNER JOIN bids_lab b ON a.auction_id = b.auction_id
WHERE a.auction_id = 102;

-- Cleanup disposable lab database cleanly (optional; leaves production test DB untouched)
DROP DATABASE hcl_day21_cascade_lab;
