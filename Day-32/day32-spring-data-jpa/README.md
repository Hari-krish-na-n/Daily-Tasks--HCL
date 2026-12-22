# Day 32 – Spring Data JPA (Part 1) & Flyway Migrations

## 1. Assignment Title
**Day 32 – Spring Data JPA, Hibernate, MySQL & Flyway Database Migrations**

## 2. Objective
- Replace in-memory storage in the Books API with **MySQL** and **Spring Data JPA**.
- Map a `Book` entity using JPA annotations and manage schema versions with **Flyway**.
- Configure `spring.jpa.hibernate.ddl-auto=validate` and environment-variable-based database credentials.
- Migrate the AuctionHub `Product` catalog module from Day 28/29 in-memory storage to JPA + Flyway.

## 3. Concepts Learned
- **Entity Lifecycle:** *Transient* (`new Book(...)`) → *Managed* (`save()` / inside Persistence Context) → *Detached* (after transaction closes) → *Removed* (`delete()`).
- **`CrudRepository` vs `JpaRepository`:** `JpaRepository` extends `CrudRepository` + `PagingAndSortingRepository`, adding batch operations, `flush()`, and `List<T>` return types.
- **Derived Queries vs JPQL vs Native SQL:** Derived queries parse method names (`findByCategoryIgnoreCase`); JPQL queries entities/Java fields (`SELECT b FROM Book b WHERE b.price <= :maxPrice`); Native SQL targets raw database tables/columns.
- **`ddl-auto` Modes:** `create`, `create-drop`, `update`, `validate` (used with Flyway). Never rely on `create`/`update` in production; use Flyway versioned migrations (`V1__...`, `V2__...`, `V3__...`).

## 4. Technologies Used
- Java 21, Spring Boot 3.4.5
- Spring Data JPA / Hibernate
- MySQL Connector/J (`mysql-connector-j`)
- Flyway (`flyway-core`, `flyway-mysql`)
- SpringDoc OpenAPI, Bean Validation, JUnit 5, H2 (test scope only, MySQL mode)

## 5. Folder Structure
```text
Day-32/day32-spring-data-jpa/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/auctionhub/day32/
    │   │   ├── Day32SpringDataJpaApplication.java
    │   │   ├── books/{controller,dto,entity,repository,service,validation}/
    │   │   ├── auctionhub/{AuctionProduct,AuctionProductRepository,AuctionProductController}.java
    │   │   └── exception/{BookNotFoundException,DuplicateIsbnException,GlobalExceptionHandler}.java
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/
    │           ├── V1__create_books_table.sql
    │           ├── V2__seed_sample_books.sql
    │           └── V3__create_auctionhub_products_table.sql
    └── test/
        ├── java/com/auctionhub/day32/Day32JpaAndFlywayTest.java
        └── resources/application-test.yml
```

## 6. AuctionHub Migration Analysis
- Earlier SQL assignments (`Day-19`–`Day-22`) defined standalone MySQL schemas (`hcl_day19_auction_test`, `hcl_day22_transactions`), while the Spring Boot `Day-28`/`Day-29` `Product` module stored products **in memory**.
- In Day 32, we migrate that `Product` catalog module to JPA (`AuctionProduct` entity, `AuctionProductRepository`, and Flyway `V3__create_auctionhub_products_table.sql`) without modifying or destroying existing Day 1–29 code or databases.

## 7. Important Annotations
- `@Entity`, `@Table`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column`, `@PrePersist`, `@PreUpdate`, `@Query`, `@Param`, `@Transactional`

## 8. API Endpoints
- `GET /api/v1/books` (optional `?category=...`)
- `GET /api/v1/books/search?title=...` or `?author=...`
- `GET /api/v1/books/max-price?value=50` (JPQL)
- `GET /api/v1/books/count?category=Programming` (Native SQL)
- `GET /api/v1/books/{id}`, `POST /api/v1/books`, `PUT /api/v1/books/{id}`, `PATCH /api/v1/books/{id}`, `DELETE /api/v1/books/{id}`
- `GET /api/v1/auctionhub/products`, `POST /api/v1/auctionhub/products`

## 9. Sample Request JSON
```json
{
  "title": "Domain-Driven Design",
  "author": "Eric Evans",
  "isbn": "9780321125217",
  "category": "Architecture",
  "price": 59.99,
  "publishedYear": 2003
}
```

## 10. Sample Response JSON
```json
{
  "id": 4,
  "title": "Domain-Driven Design",
  "author": "Eric Evans",
  "isbn": "9780321125217",
  "category": "Architecture",
  "price": 59.99,
  "publishedYear": 2003,
  "createdAt": "2026-12-22T04:30:00Z",
  "updatedAt": "2026-12-22T04:30:00Z"
}
```

## 11. Error Response Examples
Uses RFC 7807 `ProblemDetail` (`application/problem+json`) for `400`, `404`, `409`, and `500`.

## 12. How to Run with MySQL
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/hcl_day32_books?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"

cd D:\hcl\Day-32\day32-spring-data-jpa
mvn spring-boot:run
```
Restarting the app preserves all records in MySQL and Flyway tracks applied scripts in `flyway_schema_history`.

## 13. How to Test
```powershell
cd D:\hcl\Day-32\day32-spring-data-jpa
mvn test
```
Tests run against H2 in MySQL compatibility mode (`application-test.yml`) executing Flyway `V1`–`V3` and Hibernate `ddl-auto=validate`.

## 14. Common Errors and Solutions
- **`Schema-validation: missing table [books]`:** Flyway migration didn't run or table name doesn't match `@Table(name = "books")`.
- **Never edit an already applied Flyway migration:** Always add a new `V4__...sql` script instead, or checksum validation fails.

## 15. Interview Questions and Answers
1. **Why `ddl-auto=validate` with Flyway?** Flyway owns schema changes predictably; Hibernate only verifies entity mappings match the database schema at startup.
2. **Difference between JPQL and native SQL?** JPQL is database-independent and uses entity/field names; native SQL uses raw table/column names and database-specific features.

## 16. What I Learned
- Persisting Spring Boot REST APIs with MySQL, Spring Data JPA, Hibernate `validate`, and Flyway migrations.
