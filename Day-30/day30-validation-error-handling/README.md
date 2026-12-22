# Day 30 – Validation & Error Handling

## 1. Assignment Title
**Day 30 – Bean Validation, Custom Validators, Validation Groups, and RFC 7807 ProblemDetail Error Handling**

## 2. Objective
- Enforce declarative input validation on Books API and AuctionHub DTOs using Jakarta Bean Validation.
- Implement a real checksum-based custom validator (`@ValidIsbn`) and an AuctionHub business-rule validator (`@ValidAuctionSchedule`).
- Centralize error handling with `@RestControllerAdvice` returning RFC 7807 `ProblemDetail` payloads with field-level `errors`.
- Demonstrate Validation Groups (`CreateGroup`, `UpdateGroup`, `PatchGroup`) and compare them with separate DTOs.

## 3. Concepts Learned
- **Bean Validation (`jakarta.validation`):** Declarative constraints (`@NotBlank`, `@NotNull`, `@Email`, `@Size`, `@Positive`, `@Min`, `@Max`, `@Future`, `@Pattern`) triggered by `@Valid` / `@Validated`.
- **Custom Validators:** `@Constraint` + `ConstraintValidator<A, T>` with `initialize()` and `isValid()`.
- **Validation Groups vs Separate DTOs:** Groups let one DTO behave differently per operation (`CreateGroup`, `UpdateGroup`, `PatchGroup`), while separate DTOs (`BookRequest` vs `BookPatchRequest`) are often simpler and easier to read.
- **RFC 7807 `ProblemDetail`:** Standardized error JSON containing `type`, `title`, `status`, `detail`, `instance`, and custom extension fields (`errors`, `timestamp`) without leaking stack traces.

## 4. Technologies Used
- Java 21
- Spring Boot 3.4.5 (`spring-boot-starter-web`, `spring-boot-starter-validation`, `jackson-dataformat-xml`, `spring-boot-starter-test`)
- JUnit 5 & MockMvc
- Maven 3.10+

## 5. Folder Structure
```text
Day-30/day30-validation-error-handling/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/auctionhub/day30/
    │   │   ├── Day30ValidationApplication.java
    │   │   ├── books/
    │   │   │   ├── controller/{BookController,AuthorController}.java
    │   │   │   ├── dto/{BookRequest,BookPatchRequest,BookGroupRequest,BookResponse,AuthorResponse}.java
    │   │   │   ├── model/{Book,Author}.java
    │   │   │   ├── repository/{BookRepository,AuthorRepository}.java
    │   │   │   ├── service/BookService.java
    │   │   │   └── validation/{ValidIsbn,IsbnValidator,ValidationGroups}.java
    │   │   ├── auctionhub/
    │   │   │   ├── controller/AuctionHubController.java
    │   │   │   ├── dto/{SellerRegistrationRequest,BuyerRegistrationRequest,ProductSubmissionRequest,AuctionScheduleRequest,BidPlacementRequest,PaymentRequest}.java
    │   │   │   ├── service/AuctionHubService.java
    │   │   │   └── validation/{ValidAuctionSchedule,AuctionScheduleValidator}.java
    │   │   └── exception/{BookNotFoundException,DuplicateIsbnException,ResourceNotFoundException,GlobalExceptionHandler}.java
    │   └── resources/application.yml
    └── test/java/com/auctionhub/day30/
        ├── IsbnValidatorTest.java
        ├── AuctionScheduleValidatorTest.java
        ├── Day30BooksAndErrorHandlingTest.java
        └── AuctionHubValidationTest.java
```

## 6. Implementation Explanation
- **`IsbnValidator`:** Strips hyphens/spaces and verifies ISBN-10 (`sum(d_i * (10 - i)) % 11 == 0`, supporting `'X'` = 10) and ISBN-13 (`sum(d_i * (1 or 3)) % 10 == 0`).
- **`AuctionScheduleValidator`:** Class-level validator verifying `startTime` is at least 7 days in the future and `endTime` is after `startTime`.
- **`GlobalExceptionHandler`:** Maps `MethodArgumentNotValidException` (400), `ConstraintViolationException` (400), `HttpMessageNotReadableException` (400), `BookNotFoundException` (404), `DuplicateIsbnException` (409), `HttpRequestMethodNotSupportedException` (405), `HttpMediaTypeNotSupportedException` (415), `HttpMediaTypeNotAcceptableException` (406), and `Exception` (500, generic safe message).

