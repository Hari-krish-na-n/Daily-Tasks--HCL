# AI Validation and Correction Log — Day 23

**Module:** Day 23 — AI Integration (Modern Java + SQL)  
**Author:** Hari Krishnan  
**Purpose:** Record initial AI-generated Java Stream pipelines and SQL queries, identify defects through independent verification against a known-answer dataset, and verify corrected implementations.

---

## Part A: Java Stream Pipeline Validation Entries

### Validation Entry 1 — Stream Pipeline 1: Filter Active Auctions

**Requirement:** Retrieve auctions whose status is `ACTIVE` and whose auction window is currently live (`startTime <= referenceTime` and `endTime > referenceTime`), sort by `endTime` ascending, and return readable title + formatted current bid strings without mutating the source list.

**AI-generated output:**
```java
List<String> output = new ArrayList<>();
auctions.stream()
        .filter(a -> a.status() == AuctionStatus.ACTIVE)
        .map(a -> a.title() + " - " + a.currentBid())
        .forEach(output::add);
return output;
```

**Problem identified:**
1. Missing date/time bounds check (`endTime.isAfter(now)` and `!now.isBefore(startTime)`).
2. Uses `.forEach(output::add)` with an external mutable `ArrayList` instead of pure terminal `.toList()`.
3. Formats `currentBid` unformatted without deterministic sorting or null guards.

**Why it is wrong:** Auction `1002` (`Sony WH-1000XM5`) has `status = ACTIVE` in the dataset, **but** its `endTime` (`11:00`) already passed relative to `12:00` reference time. The AI pipeline returned `4` auctions instead of `3`, leaking an expired listing into active UI results, while external mutation breaks functional purity.

**Corrected output:**
```java
return auctions.stream()
        .filter(Objects::nonNull)
        .filter(a -> a.status() == AuctionStatus.ACTIVE)
        .filter(a -> !now.isBefore(a.startTime()) && a.endTime().isAfter(now))
        .sorted(Comparator.comparing(AuctionRecord::endTime)
                .thenComparingInt(AuctionRecord::auctionId))
        .map(a -> String.format(Locale.US, "%s - Current Bid: INR %,.2f",
                a.title(), a.currentBid().setScale(2, RoundingMode.HALF_UP)))
        .toList();
```

**Test dataset:** `Day23StreamApp.sampleAuctions()` (`6` auctions `1001`–`1006`, reference time `2026-12-11T12:00`, with `1002` expired at `11:00`).

**Expected result:** `3` formatted lines sorted by `endTime`:
1. `MacBook Pro M3 - Current Bid: INR 135,000.00`
2. `Rolex Oyster Watch - Current Bid: INR 240,000.00`
3. `Antique Brass Compass - Current Bid: INR 8,500.00`

**Actual result:** Executed via `Day23StreamApp` and `ValidatedStreamPipelinesTest.testPipeline1FilterActiveAuctions`: AI initial returned `4` items (including expired `1002`); corrected returned the exact `3` expected formatted lines.

**Validation status:** PASS

**Learning:** Status flags alone can go stale in real systems before a closing scheduler runs; active filters must verify both status and `endTime > referenceTime`, avoid external `.forEach` mutation, and inject deterministic timestamps for testing.

---

### Validation Entry 2 — Stream Pipeline 2: Top 5 Bidders

**Requirement:** Aggregate each bidder's total bid amount (`BigDecimal`), sort bidders in descending order (breaking ties by `bidderId` ascending), return at most the top `5`, and safely handle empty lists and datasets with fewer than `5` bidders or duplicate display names.

**AI-generated output:**
```java
Map<String, Double> totals = new HashMap<>();
bids.parallelStream().forEach(b ->
        totals.merge(b.bidderName(), b.amount().doubleValue(), Double::sum));

return totals.entrySet().stream()
        .sorted(Map.Entry.comparingByValue())
        .limit(5)
        .map(e -> new BidderSummary(0, e.getKey(), 0L, BigDecimal.valueOf(e.getValue())))
        .toList();
```

**Problem identified:**
1. **Wrong sort direction:** `Map.Entry.comparingByValue()` sorts **ascending** (lowest first) instead of descending!
2. **Thread-unsafe parallel mutation:** `bids.parallelStream().forEach(...)` mutates an unsynchronized `HashMap`, causing race conditions and dropped updates.
3. **Wrong grouping key:** Groups by non-unique `bidderName()` instead of `bidderId()`, silently merging different bidders who share a name (e.g., two `"Arjun"` users), and drops exact `BigDecimal` precision.

**Why it is wrong:** On the 6-bidder test dataset, AI returned `Sneha (8,500.00)` (the lowest bidder!) as rank #1 instead of `Arjun (450,000.00)`. Furthermore, grouping by name merged two distinct `"Arjun"` IDs (`301` and `302`) in the tie/same-name test.

