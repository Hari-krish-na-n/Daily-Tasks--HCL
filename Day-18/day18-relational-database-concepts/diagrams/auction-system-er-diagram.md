# Online Auction System — ER Diagram & Database Design Analysis

**Inspection Scope:** `Day-01` through `Day-17` (verified directly against `Day-17/day17-java-9-21-features/src/main/java/com/auction/`)

---

## Repository Inspection Report: Core DB Entities Status

> **Important Note (STEP 6 Verification):**  
> No separate `Core DB Entities` specification file or SQL schema exists in `Day-01` through `Day-17`. All persistence through Day 17 is in-memory (`InMemoryRepository`, `InMemoryBidRepository`, `ArrayList`, `HashMap`).  
> Therefore, the ER diagram below is derived **strictly from the verified Java model classes and service mappings** in `Day-17/day17-java-9-21-features`:
> - `model/BaseEntity.java`, `model/User.java`, `model/Admin.java`, `model/Seller.java`, `model/Bidder.java`
> - `model/Auction.java`, `model/Bid.java`, `model/Settlement.java`
> - `service/BiddingService.java` (`proxyBidMap`: `Map<Integer, Map<Integer, Double>>`)
> - `service/AuctionFulfillmentService.java` (`auctionToSettlementIdMap`)
> - `model/AuctionItem.java` & `service/AuditService.java` (documented separately under Supporting / Legacy Models below)

---

## Mermaid ER Diagram (Verified Core Domain Entities)

```mermaid
erDiagram
    USER {
        int id PK "Inherited from BaseEntity"
        varchar username UK "Unique login username (AuthService)"
        varchar password "Stored secret (never logged)"
        varchar name "Full display name"
        varchar email "Contact email"
        varchar role "AuctionRole: ADMIN, MANAGER, SELLER, BIDDER, GUEST"
        timestamp created_at "From BaseEntity"
        timestamp updated_at "From BaseEntity"
    }

    ADMIN {
        int user_id PK,FK "Shares User.id (1:1 subtype)"
        varchar department "Moderation department"
    }

    SELLER {
        int user_id PK,FK "Shares User.id (1:1 subtype)"
        varchar store_name "Seller storefront name"
        double seller_rating "Rating 0.0 to 5.0"
        date subscription_expiry_date "LocalDate subscription expiry"
    }

    BIDDER {
        int user_id PK,FK "Shares User.id (1:1 subtype)"
        double max_budget "Maximum configured budget"
        int total_bids_placed "Counter of bids placed"
    }

    AUCTION {
        int id PK "Inherited from BaseEntity"
        int seller_id FK "References SELLER.user_id"
        varchar product_name "Listed item title"
        varchar category "From SUPPORTED_CATEGORIES"
        text description "Listing description"
        double starting_price "Minimum opening price"
        double reserve_price "Reserve threshold for SOLD"
        double current_bid "Current highest bid"
        timestamp start_time "Auction start LocalDateTime"
        timestamp end_time "Auction deadline (anti-sniping extended)"
        varchar status "ListingStatus: PENDING, APPROVED, REJECTED, CLOSED"
        text moderation_note "Admin approval or rejection reason"
        varchar moderated_by "Admin username or Unmoderated"
        timestamp created_at "From BaseEntity"
        timestamp updated_at "From BaseEntity"
    }

    BID {
        int id PK "Inherited from BaseEntity"
        int auction_id FK "References AUCTION.id"
        int bidder_id FK "References BIDDER.user_id"
        varchar bidder_name "Present in Bid.java (denormalized snapshot)"
        double amount "Bid amount in INR"
        timestamp bid_time "Timestamp from Clock"
        boolean is_proxy "True if placed by auto-bid engine"
        timestamp created_at "From BaseEntity"
        timestamp updated_at "From BaseEntity"
    }

    PROXY_BID {
        int auction_id PK,FK "References AUCTION.id (from BiddingService.proxyBidMap)"
        int bidder_id PK,FK "References BIDDER.user_id (from BiddingService.proxyBidMap)"
        double max_proxy_amount "Maximum auto-bid ceiling"
    }

    SETTLEMENT {
        int id PK "Inherited from BaseEntity"
        int auction_id FK,UK "References AUCTION.id (1:0..1 for SOLD auctions)"
        int buyer_id FK "References BIDDER.user_id (winning bidder)"
        int seller_id FK "References SELLER.user_id"
        double gross_amount "Winning bid amount"
        double platform_fee "5 percent platform fee"
        double net_seller_payout "gross_amount minus platform_fee"
        boolean paid "Buyer payment completed flag"
        timestamp paid_at "Escrow payment timestamp"
        boolean shipped "Shipment dispatched flag"
        varchar courier_name "Shipping carrier"
        varchar tracking_number "Shipment tracking code"
        timestamp shipped_at "Shipment timestamp"
        boolean payout_released "Seller disbursement flag"
        timestamp created_at "From BaseEntity"
        timestamp updated_at "From BaseEntity"
    }

    USER ||--o| ADMIN : "specializes as (1:1)"
    USER ||--o| SELLER : "specializes as (1:1)"
    USER ||--o| BIDDER : "specializes as (1:1)"
    SELLER ||--o{ AUCTION : "lists (1:N)"
    AUCTION ||--o{ BID : "receives (1:N)"
    BIDDER ||--o{ BID : "places (1:N)"
    AUCTION ||--o{ PROXY_BID : "tracks auto-bids (1:N)"
    BIDDER ||--o{ PROXY_BID : "sets max proxy (1:N)"
    AUCTION ||--o| SETTLEMENT : "closes into (1:0..1)"
    BIDDER ||--o{ SETTLEMENT : "pays as winner (1:N)"
    SELLER ||--o{ SETTLEMENT : "receives payout (1:N)"
```