## 7. Important Annotations
- `@Valid` / `@Validated`
- `@NotBlank`, `@NotNull`, `@Email`, `@Size`, `@Positive`, `@Min`, `@Max`, `@Future`, `@Pattern`
- `@Constraint`, `@ValidIsbn`, `@ValidAuctionSchedule`
- `@RestControllerAdvice`, `@ExceptionHandler`

## 8. API Endpoints
### Books API (`/api/v1/books`, `/api/v1/authors`)
- `GET /api/v1/books`
- `GET /api/v1/books/{id}`
- `GET /api/v1/books/search?title=...`
- `POST /api/v1/books`
- `PUT /api/v1/books/{id}`
- `PATCH /api/v1/books/{id}`
- `DELETE /api/v1/books/{id}`
- `POST /api/v1/books/groups`, `PUT /api/v1/books/groups`, `PATCH /api/v1/books/groups/{id}`
- `GET /api/v1/authors`, `GET /api/v1/authors/{authorId}/books`

### AuctionHub Validation API (`/api/v1/auctionhub`)
- `POST /api/v1/auctionhub/sellers`
- `POST /api/v1/auctionhub/buyers`
- `POST /api/v1/auctionhub/products`
- `POST /api/v1/auctionhub/auctions/schedule`
- `POST /api/v1/auctionhub/bids`
- `POST /api/v1/auctionhub/payments`

## 9. Sample Request JSON
```json
{
  "authorId": 1,
  "title": "Domain-Driven Design",
  "author": "Eric Evans",
  "isbn": "978-0-321-12521-7",
  "category": "Architecture",
  "price": 59.99,
  "publishedYear": 2003,
  "publisherEmail": "contact@informit.com",
  "promotionEndDate": "2030-12-31"
}
```

## 10. Sample Response JSON
```json
{
  "id": 104,
  "authorId": 1,
  "title": "Domain-Driven Design",
  "author": "Eric Evans",
  "isbn": "9780321125217",
  "category": "Architecture",
  "price": 59.99,
  "publishedYear": 2003,
  "publisherEmail": "contact@informit.com",
  "promotionEndDate": "2030-12-31"
}
```

## 11. Error Response Examples (RFC 7807 `ProblemDetail`)
### 400 Bad Request (Validation Failed)
```json
{
  "type": "https://api.auctionhub.local/errors/validation-error",
  "title": "Validation Failed",
  "status": 400,
  "detail": "One or more request fields failed validation.",
  "instance": "/api/v1/books",
  "timestamp": "2026-12-22T04:00:00Z",
  "errors": {
    "title": "Title is required",
    "isbn": "ISBN must be a valid ISBN-10 or ISBN-13 with a valid checksum",
    "price": "Price must be greater than zero"
  }
}
```

### 409 Conflict (Duplicate ISBN)
```json
{
  "type": "https://api.auctionhub.local/errors/duplicate-isbn",
  "title": "Duplicate ISBN",
  "status": 409,
  "detail": "A book with ISBN '9780134685991' already exists",
  "instance": "/api/v1/books",
  "timestamp": "2026-12-22T04:00:00Z",
  "errors": {
    "isbn": "A book with ISBN '9780134685991' already exists"
  }
}
```

## 12. How to Run the Application
```powershell
cd D:\hcl\Day-30\day30-validation-error-handling
mvn spring-boot:run
```

## 13. How to Test the Endpoints
```powershell
cd D:\hcl\Day-30\day30-validation-error-handling
mvn test
```

## 14. Common Errors and Solutions
- **`ConstraintViolationException` not triggered on `@PathVariable`:** Add `@Validated` at the controller class level.
- **Validation groups not running:** Use Spring's `@Validated(CreateGroup.class)` instead of `@Valid`, because `@Valid` does not accept group classes.
- **500 leaking stack trace:** Always catch `Exception.class` in `@RestControllerAdvice` and return a generic `ProblemDetail` message.

## 15. Interview Questions and Answers
1. **Difference between `@Valid` and `@Validated`?** `@Valid` is standard Jakarta Bean Validation (supports nested object validation with `@Valid`); `@Validated` is Spring-specific and supports **validation groups** and **method-level parameter validation**.
2. **Why `ProblemDetail` (RFC 7807)?** It standardizes error payloads (`type`, `title`, `status`, `detail`, `instance`) across microservices.
3. **Why return `true` for `null` in `IsbnValidator`?** So `@NotBlank` controls whether the field is required, and `@ValidIsbn` only checks format/checksum when a value is present (making it reusable for `PATCH` DTOs).

## 16. What I Learned
- Building real checksum validators (`@ValidIsbn`) and cross-field class-level validators (`@ValidAuctionSchedule`).
- Returning consistent `ProblemDetail` responses with field-level `errors` and never leaking internal stack traces.