**Corrected output:**
```java
return bids.stream()
        .filter(Objects::nonNull)
        .collect(Collectors.groupingBy(BidRecord::bidderId))
        .values()
        .stream()
        .map(bidderBids -> {
            BidRecord sample = bidderBids.get(0);
            BigDecimal totalAmount = bidderBids.stream()
                    .map(BidRecord::amount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .setScale(2, RoundingMode.HALF_UP);
            return new BidderSummary(sample.bidderId(), sample.bidderName(), bidderBids.size(), totalAmount);
        })
        .sorted(Comparator.comparing(BidderSummary::totalBidAmount).reversed()
                .thenComparingInt(BidderSummary::bidderId))
        .limit(5)
        .toList();
```

**Test dataset:** `Day23StreamApp.sampleBids()` (`8` bids across `6` bidders `201`–`206`) + tie/same-name dataset (`#301 Arjun` `5000`, `#302 Arjun` `5000`) + empty list.

**Expected result:** Top 5 descending: `#203 Arjun (450,000.00)`, `#202 Meera (360,000.00)`, `#201 Krishna (120,000.00)`, `#206 Ananya (46,000.00)`, `#205 Vikram (42,000.00)` (dropping `#204 Sneha 8,500.00`). Same-name tie returns 2 distinct rows (`301` before `302`). Empty input returns `[]`.

**Actual result:** Verified via `Day23StreamApp` and `ValidatedStreamPipelinesTest.testPipeline2TopFiveBidders` / `testPipeline2SameNameAndFewBidders`: AI initial ranked `Sneha` #1; corrected matched all 5 expected bidders and passed same-name and empty edge cases.

**Validation status:** PASS

**Learning:** Never use `parallelStream().forEach()` on an unsynchronized `HashMap`, always group entities by unique primary IDs rather than display names, and verify sort order (`reversed()`) with known test inputs.

---

### Validation Entry 3 — Stream Pipeline 3: Auction Summary by Status (Checked & Confirmed Correct)

**Requirement:** Group auctions by status, compute count and `BigDecimal` total current bid per status, and return deterministic summary results without double counting.

**AI-generated output:** Used `Collectors.groupingBy(AuctionRecord::status, ...)` with `BigDecimal::add` reduction.

**Problem identified:** No logic bug in the core aggregation (`groupingBy` + `BigDecimal` sum did not double-count), though `ValidatedStreamPipelines` added explicit null guards and `EnumMap` ordering for deterministic presentation.

**Why it is wrong:** N/A (validated correct on counts and `BigDecimal` arithmetic; enhanced defensively for `null`/empty input and deterministic `EnumMap` iteration).

**Corrected output:** `summarizeAuctionsByStatus(auctions)` using `EnumMap` + `BigDecimal::add` + `.setScale(2, RoundingMode.HALF_UP)`.

**Test dataset:** `Day23StreamApp.sampleAuctions()` (`4 ACTIVE`, `1 PENDING`, `1 CLOSED`).

**Expected result:** `ACTIVE -> 4, 398,500.00`, `PENDING -> 1, 12,000.00`, `CLOSED -> 1, 46,000.00`.

**Actual result:** Verified via `Day23StreamApp` and `ValidatedStreamPipelinesTest.testPipeline3AuctionSummary` (exact match).

**Validation status:** PASS

**Learning:** Verification does not mean forcing fake errors—when `groupingBy` and `BigDecimal` reduction pass boundary tests cleanly, confirm null-safety and deterministic ordering and move on.

---

## Part B: SQL Report Validation Entries

### Validation Entry 4 — SQL Report 1: Active Auctions and Seller Report

**Requirement:** Display `auction_id`, `title`, `seller_name`, `status`, and `starting_price` for active auctions whose `end_time` has not expired as of `'2026-12-11 12:00:00'`.

**AI-generated output:**
```sql
SELECT a.id AS auction_id, a.product_name AS title, u.name AS seller_name, a.status, a.starting_price
FROM auctions a
INNER JOIN sellers s ON a.seller_id = s.user_id
INNER JOIN users u   ON s.user_id = u.id
INNER JOIN bids b    ON a.id = b.auction_id
WHERE a.status = 'ACTIVE'
ORDER BY a.id;
```

**Problem identified:**
1. Joins `bids` with `INNER JOIN` even though no bid column is selected.
2. Omits `a.end_time > '2026-12-11 12:00:00'`.

**Why it is wrong:** Joining `bids` causes row multiplication (`1001` appears `2` times, `1003` appears `3` times), drops active zero-bid auctions if present, and omits the expiration check on `1002`.

**Corrected output:**
```sql
SELECT a.id AS auction_id, a.product_name AS title,
       COALESCE(u.name, 'Unknown Seller') AS seller_name, a.status, a.starting_price
FROM auctions a
LEFT JOIN sellers s ON a.seller_id = s.user_id
LEFT JOIN users u   ON s.user_id = u.id
WHERE a.status = 'ACTIVE'
  AND a.end_time > '2026-12-11 12:00:00'
ORDER BY a.id;
```

**Test dataset:** [`sql/test-data.sql`](sql/test-data.sql) (`hcl_day23_ai_test`).

**Expected result:** `3` unique rows (`1001`, `1003`, `1004`).

