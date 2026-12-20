# Daily Tasks – HCL Java Training

Repository tracking daily Core Java learning, labs, and the progressive **Online Auction System** built throughout the HCL training program (Java 21, Maven, JUnit 5).

## Overall Content & Architecture

- **Online Auction System (`Day-01` to `Day-23`):** Evolves step by step from JVM basics and control flow into a layered Core Java application with:
  - **Roles & Auth (`FR1`):** `Admin`, `Seller`, `Bidder` extending `User` and `BaseEntity`, backed by `AuthService`.
  - **Auction Listings & Moderation (`FR2`–`FR3`):** `AuctionManager` managing catalogue state (`PENDING`, `APPROVED`, `REJECTED`, `CLOSED`) and FIFO moderation queue.
  - **Bidding, Proxy Bidding & Anti-Sniping (`FR4`–`FR6`):** `BiddingService` and `@FunctionalInterface` `BidValidationStrategy` (`StandardBidValidationStrategy`, `PremiumBidValidationStrategy`, and lambda rules).
  - **Auction Closing, Escrow Settlement & Reporting (`FR7`–`FR8`):** `AuctionFulfillmentService`, generic `CrudRepository<T, ID>` / `BidRepository`, Stream-powered `AuctionReportService`, `Optional` lookups, `java.time` scheduling/subscriptions, `CompletableFuture` async briefings (`AuctionAsyncService`), Modern Java `record` DTOs / Text Block templates, Day 18 Relational Database & ER Modeling, Day 19 MySQL CRUD Operations, Day 20 Joins & Aggregations, Day 21 Views, Indexing & Constraints, Day 22 Database Transactions & Concurrency Control, and Day 23 AI Validation & Correction (Modern Java Streams + MySQL Reports).
- **Standalone Labs & Practice Modules:** Dedicated exercises each day (e.g., `FilterEngine` on Day 13, `SalesAnalytics` on Day 14, `SubscriptionCalculator` on Day 15, `PriceAggregator` on Day 16, `ModernJavaLab` on Day 17, `college_registrations` Normalization Workshop on Day 18, `hcl_day19_crud` Employees & Departments on Day 19, `hcl_day20_ecommerce` Joins & Aggregations on Day 20, `hcl_day19_auction_test` / `hcl_day21_cascade_lab` on Day 21, `hcl_day22_transactions` / `hcl_day22_auction_tx` on Day 22, and `Day23StreamApp` + `hcl_day23_ai_test` AI Validation Lab on Day 23).

## Daily Progress Tracker

| Day | Topic / Task | Project / Code | Status |
|---|---|---|---|
| Day 01 | Java Platform Basics + Agile/Scrum | Day-01/day1-java-platform-info | Completed |
| Day 02 | Language Fundamentals + Git | Day-02/day2-language-fundamentals | Completed |
| Day 03 | Control Flow + Maven | Day-03/day3-control-flow | Completed |
| Day 04 | OOP Concepts + IDE & Debugging | Day-04/day4-oop-concepts | Completed |
| Day 05 | Inheritance & Polymorphism + Git Branching & Merging | Day-05/day5-inheritance-polymorphism | Completed |
| Day 06 | Exception Handling + AI-Assisted Debugging | Day-06/day6-exception-handling | Completed |
| Day 07 | Collections Framework — Part 1 | Day-07/day7-collections-framework | Completed |
| Day 08 | Collections Framework — Part 2 | Day-08/day8-collections-framework | Completed |
| Day 09 | Generics & AutoCloseable | Day-09/day9-generics | Completed |
| Day 10 | Memory Management & Profiling | Day-10/day10-memory-management | Completed |
| Day 11 | AI Integration (Core Java) & FR7-FR8 | Day-11/day11-ai-integration-core-java | Completed |
| Day 13 | Functional Programming | Day-13/day13-functional-programming | Completed |
| Day 14 | Streams API | Day-14/day14-streams-api | Completed |
| Day 15 | Optional & Date/Time (Core Java) | Day-15/day15-optional-datetime | Completed |
| Day 16 | Concurrency Essentials | Day-16/day16-concurrency-essentials | Completed |
| Day 17 | Java 9–21 Features + Immutable Collections & Modern APIs | Day-17/day17-java-9-21-features | Completed |
| Day 18 | Relational Database Concepts & Normalization | Day-18/day18-relational-database-concepts | Completed |
| Day 19 | CRUD Operations (MySQL) | Day-19/day19-crud-operations | Completed |
| Day 20 | Joins & Aggregations (MySQL) | Day-20/day20-joins-aggregations | SQL & Docs Ready (Pending MySQL Run) |
| Day 21 | Views, Indexing & Constraints (MySQL) | Day-21/day21-views-indexing-constraints | SQL & Docs Ready (Pending MySQL Run) |
| Day 22 | Transactions, ACID & Concurrency (MySQL) | Day-22/day22-transactions | SQL & Docs Ready (Pending MySQL Run) |
| Day 23 | AI Integration (Modern Java + SQL) | Day-23/day23-ai-integration-modern-java-sql | Java Verified (55+5 Tests) / SQL Pending Run |
| Day 25 | Spring Core Concepts (`NotificationLab` + Bean Plan) | Day-25/day25-spring-core-concepts | Verified (8 Tests) |
| Day 26 | Spring Boot Fundamentals (`auctionhub-service`) | Day-26/day26-spring-boot-fundamentals | Verified (6 Tests, dev/prod JARs) |
| Day 27 | REST Design Principles & API Contracts | Day-27/day27-rest-design-principles | Completed (Design Docs) |
| Day 28 | RESTful API Development Part 1 (Books & Product API) | Day-28/day28-restful-api-development | Verified (3 MockMvc Tests) |
| Day 29 | RESTful API Development Part 2 (JSON/XML, PATCH, Nested) | Day-29/day29-restful-api-development | Verified (3 MockMvc Tests) |

---

