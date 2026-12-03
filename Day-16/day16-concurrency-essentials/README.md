# Day 16: Concurrency Essentials

**Author:** Hari Krishnan  
**Training Program:** HCL Core Java Training — Online Auction System  
**Module:** `Day-16/day16-concurrency-essentials`

---

## Objectives

Learn and apply Java concurrency fundamentals—**Threads vs. Executors**, **`Runnable` vs. `Callable`**, **`Future`**, and **`CompletableFuture`**—by building a **`PriceAggregator`** comparing sequential vs. concurrent execution and integrating asynchronous read-only briefing & bulk notification workflows into the **Online Auction System**.

---

## 1. Threads vs. Executors

- **Direct `Thread` (`new Thread(...)`):** Creates a new OS thread for a single task and discards it when finished. Creating many threads wastes memory and CPU scheduling overhead.
- **`ExecutorService` (`Executors.newFixedThreadPool(n)`):** Maintains a reusable pool of worker threads. Tasks are submitted to a queue and executed by idle pool threads, bounding resource usage. Always shut down pools cleanly using `shutdown()` and `awaitTermination(...)`.

---

## 2. `Callable` vs. `Runnable`

| Feature | `Runnable` | `Callable<V>` |
|---|---|---|
| Method | `void run()` | `V call() throws Exception` |
| Return Value | None (`void`) | Returns a typed result `V` |
| Checked Exceptions | Cannot throw checked exceptions | Can throw checked `Exception` (e.g. `InterruptedException`) |
| Typical Use | Logging, background notifications | Fetching supplier prices, DB/API lookups |

---

## 3. `Future` and Blocking Behavior of `get()`

Submitting a `Callable<V>` to an `ExecutorService` returns a **`Future<V>`** handle immediately while the task runs on a background thread:
- `future.isDone()` returns `false` right after submission if the task is still running.
- **`future.get()` blocks** the calling thread until the background task finishes (or throws `ExecutionException` if the task failed).

---

## 4. `CompletableFuture` Methods & Purposes

Demonstrated in [`ConcurrencyConceptsDemo.java`](src/main/java/com/auction/concurrency/ConcurrencyConceptsDemo.java) and [`PriceAggregator.java`](src/main/java/com/auction/concurrency/PriceAggregator.java):
- **`supplyAsync(Supplier<U>, Executor)`:** Runs a value-producing task asynchronously and returns a `CompletableFuture<U>`.
- **`thenApply(Function)`:** Transforms the completed result (similar to `Stream.map()`). Example: adding a 2% inspection fee to Supplier B's quote.
- **`thenCombine(otherFuture, BiFunction)`:** Combines results of **two independent** futures once both complete. Example: averaging Supplier A and Supplier C quotes.
- **`allOf(f1, f2, f3)`:** Waits for multiple independent futures to finish together.
- **`exceptionally(Function<Throwable, T>)`:** Recovers gracefully from an error by returning a safe fallback value instead of crashing the pipeline.

---

## 5. Price Aggregator Execution Flow

[`SupplierService.java`](src/main/java/com/auction/concurrency/SupplierService.java) simulates three supplier API calls (`Supplier A`: 1100 ms, `Supplier B`: 1400 ms, `Supplier C`: 1200 ms) using `Thread.sleep(...)`, restoring the interrupt flag (`Thread.currentThread().interrupt()`) if interrupted:
- **Part A (Sequential):** Calls A → B → C one after another on `main`.
- **Part B (`ExecutorService` + `Callable`):** Submits 3 `Callable`s to `Executors.newFixedThreadPool(3)` and collects quotes via `Future.get()`.
- **Part C (`CompletableFuture`):** Fires 3 `supplyAsync()` calls, waits via `allOf()`, transforms with `thenApply()`, and merges with `thenCombine()`.

### Measured Timing Comparison (`System.nanoTime()`)

| Execution Method | Actual Measured Total Time |
|---|---|
| Sequential | **3,704.11 ms** |
| ExecutorService + Callable | **1,408.29 ms** |
| CompletableFuture | **1,412.12 ms** |

