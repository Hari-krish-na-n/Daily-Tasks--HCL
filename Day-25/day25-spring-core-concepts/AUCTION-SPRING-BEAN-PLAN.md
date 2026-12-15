# Online Auction System — Spring Bean Architecture Plan

This document plans how the existing **HCL Online Auction System** (`Day-17/day17-java-9-21-features`, package `com.auction.*`) can be wired using **Spring Core IoC and Constructor Injection** without modifying or breaking existing daily modules yet.

Classes that already exist in `Day-17` are marked **Implemented**; classes that would be introduced during a Spring migration are explicitly marked **Planned**.

---

## 1. Spring Bean Inventory Table

| Bean / Class | Status | Category | Responsibility | Suggested Annotation / Registration | Dependencies | Injection Method |
|---|---|---|---|---|---|---|
| `AuthService` | Implemented | Service | User registration, login, and role-based user management (`Admin`, `Seller`, `Bidder`) | `@Service` | `UserRepository` (**Planned**; currently manages in-memory `List<User>` & `Set<String>`) | Constructor |
| `AuctionService` | Implemented | Service | Validates bids with active strategy, records audit logs, and triggers notifications | `@Service` | `BidValidationStrategy`, `AuditService`, `NotificationSender` (**Planned**; currently `Consumer<String> notifier`) | Constructor |
| `BiddingService` *(maps to BidService)* | Implemented | Service | Manages live bidding state, bid validation, and auction timing | `@Service` | `BidRepository`, `AuctionRepository` (**Planned**), `Clock` (`@Bean`) | Constructor |
| `AuctionManager` | Implemented | Service | Manages auction lifecycle listings and approval states | `@Service` | `Clock` (`@Bean`), `AuctionRepository` (**Planned**) | Constructor |
| `AuctionFulfillmentService` | Implemented | Service | Closes auctions, validates reserve price, declares winners, manages settlement & shipment | `@Service` | `CrudRepository<Auction, Integer>`, `BidRepository` | Constructor |
| `AuctionReportService` | Implemented | Service | Read-only Java Streams analytics for bidder activity and seller summaries | `@Service` | *(Stateless / accepts collections; optionally repositories in future)* | Constructor |
| `AuctionAsyncService` | Implemented | Service | Concurrent `CompletableFuture` briefing report assembly for auctions | `@Service` | `AuctionManager`, `BidRepository`, `SubscriptionCalculator` | Constructor |
| `AuditService` | Implemented | Service | Records structured operation audit trails (`AuditRecord`) | `@Service` | *(None)* | Constructor |
| `OrderProcessor` | Implemented | Service | Inventory stock tracking and order fulfillment with exception chaining | `@Service` | `AuditService` | Constructor |
| `SubscriptionCalculator` | Implemented | Service | Seller subscription date/expiry calculations via `java.time.Clock` | `@Service` | `Clock` (`@Bean`) | Constructor |
| `NotificationService` | **Planned** *(prototyped in NotificationLab)* | Service | Sends auction alerts (outbid, closing soon, won) via active channel & logs history | `@Service` | `NotificationSender`, `NotificationLogRepository` (**Planned**) | Constructor |
| `InMemoryBidRepository` (`BidRepository`) | Implemented | Repository | Stores and queries `Bid` entities (`findHighestBid`, etc.) | `@Repository` | *(None; extends `InMemoryRepository<Bid, Integer>`)* | Constructor |
| `InMemoryRepository<T, ID>` (`CrudRepository`) | Implemented | Repository | Generic in-memory CRUD store backed by `LinkedHashMap` | Generic Base / `@Bean` for specific entities | `Function<T, ID> idExtractor` | Constructor (via `@Bean`) |
| `AuctionRepository` | **Planned** | Repository | Dedicated data access for `Auction` entities (currently instantiated as `InMemoryRepository<Auction, Integer>`) | `@Repository` (or `@Bean` specialization) | Storage / JDBC `DataSource` (**Planned**) | Constructor |
| `UserRepository` | **Planned** | Repository | Persistence for `User`, `Admin`, `Seller`, and `Bidder` accounts | `@Repository` | Storage / JDBC `DataSource` (**Planned**) | Constructor |
| `StandardBidValidationStrategy` | Implemented | Strategy | Default bid validation (active check, `INR 500` minimum increment, bidder budget check) | `@Component("standardBidStrategy")` + `@Primary` | *(None)* | Constructor |
| `PremiumBidValidationStrategy` | Implemented | Strategy | High-value auction validation (5% increment, reserve floor, verified bidder check) | `@Component("premiumBidStrategy")` | `double reservePriceFloor` (via `@Bean` or `@Value`) | Constructor |
| `EmailNotificationSender` | **Planned** *(prototyped in NotificationLab)* | Notification Impl | Sends auction notifications over email (`NotificationSender`) | `@Component("emailSender")` + `@Primary` | Mail configuration (**Planned**) | Constructor |
| `SmsNotificationSender` | **Planned** *(prototyped in NotificationLab)* | Notification Impl | Sends urgent auction alerts via SMS (`NotificationSender`) | `@Component("smsSender")` | SMS gateway client (**Planned**) | Constructor |
| `AuctionAppConfig` | **Planned** | Configuration | Central Java `@Configuration` + `@ComponentScan("com.auction")` + third-party/value `@Bean` definitions (`Clock`, typed repositories, strategy floors) | `@Configuration` | *(None)* | `@Bean` factory methods |