---

## Verified Relationships & Cardinalities Explained

| Relationship | Cardinality | Basis in Existing Java Code |
|---|---|---|
| `USER` ↔ `ADMIN` / `SELLER` / `BIDDER` | **1:1** (optional subtype) | `Admin`, `Seller`, `Bidder` extend `User` (`BaseEntity.id`). Mapped via Class-Table Inheritance (`user_id` is both PK and FK). |
| `SELLER` → `AUCTION` | **1:N** | `Auction` holds `private Seller seller`. One seller lists many auctions; each auction has one seller. |
| `AUCTION` → `BID` | **1:N** | `Bid` stores `private int auctionId`, and `BiddingService` stores `Map<Integer, List<Bid>> bidHistoryMap`. |
| `BIDDER` → `BID` | **1:N** | `Bid` stores `private int bidderId`. A bidder can place multiple bids across one or more auctions. |
| `BIDDER` ↔ `AUCTION` via `PROXY_BID` | **M:N** (junction table) | `BiddingService` defines `Map<Integer, Map<Integer, Double>> proxyBidMap` (`auctionId -> (bidderId -> maxProxyAmount)`). A bidder can set proxy limits on many auctions, and an auction can have many proxy bidders, with **one ceiling per `(auction_id, bidder_id)` pair**. |
| `AUCTION` ↔ `SETTLEMENT` | **1:0..1** (optional 1:1) | `Settlement` stores `auctionId`, and `AuctionFulfillmentService` enforces one settlement per sold auction via `auctionToSettlementIdMap`. Unsold/cancelled auctions have zero settlements. |
| `BIDDER` → `SETTLEMENT` | **1:N** | `Settlement.buyerId` points to the winning `Bidder`. One bidder can win and pay for multiple auctions over time. |
| `SELLER` → `SETTLEMENT` | **1:N** | `Settlement.sellerId` points to the auction's `Seller`. One seller receives payouts for multiple sold auctions. |

---

## Supporting / Legacy Models Observed in Repo (Not Falsely Joined)