## Day 26–29 Overview: Spring Boot & RESTful Web Services

Builds from Spring Boot fundamentals into resource-oriented REST API design and implementation (consolidated in [docs/DAY-26-TO-29-LEARNING-GUIDE.md](./docs/DAY-26-TO-29-LEARNING-GUIDE.md)):

- **Day 26 (`auctionhub-service`):** Spring Boot `3.4.5` + Java 21 app demonstrating starters, `@ConfigurationProperties`, `@ConditionalOnClass` / `@ConditionalOnProperty` / `@ConditionalOnMissingBean`, `dev`/`prod`/`test` YAML profiles, Actuator (`/actuator/health`, `/actuator/info`), DevTools, and `--debug` auto-configuration reporting (`6/6` tests passing, `dev` & `prod` JARs verified).
- **Day 27 (`REST_API_DESIGN.md`):** Resource-oriented REST specification covering the School Library API, 12 anti-pattern critiques, safe/idempotent semantics, statelessness, HATEOAS, and the AuctionHub endpoint contract (implemented vs proposed).
- **Day 28 (`day28-restful-api-development`):** Layered in-memory Books API (`/api/v1/books`) and educational AuctionHub Product API (`/api/v1/products`) with DTO `record`s, Bean Validation, `201 Created` + `Location`, `204 No Content`, and Postman collection (`3/3` MockMvc tests passing).
- **Day 29 (`day29-restful-api-development`):** Extends Day 28 with JSON/XML content negotiation (`jackson-dataformat-xml`, `406`/`415`), null-safe `PATCH`, nested routes (`/api/v1/authors/{authorId}/books/{bookId}`, `/api/v1/categories/{categoryId}/products`), URI versioning, and Postman `pm.test` scripts (`3/3` MockMvc tests passing).

---

## Day 25 Overview: Spring Core Concepts (`NotificationLab` + Bean Plan)

Standalone Spring Core `6.2.6` (`AnnotationConfigApplicationContext`) lab demonstrating IoC, strict constructor injection (`@Primary` vs `@Qualifier`), `@Component` / `@Service` / `@Repository` / `@Configuration` / `@Bean`, Singleton vs Prototype scopes (`==` and `System.identityHashCode()`), and `@PostConstruct` / `@PreDestroy` lifecycle callbacks (`8/8` JUnit 5 tests passing), paired with [AUCTION-SPRING-BEAN-PLAN.md](./Day-25/day25-spring-core-concepts/AUCTION-SPRING-BEAN-PLAN.md).

---

## Day 23 Overview: AI Integration (Modern Java + SQL)

Critically reviews, tests, and corrects AI-generated **Java Stream pipelines** and **MySQL reporting queries** against a shared known-answer dataset (`6` auctions, `8` bids, `6` bidders, `3` sellers):

- **AI Validation Log (`AI-USAGE.md`):** Documents 3 Java Stream validations (fixing missing expired-auction timestamp filtering, external `.forEach` mutation, ascending top-5 sort, parallel `HashMap` race, and grouping by non-unique bidder name) and 3 SQL validations (`INNER JOIN` dropping zero-bid rows, missing `ONLY_FULL_GROUP_BY` columns, `1:N` auction-to-bid row multiplication, and `WHERE SUM(...)` vs `HAVING`).
- **Standalone Java Module (`java/`):** Compares `AiInitialStreamPipelines` vs `ValidatedStreamPipelines` (`Day23StreamApp`, 5 JUnit 5 tests passing).
- **Auction Project Integration (`Day-17` `AuctionReportService`):** Added pure `getActiveAuctionDisplaySummaries()` and `summarizeAuctionsByStatus()` (`EnumMap` + `BigDecimal`, 55/55 JUnit 5 tests passing).
- **SQL Test Suite (`sql/`):** Isolated `hcl_day23_ai_test` seed data, initial vs corrected queries, and manually computed expected answers (`expected-results.md`).

---

## Day 22 Overview: Database Transactions (MySQL / InnoDB)

A MySQL 8.0+ (`InnoDB`) practical module covering ACID properties, autocommit, savepoints, isolation levels, lost updates, row-level locks, and transactional bid placement:

- **Concepts & Concurrency Guides (`concepts/`):** Explains transactions, ACID, `START TRANSACTION`/`COMMIT`/`ROLLBACK`/`SAVEPOINT`, `@@autocommit`, all 4 isolation levels (`READ UNCOMMITTED`, `READ COMMITTED`, `REPEATABLE READ`, `SERIALIZABLE`), dirty/non-repeatable/phantom reads, and a two-session Lost Update vs `SELECT ... FOR UPDATE` walkthrough (`LOST-UPDATE-DEMO.md`).
- **Bank Transfer Lab (`hcl_day22_transactions`):** Repeatable `schema.sql` & `seed.sql` (4 accounts totaling `INR 92,000.00` + `transfer_logs`), plus `bank-transfer.sql` covering successful `COMMIT`, controlled failure `ROLLBACK`, and `SAVEPOINT` / `ROLLBACK TO SAVEPOINT`.
- **Online Auction Transaction (`auction-transactions.sql`):** Implements atomic FR4/FR6 bid placement with `SELECT ... FOR UPDATE` row locking and anti-sniping extension, plus controlled minimum-increment failure `ROLLBACK` in isolated `hcl_day22_auction_tx`.

---

## Day 21 Overview: Views, Indexing & Constraints (MySQL)

Applies constraints, B-tree composite indexes, reporting views, and referential delete rules directly to the Online Auction System MySQL schema (`hcl_day19_auction_test`):

