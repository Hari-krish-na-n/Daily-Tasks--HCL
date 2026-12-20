# Day 29 – RESTful API Development (Part 2)

## 1. Day Number and Title
**Day 29 – RESTful API Development Part 2 (Content Negotiation, PATCH, Nested Resources & Versioning)**

## 2. Learning Objectives
- Support both **JSON** (`application/json`) and **XML** (`application/xml`) via HTTP `Accept` and `Content-Type` negotiation.
- Understand `produces`, `consumes`, `406 Not Acceptable`, and `415 Unsupported Media Type`.
- Implement safe `PATCH` partial updates without overwriting omitted fields.
- Expose and validate nested parent-child resources (`/api/v1/authors/{authorId}/books/{bookId}`, `/api/v1/categories/{categoryId}/products`).
- Apply URI versioning (`/api/v1/...`) and compare alternative versioning strategies.

## 3. Concepts Covered
- **Accept vs Content-Type:** `Accept` tells the server what representation the client wants *back* (`406 Not Acceptable` if unsupported). `Content-Type` tells the server what format the client is *sending* in the request body (`415 Unsupported Media Type` if unsupported).
- **PUT vs PATCH:** `PUT` replaces the entire resource (`BookRequest` requires all fields), whereas `PATCH` updates only provided fields (`BookPatchRequest` leaves `null`/omitted fields unchanged).
- **Nested Resources:** Expresses `1:N` ownership (`/authors/{authorId}/books`, `/categories/{categoryId}/products`) and verifies both parent existence and child ownership (`404 Not Found` on mismatch).
- **API Versioning Options:** URI (`/api/v1/books`, used here), query parameter (`/api/books?version=1`), custom header (`X-API-Version: 1`), and media-type (`Accept: application/vnd.auctionhub.v1+json`).

## 4. Project Structure

```text
Day-29/day29-restful-api-development/
├── pom.xml
├── README.md
├── postman/
│   └── Day-29-Books-API.postman_collection.json
└── src/
    ├── main/
    │   ├── java/com/auctionhub/day29/
    │   │   ├── Day29RestApiApplication.java
    │   │   ├── author/{controller,dto,model,repository}/
    │   │   ├── book/{controller,dto,model,repository,service}/
    │   │   ├── category/{controller,dto,model,repository}/
    │   │   ├── product/{controller,dto,model,repository,service}/
    │   │   └── exception/{ApiErrorResponse,GlobalExceptionHandler,ResourceNotFoundException}.java
    │   └── resources/application.yml
    └── test/java/com/auctionhub/day29/Day29RestApiTests.java
```

## 5. Implementation Explanation
- Added `jackson-dataformat-xml` in `pom.xml` so Spring Boot automatically registers `MappingJackson2XmlHttpMessageConverter`.
- Annotated controllers with `produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}` and `consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}`.
- Added `GlobalExceptionHandler` handlers for `HttpMediaTypeNotAcceptableException` (`406`) and `HttpMediaTypeNotSupportedException` (`415`).
- `AuthorController` and `CategoryController` validate parent-child relationships before returning nested DTO lists/items.

## 6. Important Spring Annotations
- `@GetMapping(produces = ...)` / `@PostMapping(consumes = ..., produces = ...)`
- `@PatchMapping`, `@PathVariable`, `@RequestParam`, `@RequestBody`, `@Valid`
- `@RestControllerAdvice`, `@ExceptionHandler`

## 7. API Endpoint Table

| Method | Endpoint | Operation | Status Codes |
|---|---|---|---|
| `GET` | `/api/v1/books` / `/api/v1/books/{id}` | List or fetch books (JSON/XML) | `200`, `404`, `406` |
| `POST` / `PUT` / `PATCH` / `DELETE` | `/api/v1/books` & `/api/v1/books/{id}` | Create, replace, patch, delete book | `200`, `201`, `204`, `400`, `404`, `415` |
| `GET` | `/api/v1/authors/{authorId}/books` | List books belonging to author | `200`, `404`, `406` |
| `GET` | `/api/v1/authors/{authorId}/books/{bookId}` | Fetch single book if owned by author | `200`, `404`, `406` |
| `GET` / `PATCH` | `/api/v1/products/{id}` | Educational AuctionHub Product JSON/XML + partial update | `200`, `404`, `406`, `415` |
| `GET` | `/api/v1/categories/{categoryId}/products` | Nested AuctionHub products by category | `200`, `404`, `406` |

## 8. Sample Request and Response JSON / XML

### `GET /api/v1/books/1` (`Accept: application/xml`)
```xml
<BookResponse>
  <id>1</id>
  <authorId>1</authorId>
  <title>Modern Java Architecture</title>
  <author>Ananya Rao</author>
  <isbn>978-0-1000-0001-1</isbn>
  <category>Programming</category>
  <price>650.00</price>
  <publishedYear>2024</publishedYear>
</BookResponse>
```

### `PATCH /api/v1/books/2` (`Content-Type: application/json`)
Request:
```json
{
  "price": 450.00
}
```
Response (`200 OK`, title/author/year preserved):
```json
{
  "id": 2,
  "authorId": 2,
  "title": "Spring Boot Microservices Lab",
  "author": "Karthik Menon",
  "isbn": "978-0-1000-0002-2",
  "category": "Spring Boot",
  "price": 450.00,
  "publishedYear": 2025
}
```

## 9. How to Run the Application
```powershell
mvn test
mvn spring-boot:run
```

## 10. How to Test with Postman
1. Start the app (`mvn spring-boot:run`).
2. Import [Day-29-Books-API.postman_collection.json](./postman/Day-29-Books-API.postman_collection.json).
3. Run the collection — built-in `pm.test` scripts assert `200`, `201`, `204`, `404`, `406`, and `415` responses automatically.

## 11. Common Errors and Solutions
| Error | Cause | Solution |
|---|---|---|
| `406 Not Acceptable` | Unsupported `Accept` header (e.g., `text/plain`) | Send `Accept: application/json` or `Accept: application/xml`. |
| `415 Unsupported Media Type` | Unsupported `Content-Type` (e.g., `text/plain`) | Send `Content-Type: application/json` or `Content-Type: application/xml`. |
| `404` on `/authors/1/books/2` | Book `2` belongs to Author `2`, not Author `1` | Query `/api/v1/authors/1/books` to see valid child IDs (`1`, `4`). |

## 12. Interview Questions and Answers
1. **What is the difference between `Accept` and `Content-Type`?**  
   `Accept` negotiates the *response* format (`406` if unsupported); `Content-Type` declares the *request body* format (`415` if unsupported).
2. **Why is `PATCH` trickier than `PUT` in Java DTOs?**  
   `PATCH` only updates non-null fields supplied by the client, so omitting a field must leave the existing entity property intact instead of resetting it to `null`.

## 13. What I Learned
- Implementing multi-format content negotiation, null-safe `PATCH` updates, and validated nested parent-child REST endpoints in Spring Boot.