- **`AuctionItem` (`model/AuctionItem.java`):** Early Day 4–6 simplified product model (`id`, `productName`, `startingPrice`, `currentBid`, `active`) used by `AuctionService` and `OrderProcessor` (`inventory` map `itemId -> stock`). It does not reference `Auction` or `Seller`, so no unverified foreign key is drawn.
- **`AuditRecord` (`service/AuditService.java`):** In-memory operational log (`timestamp`, `operation`, `success`, `details`) without entity foreign keys.
- **Immutable DTO Records (`BidResult`, `AuctionCloseResult`, `SubscriptionCalculator.*Result`):** Return-value DTOs introduced in Days 15–17, not persisted database entities.
- **Note on `Auction.moderatedBy`:** In `Auction.java`, `moderatedBy` is stored as a `String` username rather than an integer `admin_id` foreign key; if converted to an FK later, it would add `ADMIN ||--o{ AUCTION : moderates (1:N)`.

---

## STEP 7 — Applying Relational Database Concepts to the Online Auction System

1. **Why an RDBMS Fits the Online Auction System:**  
   Online auctions involve strict **ACID transactions**: validating minimum bid increments (`currentBid + 500`), updating `AUCTION.current_bid` alongside inserting a `BID` row, extending `end_time` safely during anti-sniping, closing auctions at reserve price, and running escrow (`paid` -> `shipped` -> `payout_released`) without partial updates. An RDBMS guarantees consistency and row-level locking under concurrent bidding.
2. **One-to-Many (`1:N`) Relationships:**  
   `SELLER -> AUCTION`, `AUCTION -> BID`, `BIDDER -> BID`, `BIDDER -> SETTLEMENT`, and `SELLER -> SETTLEMENT` all place the Foreign Key on the child (`N`) table.
3. **Many-to-Many (`M:N`) and One-to-One (`1:1`) Relationships:**  
   - **M:N:** `BIDDER` ↔ `AUCTION` for auto-bidding is resolved by the **`PROXY_BID`** junction entity with composite PK `(auction_id, bidder_id)` and attribute `max_proxy_amount`. (`BID` also connects many bidders to many auctions over time as a timestamped event log.)  
   - **1:1:** `USER` ↔ `SELLER`/`BIDDER`/`ADMIN` role specialization, and `AUCTION` ↔ `SETTLEMENT` (at most one settlement per auction).
4. **Entities Requiring Foreign Keys:**  
   `ADMIN`, `SELLER`, `BIDDER` (`user_id`), `AUCTION` (`seller_id`), `BID` (`auction_id`, `bidder_id`), `PROXY_BID` (`auction_id`, `bidder_id`), and `SETTLEMENT` (`auction_id`, `buyer_id`, `seller_id`).
5. **Maintaining Referential Integrity:**  
   Foreign key constraints (`ON DELETE RESTRICT`) prevent deleting a `Seller` who owns active listings, deleting an `Auction` that already has bids or a settlement, or inserting a `Bid` for an invalid `auction_id` or `bidder_id`.
6. **How Normalization Reduces Redundancy in Existing Java Entities:**  
   - In `Bid.java`, both `bidderId` and `bidderName` are stored. In a 3NF database table, `bidder_name` depends transitively on `bidder_id -> USER.name`; normalizing removes `bidder_name` from `BID` and retrieves it via `JOIN`, preventing stale names if a bidder renames their profile.  
   - Similarly, `AUCTION` stores only `seller_id` instead of duplicating `store_name` and `email`, and `SETTLEMENT` links by IDs without copying product descriptions or buyer emails.
7. **Preserving All Existing FR1–FR8 Business Rules:**  
   This relational design models the existing Day 1–17 architecture cleanly without changing Java business logic for auth/roles (FR1), listing/moderation (FR2–FR3), min increment & proxy bidding (FR4–FR5), anti-sniping (FR6), reserve-price closing (FR7), or 5%-fee escrow fulfillment (FR8).
