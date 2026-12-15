# Day 25: Spring Core Concepts (`NotificationLab` + Online Auction Bean Plan)

This module completes **Day 25: Spring Core Concepts** for the HCL Java training repository without converting existing daily assignments (`Day-01` to `Day-23`) to Spring Boot. It demonstrates **Spring IoC**, **Constructor Dependency Injection**, **Bean Registration**, **@Primary vs @Qualifier**, **Singleton vs Prototype Scopes**, and **@PostConstruct / @PreDestroy Lifecycle Callbacks** in a standalone Spring Core Maven project (`NotificationLab`), alongside a migration blueprint for the Online Auction System in [AUCTION-SPRING-BEAN-PLAN.md](./AUCTION-SPRING-BEAN-PLAN.md).

---

## 1. Core Spring Concepts Explained

### 1.1 IoC (Inversion of Control) and DI (Dependency Injection)
- **What is Spring Framework?**  
  An enterprise Java framework whose foundation is the **Spring Core IoC Container**, responsible for creating, configuring, wiring, and managing the lifecycle of Java objects across an application.
- **What is Inversion of Control (IoC)?**  
  Normally, your class creates its own dependencies (`private final AuctionRepository repo = new InMemoryAuctionRepository();`), meaning your class controls object creation. With **IoC**, control is inverted: an external container (`ApplicationContext`) creates objects and supplies them to your class when needed.
- **What is Dependency Injection (DI)?**  
  DI is the specific pattern Spring uses to implement IoC. Instead of `AuctionService` constructing its own `AuctionRepository`, `AuctionService` declares what it needs in its constructor, and Spring *injects* a matching `AuctionRepository` bean at startup.
- **Manual `new` vs Spring-Managed Objects & Tight Coupling:**  
  Using `new InMemoryAuctionRepository()` directly inside `AuctionService` hardcodes a concrete implementation. Switching to a MySQL `JdbcAuctionRepository` or injecting a mock in unit tests requires editing `AuctionService`. With DI, `AuctionService` depends only on the interface/abstraction (`AuctionRepository`), keeping components loosely coupled and trivially testable.

### 1.2 Spring IoC Container & `ApplicationContext`
- The **IoC Container** reads configuration (`@Configuration`, `@ComponentScan`, `@Bean`), instantiates beans, resolves dependencies, manages scopes, and executes lifecycle callbacks.
- **`ApplicationContext`** (specifically `AnnotationConfigApplicationContext` here) is Spring's central container interface. Calling `new AnnotationConfigApplicationContext(NotificationConfig.class)` boots the container, wires all beans, and lets you request beans via `context.getBean(...)`.

### 1.3 What Spring Beans Are
- A **Spring Bean** is simply any Java object whose lifecycle (instantiation, dependency wiring, configuration, and destruction) is managed by the Spring IoC container.

### 1.4 Constructor Injection and Why It Is Preferred
Spring supports three injection styles:
1. **Constructor Injection** *(used exclusively in `NotificationLab`)*:
   ```java
   @Service
   public class NotificationService {
       private final NotificationSender defaultSender;
       public NotificationService(NotificationSender defaultSender) {
           this.defaultSender = defaultSender;
       }
   }
   ```
2. **Setter Injection:** Calling `setSender(...)` after no-arg construction. Useful only for truly optional dependencies, because objects can exist in a partially initialized state.
3. **Field Injection (`@Autowired private NotificationSender sender;`):** Hides dependencies, prevents `final` immutability, makes plain JUnit testing without Spring harder, and can mask circular dependencies or excessive coupling.

**Why Constructor Injection is preferred:**
- Dependencies can be marked `private final` (immutable, thread-safe references).
- Objects cannot be instantiated without required dependencies (fail-fast guarantee).
- Plain Java unit tests can pass mocks or fakes directly via `new NotificationService(...)` without reflection.
- Single-constructor `@Service`/`@Component` beans do not even require `@Autowired` (Spring infers it automatically).

### 1.5 Stereotype Annotations: `@Component`, `@Service`, and `@Repository`
- **`@Component`**: Generic Spring-managed component stereotype (used on `EmailNotificationSender`, `SmsNotificationSender`, `SingletonDemoBean`, `PrototypeDemoBean`).
- **`@Service`**: Specialization of `@Component` marking business-logic services (`NotificationService`).
- **`@Repository`**: Specialization of `@Component` marking data-access / persistence classes (`NotificationLogRepository`), enabling persistence exception translation in larger Spring apps.

### 1.6 `@Configuration` and `@Bean`
- **`@Configuration`**: Marks a Java class (`NotificationConfig`) as a source of bean definitions and enables `@ComponentScan`.
- **`@Bean`**: Explicitly declares a method whose return value is registered as a Spring bean (used in `NotificationConfig` to instantiate `LifecycleDemoBean("AuctionHub-Notification-Monitor")`).

