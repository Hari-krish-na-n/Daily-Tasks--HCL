# Day 26 to Day 29 Learning Guide – Spring Boot & RESTful Web Services

This guide connects **Day 26 through Day 29** of the HCL Java Full Stack training track and shows how each module builds toward the **AuctionHub Online Auction System**.

---

## 1. Day-by-Day Comparison

| Day | Module | Primary Focus | Key Technologies & Concepts | Deliverable |
|---|---|---|---|---|
| **Day 26** | `Day-26/day26-spring-boot-fundamentals` | Spring Boot foundation & configuration | Starters, `@SpringBootApplication`, `@ConfigurationProperties`, `@ConditionalOn*`, `dev`/`prod`/`test` YAML profiles, Actuator, DevTools, `--debug` auto-config report | `auctionhub-service` |
| **Day 27** | `Day-27/day27-rest-design-principles` | REST architecture & API contracts | Resource nouns vs verbs, safe & idempotent methods, statelessness, HATEOAS, `/api/v1` versioning, `4xx`/`5xx` status codes, 12 anti-pattern critiques | `docs/REST_API_DESIGN.md` |
| **Day 28** | `Day-28/day28-restful-api-development` | RESTful API Development (Part 1) | `@RestController`, `@PathVariable`, `@RequestParam`, `@RequestBody`, DTO `record`s, `ResponseEntity` (`201` + `Location`, `204`), layered in-memory CRUD + Postman | Books API + Educational AuctionHub Product API |
| **Day 29** | `Day-29/day29-restful-api-development` | RESTful API Development (Part 2) | Content negotiation (`Accept` JSON/XML), `406`/`415`, null-safe `PATCH`, nested resources (`/authors/{id}/books`, `/categories/{id}/products`), URI versioning + Postman assertions | Extended Books API + Category/Product API |

---

## 2. How These Four Days Connect to AuctionHub

1. **Day 26 → AuctionHub Configuration & Observability:**
   - The real `ONLINE Auction System/backend` uses `spring-boot-starter-parent` (`3.4.5`), Java 21, and profile-based YAML (`dev` vs production). Day 26 teaches the exact mechanics behind `@SpringBootApplication`, Actuator (`/actuator/health`), and externalized YAML properties (`auctionhub.max-bid-increment`).
2. **Day 27 → AuctionHub Endpoint Contract:**
   - Documents the existing `ONLINE Auction System` controllers (`AuthController`, `SellerController`, `AdminController`, `PublicAuctionController`, `HealthController`) alongside proposed `/api/v1` routes for **Bidding**, **Watchlist**, and **Escrow Payments**.
3. **Day 28 → Layered DTO & Controller Discipline:**
   - Practices separating controllers (`BookController`, `ProductController`), services, repositories, and Java `record` DTOs without exposing storage internals—the same pattern used in `AuctionHub` so business logic never leaks into controllers.
4. **Day 29 → Production-Grade REST Semantics:**
   - Adds strict `PATCH` partial updates, parent-child ownership checks (`/categories/{categoryId}/products`), and content negotiation (`406`/`415`), preparing you for real-world multi-client APIs.

---

## 3. Build, Run & API Testing Commands

```powershell
# Day 26: Build, test, and run with dev/prod profiles
cd Day-26/day26-spring-boot-fundamentals
mvn clean package
mvn spring-boot:run -Dspring-boot.run.profiles=dev
mvn spring-boot:run -Dspring-boot.run.profiles=prod
java -jar target/auctionhub-service-1.0.0.jar --spring.profiles.active=dev --debug

# Day 28: Run Books + Product API tests and server
cd Day-28/day28-restful-api-development
mvn test
mvn spring-boot:run

# Day 29: Run Content Negotiation + Nested Resource tests and server
cd Day-29/day29-restful-api-development
mvn test
mvn spring-boot:run
```

### Postman Testing
- Import `Day-28/day28-restful-api-development/postman/Day-28-Books-API.postman_collection.json` for Day 28 CRUD, search, and category filter tests.
- Import `Day-29/day29-restful-api-development/postman/Day-29-Books-API.postman_collection.json` for JSON/XML `Accept` negotiation, `PATCH`, nested routes, and `404`/`406`/`415` automated test scripts.

---

## 4. Consolidated Interview Questions (Days 26–29)

1. **How does Spring Boot auto-configuration work under the hood?**  
   `@EnableAutoConfiguration` loads candidate configuration classes and evaluates `@ConditionalOnClass`, `@ConditionalOnMissingBean`, and `@ConditionalOnProperty` against the classpath and YAML properties.
2. **How do you activate a Spring profile in production?**  
   Via `--spring.profiles.active=prod` on the command line or the `SPRING_PROFILES_ACTIVE=prod` environment variable.
3. **What makes an HTTP method safe or idempotent?**  
   Safe methods (`GET`) never alter server state. Idempotent methods (`GET`, `PUT`, `DELETE`) produce the same final server state even if called multiple times; `POST` is neither safe nor idempotent.
4. **What is the difference between `PUT` and `PATCH`?**  
   `PUT` replaces the entire resource representation, whereas `PATCH` applies partial updates only to the supplied fields while preserving omitted ones.
5. **What is the difference between `Accept` (`406`) and `Content-Type` (`415`)?**  
   `Accept` tells the server what response format the client expects (returning `406 Not Acceptable` if unsupported); `Content-Type` tells the server the format of the request body (returning `415 Unsupported Media Type` if unsupported).
6. **Why validate nested ownership in `/api/v1/authors/{authorId}/books/{bookId}`?**  
   To prevent cross-parent data leaks and return `404 Not Found` if the parent does not exist or does not own the child resource.
