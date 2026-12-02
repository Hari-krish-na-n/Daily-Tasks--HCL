# Day 15: Optional & Date/Time (Core Java)

**Author:** Hari Krishnan  
**Training Program:** HCL Core Java Training — Online Auction System  
**Module:** `Day-15/day15-optional-datetime`

---

## Overview

Day 15 applies **`java.util.Optional`** and the modern **`java.time` API** throughout the **Online Auction System**, adds a [`SubscriptionCalculator`](src/main/java/com/auction/service/SubscriptionCalculator.java), eliminates every `null`-returning lookup method, and validates date/time rules across auctions and bidding.

---

## 1. What `Optional` Is and Why It Is Useful

`Optional<T>` is a container object that may or may not hold a non-null value. Returning `Optional<T>` from lookup methods makes missing results explicit in the method signature, preventing accidental `NullPointerException` bugs caused by forgotten `null` checks.

### `Optional` Methods Demonstrated ([OptionalAndDateTimeDemo.java](src/main/java/com/auction/demo/OptionalAndDateTimeDemo.java))
- **`Optional.of(value)`:** Wraps a value guaranteed to be non-null (throws `NullPointerException` immediately if null).
- **`Optional.ofNullable(value)`:** Wraps a value that may be null (`Optional.empty()` if null).
- **`Optional.empty()`:** Explicitly represents an absent result.
- **`map(fn)`:** Transforms the value inside the `Optional` if present.
- **`flatMap(fn)`:** Transforms and flattens nested `Optional` results (`Optional<Optional<T>>` → `Optional<T>`).
- **`orElse(fallback)`:** Returns fallback if empty, **always evaluating** the fallback expression even when present.
- **`orElseGet(supplier)`:** Returns `supplier.get()` **lazily**—only invoked when the `Optional` is empty.
- **`orElseThrow(exceptionSupplier)`:** Throws a meaningful domain exception (`AuctionNotFoundException`, `BidderNotFoundException`, `SellerNotFoundException`) when a required record is missing.

### When **NOT** to Use `Optional`
- Do **not** use `Optional` as an entity field (not `Serializable` and adds unnecessary wrapper overhead).
- Do **not** use `Optional` as a method parameter (use overloaded methods or clear validation instead).
- Do **not** wrap collections in `Optional<List<T>>` (return an empty collection like `List.of()`).
- Do **not** call `.get()` blindly without checking `isPresent()`/`isEmpty()`.

---

## 2. Modern `java.time` API Concepts

| Class | Purpose | Usage in Online Auction System |
|---|---|---|
| `LocalDate` | Date without time or timezone | Seller `subscriptionExpiryDate`, subscription start/expiry/grace dates |
| `LocalDateTime` | Date + time without timezone | `Auction` `startTime`/`endTime`, `Bid.bidTime`, `Settlement` timestamps |
| `ZonedDateTime` | Date + time + `ZoneId` | IST (`Asia/Kolkata`) and UTC auction deadline displays |
| `Instant` | Exact point on the UTC timeline | Timezone-independent conversion between IST and UTC |
| `Duration` | Time-based amount (hours/minutes/seconds) | Remaining auction duration, anti-sniping window (`120s`) |
| `Period` | Date-based amount (years/months/days) | Subscription plan lengths (`3 months`) and grace periods (`7 days`) |

### `Duration` vs. `Period`
- **`Period`** measures **calendar dates** (`Period.between(2026-01-01, 2026-04-16)` = `3 months, 15 days`), respecting varying month lengths and leap years.
- **`Duration`** measures **exact time** in seconds/nanoseconds (`Duration.between(10:00, 14:30)` = `4 hours` / `270 minutes`).

### `DateTimeFormatter` Examples
- `dd-MM-yyyy` → `02-01-2027`
- `dd MMM yyyy` → `02 Jan 2027`
- `yyyy-MM-dd HH:mm:ss` → `2026-12-02 14:30:00`

### IST (`Asia/Kolkata`) and UTC Conversion
For the exact instant `2026-12-02T09:00:00Z`:
- **UTC:** `2026-12-02 09:00:00 UTC (Z)`
- **IST:** `2026-12-02 14:30:00 IST (+05:30)`

Both `ZonedDateTime` objects point to the **exact same `Instant`**; the wall-clock time differs because IST is `UTC+05:30`.

---

## 3. `SubscriptionCalculator` Operations ([SubscriptionCalculator.java](src/main/java/com/auction/service/SubscriptionCalculator.java))

1. **Calculate Subscription Expiry:** `calculateExpiryDate(startDate, Period)` using `LocalDate.plus()`.
2. **Calculate Days Remaining:** `calculateDaysRemaining(expiryDate)` using `ChronoUnit.DAYS.between(...)` and injectable `Clock`, handling `ACTIVE`, `EXPIRING_TODAY`, and `EXPIRED`.
3. **Calculate Grace Period:** `calculateGracePeriod(originalExpiryDate, graceDays)` clearly preserving both original expiry and final grace end date.
4. **Date/Time Differences:** `calculatePeriodDifference()` (`Period`) and `calculateDurationDifference()` (`Duration`).
5. **Date Formatting:** `formatDdMmYyyy()`, `formatDdMmmYyyy()`, `formatDateTime()`.
6. **IST/UTC Conversion:** `representInstantInIstAndUtc()`, `convertIstToUtc()`, `convertUtcToIst()`.