### 1.7 Resolving Multiple Candidates: `@Primary` vs `@Qualifier`
When multiple beans implement `NotificationSender` (`emailSender` and `smsSender`), Spring faces ambiguity:
- **What happens if neither `@Primary` nor `@Qualifier` is present?**  
  Spring fails fast at context startup with **`NoUniqueBeanDefinitionException`** (wrapped in `UnsatisfiedDependencyException`), as verified in `NotificationLabTest#ambiguousBeansWithoutPrimaryOrQualifierThrowException()`.
- **`@Primary`**: Marks `EmailNotificationSender` as the default bean when a consumer asks for `NotificationSender` without specifying a qualifier.
- **`@Qualifier("smsSender")`**: Explicitly picks `SmsNotificationSender` by bean name on the constructor parameter, **overriding `@Primary`**.

### 1.8 Bean Scopes: Singleton vs Prototype
- **Singleton (`@Scope("singleton")`, Spring's default):** One shared instance is created per `ApplicationContext`. Calling `context.getBean(SingletonDemoBean.class)` multiple times returns the **exact same object reference** (`singleton1 == singleton2` is `true`).
- **Prototype (`@Scope("prototype")`):** A **brand-new object instance** is created on every `context.getBean(PrototypeDemoBean.class)` request (`prototype1 == prototype2` is `false`).
- **Lifecycle caveat:** Spring invokes `@PreDestroy` automatically for managed **singleton** beans when `context.close()` runs, whereas Spring does **not** track or call `@PreDestroy` automatically on **prototype** beans after handing them off to client code.

### 1.9 Bean Lifecycle: `@PostConstruct` and `@PreDestroy`
Using `jakarta.annotation.PostConstruct` and `jakarta.annotation.PreDestroy` (for Spring 6 / Java 21):
- **`@PostConstruct`**: Runs automatically right after the bean's constructor runs and all dependencies are injected, before the bean serves application requests.
- **`@PreDestroy`**: Runs automatically right before the `ApplicationContext` shuts down when `context.close()` (or `try-with-resources`) is invoked, releasing resources cleanly for singleton beans.

### 1.10 Annotation-Based vs Java-Based Configuration
- **Annotation-Based (`@Component`, `@Service`, `@Repository` + `@ComponentScan`)**: Best for application classes you own—minimizes boilerplate by discovering beans automatically.
- **Java-Based (`@Configuration` + `@Bean`)**: Essential when registering third-party/JDK classes you cannot edit (e.g., `java.time.Clock`) or when a bean needs custom constructor/factory setup (like `LifecycleDemoBean("AuctionHub-Notification-Monitor")` or parameterized repository/strategy beans).

---

## 2. Project Structure

```text
Day-25/day25-spring-core-concepts/
├── AUCTION-SPRING-BEAN-PLAN.md
├── README.md
├── screenshots/
│   ├── console-output.txt
│   └── README.md
└── NotificationLab/
    ├── pom.xml
    └── src/
        ├── main/java/com/auction/notification/
        │   ├── NotificationLabApplication.java
        │   ├── config/NotificationConfig.java
        │   ├── lifecycle/LifecycleDemoBean.java
        │   ├── repository/NotificationLogRepository.java
        │   ├── scope/PrototypeDemoBean.java
        │   ├── scope/SingletonDemoBean.java
        │   ├── sender/EmailNotificationSender.java
        │   ├── sender/NotificationSender.java
        │   ├── sender/SmsNotificationSender.java
        │   └── service/NotificationService.java
        └── test/java/com/auction/
            ├── isolated/AmbiguousConfig.java
            └── notification/NotificationLabTest.java
```

---

## 3. Dependencies & Versions (`NotificationLab/pom.xml`)

- **Java**: `21` (`<maven.compiler.release>21</maven.compiler.release>`)
- **`org.springframework:spring-context`**: `6.2.6` *(Spring Core / Context only — no Spring Boot or web server)*
- **`jakarta.annotation:jakarta.annotation-api`**: `2.1.1` *(Jakarta `@PostConstruct` and `@PreDestroy`)*
- **`org.junit.jupiter:junit-jupiter`**: `5.10.2` *(test scope)*

---

## 4. How to Build and Run

From `Day-25/day25-spring-core-concepts/NotificationLab`:

```powershell
# 1. Run Maven build and JUnit 5 verification tests
mvn test

# 2. Build runtime classpath and execute NotificationLabApplication
mvn dependency:build-classpath "-Dmdep.outputFile=target/cp.txt" -q
$cp = "target/classes;" + (Get-Content target/cp.txt -Raw).Trim()
java -cp $cp com.auction.notification.NotificationLabApplication
```

---

## 5. Actual Console Output (`NotificationLabApplication`)

Captured verbatim in `screenshots/console-output.txt`:

```text
=== 1. Starting Spring AnnotationConfigApplicationContext ===
[LIFECYCLE-CONSTRUCTOR] LifecycleDemoBean created for: AuctionHub-Notification-Monitor
[LIFECYCLE-@PostConstruct] Initializing resources for: AuctionHub-Notification-Monitor

=== 2. Retrieving NotificationService Bean ===
Default Sender class (@Primary): EmailNotificationSender
Urgent Sender class (@Qualifier): SmsNotificationSender

=== 3. Test 1: Sending Notification via @Primary ===
[EMAIL] Delivering notification via SMTP: Bid #401 placed on Vintage Pocket Watch for INR 45,000

=== 4. Test 2: Sending Notification via @Qualifier("smsSender") ===
[SMS] Delivering notification via SMS Gateway: Auction #108 closing in 2 minutes! Current high bid: INR 92,000

=== 5. Verifying @Repository Audit Trail ===
Saved notification logs count: 2
  Log -> [EMAIL] Delivering notification via SMTP: Bid #401 placed on Vintage Pocket Watch for INR 45,000
  Log -> [SMS] Delivering notification via SMS Gateway: Auction #108 closing in 2 minutes! Current high bid: INR 92,000

=== 6. Demonstrating Singleton vs Prototype Bean Scopes ===
Singleton 1 identityHashCode: 1819063424 | instance #1
Singleton 2 identityHashCode: 1819063424 | instance #1
singleton1 == singleton2 ? true
Prototype 1 identityHashCode: 543846639 | instance #1
Prototype 2 identityHashCode: 690686166 | instance #2
prototype1 == prototype2 ? false

=== 7. Checking LifecycleDemoBean State Before Close ===
Initialized (@PostConstruct ran): true
Destroyed (@PreDestroy ran yet?): false

=== 8. Closing ApplicationContext (triggers @PreDestroy) ===
[LIFECYCLE-@PreDestroy] Cleaning up resources for: AuctionHub-Notification-Monitor
Destroyed after context.close(): true
```

---

## 6. Actual JUnit 5 Test Results

Command: `mvn test` in `Day-25/day25-spring-core-concepts/NotificationLab`

- **Result:** `Tests run: 8, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
- **Verified Behaviors (`NotificationLabTest`):**
  1. `ApplicationContext` starts and registers both `emailSender` and `smsSender`.
  2. `@Primary` selects `EmailNotificationSender` when no `@Qualifier` is provided.
  3. `@Qualifier("smsSender")` overrides `@Primary` and selects `SmsNotificationSender`.
  4. Multiple `NotificationSender` beans without `@Primary` or `@Qualifier` throw `NoUniqueBeanDefinitionException`.
  5. `SingletonDemoBean` returns the same instance (`assertSame`); `PrototypeDemoBean` returns distinct instances (`assertNotSame`).
  6. `@PostConstruct` runs on initialization and `@PreDestroy` runs upon `context.close()`.
  7. Reflection check confirms zero field or setter `@Autowired` injection on `NotificationService` (constructor injection only).
  8. `NotificationLogRepository` stores dispatched notification logs.

---

## 7. Auction Spring Bean Plan Summary

The full bean blueprint for the existing **Online Auction System** (`Day-17/day17-java-9-21-features`) is documented in [AUCTION-SPRING-BEAN-PLAN.md](./AUCTION-SPRING-BEAN-PLAN.md):
- Maps **existing** `com.auction.service.*` classes (`AuthService`, `AuctionService`, `BiddingService`, `AuctionManager`, `AuctionFulfillmentService`, `AuctionReportService`, `AuctionAsyncService`, `AuditService`, `OrderProcessor`, `SubscriptionCalculator`), `com.auction.repository.*` (`InMemoryBidRepository`, `InMemoryRepository`), and `com.auction.strategy.*` (`StandardBidValidationStrategy`, `PremiumBidValidationStrategy`) to `@Service`, `@Repository`, and `@Component` beans using **constructor injection**.
- Clearly marks unimplemented components (`AuctionRepository`, `UserRepository`, `NotificationService`, `EmailNotificationSender`, `SmsNotificationSender`, `AuctionAppConfig`) as **Planned**.
- Explains using `@Configuration` + `@Bean` for JDK/parameterized dependencies (`Clock`, `reservePriceFloor`, `idExtractor`) and `@Primary` / `@Qualifier` to switch `BidValidationStrategy` and `NotificationSender` implementations cleanly.
