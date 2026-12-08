-- =============================================================================
-- Day 20: Online Auction System — 5 Business Reports (MySQL 8.0+ / InnoDB)
-- File: project-reports.sql
--
-- Grounding & Schema Source:
--   - Uses the verified Online Auction System tables and columns created in
--     Day 19 (Day-19/day19-crud-operations/sql/auction-crud-examples.sql)
--     inside database `hcl_day19_auction_test`:
--       users(id, username, name, email, role)
--       sellers(user_id, store_name, seller_rating, subscription_expiry_date)
--       bidders(user_id, max_budget, total_bids_placed)
--       auctions(id, seller_id, product_name, category, starting_price,
--                reserve_price, current_bid, start_time, end_time, status)
--       bids(id, auction_id, bidder_id, amount, bid_time, is_proxy)
--       settlements(id, auction_id, buyer_id, seller_id, gross_amount,
--                   platform_fee, net_seller_payout, paid, paid_at,
--                   shipped, courier_name, tracking_number, shipped_at,
--                   payout_released)
--   - Prerequisite: Run Day-19/day19-crud-operations/sql/auction-crud-examples.sql
--     before running this script.
--   - Read-only SELECT queries only: Java FR1-FR8 logic and schema are untouched.
-- =============================================================================

USE hcl_day19_auction_test;

-- -----------------------------------------------------------------------------
-- Report 1: Seller Auction Summary
-- Business Question: How many total, active (APPROVED), and completed (CLOSED)
-- auctions has each seller created?
-- Joins only sellers -> users -> auctions (does NOT join bids) so auction
-- counts are never multiplied by multiple bids per auction.
-- -----------------------------------------------------------------------------
SELECT s.user_id                                                 AS seller_id,
       u.name                                                    AS seller_name,
       s.store_name,
       s.seller_rating,
       COUNT(a.id)                                               AS total_auctions,
       SUM(CASE WHEN a.status = 'APPROVED' THEN 1 ELSE 0 END)    AS active_auctions,
       SUM(CASE WHEN a.status = 'CLOSED'   THEN 1 ELSE 0 END)    AS completed_auctions,
       SUM(CASE WHEN a.status = 'PENDING'  THEN 1 ELSE 0 END)    AS pending_auctions
FROM sellers s
INNER JOIN users u    ON s.user_id = u.id
LEFT JOIN auctions a  ON s.user_id = a.seller_id
GROUP BY s.user_id, u.name, s.store_name, s.seller_rating
ORDER BY total_auctions DESC, s.user_id;

-- -----------------------------------------------------------------------------
-- Report 2: Auction Bid Summary
-- Business Question: For each auction, how many bids were placed, what is the
-- highest bid, and what is the average bid amount?
-- Uses LEFT JOIN so auctions with zero bids still appear cleanly with 0 counts.
-- -----------------------------------------------------------------------------
SELECT a.id                               AS auction_id,
       a.product_name                     AS auction_title,
       a.category,
       a.status,
       COUNT(b.id)                        AS number_of_bids,
       COALESCE(MAX(b.amount), 0.00)      AS highest_bid,
       COALESCE(ROUND(AVG(b.amount), 2), 0.00) AS average_bid_amount
FROM auctions a
LEFT JOIN bids b ON a.id = b.auction_id
GROUP BY a.id, a.product_name, a.category, a.status
ORDER BY number_of_bids DESC, a.id;

-- -----------------------------------------------------------------------------
-- Report 3: Bidder Activity Report
-- Business Question: How many distinct auctions has each bidder participated in,
-- and how many total bids have they placed?
-- Uses COUNT(DISTINCT b.auction_id) to count unique auctions without counting
-- multiple bids on the same auction twice, and COUNT(b.id) for total bids.
-- -----------------------------------------------------------------------------
SELECT bd.user_id                     AS bidder_id,
       u.name                         AS bidder_name,
       u.email,
       bd.max_budget,
       COUNT(DISTINCT b.auction_id)   AS auctions_participated,
       COUNT(b.id)                    AS total_bids_placed,
       COALESCE(MAX(b.amount), 0.00)  AS highest_bid_placed
FROM bidders bd
INNER JOIN users u ON bd.user_id = u.id
LEFT JOIN bids b   ON bd.user_id = b.bidder_id
GROUP BY bd.user_id, u.name, u.email, bd.max_budget
ORDER BY total_bids_placed DESC, bd.user_id;

-- -----------------------------------------------------------------------------
-- Report 4: Auction Performance Report (Pre-aggregated bids subquery)
-- Business Question: How is each auction performing against its reserve price?
-- Pre-aggregates bids by auction_id in derived table `bid_stats` before joining
-- to auctions and sellers, guaranteeing zero row multiplication.
-- -----------------------------------------------------------------------------
SELECT a.id                            AS auction_id,
       a.product_name                  AS auction_title,
       u.name                          AS seller_name,
       s.store_name,
       COALESCE(bs.total_bids, 0)      AS total_bids,
       COALESCE(bs.highest_bid, 0.00)  AS highest_bid,
       a.reserve_price,
       a.status                        AS auction_status
FROM auctions a
INNER JOIN sellers s ON a.seller_id = s.user_id
INNER JOIN users u   ON s.user_id = u.id
LEFT JOIN (
    SELECT auction_id,
           COUNT(id)   AS total_bids,
           MAX(amount) AS highest_bid
    FROM bids
    GROUP BY auction_id
) bs ON a.id = bs.auction_id
ORDER BY a.id;

-- -----------------------------------------------------------------------------
-- Report 5: Settlement and Shipment Report
-- Business Question: What are the escrow payment, platform fee, net payout,
-- and shipment tracking details for settled auctions?
-- Joins settlements with auctions, seller user profile, and winning bidder.
-- -----------------------------------------------------------------------------
SELECT st.id              AS settlement_id,
       a.id               AS auction_id,
       a.product_name     AS auction_title,
       seller_u.name      AS seller_name,
       buyer_u.name       AS winning_bidder,
       st.gross_amount,
       st.platform_fee,
       st.net_seller_payout,
       st.paid,
       st.paid_at,
       st.shipped,
       st.courier_name,
       st.tracking_number,
       st.shipped_at,
       st.payout_released
FROM settlements st
INNER JOIN auctions a    ON st.auction_id = a.id
INNER JOIN users seller_u ON st.seller_id = seller_u.id
INNER JOIN users buyer_u  ON st.buyer_id  = buyer_u.id
ORDER BY st.id;
