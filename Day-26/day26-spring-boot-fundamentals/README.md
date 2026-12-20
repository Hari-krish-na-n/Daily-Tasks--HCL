# Day 26 – Spring Boot Fundamentals (`auctionhub-service`)

## 1. Day Number and Title
**Day 26 – Spring Boot Fundamentals**

## 2. Learning Objectives
- Understand how Spring Boot builds on Spring Framework with opinionated starters and auto-configuration.
- Create a Spring Boot 3.4.5 Maven project (`auctionhub-service`) on Java 21 using layered packages (`controller`, `service`, `repository`, `entity`, `dto`, `config`).
- Externalize configuration via `application.yml`, profile-specific YAML files (`dev`, `prod`, `test`), and `@ConfigurationProperties`.
- Inspect conditional beans (`@ConditionalOnClass`, `@ConditionalOnMissingBean`, `@ConditionalOnProperty`) and the `--debug` auto-configuration report.
- Monitor application status using Spring Boot Actuator (`/actuator/health`, `/actuator/info`).

## 3. Concepts Covered
- **Spring Framework vs Spring Boot:** Spring Framework provides core IoC, DI, and MVC wiring, while Spring Boot adds starters, embedded Tomcat, externalized YAML binding, Actuator, and auto-configuration so services run with minimal boilerplate.
- **Spring Initializr & Starters:**
  - `spring-boot-starter-web`: Spring MVC, embedded Tomcat, and Jackson JSON serialization.
  - `spring-boot-starter-actuator`: Built-in `/actuator/health`, `/actuator/info`, and `/actuator/conditions` endpoints.
  - `spring-boot-devtools`: Automatic restarts during local development (excluded from packaged production JARs).
  - `spring-boot-configuration-processor`: Generates IDE metadata for `@ConfigurationProperties`.
- **Auto-Configuration & Conditional Beans:** Spring Boot scans `AutoConfiguration.imports` and activates beans conditionally:
  - `@ConditionalOnClass`: Registers a bean only if a library class is present on the classpath.
  - `@ConditionalOnMissingBean`: Registers a default bean only when you have not defined your own.
  - `@ConditionalOnProperty`: Enables or disables beans from `application.yml` flags.
- **Profiles:** `application.yml` defines defaults; `application-dev.yml` (port `8081`), `application-prod.yml` (port `8082`), and `application-test.yml` override values per environment.

## 4. Project Structure

```text
Day-26/day26-spring-boot-fundamentals/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/auctionhub/fundamentals/
    │   │   ├── AuctionHubServiceApplication.java
    │   │   ├── config/
    │   │   │   ├── AuctionHubProperties.java
    │   │   │   └── ConditionalFeaturesConfig.java
    │   │   ├── controller/WelcomeController.java
    │   │   ├── dto/
    │   │   │   ├── AuctionSettingsResponse.java
    │   │   │   ├── AuctionSummaryDto.java
    │   │   │   └── WelcomeResponse.java
    │   │   ├── entity/AuctionSummary.java
    │   │   ├── repository/AuctionSummaryRepository.java
    │   │   └── service/AuctionPlatformService.java
    │   └── resources/
    │       ├── application.yml
    │       ├── application-dev.yml
    │       ├── application-prod.yml
    │       └── application-test.yml
    └── test/java/com/auctionhub/fundamentals/
        ├── AuctionHubServiceApplicationTests.java
        └── ConditionalBeanProfileTest.java
```

## 5. Implementation Explanation
- `AuctionHubProperties` binds `auctionhub.name`, `auctionhub.description`, `auctionhub.max-bid-increment`, `auctionhub.environment-label`, and `auctionhub.features.audit-enabled` from YAML.
- `ConditionalFeaturesConfig` creates `AuditBannerProvider` only when `DispatcherServlet` is on the classpath, `auctionhub.features.audit-enabled` is `true`, and no custom `AuditBannerProvider` bean exists.
- `AuctionPlatformService` uses constructor injection to combine `AuctionHubProperties`, `AuctionSummaryRepository`, `Environment`, and `ObjectProvider<AuditBannerProvider>`.
- `WelcomeController` delegates directly to `AuctionPlatformService` without business logic.

## 6. Important Spring Annotations
- `@SpringBootApplication`: Combines `@SpringBootConfiguration`, `@EnableAutoConfiguration`, and `@ComponentScan`.
- `@ConfigurationProperties(prefix = "auctionhub")` & `@ConfigurationPropertiesScan`: Binds structured YAML keys to Java properties.
- `@ConditionalOnClass`, `@ConditionalOnProperty`, `@ConditionalOnMissingBean`: Guard auto-configured beans.
- `@RestController`, `@RequestMapping`, `@GetMapping`: Expose JSON REST endpoints.

