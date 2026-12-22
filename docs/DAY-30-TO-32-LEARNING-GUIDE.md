# HCL Java Full Stack Training — Days 30 to 32 Learning Guide

This beginner-friendly guide explains **Validation & Error Handling (Day 30)**, **API Documentation (Day 31)**, and **Spring Data JPA & Flyway (Day 32)** using the actual files implemented in this repository.

---

## 1. Day 30 — Validation & Error Handling

**Project:** `Day-30/day30-validation-error-handling`

### Flow of a Request
1. Client sends JSON to `BookController` (`@Valid @RequestBody BookRequest`) or `AuctionHubController`.
2. Jakarta Bean Validation runs constraints (`@NotBlank`, `@Positive`, `@Email`, `@Future`, `@Pattern`, `@ValidIsbn`, `@ValidAuctionSchedule`).
3. If validation fails, Spring throws `MethodArgumentNotValidException` (body) or `ConstraintViolationException` (`@PathVariable`/`@RequestParam`).
4. `GlobalExceptionHandler` (`@RestControllerAdvice`, `@Order(Ordered.HIGHEST_PRECEDENCE)`) converts the exception into an **RFC 7807 `ProblemDetail`** JSON response with `type`, `title`, `status`, `detail`, `instance`, `timestamp`, and `errors`.

### Key Files
- `books/validation/ValidIsbn.java` & `IsbnValidator.java` — Actual ISBN-10 and ISBN-13 checksum verification.
- `books/validation/ValidationGroups.java` & `books/dto/BookGroupRequest.java` — Marker interfaces `CreateGroup`, `UpdateGroup`, `PatchGroup`.
- `auctionhub/validation/ValidAuctionSchedule.java` & `AuctionScheduleValidator.java` — Class-level business rule (7-day advance + `endTime > startTime`).
- `exception/GlobalExceptionHandler.java` — Centralized `ProblemDetail` handler for 400, 404, 405, 406, 409, 415, and safe 500 responses.

---

## 2. Day 31 — API Documentation (OpenAPI 3.0 & Swagger UI)

**Project:** `Day-31/day31-api-documentation`

### How It Works
- `config/OpenApiConfig.java` registers API metadata (`Books Management API`, version `1.0`), tags (`Books`, `Authors`, `AuctionHub`), and the `bearerAuth` HTTP Bearer JWT security scheme.
- `books/controller/BookController.java`, `AuthorController.java`, and `auctionhub/AuctionHubController.java` describe operations with `@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`, `@Schema`, `@ExampleObject`, and `@SecurityRequirement`.
- Running `mvn test` verifies `/v3/api-docs` and `/swagger-ui.html` and exports the generated specification to `Day-31/day31-api-documentation/docs/openapi.json`.

---

## 3. Day 32 — Spring Data JPA (Part 1) & Flyway

**Project:** `Day-32/day32-spring-data-jpa`

### Layered Architecture
```text
Controller  -->  Service (@Transactional)  -->  Repository (JpaRepository)  -->  Database (MySQL / Flyway)
```

### Key Files
- `books/entity/Book.java` — Mapped with `@Entity`, `@Table(name = "books")`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@PrePersist`, `@PreUpdate`.
- `books/repository/BookRepository.java` — Derived queries (`findByTitleContainingIgnoreCase`, `findByAuthorContainingIgnoreCase`, `findByCategoryIgnoreCase`, `findByIsbn`, `existsByIsbn`), JPQL `@Query`, and native SQL `@Query(nativeQuery = true)`.
- `src/main/resources/db/migration/V1__create_books_table.sql`, `V2__seed_sample_books.sql`, `V3__create_auctionhub_products_table.sql` — Versioned Flyway migrations verified with `spring.jpa.hibernate.ddl-auto=validate`.
- `auctionhub/AuctionProduct.java`, `AuctionProductRepository.java`, `AuctionProductController.java` — Migrates the Day 28/29 in-memory AuctionHub `Product` catalog to database persistence.

---

## 4. Key Comparisons (Interview Cheat Sheet)

| Comparison | Explanation |
|---|---|
| **Validation vs Exception Handling** | Validation checks input *rules* (`@NotBlank`, `@ValidIsbn`). Exception handling catches thrown errors (`MethodArgumentNotValidException`, `BookNotFoundException`) and formats consistent HTTP responses (`ProblemDetail`). |
| **OpenAPI vs Swagger UI** | OpenAPI is the JSON/YAML *specification standard*. Swagger UI is the interactive browser *viewer* that reads the OpenAPI spec. |
| **JPA vs Hibernate vs JDBC** | **JDBC** is the low-level Java SQL API. **JPA** is the ORM specification (`@Entity`, `EntityManager`). **Hibernate** is the default JPA implementation used by Spring Data JPA. |
| **JPQL vs SQL** | **JPQL** queries Java entities/fields (`SELECT b FROM Book b WHERE b.price <= :maxPrice`) and is DB-agnostic. **SQL** queries raw table/column names directly. |
| **Hibernate `ddl-auto` vs Flyway** | `ddl-auto` (`create`, `create-drop`, `update`, `validate`) auto-manages tables during dev/tests. **Flyway** tracks versioned SQL scripts in `flyway_schema_history` for predictable, repeatable production migrations. Pair Flyway with `ddl-auto=validate`. |
| **In-Memory vs DB Persistence** | In-memory (`ConcurrentHashMap`) loses all data on restart. Database persistence (MySQL + JPA) stores rows durably on disk and survives application restarts. |