- **Constraints & Negative Tests (`constraints.sql`):** Adds missing `uq_users_email`, `chk_auctions_current_bid`, `chk_settlements_ship_requires_paid`, and `chk_settlements_payout_balance` constraints, plus valid + intentionally invalid test cases (`PK`, `UNIQUE`, `NOT NULL`, `FK`, negative amounts, `CHECK`, `DEFAULT`).
- **Indexing & `EXPLAIN` (`indexes.sql`, `explain-before.sql`, `explain-after.sql`):** Adds two justified composite B-tree indexes — `idx_auctions_status_endtime (status, end_time)` and `idx_bids_auction_amount (auction_id, amount DESC)` — with leftmost-prefix explanations and before/after `EXPLAIN` queries.
- **Reporting & Security View (`views.sql`):** Creates read-only `auction_summary_view` using a pre-aggregated `bids` subquery while excluding passwords, emails, and private bidder/escrow data.
- **Cascade Delete Rules (`cascade-tests.sql`):** Isolated `hcl_day21_cascade_lab` scripts demonstrating `ON DELETE CASCADE`, `ON DELETE SET NULL`, and `ON DELETE RESTRICT` while leaving existing auction tables untouched.

---

## Day 20 Overview: Joins & Aggregations (MySQL)

A MySQL 8.0+ (`InnoDB`) practical module covering SQL `JOIN`s (`INNER`, `LEFT`, `RIGHT`, `FULL OUTER` emulation via `UNION`, and `SELF JOIN`), aggregation functions (`COUNT`, `SUM`, `AVG`, `MAX`, `MIN`), `GROUP BY`, `HAVING` vs `WHERE`, `COUNT(*)` vs `COUNT(column)`, 10 e-commerce reporting queries, and 5 Online Auction System business reports:

- **Concepts & Validation Guides:** Covers all five `JOIN` types, `UNION` vs `UNION ALL`, `GROUP BY`, `HAVING` vs `WHERE`, and duplicate-row prevention (`concepts/SQL-JOINS-AND-AGGREGATIONS.md`, `exercises/TEN-ECOMMERCE-REPORTS.md`).
- **E-Commerce Lab (`hcl_day20_ecommerce`):** 7 `InnoDB` tables (`customers`, `categories`, `suppliers`, `products`, `orders`, `order_items`, `employees`) seeded with 10 customers (2 with 0 orders), 5 categories, 8 suppliers (1 with 0 products), 20 products (1 with `NULL` supplier, 3 with 0 sales), 20 orders, 32 `order_items`, and 8 employees (2 top-level managers).
- **10 E-Commerce & 5 Auction Reports:** Implemented in `sql/joins.sql` and `sql/project-reports.sql` (read-only queries against verified Day 18/19 `hcl_day19_auction_test` tables using pre-aggregation to avoid row multiplication).

---

## Day 19 Overview: CRUD Operations (MySQL)

A MySQL 8.0+ (`InnoDB`) practical module covering DDL vs DML, exact monetary types (`DECIMAL`), CRUD operations, 12 filtering/sorting/JOIN exercises, safe transactions, and isolated Online Auction System CRUD SQL scripts:

- **Concepts & SQL Safety:** Covers `CREATE`, `INSERT`, `SELECT`, `UPDATE`, `DELETE`, DDL vs DML vs DQL, `INT`/`VARCHAR`/`DECIMAL`/`DATE`/`DATETIME`/`BOOLEAN`, `WHERE` safety rules, and `START TRANSACTION`/`COMMIT`/`ROLLBACK` (`CRUD-AND-SQL-CONCEPTS.md`).
- **Employees & Departments Lab (`hcl_day19_crud`):** Repeatable `schema.sql` with `InnoDB`, PK/FK/UNIQUE/CHECK/DEFAULT constraints, and `seed.sql` inserting 6 departments (`101`–`106`) and 32 realistic employees (`1001`–`1032`, including 5 `NULL` phone numbers).
- **12 Numbered Exercises & Transactions (`queries.sql` / `CRUD-EXERCISES.md`):** Practice `INSERT`, `UPDATE`, `DELETE`, `WHERE`, `IN`, `BETWEEN`, `LIKE` (`A%`, `%n`, `%ar%`), `IS NULL`, `ORDER BY`, `LIMIT 5`, `INNER JOIN`, `AND`/`OR`/`NOT`, plus `COMMIT` and `ROLLBACK` demonstrations.
- **Online Auction System CRUD (`auction-crud-examples.sql`):** Maps FR1–FR8 operations onto verified entities (`users`, `admins`, `sellers`, `bidders`, `auctions`, `bids`, `proxy_bids`, `settlements`) inside an isolated test database (`hcl_day19_auction_test`).

---

## Day 18 Overview: Relational Database Concepts & Normalization

A database design and SQL modeling module covering relational fundamentals, normalization from `0NF` to `3NF`, and ER modeling for the Online Auction System:

- **Relational Concepts & RDBMS vs NoSQL:** Tables, candidate/primary/foreign keys, referential integrity (`ON DELETE RESTRICT`), `1:1` / `1:N` / `M:N` cardinalities, junction tables, and ACID vs BASE trade-offs (`RELATIONAL-DATABASE-CONCEPTS.md`).
- **College Registration Normalization Workshop (`0NF → 3NF`):** Decomposed the flat `college_registrations` dataset (`Student, Courses, Faculty, Fees`) into 4 normalized 3NF tables (`students`, `faculty`, `courses`, `registrations`), eliminating repeating groups, partial dependencies, transitive dependencies, and insertion/update/deletion anomalies.
- **PostgreSQL SQL Scripts:** Constraint-enforced DDL, parent-first sample data inserts, single-table queries, and `1:N` / `M:N` `JOIN` queries in `sql/01`–`04_*.sql`.
- **Mermaid ER Diagrams:** Matching `college-registration-er-diagram.md` and `auction-system-er-diagram.md` derived strictly from the verified Java entities (`User`, `Admin`, `Seller`, `Bidder`, `Auction`, `Bid`, `PROXY_BID`, `Settlement`).

---

## Day 17 Overview: Java 9–21 Features + Immutable Collections & Modern APIs

A Core Java module applying standard Java 21 features in a standalone **Shape & Invoice Lab** (`ModernJavaLab`) and across the Online Auction System:

