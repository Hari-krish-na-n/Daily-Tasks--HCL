# Day 17: Java 9–21 Features + Immutable Collections & Modern APIs

**Author:** Hari Krishnan  
**Training Program:** HCL Core Java Training — Online Auction System  
**Module:** `Day-17/day17-java-9-21-features`

---

## 1. Objectives

Master and apply standard, non-preview Modern Java (Java 9–21) features—**Records**, **Sealed Interfaces**, **Switch Expressions**, **Pattern Matching (`instanceof` & `switch`)**, **Text Blocks**, **`var`**, **Immutable Collections**, and **Modern String APIs**—in both a standalone **Shape & Invoice Lab** ([`ModernJavaLab`](src/main/java/com/auction/modernjava/ModernJavaLab.java)) and the **Online Auction System**.

---

## 2. Java Version Used

- **Installed Runtime:** Oracle JDK **27** (`java version "27"`)
- **Maven Compiler Release:** **Java 21** (`<maven.compiler.release>21</maven.compiler.release>`)
- **Preview Features:** None required or enabled (all features are standard in Java 21).

---

## 3. Records & Compact Constructors

A Java **record** (standard since Java 16) is a concise immutable data carrier:
```java
public record Circle(double radius) implements Shape {
    public Circle {
        if (radius <= 0) {
            throw new IllegalArgumentException("Circle radius must be positive.");
        }
    }
}
```
- **What records generate automatically:** `private final` fields, canonical constructor, accessor methods (`radius()`, `invoiceNumber()`), `equals()`, `hashCode()`, and `toString()`.
- **Compact constructor:** Validates dimensions, prices, quantities, and non-blank text before fields are assigned.
- **Why records differ from ordinary classes:** Records are implicitly `final`, cannot extend other classes (though they can implement interfaces), and prioritize immutable data carriers over mutable state.

---

## 4. Sealed Interfaces & Classes

[`Shape.java`](src/main/java/com/auction/modernjava/Shape.java) restricts implementations using `permits`:
```java
public sealed interface Shape permits Circle, Rectangle, Triangle {}
```
- **`sealed`:** Only types named in `permits` may implement/extend this type.
- **`final`:** Cannot be subclassed further (all Java `record` types are implicitly `final`).
- **`non-sealed`:** Re-opens a permitted class so any class can extend it again.
- **Note on Auction Status:** `ListingStatus` and `AuctionCloseStatus` remain enums because a fixed set of constants with labels fits enums better than a sealed class hierarchy.

---

## 5. Switch Expressions

Arrow syntax (`->`), multiple case labels, and value-returning switches eliminate `break` fall-through bugs:
```java
return switch (status) {
    case PAID -> "Payment confirmed - ready for dispatch";
    case PENDING, OVERDUE -> "Payment awaiting completion - reminder sent";
    case CANCELLED -> "Invoice voided - no payment required";
};
```

---

## 6. Pattern Matching (`instanceof` & `switch`)

- **Pattern matching for `instanceof` (Java 16+):** Binds the typed variable directly without a manual cast:
  `if (shape instanceof Circle c) { return "Circle with radius " + c.radius(); }`
- **Pattern matching for `switch` (Java 21+):** Exhaustive area calculation over the sealed `Shape` hierarchy with no `default` branch needed:
  ```java
  return switch (shape) {
      case Circle c -> Math.PI * c.radius() * c.radius();
      case Rectangle r -> r.width() * r.height();
      case Triangle t -> 0.5 * t.base() * t.height();
  };
  ```

---

## 7. Text Blocks (`"""`)

Text blocks preserve multi-line indentation and remove `\n` concatenation clutter for email/notification templates (used in `ModernJavaLab.buildInvoiceEmail()` and `AuctionAsyncService.formatAuctionNotificationTemplate()`). Indentation is determined by the closing `"""` delimiter position, and `.formatted(...)` injects dynamic fields cleanly.

---

## 8. `var` Guidelines

- Allowed **only** for local variables with an initializer (`var invoice = new Invoice(...)`, `var items = List.of(...)`, loop variables `for (var entry : map.entrySet())`).
- **Not allowed** for class fields, method parameters, or uninitialized local variables.
- Use `var` only when the right-hand type is obvious; keep explicit types where readability benefits.

---

## 9. Immutable Collections (`List.of()`, `Set.of()`, `Map.of()`)

- Fixed-size unmodifiable collections created via factory methods.
- Reject `null` elements/keys/values (`NullPointerException`) and reject mutations (`add`, `remove`, `put` throw `UnsupportedOperationException`), unlike mutable `ArrayList` or `HashMap`.
- Applied in `AuctionManager.SUPPORTED_CATEGORIES` (`Set.of(...)`) and `AuctionAsyncService.STATUS_BADGES` (`Map.of(...)`).

---

## 10. Modern String APIs

