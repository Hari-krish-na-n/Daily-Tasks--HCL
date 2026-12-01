# Day 14: Java Streams API

**Author:** Hari Krishnan  
**Training Program:** HCL Core Java Training — Online Auction System  
**Module:** `Day-14/day14-streams-api`

---

## Overview

Day 14 explores the **Java Streams API** (`java.util.stream`), declarative data pipelines, the **Collectors API**, **stream laziness**, **sequential vs. parallel execution**, a 1,000-order **Sales Analytics** exercise in [`SalesAnalytics`](src/main/java/com/auction/streams/SalesAnalytics.java), and stream-powered reporting in the **Online Auction System** via [`AuctionReportService`](src/main/java/com/auction/service/AuctionReportService.java).

---

## Key Concepts Covered

### 1. Stream Creation
- `collection.stream()` — stream from `List`/`Set`.
- `Stream.of(...)` — stream from explicit values.
- `Arrays.stream(...)` — stream from primitive or object arrays.
- `Stream.generate(...)` — infinite stream bounded with `.limit(n)`.
- `Stream.iterate(...)` — seeded iterative sequence (with predicate or `.limit(n)`).

### 2. Intermediate vs. Terminal Operations
- **Intermediate operations** (`filter`, `map`, `flatMap`, `sorted`, `distinct`, `limit`) are **lazy** and return a new `Stream`.
- **Terminal operations** (`collect`, `reduce`, `count`, `anyMatch`, `findFirst`) trigger pipeline execution, produce a non-stream result, and **consume** the stream.

### 3. Collectors API (`java.util.stream.Collectors`)
1. `Collectors.groupingBy()` — group orders by `OrderStatus` or category.
2. `Collectors.partitioningBy()` — split orders into delivered (`true`) vs. non-delivered (`false`).
3. `Collectors.toMap()` — handles duplicate category keys safely with merge function `Double::sum`.
4. `Collectors.joining()` — joins distinct sorted product names with `", "`.
5. `Collectors.summarizingDouble()` — computes `count`, `sum`, `min`, `average`, and `max` in one pass.
6. `Collectors.summingDouble()` — computes total revenue per group.
7. `Collectors.averagingDouble()` — computes average basket size (units per order).

### 4. Stream Laziness & Single-Use Rule
Verified in `SalesAnalytics.observeStreamLaziness()`:
- `0` filter/map operations run before a terminal operation is invoked.
- Calling `findFirst()` short-circuits after evaluating only the first matching element (`[filter:Camera, map:Camera]`).
- Attempting to reuse the consumed stream throws `IllegalStateException`.

### 5. Sequential vs. Parallel Streams (Measured Benchmark)
Tested on a deterministic 400,000-element CPU-bound integer transform (`cpuHeavyTransform`, 80 iterations per element, 2 warm-up rounds, 3 measured rounds, 12 available CPU cores):
- **Measured Run 1 (`SalesAnalytics`):** Sequential avg = `376.40 ms` | Parallel avg = `126.48 ms` | Equivalent result = `199979437032486` (`true`)
- **Measured Run 2 (`Day14App`):** Sequential avg = `392.94 ms` | Parallel avg = `107.49 ms` | Equivalent result = `199979437032486` (`true`)

Parallel streams speed up sufficiently large, stateless, CPU-bound workloads across multiple cores, but can hurt performance on small datasets, I/O-bound tasks, or shared-state contention due to `ForkJoinPool` splitting/merging overhead. Parallel streams are intentionally **not** used in business-critical bidding or auction state transitions.

---

## Sales Analytics Results (1,000-Order Deterministic Dataset)

Sample output from `SalesAnalytics` (1,000 orders):
```text
--- E. Sales Analytics Reports (Dataset: 1000 Orders) ---
   1. Total Revenue by Category:
      - Books          : INR 740,000.00
      - Collectibles   : INR 9,575,000.00
      - Electronics    : INR 19,325,000.00
      - Home           : INR 8,370,000.00
      - Watches        : INR 90,950,000.00
   2. Top 3 Customers by Total Spending:
      #1 CUST-020   : INR 17,000,000.00
      #2 CUST-030   : INR 17,000,000.00
      #3 CUST-050   : INR 16,580,000.00
   3. Orders Partitioned by Delivered Status: Delivered=400, Non-Delivered=600
   4. Average Basket Size: 2.50 units/order
   5. Comma-Joined Distinct Products: 1965 Silver Coin Set, 4K OLED Monitor, ...
   6. Revenue Statistics: Count=1000 | Sum=INR 128,960,000.00 | Avg=INR 128,960.00 | Min=INR 1,200.00 | Max=INR 1,280,000.00
      (BigDecimal exact sum verification = INR 128,960,000.00)
   7. Total Orders (count()): 1000
```
*Note on precision:* `double` is used to match the `Collectors.summarizingDouble()`/`summingDouble()`/`averagingDouble()` exercises and existing project models, while `BigDecimal` is shown alongside as best practice to avoid binary floating-point rounding in production financial billing.

---

## Online Auction System Stream Refactoring

| Component | Refactoring / Addition |
|---|---|
| [`InMemoryBidRepository`](src/main/java/com/auction/repository/InMemoryBidRepository.java) | Refactored `findByAuctionId()`, `findByBidderId()`, and `findHighestBid()` to side-effect-free stream `filter` / `max` pipelines. |
| [`AuctionManager`](src/main/java/com/auction/service/AuctionManager.java) | Refactored `findById()`, `findAuctions()`, `getAuctionsSorted()`, and `mapAuctions()` to use stream pipelines. |
| [`AuthService`](src/main/java/com/auction/service/AuthService.java) | Refactored `login()`, `findByUsername()`, and `findUsers()` to stream `filter` / `findFirst` pipelines. |
| [`BiddingService`](src/main/java/com/auction/service/BiddingService.java) | Refactored `getBidsMatching()` to streams and added `getAllBids()` using `flatMap(List::stream)`. |
| [`AuctionFulfillmentService`](src/main/java/com/auction/service/AuctionFulfillmentService.java) | Refactored settlement summaries and added `getTotalGrossSettlementVolume()`, `getTotalPlatformFeesCollected()`, and `partitionSettlementsByPaidStatus()`. |
| [`AuctionReportService`](src/main/java/com/auction/service/AuctionReportService.java) | Added pure read-only stream reports: active auctions, approved filter, sort by highest bid, bid counts per auction, grouping by category & status, total auction values, top bidders, bidder activity report, and seller-wise auction summaries. |

---

## Build, Run, and Test

```bash
cd Day-14/day14-streams-api

# Run all 35 JUnit 5 tests
mvn clean test

# Package JAR
mvn package

# Run standalone SalesAnalytics practice program
java -cp target/classes com.auction.streams.SalesAnalytics

# Run full Day 14 application (SalesAnalytics + Online Auction System Reports)
java -jar target/day14-streams-api-1.0-SNAPSHOT.jar
```