- **Records & Compact Constructors:** `Circle`, `Rectangle`, `Triangle`, `Invoice`, plus auction DTOs `AuctionCloseResult` and `BidResult` converted to immutable `record`s with validation and delegating getters.
- **Sealed Interfaces & Pattern Matching:** `sealed interface Shape permits Circle, Rectangle, Triangle`, pattern matching for `instanceof`, and exhaustive Java 21 pattern-matching `switch` for area calculations.
- **Switch Expressions & Text Blocks:** `InvoiceStatus` switch expression, `ListingStatus.getLifecycleGuidance()`, and Text Block templates for invoice emails and `AuctionAsyncService` notifications.
- **Immutable Collections, `var` & Modern String APIs:** `List.of()`, `Set.of()`, `Map.of()` (`AuctionManager.SUPPORTED_CATEGORIES`, `AuctionAsyncService.STATUS_BADGES`), `isBlank()`, `strip()`, `lines()`, and `repeat()`.
- **Automated Testing:** 54 automated JUnit 5 tests passing (`ModernJavaLabTest` + carried-forward auction tests).

---

## Day 16 Overview: Concurrency Essentials

A Core Java module exploring multithreading and asynchronous pipelines via `ConcurrencyConceptsDemo`, `PriceAggregator`, and `AuctionAsyncService`:

- **Concurrency Fundamentals:** Direct `Thread` vs `ExecutorService` thread pools, `Runnable` vs `Callable<V>`, blocking `Future.get()`, and `CompletableFuture` (`supplyAsync`, `thenApply`, `thenCombine`, `allOf`, `exceptionally`).
- **Price Aggregator Lab:** Compares 3 simulated supplier APIs (~1.1s–1.4s each): Sequential (`3,704.11 ms`) vs `ExecutorService + Callable` (`1,408.29 ms`) vs `CompletableFuture` (`1,412.12 ms`), plus graceful failure recovery via `exceptionally()`.
- **Online Auction Integration:** `AuctionAsyncService` prepares concurrent read-only auction briefings and bulk notifications without altering bidding, reserve, proxy, or anti-sniping rules.
- **Automated Testing:** 48 automated JUnit 5 tests passing (`PriceAggregatorTest`, `AuctionAsyncServiceTest`, and auction tests).

---

## Day 15 Overview: Optional & Date/Time (Core Java)

A Core Java module eliminating null-returning lookups and standardizing `java.time` across the Online Auction System:

- **Optional Refactoring:** Refactored 11 single-record lookups (`BidRepository.findHighestBid`, `AuctionManager.findById`/`peekNextPending`, `AuctionService.findById`, `AuthService.findById`/`findBidderById`/`findSellerById`/`findByUsername`/`login`, `BiddingService.findAuctionById`/`getAuction`) to return `Optional<T>`, paired with `AuctionNotFoundException`, `BidderNotFoundException`, and `SellerNotFoundException`.
- **`SubscriptionCalculator` (`java.time`):** Expiry calculation (`LocalDate` + `Period`), days remaining (`ChronoUnit.DAYS` + injectable `Clock`), grace period, `Period` vs `Duration`, `DateTimeFormatter`, and `Asia/Kolkata` (IST) ↔ `UTC` `ZonedDateTime`/`Instant` conversions.
- **Auction Date/Time Validation:** Validated `endTime.isAfter(startTime)` on `Auction`, added `isActiveAt`, `getRemainingDuration`, and `Clock` injection in `AuctionManager` and `BiddingService`.
- **Automated Testing:** 40 automated JUnit 5 tests passing (`OptionalAndDateTimeTest`, `SubscriptionCalculatorTest`, and auction tests).

---

## Day 14 Overview: Streams API

A Core Java application applying the **Java Streams API** to a 1,000-order `SalesAnalytics` dataset and refactoring Online Auction System queries and reports with pure, side-effect-free stream pipelines and Collectors.

- **Stream Creation & Operations:** Demonstrated `collection.stream()`, `Stream.of()`, `Arrays.stream()`, `Stream.generate()`, `Stream.iterate()`, intermediate (`filter`, `map`, `flatMap`, `sorted`, `distinct`, `limit`), and terminal (`collect`, `reduce`, `count`, `anyMatch`) operations.
- **Collectors API:** Applied `groupingBy()`, `partitioningBy()`, `toMap()` (with duplicate-key merge function), `joining()`, `summarizingDouble()`, `summingDouble()`, and `averagingDouble()`.
- **Sales Analytics (1,000 Orders):** Computed category revenue, top-3 spending customers, delivered/non-delivered partitioning, average basket size, comma-joined product names, and revenue statistics.
- **Stream Laziness & Parallel Benchmark:** Verified lazy evaluation and single-use consumption (`IllegalStateException` on reuse), and benchmarked sequential vs. parallel streams (`376.40 ms` vs `126.48 ms` on 400,000 CPU-bound elements with identical results).
- **Auction System Reports:** Refactored `InMemoryBidRepository`, `AuctionManager`, `AuthService`, `BiddingService`, and `AuctionFulfillmentService` to Streams and built `AuctionReportService` for active/approved listings, bid counts, category/status grouping, bidder activity, and seller summaries.
- **Automated Testing:** 35 automated JUnit 5 tests covering `SalesAnalytics`, `AuctionReportService`, and existing auction services.

---

## Day 13 Overview: Functional Programming

A Core Java application exploring **Functional Programming** in Java 21 via a standalone `FilterEngine` and direct improvements to the Online Auction System.

