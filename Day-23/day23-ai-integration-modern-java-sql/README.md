# Day 23: AI Integration (Modern Java + SQL)

**Author:** Hari Krishnan  
**Training Program:** HCL Java Training — Online Auction System Track  
**Module:** `Day-23/day23-ai-integration-modern-java-sql`  
**Java / Maven:** JDK 27 (compiled with `<maven.compiler.release>21</maven.compiler.release>`), JUnit 5 (`5.10.2`)  
**SQL Engine:** MySQL 8.0 (`InnoDB`)

---

## 1. Objectives

Demonstrate responsible AI-assisted engineering by generating initial **Java Stream API pipelines** and **MySQL reporting queries** from written requirements, **critically reviewing and correcting AI mistakes**, verifying every output against an independently calculated **known-answer dataset**, and applying pure Stream improvements cleanly back to the Online Auction System.

---

## 2. Folder Structure

```text
Day-23/day23-ai-integration-modern-java-sql/
├── AI-USAGE.md                   <-- Mandatory validation & correction log (5+ entries)
├── README.md
├── java/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/auction/ai/
│       │   ├── AuctionModels.java
│       │   ├── AiInitialStreamPipelines.java
│       │   ├── ValidatedStreamPipelines.java
│       │   └── Day23StreamApp.java
│       └── test/java/com/auction/ai/
│           └── ValidatedStreamPipelinesTest.java
├── sql/
│   ├── test-data.sql
│   ├── ai-initial-queries.sql
│   ├── corrected-queries.sql
│   └── expected-results.md
└── screenshots/
    └── README.md
```

---

## 3. Standalone Java Stream Exercises (`java/`)

Three Stream exercises tested against deterministic data (`6` auctions, `8` bids, `6` bidders, reference time `2026-12-11T12:00`):

1. **Pipeline 1 — Filter Active Auctions:** Fixed AI omission of `endTime.isAfter(now)` (which leaked expired auction `1002`), removed external `.forEach(list::add)` mutation, and injected deterministic `referenceTime`.
2. **Pipeline 2 — Top 5 Bidders:** Fixed AI's ascending sort (`Sneha 8,500` ranked #1 instead of `Arjun 450,000`), replaced `parallelStream().forEach()` into an unsynchronized `HashMap`, grouped by `bidderId` rather than duplicate-prone `bidderName`, and summed `BigDecimal` cleanly.
3. **Pipeline 3 — Auction Summary by Status:** Validated `groupingBy(status)` + `BigDecimal` totals (`ACTIVE -> 4, 398,500.00`, `PENDING -> 1, 12,000.00`, `CLOSED -> 1, 46,000.00`) and strengthened with null guards and `EnumMap`.

---

## 4. SQL Reports & Known-Answer Dataset (`sql/`)

Shared deterministic dataset (`hcl_day23_ai_test`) in [`sql/test-data.sql`](sql/test-data.sql):
- **Report 1 — Active Auctions & Seller:** Removed AI's unnecessary `INNER JOIN bids` (which dropped 0-bid rows and duplicated multi-bid rows) and added `end_time > '2026-12-11 12:00:00'`.
- **Report 2 — Bid Statistics per Auction:** Replaced `INNER JOIN` with `LEFT JOIN`, `COUNT(*)` with `COUNT(b.id)`, and added `a.product_name` to `GROUP BY` for MySQL 8.0 `ONLY_FULL_GROUP_BY`.
- **Report 3 — Seller Performance (`HAVING >= 50,000`):** Fixed `1:N` auction-to-bid row multiplication using a pre-aggregated derived subquery `bs` and moved `SUM(a.current_bid) >= 50000.00` from `WHERE` to `HAVING`.

Expected calculations recorded independently before execution in [`sql/expected-results.md`](sql/expected-results.md).  
Full defect/fix documentation recorded in [`AI-USAGE.md`](AI-USAGE.md).

---

## 5. Project Integration (`Day-17` `AuctionReportService`)

Applied validated Stream reporting improvements directly into [`Day-17/day17-java-9-21-features/src/main/java/com/auction/service/AuctionReportService.java`](../../Day-17/day17-java-9-21-features/src/main/java/com/auction/service/AuctionReportService.java) without modifying any FR1–FR8 bidding/settlement rules:
- Tightened `getActiveAuctions()` to verify `startTime` as well as `endTime > now`.
- Added pure, side-effect-free `getActiveAuctionDisplaySummaries()` and `summarizeAuctionsByStatus()` (`EnumMap` + `BigDecimal`), verified via [`AuctionReportServiceTest.java`](../../Day-17/day17-java-9-21-features/src/test/java/com/auction/service/AuctionReportServiceTest.java).

---

## 6. Execution & Verification Results

### Java Tests & App (Executed Live)
```bash
# 1. Standalone Day 23 Java module
cd Day-23/day23-ai-integration-modern-java-sql/java
mvn clean test
java -cp target/classes com.auction.ai.Day23StreamApp
# Observed Result: 5 tests run, 0 failures, 0 errors (BUILD SUCCESS)

# 2. Integrated Online Auction Project tests
cd Day-17/day17-java-9-21-features
mvn test
# Observed Result: 55 tests run, 0 failures, 0 errors (BUILD SUCCESS)
```

### SQL Scripts (`NOT RUN` Live — Manual Execution Commands)
`mysql.exe Ver 8.0.46` / `MySQL80` is installed and running locally, but non-interactive login requires your local `root` password (`ERROR 1045` without password). Execute locally:
```bash
cd Day-23/day23-ai-integration-modern-java-sql/sql
mysql -u root -p < test-data.sql
mysql -u root -p -t < corrected-queries.sql
```
*(Run `mysql -u root -p -f -t < ai-initial-queries.sql` if you wish to inspect the exact MySQL errors/duplicated rows from the initial AI drafts.)*