**Actual result:** **NOT RUN** — `MySQL80` is running locally (`Ver 8.0.46`), but non-interactive root password authentication prevented execution in this session (`ERROR 1045`). Static inspection verified syntax and `ONLY_FULL_GROUP_BY` compliance.

**Validation status:** NOT RUN (Statically Validated)

**Learning:** Never join a child `1:N` table (`bids`) into a parent listing report unless columns from `bids` are aggregated or explicitly requested per row.

---

### Validation Entry 5 — SQL Report 2: Bid Statistics Across All Auctions

**Requirement:** Display `auction_id`, `title`, `total_bids`, and `highest_bid` across all `6` auctions, including `0`-bid auctions (`1002` and `1006`).

**AI-generated output:**
```sql
SELECT a.id AS auction_id, a.product_name AS title, COUNT(*) AS total_bids, MAX(b.amount) AS highest_bid
FROM auctions a
INNER JOIN bids b ON a.id = b.auction_id
GROUP BY a.id
ORDER BY a.id;
```

**Problem identified:**
1. Uses `INNER JOIN bids`, dropping `1002` and `1006` (which have `0` bids).
2. Uses `COUNT(*)` instead of `COUNT(b.id)`.
3. Omits `a.product_name` from `GROUP BY`, failing MySQL 8.0 `ONLY_FULL_GROUP_BY` (`ERROR 1055`).

**Why it is wrong:** Violates the requirement to include zero-bid auctions and fails execution on MySQL 8.0+ strict SQL mode. Even if `INNER JOIN` were changed to `LEFT JOIN`, `COUNT(*)` would wrongly report `1` bid for `1002` and `1006`.

**Corrected output:**
```sql
SELECT a.id AS auction_id, a.product_name AS title,
       COUNT(b.id) AS total_bids, COALESCE(MAX(b.amount), 0.00) AS highest_bid
FROM auctions a
LEFT JOIN bids b ON a.id = b.auction_id
GROUP BY a.id, a.product_name
ORDER BY a.id;
```

**Test dataset:** [`sql/test-data.sql`](sql/test-data.sql).

**Expected result:** `6` rows (`1001 -> 2 / 135000.00`, `1002 -> 0 / 0.00`, `1003 -> 3 / 240000.00`, `1004 -> 1 / 8500.00`, `1005 -> 2 / 46000.00`, `1006 -> 0 / 0.00`).

**Actual result:** **NOT RUN** (MySQL root authentication required in local CLI session).

**Validation status:** NOT RUN (Statically Validated)

**Learning:** With `LEFT JOIN`, always use `COUNT(child.id)` instead of `COUNT(*)` and include every non-aggregated `SELECT` column in `GROUP BY`.

---

### Validation Entry 6 — SQL Report 3: Seller Performance (`HAVING >= 50,000.00`)

**Requirement:** Group auctions by seller, compute `auction_count`, `total_auction_value` (`SUM(a.current_bid)`), `total_bids_received`, and `total_bid_volume`, filtering to sellers whose `total_auction_value >= 50000.00`.

**AI-generated output:**
```sql
SELECT s.user_id AS seller_id, u.name AS seller_name,
       COUNT(a.id) AS auction_count, SUM(a.current_bid) AS total_auction_value,
       SUM(b.amount) AS total_bid_volume
FROM sellers s
INNER JOIN users u    ON s.user_id = u.id
INNER JOIN auctions a ON s.user_id = a.seller_id
LEFT JOIN bids b      ON a.id = b.auction_id
WHERE SUM(a.current_bid) >= 50000.00
GROUP BY s.user_id, u.name;
```

**Problem identified:**
1. Joining two `1:N` hops (`sellers -> auctions -> bids`) multiplies each auction row by its bid count, inflating `SUM(a.current_bid)` and `COUNT(a.id)`.
2. Filters aggregate `SUM(...)` in `WHERE` instead of `HAVING` (`ERROR 1111`).

**Why it is wrong:** `Ravi`'s `1001` (`135,000`) is counted twice and `1005` (`46,000`) is counted twice (`377,000` instead of `196,000`!), while `Priya`'s `1003` (`240,000`) is counted 3 times (`728,500` instead of `248,500`!). Putting `SUM()` in `WHERE` also crashes in MySQL because `WHERE` runs before `GROUP BY`.

**Corrected output:** Pre-aggregate `bids` per `auction_id` in derived table `bs` before joining `auctions`, and filter group totals in `HAVING` (see [`sql/corrected-queries.sql`](sql/corrected-queries.sql)).

**Test dataset:** [`sql/test-data.sql`](sql/test-data.sql).

**Expected result:** `2` rows (`102 Priya: 2 auctions, 248500.00, 4 bids, 683500.00`; `101 Ravi: 3 auctions, 196000.00, 4 bids, 543000.00`; `103 Karthik` excluded by `HAVING` because `12000.00 < 50000.00`).

**Actual result:** **NOT RUN** (MySQL root authentication required in local CLI session).

**Validation status:** NOT RUN (Statically Validated)

**Learning:** Never join two `1:N` levels directly before aggregating parent-level monetary sums—pre-aggregate child tables first and always filter group aggregates with `HAVING`.