- **Lambda Expressions & Variable Capture:** Zero-, single-, and multi-parameter lambdas, void vs. return bodies, effectively final variable capture, and replacing anonymous inner classes.
- **Built-in Functional Interfaces & Composition:** `Predicate<T>`, `Function<T, R>`, `Consumer<T>`, and `Supplier<T>`, plus `Predicate` composition (`and()`, `or()`, `negate()`) and `Function` composition (`andThen()`, `compose()`).
- **All 4 Method Reference Types:** Static (`FilterEngine::formatProductLine`), bound instance (`inrFormatter::format`), arbitrary object instance (`Product::getName`, `Auction::isApproved`), and constructor references (`Product::new`, `AuctionItem::new`, `User::new`).
- **Custom `@FunctionalInterface` (`BidValidator`):** Single abstract method contract with `default` `.and()` composition and `static` rule factory.
- **Auction System Improvements:** Converted `BidValidationStrategy` to `@FunctionalInterface`, replaced `AuthService` role-creation switch with an `EnumMap` lambda factory, and added `Predicate`/`Function`/`Consumer`/`Supplier` hooks across `AuctionManager`, `AuctionService`, `BiddingService`, and `AuctionFulfillmentService`.
- **Automated Testing:** 28 automated JUnit 5 tests covering `FilterEngine` and functional auction system integrations.

---

## Day 11 Overview: AI Integration (Core Java) & FR7–FR8

A Core Java application exploring AI-assisted software engineering, critical code review of AI-generated Java solutions, prompt engineering comparison, and the realization of Functional Requirements FR7 (Auction Closing & Winner Declaration) and FR8 (Settlement & Shipment) for the Online Auction System.

- **Student POJO Prompt Comparison:** Contrasted vague vs specific prompts, establishing why explicit constraints (encapsulation, validation, equals/hashCode contract, defensive copies) are required for enterprise code.
- **StudentService Critical Code Review:** Uncovered and repaired 6 genuine architectural weaknesses (defensive copying via `Collections.unmodifiableList`, `LinkedHashMap` duplicate ID handling, O(1) indexed lookups, Optional query returns, and boundary validations).
- **Specialized Repository Architecture:** Extended Day 9's generic `CrudRepository<T, ID>` and `InMemoryRepository<T, ID>` into `BidRepository` and `InMemoryBidRepository` without rewriting storage logic.
- **FR7 — Auction Closing & Winner Declaration:** Evaluated closing deadlines and reserve prices, declaring winners with `SOLD` status or marking auctions `UNSOLD` when reserve is not met.
- **FR8 — Settlement & Shipment:** End-to-end escrow workflow deducting 5% platform fee, enforcing payment before shipment, capturing courier tracking, and releasing net payout to the seller.
- **Automated Testing:** 16 automated JUnit 5 tests covering Student POJO & StudentService, BidRepository queries, and FR7/FR8 closing and settlement workflows.

---

## Day 10 Overview: Memory Management & Profiling

A Core Java application exploring JVM memory architecture, garbage collection mechanics, and memory leak mitigation within the Online Auction System.

- **Stack vs Heap & StackOverflowError:** Measured recursive call depth across `-Xss256k` (1,541 frames) and `-Xss1m` (13,959 frames) demonstrating thread stack exhaustion.
- **OutOfMemoryError & Heap Retention:** Reproduced heap exhaustion under `-Xmx64m` (stopped at 31 MB retained) showing how retained references act as GC roots.
- **String += vs StringBuilder:** Nanosecond benchmarking showing `StringBuilder` running ~34.8x faster with zero GC pressure compared to quadratic array copies from immutable string concatenation.
- **Garbage Collection Logging (-Xlog:gc):** Analyzed HotSpot G1 logs during Young GC sweeps and `System.gc()` Full GC pauses, tracing generational transitions and object reachability.
- **Boxed Integer Cache:** Verified JLS §5.1.7 caching behavior for [-128, 127] demonstrating why `==` fails for 1000 while `.equals()` maintains value equality.
- **Project Memory Review & Stack/Heap Diagram:** Fixed unbounded memory growth in `AuditService` using bounded capacity (FIFO eviction), added proxy limit cleanup in `BiddingService`, and drew a complete Mermaid stack/heap diagram for `BiddingService.placeBid()`.
- **Automated Testing:** 13 automated JUnit 5 tests covering memory lab behaviors, bounded memory policies, and auction bidding flows.

---

## Day 09 Overview: Generics + AutoCloseable

A Core Java application exploring generic abstractions, resource lifecycle management, and generic data persistence for the Online Auction System.

- **Generic Toolkit:** Implemented `Pair<K, V>` and `Box<T extends Number>` enforcing compile-time numeric type boundaries.
- **Bounded Methods & Wildcards:** Generic `max()` with `<T extends Comparable<T>>`, upper-bounded `List<? extends Number>` reading, and lower-bounded `Collection<? super Integer>` writing demonstrating the **PECS** rule (Producer Extends, Consumer Super).
- **try-with-resources & AutoCloseable:** Robust reading of `products.csv` using try-with-resources alongside a custom `ResourceTracker` verifying LIFO closing order and resilient malformed CSV row handling.
- **Generic CRUD Repository:** Developed `CrudRepository<T, ID>` interface and `InMemoryRepository<T, ID>` backed by `LinkedHashMap` with upsert duplicate semantics and type-safe `Function<T, ID> idExtractor`, reused across `User`, `Auction`, and `Bid` entities.
- **Automated Testing:** 16 automated JUnit 5 tests covering all generic components, bounded operations, CSV parsing, and repository behaviors.

---

## Day 08 Overview: Collections Framework — Part 2

A Core Java application based on the Online Auction System implementing functional requirements FR4–FR6, demonstrating Map architectures, sorting contracts, and reproducible equals/hashCode integrity.