## 7. API Endpoint Table

| Method | Endpoint | Purpose | Success Status |
|---|---|---|---|
| `GET` | `/api/v1/welcome` | Returns app metadata, active profile, `maxBidIncrement`, and conditional banner | `200 OK` |
| `GET` | `/api/v1/config` | Returns bound `AuctionHubProperties` settings | `200 OK` |
| `GET` | `/api/v1/auctions` | Returns sample `AuctionSummaryDto` list | `200 OK` |
| `GET` | `/actuator/health` | Returns service health (`details` shown in `dev`, hidden in `prod`) | `200 OK` |
| `GET` | `/actuator/info` | Returns app info from `info.app.*` | `200 OK` |

## 8. Sample Request and Response JSON

### `GET http://localhost:8081/api/v1/welcome` (`dev` profile)
```json
{
  "applicationName": "AuctionHub Dev Service",
  "description": "Development profile with verbose logging, DevTools auto-restart, and relaxed bid increment caps",
  "environmentLabel": "development",
  "activeProfiles": ["dev"],
  "maxBidIncrement": 10000.0,
  "auditBanner": "Conditional Audit Banner Active (registered via @ConditionalOnClass + @ConditionalOnProperty + @ConditionalOnMissingBean)",
  "timestamp": "2026-12-19T09:19:32.572125800Z"
}
```

### `GET http://localhost:8082/api/v1/welcome` (`prod` profile)
```json
{
  "applicationName": "AuctionHub Production Service",
  "description": "Production-hardened AuctionHub service with strict increment limits and minimal health exposure",
  "environmentLabel": "production",
  "activeProfiles": ["prod"],
  "maxBidIncrement": 2500.0,
  "auditBanner": "Conditional Audit Banner Active (registered via @ConditionalOnClass + @ConditionalOnProperty + @ConditionalOnMissingBean)",
  "timestamp": "2026-12-19T09:19:50.682130200Z"
}
```

### `GET http://localhost:8082/actuator/health` (`prod` profile)
```json
{"status":"UP"}
```

## 9. How to Run the Application

### Run Tests & Build JAR
```powershell
mvn clean package
```
Verified test output: `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).

### Activate Profiles (`dev` / `prod`)
```powershell
# 1. Maven Spring Boot plugin
mvn spring-boot:run -Dspring-boot.run.profiles=dev
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# 2. Packaged executable JAR + command-line profile + --debug auto-configuration report
java -jar target/auctionhub-service-1.0.0.jar --spring.profiles.active=dev --debug
java -jar target/auctionhub-service-1.0.0.jar --spring.profiles.active=prod

# 3. Environment variable activation (PowerShell)
$env:SPRING_PROFILES_ACTIVE = "prod"
java -jar target/auctionhub-service-1.0.0.jar
```

## 10. How to Test with Postman
1. Start the `dev` profile (`port 8081`).
2. Send `GET http://localhost:8081/api/v1/welcome`, `GET http://localhost:8081/actuator/health`, and `GET http://localhost:8081/actuator/info`.
3. Switch to `prod` (`port 8082`) and confirm `maxBidIncrement` changes from `10000.0` to `2500.0` and `/actuator/health` hides component details.

## 11. Common Errors and Solutions
| Error | Cause | Solution |
|---|---|---|
| `Web server failed to start. Port 8080 was already in use` | Another service occupies the port | Configure distinct `server.port` in `application-dev.yml` (`8081`) / `application-prod.yml` (`8082`). |
| `AuctionHubProperties` fields are `null` | Missing `@ConfigurationPropertiesScan` or setters | Add `@ConfigurationPropertiesScan` on the main class and standard getters/setters. |
| Actuator endpoints return `404` | Not exposed over HTTP | Set `management.endpoints.web.exposure.include: health,info`. |

## 12. Interview Questions and Answers
1. **What does `@SpringBootApplication` do internally?**  
   It combines `@SpringBootConfiguration`, `@EnableAutoConfiguration`, and `@ComponentScan`.
2. **How does Spring Boot decide which auto-configurations to apply?**  
   It evaluates `@Conditional*` annotations (`@ConditionalOnClass`, `@ConditionalOnMissingBean`, `@ConditionalOnProperty`) and logs decisions in the Conditions Evaluation Report (`--debug`).
3. **Why use `@ConfigurationProperties` instead of many `@Value` annotations?**  
   It groups related settings into a type-safe object with hierarchical YAML binding and IDE autocomplete metadata.

## 13. What I Learned
- How Spring Boot starters, auto-configuration conditions, externalized YAML profiles, and Actuator work together to turn a core Spring app into a configurable service.