| Method | Purpose | Example |
|---|---|---|
| `isBlank()` | Checks if empty or whitespace-only | `"   \t  ".isBlank()` → `true` |
| `strip()` | Removes leading/trailing Unicode whitespace | `"  \u2000 MacBook Pro M3 \t ".strip()` → `"MacBook Pro M3"` |
| `lines()` | Splits multiline string into a `Stream<String>` | `email.lines().count()` → `15` |
| `repeat(n)` | Repeats a string `n` times | `"=".repeat(65)` |

---

## 11. Shape & Invoice Lab ([`ModernJavaLab.java`](src/main/java/com/auction/modernjava/ModernJavaLab.java))

- **Part A:** `Shape` sealed interface + `Circle`, `Rectangle`, `Triangle` records, equality, compact constructor validation, `instanceof` & Java 21 `switch` pattern matching.
- **Part B:** `Invoice` record + `InvoiceStatus` switch expression + Text Block email + `lines()`.
- **Part C:** `List.of()`, `Set.of()`, `Map.of()` + `UnsupportedOperationException` & `NullPointerException` demos.
- **Part D:** Input cleaning with `strip()`, `isBlank()`, `lines()`, and `repeat()`.
- **Part E:** Selective `var` usage.

---

## 12. Online Auction System Refactoring Details

| Component | Refactoring Applied | Business Logic Impact |
|---|---|---|
| [`AuctionCloseResult`](src/main/java/com/auction/model/AuctionCloseResult.java) & [`BidResult`](src/main/java/com/auction/model/BidResult.java) | Converted pure immutable DTOs to Java `record`s while keeping delegating getters (`getFinalPrice()`, `isSuccess()`, etc.) | Preserved 100% compatibility |
| [`ListingStatus`](src/main/java/com/auction/model/ListingStatus.java) | Added `getLifecycleGuidance()` using an exhaustive `switch` expression | Preserved enum values & rules |
| [`AuctionAsyncService`](src/main/java/com/auction/service/AuctionAsyncService.java) | Added `STATUS_BADGES` (`Map.of`), Text Block notification template (`formatAuctionNotificationTemplate`), and selective `var` | Preserved async briefing logic |
| [`AuctionManager`](src/main/java/com/auction/service/AuctionManager.java) | Added `SUPPORTED_CATEGORIES` (`Set.of`) and modernized input checks with `isBlank()` / `strip()` | Preserved FR2 & FR3 rules |
| [`AuthService`](src/main/java/com/auction/service/AuthService.java) | Modernized registration input checks and cleaning with `isBlank()` / `strip()` | Preserved FR1 auth & security |

---

## 13. How to Compile, Test, and Run

```bash
cd Day-17/day17-java-9-21-features

# Compile and run all 54 JUnit 5 tests
mvn clean test

# Build executable JAR
mvn package

# Run full Day 17 application (ModernJavaLab + Auction Refactoring Demo)
java -jar target/day17-java-9-21-features-1.0-SNAPSHOT.jar

# Or run standalone Shape & Invoice Lab
java -cp target/classes com.auction.modernjava.ModernJavaLab
```

---

## 14. Actual Sample Output

```text
--- Part A: Sealed Shape Hierarchy, Records & Pattern Matching ---
   Record toString(): Circle[radius=5.0]
   Record equals() & hashCode() match? true
   Circle with radius 5.00            | Area = 78.54
   Rectangle 4.00 x 6.00              | Area = 24.00
   Triangle base=8.00, height=3.00    | Area = 12.00
   Compact constructor rejected invalid Circle(-3): Circle radius must be positive. Given: -3.0

--- Part B: Invoice Record, Switch Expression & Text Block Email ---
   Generated Email (15 lines processed via String.lines()):
   Subject: Auction Invoice INV-2026-1001 - PAID
   ------------------------------------------------------------
   Dear Krishna Kumar,

   Thank you for participating in the Online Auction System.
   Here are your invoice details:
     Invoice Number : INV-2026-1001
     Invoice Date   : 04 Dec 2026
     Item           : MacBook Pro M3 (Qty: 1)
     Total Amount   : INR 145,000.00
     Payment Status : PAID (Payment confirmed - ready for dispatch)

   Regards,
   Online Auction Billing Team
   ------------------------------------------------------------

--- Part C: Immutable Collections (List.of, Set.of, Map.of) ---
   Modifying List.of() threw UnsupportedOperationException (immutable by design).
   List.of() rejected null element with NullPointerException.

--- ONLINE AUCTION SYSTEM - MODERN JAVA REFACTORING DEMO ---
1. Immutable Set.of() Categories: [Electronics, General, Watches, Collectibles, Home, Books]
4. Text Block Auction Notification Template:
   [NOTIFICATION] [LIVE] Auction #1001 - MacBook Pro M3
     Bid Status   : No bids yet (Starting: INR 120,000.00)
     Subscription : Subscription is ACTIVE (365 day(s) remaining).
     Guidance     : Live for bidding until auction deadline.
```