- **Map Showcase:** `HashMap` (O(1) lookup), `LinkedHashMap` (insertion order), and `TreeMap` (sorted key order), along with Map APIs and department frequency aggregation using `Map.merge()`.
- **Comparable & Comparator:** Natural sorting via `Comparable<Employee>` on ID, custom salary-descending `Comparator`, chained tie-breaking by name ascending, and a safe top-five salary report.
- **equals() & hashCode() Contract:** Deterministic demonstration of the missing-`hashCode()` bug in `HashSet` and `HashMap` alongside verified fix with contract compliance.
- **FR4 — Bidding Validation:** Comprehensive validation ensuring bids meet minimum increment (`currentHighestBid + 500`), obey starting price rules, and respect auction timing boundaries.
- **FR5 — Proxy/Auto-Bidding:** Dynamic auto-bidding engine maintaining maximum limits in nested Maps and automatically countering competitors up to each bidder's limit.
- **FR6 — Anti-Sniping:** Automatic 5-minute auction deadline extension when bids arrive within the final 2 minutes.
- **Automated Testing:** 14 automated JUnit 5 tests verifying all Map operations, sorting logic, contract integrity, and FR4–FR6 bidding workflows.

---

## Day 07 Overview: Collections Framework — Part 1

A Core Java application extending the Online Auction System to implement functional requirements FR1–FR3 using the Java Collections Framework, demonstrating core collection behaviors, a standalone library waitlist model, and empirical performance analysis.

- **FR1 — User Authentication:** `ArrayList<User>` master registry paired with `HashSet<String>` for instant $\mathcal{O}(1)$ duplicate username prevention. Passwords remain confidential and are never printed.
- **FR2 — Auction Listing Creation:** `ArrayList<Auction>` master catalogue supporting seller listing creation with price validation, default `PENDING` moderation state, and rich status tracking.
- **FR3 — Admin Moderation:** `ArrayDeque<Auction>` FIFO queue for pending moderation, status transitions (`APPROVED` / `REJECTED`), and prevention of duplicate moderation.
- **Collections Framework Showcase:** Focused demos of `ArrayList` vs `LinkedList`, `HashSet` vs `LinkedHashSet` vs `TreeSet`, `ArrayDeque` vs `PriorityQueue`, and safe iteration patterns (`Iterator.remove()`, `ListIterator`).
- **ConcurrentModificationException:** Isolated demonstration showing how fail-fast iterators detect structural changes during iteration, accompanied by the safe `Iterator.remove()` solution.
- **Library Waitlist Exercise:** Separate domain exercise modeling book catalogue (`ArrayList`), request deduplication (`LinkedHashSet`), FIFO borrower waitlist (`ArrayDeque`), faculty-first queue (`PriorityQueue`), and overdue purging (`Iterator.remove()`).
- **ArrayList vs. LinkedList Benchmark:** Real nanosecond benchmarking using `System.nanoTime()` measuring head insertion and indexed `get(i)` lookups.
- **Comprehensive Testing:** 54 automated JUnit 5 tests covering FR1–FR3 and legacy domain features.

---

## Day 06 Overview: Exception Handling + AI-Assisted Debugging

A Core Java application based on the Online Auction System domain demonstrating checked and unchecked custom exception handling, multi-catch, exception chaining, audit logging via `finally`, and AI-assisted debugging practices.

- **Custom Exceptions:** Checked `InsufficientStockException` and unchecked `InvalidQuantityException` and `InvalidBidException`.
- **OrderProcessor Service:** Manages in-memory inventory with atomic updates and error recovery.
- **Exception Chaining:** `OrderProcessingException` wraps lower-level exceptions preserving original causes accessible via `getCause()`.
- **Auditing with `finally`:** `AuditService` logs every operation attempt unconditionally in `finally` blocks.
- **Graceful Error Recovery:** Console menu recovers from input parsing errors (`NumberFormatException`) and domain rule rejections without crashing.
- **Comprehensive Testing:** 45 automated JUnit 5 tests covering all edge cases and legacy OOP behaviors.
- **AI-Assisted Debugging:** Root-cause analysis, reproduction, and verification for application-level checked exceptions and runtime input errors.

---

## Day 05 Overview: Inheritance & Polymorphism + Git Branching & Merging

A Core Java application based on the Online Auction System domain demonstrating advanced OOP concepts (abstract classes, interfaces, method overriding/overloading, runtime polymorphism, and Strategy Pattern) alongside professional Git branching, merging, conflict resolution, and rebasing.

- **Abstract Base Entity:** `BaseEntity` providing `id`, `createdAt`, `updatedAt`, `markUpdated()`, and abstract `getSummary()`.
- **Inheritance Hierarchy:** `BaseEntity` extended by `User` (subclassed by `Bidder` and `Seller`) and `AuctionItem`.
- **Polymorphic Role Hierarchy:** `AuctionRole` enum implementing Spring Security-compatible authorities with role-specific permissions and descriptions.
- **Strategy Pattern (Dynamic Polymorphism):** `BidValidationStrategy` interface with `StandardBidValidationStrategy` (₹500 min increment + budget check) and `PremiumBidValidationStrategy` (5% increment + floor + verified bidder check).
- **Payment Hierarchy Learning Exercise:** Abstract `Payment` class (`pay()`, `pay(note)`, `printReceipt()`), `Refundable` interface, and concrete classes `CardPayment`, `UpiPayment`, and `CashPayment`.
- **Git Branching & Merging Practice:** Feature branch workflow (`feature/day-5-inheritance-polymorphism`), fast-forward vs three-way merges, simulated merge conflict resolution (`practice/conflict-branch-a` & `b`), and interactive rebase demonstration (`practice/rebase-demo`).
- **Comprehensive Testing:** 36 automated JUnit 5 tests covering all hierarchies, validations, and edge cases.

---

A Core Java console application based on the Online Auction System domain demonstrating Object-Oriented Programming (OOP) concepts and IDE debugging techniques.

- **Classes & Inheritance:** `User` base class with specialized `Seller` and `Bidder` subclasses demonstrating `extends` and `super()`.
- **Constructors & Chaining:** Multiple overloaded constructors in `Auction` chained using `this(...)`.
- **Static vs Instance Members:** `private static int auctionCount` counter incremented upon object creation and accessed via `Auction.getAuctionCount()`.
- **Encapsulation:** Private entity fields protected by validated getters and setters.
- **equals() & hashCode():** Overridden in `Bid` comparing unique `bidId` values.
- **Service Layer & Packages:** Clean separation across `com.auction.model`, `com.auction.service`, and `com.auction.app`.
- **IDE Debugging:** Planted logic bug in bid increment validation diagnosed using breakpoints, conditional breakpoints (`newBid < currentBid`), watch variables, call stack, logpoint, and hot code replace.

