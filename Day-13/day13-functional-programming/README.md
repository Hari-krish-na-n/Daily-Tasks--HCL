# Day 13: Functional Programming

**Author:** Hari Krishnan  
**Training Program:** HCL Core Java Training — Online Auction System  
**Module:** `Day-13/day13-functional-programming`

---

## Overview

Day 13 introduces **Java Functional Programming** using lambdas, built-in functional interfaces, predicate and function composition, method references, and custom `@FunctionalInterface` definitions—first practiced in a standalone [`FilterEngine`](src/main/java/com/auction/functional/FilterEngine.java) and then applied directly across the **Online Auction System**.

---

## Key Concepts Covered

### 1. Lambda Expressions
- **Zero parameters:** `() -> System.out.println("...")` (`Runnable`), `() -> "AUC-2026-LIVE"` (`Supplier<String>`).
- **Single parameter:** `message -> System.out.println(message)` (`Consumer<String>`).
- **Multiple parameters:** `(winningBid, feePercent) -> winningBid + (winningBid * feePercent / 100.0)` (`BiFunction<Double, Double, Double>`).
- **With vs. without return value:** Expression lambdas and `{ ... return ...; }` block lambdas vs. `void` consumers.
- **Anonymous inner class replacement:** Replaced verbose anonymous `Comparator<Product>` with `(p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice())` (and `Comparator.comparingDouble(Product::getPrice)`).

### 2. Effectively Final Variable Capture
A local variable captured by a lambda does not have to be explicitly marked `final`, as long as its value is **never reassigned** after initialization ("effectively final"):
```java
double maxBudgetLimit = 25000.0; // effectively final
Predicate<Double> withinBidderBudget = bid -> bid <= maxBudgetLimit;
```
Reassigning `maxBudgetLimit` later would cause a compile error because lambdas capture variable values safely without shared mutable stack state.

### 3. Built-in Functional Interfaces (`java.util.function`)
| Interface | Signature | Purpose | Auction / FilterEngine Example |
|---|---|---|---|
| `Predicate<T>` | `boolean test(T t)` | Condition / filtering | `p -> p.getPrice() >= 40000.0`, `Auction::isApproved` |
| `Function<T, R>` | `R apply(T t)` | Value transformation | `Product::getName`, `Auction::getSummary` |
| `Consumer<T>` | `void accept(T t)` | Side-effect / output action | `System.out::println`, `onBidPlacedListener` |
| `Supplier<T>` | `T get()` | Lazy / default value creation | `Product::new`, `AuctionItem::new`, `User::new` |

### 4. Predicate Composition (`FilterEngine`)
`FilterEngine` builds reusable predicates on [`Product`](src/main/java/com/auction/functional/Product.java) (`productId`, `name`, `category`, `price`, `inStock`):
- `priceBetween(min, max)`
- `hasCategory(category)`
- `isInStock()` (`Product::isInStock`)

Composed via:
- `and()` — In-stock Electronics within INR 10,000–150,000
- `or()` — Electronics OR Collectibles that are in stock
- `negate()` — Out-of-stock products (`isInStock.negate()`) and non-Electronics (`electronics.negate()`)

### 5. Function Composition (`andThen` vs. `compose`)
- **`f.andThen(g)`**: executes `f` first, then passes its result to `g` (left-to-right).  
  Example: `Product::getPrice -> applyDiscount(10%) -> formatPrice`
- **`f.compose(g)`**: executes `g` first, then passes its result to `f` (right-to-left).  
  Example: `formatInr.compose(addGst(18%))`

### 6. Four Method Reference Types
1. **Static method reference (`ClassName::staticMethod`):** `FilterEngine::formatProductLine`
2. **Bound instance method reference (`object::instanceMethod`):** `inrFormatter::format`
3. **Arbitrary object instance method reference (`ClassName::instanceMethod`):** `Product::getName`, `String::toUpperCase`, `Auction::isApproved`
4. **Constructor reference (`ClassName::new`):** `Product::new` (both no-arg via `Supplier<Product>` and 5-arg via `ProductFactory`), `AuctionItem::new`, `User::new`