---

## 2. Grouping by Bean Role & Rationale

### A. Service Beans (`@Service`)
- **Classes:** `AuthService`, `AuctionService`, `BiddingService`, `AuctionManager`, `AuctionFulfillmentService`, `AuctionReportService`, `AuctionAsyncService`, `AuditService`, `OrderProcessor`, `SubscriptionCalculator`, and **Planned** `NotificationService`.
- **Why Spring-managed:** Services coordinate domain rules across repositories and helper components. Instead of callers manually wiring dependency chains (`new AuctionFulfillmentService(new InMemoryRepository<>(...), new InMemoryBidRepository())`), Spring constructs the graph once as singletons and injects dependencies consistently through constructors.

### B. Repository Beans (`@Repository`)
- **Classes:** `InMemoryBidRepository` (existing), plus **Planned** `AuctionRepository`, `UserRepository`, and `NotificationLogRepository`.
- **Why Spring-managed:** Repositories abstract storage so services stay decoupled from `LinkedHashMap` vs JDBC/MySQL. Adding `@Repository` allows Spring to manage shared repository singletons and later integrate transaction management and persistence exception translation.

### C. Strategy Beans (`@Component`)
- **Classes:** `StandardBidValidationStrategy`, `PremiumBidValidationStrategy` (both implementing `BidValidationStrategy`).
- **Why Spring-managed:** Bidding validation rules vary by auction tier. Making each strategy a Spring bean lets `AuctionService` depend strictly on the `BidValidationStrategy` interface.

### D. Notification Implementation Beans (`@Component`, **Planned**)
- **Classes:** `EmailNotificationSender`, `SmsNotificationSender` (implementing `NotificationSender`).
- **Why Spring-managed:** In `Day-17`, `AuctionService` receives `Consumer<String> notifier`. Replacing or bridging this with a Spring-managed `NotificationSender` interface allows switching delivery channels cleanly without changing `AuctionService` code.

### E. Configuration Beans (`@Configuration` & `@Bean`, **Planned**)
- **Class:** `AuctionAppConfig`
- **Why Java `@Bean` configuration is needed here:**
  - `java.time.Clock` is a JDK class, so you cannot put `@Component` on its source code. Declaring `@Bean public Clock systemClock() { return Clock.systemDefaultZone(); }` in `AuctionAppConfig` allows `BiddingService`, `AuctionManager`, and `SubscriptionCalculator` to receive `Clock` via constructor injection in production while unit tests pass `Clock.fixed(...)`.
  - `InMemoryRepository<Auction, Integer>` takes a lambda `idExtractor` (`Auction::getAuctionId`), and `PremiumBidValidationStrategy` takes `double reservePriceFloor` — both are cleanly constructed via `@Bean` factory methods.

---

## 3. Selecting Multiple Strategy / Notification Implementations (`@Primary` & `@Qualifier`)

When two or more beans implement the same interface (`BidValidationStrategy` or `NotificationSender`), Spring throws `NoUniqueBeanDefinitionException` unless ambiguity is resolved:

1. **Default Selection with `@Primary`:**
   - Mark `StandardBidValidationStrategy` with `@Primary` (and `EmailNotificationSender` with `@Primary` for notifications).
   - `AuctionService(BidValidationStrategy validationStrategy, AuditService auditService, NotificationSender sender)` will automatically receive `StandardBidValidationStrategy` and `EmailNotificationSender` without needing `@Qualifier`.
2. **Explicit Selection with `@Qualifier`:**
   - For a high-value luxury auction service, inject the specific bean by name via constructor parameter:
     ```java
     public LuxuryAuctionService(
             @Qualifier("premiumBidStrategy") BidValidationStrategy validationStrategy,
             @Qualifier("smsSender") NotificationSender urgentNotifier) {
         this.validationStrategy = validationStrategy;
         this.urgentNotifier = urgentNotifier;
     }
     ```
   - `@Qualifier` always overrides `@Primary`, giving fine-grained control per service while keeping constructor injection clean and testable.