---

## Day 03 Overview: Control Flow + Maven

A Java console application based on the Online Auction System project. This task is mainly used to practice Java control flow and Maven.

- **Control Flow:** Used `if`, `if/else`, `else-if`, `switch`, `while`, `do-while`, traditional `for`, and `enhanced for` loops.
- **Break and Continue:** Used `break` for a 3-attempt PIN login check, and `continue` to skip invalid/rejected auction records during audits.
- **Labelled Break:** Used `break searchAuction;` to exit an outer loop directly while searching for a bidder inside nested loops.
- **Input Validation:** Safe scanner methods that handle invalid menu options, negative numbers, empty input, and text (such as `abc`) without crashing.
- **Auction Menu:** Interactive console menu with options corresponding to the 8 functional requirements.
- **Maven:** Standard Maven project layout, Java 21 POM configuration, build lifecycle phases (`validate`, `compile`, `test`, `package`), automated JUnit 5 tests, and `dev`/`prod` profiles.

---

## Day 02 Overview: Language Fundamentals + Git

A Core Java console application used to practice basic Java language concepts using the Online Auction System domain.

- **Primitive Data Types:** Demonstration of Java primitive types (`byte`, `short`, `int`, `long`, `float`, `double`, `char`, `boolean`) with auction examples.
- **Arrays:** 1-D arrays for daily bid totals and 2-D arrays for multi-auction bid matrices.
- **Constants:** Auction business rules stored using `public static final` constants in `AuctionConstants.java`.
- **Operators:** Arithmetic, relational, logical, assignment, and ternary operators.
- **Type Casting:** Widening (implicit) and narrowing (explicit) type conversions.
- **Overflow:** Demonstration of integer overflow and resolving it using `long`.
- **Floating-Point Precision:** Limitations of `double` precision and safe comparisons.
- **Git:** Repository setup, `.gitignore`, and Git commit workflow.

---

## Day 01 Overview: Java Platform Basics + Agile/Scrum

Java platform inspection program and Agile documentation for the Online Auction System.

- **PlatformInfo.java:** Program printing `java.version`, `os.name`, available processors, max heap, used heap, and free heap memory.
- **Compilation & Execution:** Compiling and running with standard `javac` and `java` commands.
- **Bytecode & Class Loading:** Inspecting bytecode using `javap -c` and class loading using `java -verbose:class`.
- **JVM Architecture:** Notes on JDK, JRE, JVM, ClassLoader, memory areas, and garbage collection.
- **Agile Documentation:** 8 functional requirements converted into user stories with story points, acceptance criteria, and a Definition of Done.

---

## Repository Structure

```text
Day-01/
└── day1-java-platform-info/

Day-02/
└── day2-language-fundamentals/

Day-03/
└── day3-control-flow/

Day-04/
└── day4-oop-concepts/
    ├── pom.xml
    ├── README.md
    ├── src/
    │   └── main/java/com/auction/
    │       ├── model/
    │       ├── service/
    │       └── app/
    └── docs/
        ├── OOP_NOTES.md
        └── DEBUGGING_NOTES.md

Day-05/
└── day5-inheritance-polymorphism/
    ├── pom.xml
    ├── README.md
    ├── src/
    │   ├── main/java/com/auction/
    │   │   ├── app/
    │   │   ├── learning/payment/
    │   │   ├── model/
    │   │   ├── service/
    │   │   └── strategy/
    │   └── test/java/com/auction/
    └── docs/
        └── CONFLICT_PRACTICE.md

Day-06/
└── day6-exception-handling/
    ├── pom.xml
    ├── README.md
    ├── src/
    │   ├── main/java/com/auction/
    │   │   ├── app/
    │   │   ├── exception/
    │   │   ├── learning/payment/
    │   │   ├── model/
    │   │   ├── service/
    │   │   └── strategy/
    │   └── test/java/com/auction/
    └── docs/
        ├── EXCEPTION_HANDLING_NOTES.md
        └── AI_DEBUGGING_NOTES.md

Day-07/
└── day7-collections-framework/
    ├── pom.xml
    ├── README.md
    ├── src/
    │   ├── main/java/com/auction/
    │   │   ├── app/
    │   │   ├── demo/
    │   │   ├── exception/
    │   │   ├── learning/payment/
    │   │   ├── model/
    │   │   ├── service/
    │   │   └── strategy/
    │   └── test/java/com/auction/
    └── docs/
        ├── COLLECTIONS_NOTES.md
        ├── COLLECTION_TIMING.md
        └── FR1_FR3_IMPLEMENTATION.md

Day-08/
└── day8-collections-framework/

Day-09/
└── day9-generics/

Day-10/
└── day10-memory-management/

Day-11/
└── day11-ai-integration-core-java/

Day-13/
└── day13-functional-programming/

Day-14/
└── day14-streams-api/

Day-15/
└── day15-optional-datetime/

Day-16/
└── day16-concurrency-essentials/

Day-17/
└── day17-java-9-21-features/

Day-18/
└── day18-relational-database-concepts/

Day-19/
└── day19-crud-operations/

Day-20/
└── day20-joins-aggregations/

Day-21/
└── day21-views-indexing-constraints/

Day-22/
└── day22-transactions/

Day-23/
└── day23-ai-integration-modern-java-sql/

.gitignore
README.md
```

---

## How to Run

### Day 01
```bash
cd Day-01/day1-java-platform-info
javac PlatformInfo.java
java PlatformInfo
```

### Day 02
```bash
cd Day-02/day2-language-fundamentals
mvn compile
mvn exec:java
```

