# Day 28 – RESTful API Development (Part 1)

## 1. Day Number and Title
**Day 28 – RESTful API Development Part 1 (Books API + Educational AuctionHub Product API)**

## 2. Learning Objectives
- Build REST controllers using Spring Boot Web (`@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`).
- Bind path variables (`@PathVariable`), query parameters (`@RequestParam`), and validated request bodies (`@Valid @RequestBody`).
- Separate internal in-memory models from public Java `record` DTOs.
- Return proper `ResponseEntity` status codes (`200 OK`, `201 Created` + `Location` header, `204 No Content`, `400 Bad Request`, `404 Not Found`).

## 3. Concepts Covered
- Layered architecture (`controller` → `service` → `repository` → `model`/`dto`)
- Constructor injection and Bean Validation (`jakarta.validation.constraints.*`)
- Thread-safe in-memory storage (`ConcurrentHashMap` + `AtomicLong`) without JPA/database
- Centralized error handling (`@RestControllerAdvice`)

## 4. Project Structure

```text
Day-28/day28-restful-api-development/
├── pom.xml
├── README.md
├── postman/
│   └── Day-28-Books-API.postman_collection.json
└── src/
    ├── main/
    │   ├── java/com/auctionhub/day28/
    │   │   ├── Day28RestApiApplication.java
    │   │   ├── book/{controller,dto,model,repository,service}/
    │   │   ├── product/{controller,dto,model,repository,service}/
    │   │   └── exception/{ApiErrorResponse,GlobalExceptionHandler,ResourceNotFoundException}.java
    │   └── resources/application.yml
    └── test/java/com/auctionhub/day28/Day28RestApiTests.java
```

## 5. Implementation Explanation
- **Part A (Books API):** `BookController` exposes `/api/v1/books` for listing, category filtering, title search, creation with `Location` header, full `PUT` replacement, partial `PATCH`, and `DELETE`.
- **Part B (Educational AuctionHub Product API):** `ProductController` exposes `/api/v1/products` backed by an in-memory `ProductRepository`. This is an educational module separate from the database-backed `ONLINE Auction System` backend.
- **Part C (Postman):** Ready-to-import collection in `postman/Day-28-Books-API.postman_collection.json`.

## 6. Important Spring Annotations
- `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`
- `@PathVariable`, `@RequestParam`, `@RequestBody`, `@Valid`
- `@RestControllerAdvice`, `@ExceptionHandler`

## 7. API Endpoint Table

### Books API (`/api/v1/books`)
| Method | Endpoint | Operation | Success Status |
|---|---|---|---|
| `GET` | `/api/v1/books` | Get all books | `200 OK` |
| `GET` | `/api/v1/books?category={value}` | Filter books by category | `200 OK` |
| `GET` | `/api/v1/books/search?title={value}` | Search books by title | `200 OK` |
| `GET` | `/api/v1/books/{id}` | Get book by ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/v1/books` | Create book | `201 Created` + `Location` |
| `PUT` | `/api/v1/books/{id}` | Replace book | `200 OK` / `404 Not Found` |
| `PATCH` | `/api/v1/books/{id}` | Partial update | `200 OK` / `404 Not Found` |
| `DELETE` | `/api/v1/books/{id}` | Delete book | `204 No Content` |

### Educational AuctionHub Product API (`/api/v1/products`)
| Method | Endpoint | Operation | Success Status |
|---|---|---|---|
| `GET` | `/api/v1/products` | List/filter products (`?category=`) | `200 OK` |
| `GET` | `/api/v1/products/{id}` | Get product by ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/v1/products` | Create product | `201 Created` + `Location` |
| `PUT` | `/api/v1/products/{id}` | Replace product | `200 OK` |
| `PATCH` | `/api/v1/products/{id}` | Partial update | `200 OK` |
| `DELETE` | `/api/v1/products/{id}` | Delete product | `204 No Content` |

## 8. Sample Request and Response JSON

### `POST /api/v1/books`
```json
{
  "title": "Distributed API Patterns",
  "author": "Rohan Kulkarni",
  "isbn": "978-0-1000-0099-9",
  "category": "Architecture",
  "price": 825.00,
  "publishedYear": 2025
}
```
Response (`201 Created`, `Location: http://localhost:8080/api/v1/books/4`):
```json
{
  "id": 4,
  "title": "Distributed API Patterns",
  "author": "Rohan Kulkarni",
  "isbn": "978-0-1000-0099-9",
  "category": "Architecture",
  "price": 825.00,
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
2. Import [Day-28-Books-API.postman_collection.json](./postman/Day-28-Books-API.postman_collection.json) into Postman.
3. Run requests in order (`Create Book` -> `Get All Books` -> `Update` -> `Delete`).

## 11. Common Errors and Solutions
| Error | Cause | Solution |
|---|---|---|
| `400 Bad Request` on `POST` | Missing `@NotBlank` / invalid `@DecimalMin` field | Inspect `fieldErrors` in the JSON response and fix invalid properties. |
| `404 Not Found` | ID does not exist in `ConcurrentHashMap` | Query `GET /api/v1/books` first to confirm valid IDs (`1`, `2`, `3`). |

## 12. Interview Questions and Answers
1. **Why return DTO records instead of entity classes directly?**  
   DTOs decouple the external API contract from internal model storage, prevent accidental field leakage, and allow distinct validation rules for `POST` vs `PATCH`.
2. **Why include the `Location` header on `201 Created`?**  
   It tells the client the exact canonical URI where the newly created resource can be fetched immediately.

## 13. What I Learned
- Building clean, layered Spring Boot REST controllers using in-memory repositories, DTO records, and structured `ResponseEntity` responses.