### 7. Custom `@FunctionalInterface` (`BidValidator`)
[`BidValidator`](src/main/java/com/auction/functional/BidValidator.java) defines a **Single Abstract Method (SAM)**:
```java
@FunctionalInterface
public interface BidValidator {
    boolean validate(double currentBid, double newBid, Bidder bidder);
    default BidValidator and(BidValidator other) { ... }
    static BidValidator minimumIncrement(double minIncrement) { ... }
}
```
- **Why only one abstract method?** So the Java compiler has an unambiguous target method for any lambda expression implementing `BidValidator`.
- **Why are `default` and `static` methods allowed?** Because they already have concrete bodies and create no ambiguity for lambda target typing.

---

## Functional Programming Applied to the Online Auction System

| File | Improvement |
|---|---|
| [`BidValidationStrategy`](src/main/java/com/auction/strategy/BidValidationStrategy.java) | Converted to `@FunctionalInterface` by giving `getStrategyName()` a `default` implementation; existing OOP classes (`StandardBidValidationStrategy`, `PremiumBidValidationStrategy`) stay intact while lambda strategies are now supported directly. |
| [`AuthService`](src/main/java/com/auction/service/AuthService.java) | Replaced the `switch (role)` instantiation ladder with an `EnumMap<AuctionRole, RoleUserFactory>` of lambda factories; added `findUsers(Predicate<User>)`, `processUsers(Predicate<User>, Consumer<User>)`, and `getDefaultGuestSupplier()`. |
| [`AuctionManager`](src/main/java/com/auction/service/AuctionManager.java) | Added `findAuctions(Predicate<Auction>)`, refactored `getApprovedAuctions()` to `findAuctions(Auction::isApproved)`, added `getAuctionsSorted(Comparator<Auction>)`, `mapAuctions(...)`, and `processAuctions(...)`. |
| [`AuctionService`](src/main/java/com/auction/service/AuctionService.java) | Added `Consumer<String>` notification hook (defaulting to `System.out::println`), `findItems(Predicate<AuctionItem>)`, and `getDefaultItemSupplier()`. |
| [`BiddingService`](src/main/java/com/auction/service/BiddingService.java) | Added `Consumer<Bid>` `onBidPlacedListener` callback for manual & proxy bids and `getBidsMatching(int, Predicate<Bid>)`. |
| [`AuctionFulfillmentService`](src/main/java/com/auction/service/AuctionFulfillmentService.java) | Added `getSettlementSummaries(Function<Settlement, String>)`, `processMatchingSettlements(Predicate<Settlement>, Consumer<Settlement>)`, and `createDefaultCloseMessageSupplier(int)`. |

---

## Build, Run, and Test

```bash
cd Day-13/day13-functional-programming

# Run all 28 JUnit 5 tests
mvn clean test

# Package JAR
mvn package

# Run standalone FilterEngine practice program
java -cp target/classes com.auction.functional.FilterEngine

# Run full Day 13 application (FilterEngine + Auction System functional demo)
java -jar target/day13-functional-programming-1.0-SNAPSHOT.jar
```

### Sample Measured Run Output (Excerpt)
```text
--- C. Predicate Composition (and, or, negate) ---
   1. In-Stock Electronics (INR 10k - 150k) [and()] (2 found):
      - #101 MacBook Pro M3 [Electronics] - INR 145,000.00 (In Stock)
      - #102 Sony WH-1000XM5 [Electronics] - INR 24,000.00 (In Stock)
   3. Out-of-Stock Products [negate()] (2 found):
      - #103 Vintage Rolex Submariner [Watches] - INR 320,000.00 (Out of Stock)
      - #105 Canon EOS R6 Camera [Electronics] - INR 185,000.00 (Out of Stock)

--- D. Function Composition (andThen & compose) ---
   Product: MacBook Pro M3 (Original: INR 145,000.00)
   andThen() result: Discounted Auction Floor: INR 130,500.00
   compose() result: Final Invoice (incl. 18% GST): INR 171,100.00

--- F. Custom @FunctionalInterface (BidValidator) ---
   Current Auction Bid: INR 25,000.00
   Valid bid (INR 26,000 by Krishna, budget 100k, verified): true
   Invalid bid (INR 25,200 by Krishna - below +500 increment): false
   Invalid bid (INR 26,000 by Aarav - unverified & over 20k budget): false
```