### Day 03
```bash
cd Day-03/day3-control-flow

# Build and package
mvn clean package

# Run console app
java -jar target/day3-control-flow-1.0-SNAPSHOT.jar

# Or run via Maven
mvn exec:java

# Run with profiles
mvn clean package -Pdev
mvn clean package -Pprod
```

### Day 04
```bash
cd Day-04/day4-oop-concepts

# Build and package
mvn clean package

# Run console app
java -jar target/day4-oop-concepts-1.0-SNAPSHOT.jar
```

### Day 05
```bash
cd Day-05/day5-inheritance-polymorphism

# Run all 36 JUnit 5 tests
mvn clean test

# Build and package
mvn clean package

# Run the console demo application
mvn exec:java
```

### Day 06
```bash
cd Day-06/day6-exception-handling

# Run all 45 JUnit 5 tests
mvn clean test

# Build and package
mvn clean package

# Run automated demo
java -jar target/day6-exception-handling-1.0-SNAPSHOT.jar --demo

# Run interactive console app
java -jar target/day6-exception-handling-1.0-SNAPSHOT.jar
```

### Day 07
```bash
cd Day-07/day7-collections-framework

# Run all 54 JUnit 5 tests
mvn test

# Build and package executable JAR
mvn package -DskipTests

# Run automated showcase (all demos & benchmark)
java -jar target/day7-collections-framework-1.0-SNAPSHOT.jar --demo

# Run interactive console application
java -jar target/day7-collections-framework-1.0-SNAPSHOT.jar

# Run ArrayList vs LinkedList timing benchmark standalone
java -cp target/day7-collections-framework-1.0-SNAPSHOT.jar com.auction.demo.ListPerformanceBenchmark
```

### Day 13
```bash
cd Day-13/day13-functional-programming

# Run all 28 JUnit 5 tests
mvn clean test

# Build and package executable JAR
mvn package

# Run standalone FilterEngine practice program
java -cp target/classes com.auction.functional.FilterEngine

# Run full Day 13 application
java -jar target/day13-functional-programming-1.0-SNAPSHOT.jar
```

### Day 14
```bash
cd Day-14/day14-streams-api

# Run all 35 JUnit 5 tests
mvn clean test

# Build and package executable JAR
mvn package

# Run standalone SalesAnalytics practice program
java -cp target/classes com.auction.streams.SalesAnalytics

# Run full Day 14 application (SalesAnalytics + Auction Reports)
java -jar target/day14-streams-api-1.0-SNAPSHOT.jar
```

### Day 15
```bash
cd Day-15/day15-optional-datetime

# Run all 40 JUnit 5 tests
mvn clean test

# Build executable JAR
mvn package

# Run Day 15 application
java -jar target/day15-optional-datetime-1.0-SNAPSHOT.jar
```

### Day 16
```bash
cd Day-16/day16-concurrency-essentials

# Run all 48 JUnit 5 tests
mvn clean test

# Build executable JAR
mvn package

# Run Day 16 application (Concepts Demo + PriceAggregator + AuctionAsyncService)
java -jar target/day16-concurrency-essentials-1.0-SNAPSHOT.jar
```

### Day 17
```bash
cd Day-17/day17-java-9-21-features

# Run all 54 JUnit 5 tests
mvn clean test

# Build executable JAR
mvn package

# Run Day 17 application (ModernJavaLab + Auction Refactoring Demo)
java -jar target/day17-java-9-21-features-1.0-SNAPSHOT.jar
```

### Day 18
```bash
cd Day-18/day18-relational-database-concepts

# Execute SQL scripts sequentially in PostgreSQL 16+
psql -U postgres -d college_db -f sql/01_create_tables.sql
psql -U postgres -d college_db -f sql/02_insert_sample_data.sql
psql -U postgres -d college_db -f sql/03_select_queries.sql
psql -U postgres -d college_db -f sql/04_relationship_queries.sql
```

### Day 19
```bash
cd Day-19/day19-crud-operations/sql

# Execute scripts sequentially in MySQL 8.0+ (InnoDB)
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -u root -p < queries.sql
mysql -u root -p < auction-crud-examples.sql
```

### Day 20
```bash
cd Day-20/day20-joins-aggregations/sql

# Execute e-commerce lab and 10 reporting questions
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -u root -p -t < joins.sql

# Execute Online Auction System prerequisite and 5 business reports
mysql -u root -p < ../../Day-19/day19-crud-operations/sql/auction-crud-examples.sql
mysql -u root -p -t < project-reports.sql
```

### Day 21
```bash
# Ensure hcl_day19_auction_test prerequisite exists, then run Day 21 scripts in order
mysql -u root -p < Day-19/day19-crud-operations/sql/auction-crud-examples.sql

cd Day-21/day21-views-indexing-constraints
mysql -u root -p -f < constraints.sql
mysql -u root -p -t < explain-before.sql
mysql -u root -p < indexes.sql
mysql -u root -p -t < explain-after.sql
mysql -u root -p -f -t < views.sql
mysql -u root -p -f -t < cascade-tests.sql
```

### Day 22
```bash
cd Day-22/day22-transactions/sql

# Execute Bank Transfer Transaction Lab
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -u root -p -t < bank-transfer.sql

# Execute Isolated Online Auction System Transaction Lab
mysql -u root -p -t < auction-transactions.sql
```

### Day 23
```bash
# Run Day 23 standalone Java Stream validation tests & demo
cd Day-23/day23-ai-integration-modern-java-sql/java
mvn clean test
java -cp target/classes com.auction.ai.Day23StreamApp

# Run integrated Online Auction project tests (Day 17 AuctionReportService)
cd ../../../Day-17/day17-java-9-21-features
mvn test

# Run Day 23 deterministic SQL test dataset & corrected reports in MySQL 8.0+
cd ../../Day-23/day23-ai-integration-modern-java-sql/sql
mysql -u root -p < test-data.sql
mysql -u root -p -t < corrected-queries.sql
```