---

## 4. Before-and-After Summary

| Before | After | Reason |
|---|---|---|
| Lookup returning `null` (`BidRepository.findHighestBid`, `AuctionManager.findById`, `AuctionService.findById`, `AuthService.findByUsername`/`login`, `BiddingService.getAuction`) | `Optional<T>` return types + `Optional.empty()` | Safe missing-value handling; zero null-returning methods |
| `java.util.Date` / `Calendar` (avoided project-wide) + unvalidated auction time bounds | `java.time` (`LocalDate`, `LocalDateTime`, `ZonedDateTime`, `Instant`, `Duration`, `Period`, `Clock`) + strict `endTime.isAfter(startTime)` validation | Modern immutable thread-safe date/time API and predictable `Clock`-based tests |
| Unsafe nullable access or `IllegalArgumentException` on missing IDs | `orElseThrow(() -> new AuctionNotFoundException(...))`, `BidderNotFoundException`, `SellerNotFoundException` | Explicit, domain-clear error handling |

---

## 5. Build, Test, and Sample Output

```bash
cd Day-15/day15-optional-datetime

# Compile and run all 40 JUnit 5 tests
mvn test

# Package executable JAR
mvn package

# Run Day 15 application
java -jar target/day15-optional-datetime-1.0-SNAPSHOT.jar
```

### Actual Test Results
`mvn test package -f Day-15\day15-optional-datetime\pom.xml`:
- `BidRepositoryTest`: 4 passed, 0 failed
- `AuctionFulfillmentServiceTest`: 4 passed, 0 failed
- `AuctionFunctionalTest`: 5 passed, 0 failed
- `AuctionReportServiceTest`: 6 passed, 0 failed
- `BiddingServiceTest`: 8 passed, 0 failed
- `OptionalAndDateTimeTest`: 7 passed, 0 failed
- `SubscriptionCalculatorTest`: 6 passed, 0 failed
- **Total:** **40 tests run, 0 failures, 0 errors, 0 skipped** (`BUILD SUCCESS`)

### Actual Application Output
```text
=================================================================
     ONLINE AUCTION SYSTEM - DAY 15: OPTIONAL & DATE/TIME
=================================================================

--- A. Optional Class Patterns ---
   1. Optional.of() present? true -> Tech Hub
   2. Optional.ofNullable(null) isEmpty? true | ofNullable('Verified Seller') isPresent? true
   3. Optional.empty() isEmpty? true
   4. map() on Auction #1001 product name: MACBOOK PRO M3
      flatMap() to seller store name: Ravi Electronics
   5. orElse() vs orElseGet() on PRESENT Optional:
      Result1=Verified Seller (eager fallback called 1 time)
      Result2=Verified Seller (lazy supplier called 0 times)
   6. orElseThrow() missing ID 9999 threw: Auction not found with ID: 9999
   7. AuthService lookup 'krishna' found: User[id=103, username=krishna, name=Krishna, role=ROLE_BIDDER], maxBudget=75000.0, bidsPlaced=0

--- B. SubscriptionCalculator & java.time Operations ---
   1. Start Date: 02 Oct 2026 | Plan: 3 Months | Expiry Date: 02 Jan 2027
   2. Days Remaining Checks:
      a) Active:         Subscription is ACTIVE (15 day(s) remaining).
      b) Expiring Today: Subscription EXPIRES TODAY (02 Dec 2026).
      c) Expired:        Subscription EXPIRED 5 day(s) ago.
   3. Original Expiry: 02-01-2027 | Grace Period: 7 days | Final Grace End Date: 09-01-2027
   4. Period (2026-01-01 to 2026-04-16): 3 months, 15 days
      Duration (10:00 to 14:30): 4 hours (270 minutes)
   5. DateTimeFormatter Examples:
      dd-MM-yyyy:          02-01-2027
      dd MMM yyyy:         02 Jan 2027
      yyyy-MM-dd HH:mm:ss: 2026-12-02 14:30:00
   6. IST / UTC Conversion for Instant 2026-12-02T09:00:00Z:
      UTC: 2026-12-02 09:00:00 UTC (Z)
      IST: 2026-12-02 14:30:00 IST (+05:30)
      (Same exact instant in time; IST local clock is +05:30 ahead of UTC.)

--- C. Online Auction System (Optional & java.time Integration) ---
   1. Seller loaded via getSellerOrThrow(102): Ravi | Subscription: Subscription is ACTIVE (365 day(s) remaining).
   2. Auction #1001 active? true | Time remaining: 119 hours | Ends (IST): 2026-12-07 12:16:15 IST (+05:30)
   3. Bid placed via Clock: BidResult[success=true, msg='Bid accepted successfully.', highest=INR 125,000.00 by Krishna, extended=false]
   4. Missing bidder handled safely: Bidder not found with ID: 999
   5. Auction closed using Optional<Bid>: Auction #2001 CLOSED [SOLD]: Winner=Krishna (ID: 103), Winning Bid=INR 13,500.00 (Reserve: INR 12,000.00)
```