**Why is concurrent faster here?** Each supplier simulates slow I/O waiting (~1.1s–1.4s). Sequential execution adds all waits (`1.1 + 1.4 + 1.2 ≈ 3.7s`), whereas concurrent execution overlaps the waits so total time is roughly the slowest single supplier (`~1.4s`). Actual timings vary with OS scheduling and system load, and concurrency does **not** speed up tiny CPU-only tasks where thread-switching overhead outweighs the work.

---

## 6. Supplier Failure Handling

In `PriceAggregator.demonstrateSupplierFailure()`, Supplier B intentionally throws `IllegalStateException("Supplier B API failed: 503 Service Unavailable")`:
- `.exceptionally(...)` catches the failure and returns a fallback `SupplierQuote` (`INR 0.00 [FALLBACK]`).
- Supplier A (`INR 138,500.00`) and Supplier C (`INR 141,200.00`) complete normally, and the application stays stable.

---

## 7. Online Auction System Integration ([`AuctionAsyncService.java`](src/main/java/com/auction/service/AuctionAsyncService.java))

Integrates `CompletableFuture` safely into read-only auction dashboard & notification workflows without modifying bidding, reserve price, proxy bidding, or anti-sniping rules:
- **`prepareAuctionBriefingAsync(auctionId, now)`:** Concurrently fetches highest bid (`BidRepository.findHighestBid`) + reserve check (`supplyAsync` + `thenApply`), checks seller subscription (`SubscriptionCalculator`), combines them into a notification preview (`thenCombine`), waits via `allOf()`, and guards every stage with `exceptionally()`.
- **`prepareBulkNotifications(auctions)`:** Prepares alert messages across multiple auctions in parallel with `allOf()` + per-item `exceptionally()` recovery.

---

## 8. How to Compile, Test, and Run

```bash
cd Day-16/day16-concurrency-essentials

# Run all 48 JUnit 5 tests (Day 16 + Days 1-15 carried auction tests)
mvn clean test

# Build executable JAR
mvn package

# Run full Day 16 application (Concepts Demo + PriceAggregator + AuctionAsyncService)
java -jar target/day16-concurrency-essentials-1.0-SNAPSHOT.jar

# Or run standalone PriceAggregator lab
java -cp target/classes com.auction.concurrency.PriceAggregator
```

---

## 9. Actual Sample Output (Excerpt)

```text
--- STEP 4: Timing Comparison (Actual Measured Times) ---
+------------------------------+------------------+
| Execution Method             | Total Time (ms)  |
+------------------------------+------------------+
| Sequential                   |       3704.11 ms |
| ExecutorService + Callable   |       1408.29 ms |
| CompletableFuture            |       1412.12 ms |
+------------------------------+------------------+

--- Supplier Failure Scenario (exceptionally() Recovery) ---
   [FINAL] Supplier A | MacBook Pro M3     | INR 138,500.00 (Thread: pool-5-thread-1)
   [FINAL] Supplier B | MacBook Pro M3     | INR       0.00 [FALLBACK] (Recovered via exceptionally(): Supplier B API failed: 503 Service Unavailable)
   [FINAL] Supplier C | MacBook Pro M3     | INR 141,200.00 (Thread: pool-5-thread-3)

--- ONLINE AUCTION SYSTEM - ASYNC BRIEFING & BULK NOTIFICATIONS ---
1. Concurrent Auction Briefing (Auction #1001):
   Product:      MacBook Pro M3
   Bid Status:   Highest Bid: INR 142,000.00 by Krishna (Reserve Met)
   Subscription: Subscription is ACTIVE (365 day(s) remaining).
   Remaining:    7199 minute(s)
   Preview:      [NOTIFICATION] Auction #1001 (MacBook Pro M3) | Highest Bid: INR 142,000.00 by Krishna (Reserve Met) | Subscription is ACTIVE (365 day(s) remaining).
```
