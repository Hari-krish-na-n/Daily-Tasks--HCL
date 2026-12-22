# Day 31 – API Documentation (OpenAPI 3.0 & Swagger UI)

## 1. Assignment Title
**Day 31 – API Documentation with SpringDoc OpenAPI 3.0 & Swagger UI**

## 2. Objective
- Integrate SpringDoc OpenAPI into the Books Management API and AuctionHub endpoints.
- Document every endpoint with descriptions, parameters, examples, status codes, and JWT Bearer security.
- Expose Swagger UI at `http://localhost:8080/swagger-ui/index.html` and OpenAPI JSON at `http://localhost:8080/v3/api-docs`.
- Export the live OpenAPI specification to [`docs/openapi.json`](docs/openapi.json).

## 3. Concepts Learned
- **OpenAPI 3.0 vs Swagger UI:** OpenAPI is the machine-readable YAML/JSON specification standard describing endpoints, schemas, and security. Swagger UI is the interactive web interface that renders that specification so developers can explore and execute requests.
- **Code-First vs Contract-First:**
  - *Code-First:* Write Spring Boot controllers/DTOs and generate `openapi.json` automatically via SpringDoc (used here).
  - *Contract-First:* Write `openapi.yaml` first, agree on it with frontend/QA teams, and generate server stubs/client SDKs from it.
- **Bearer JWT Security Scheme:** Adding `SecurityScheme.Type.HTTP` (`scheme = "bearer"`, `bearerFormat = "JWT"`) adds an **Authorize** button in Swagger UI for secured endpoints.

## 4. Technologies Used
- Java 21
- Spring Boot 3.4.5
- `springdoc-openapi-starter-webmvc-ui` 2.8.6
- Bean Validation & RFC 7807 `ProblemDetail`
- JUnit 5 & MockMvc

## 5. Folder Structure
```text
Day-31/day31-api-documentation/
├── pom.xml
├── README.md
├── docs/
│   └── openapi.json
└── src/
    ├── main/java/com/auctionhub/day31/
    │   ├── Day31ApiDocumentationApplication.java
    │   ├── config/OpenApiConfig.java
    │   ├── books/{controller,dto,model,repository,service,validation}/
    │   ├── auctionhub/AuctionHubController.java
    │   └── exception/{BookNotFoundException,DuplicateIsbnException,ResourceNotFoundException,GlobalExceptionHandler}.java
    ├── main/resources/application.yml
    └── test/java/com/auctionhub/day31/Day31OpenApiTest.java
```

## 6. Implementation Explanation
- **`OpenApiConfig`:** Declares API title `Books Management API`, version `1.0`, contact `Hari Krishnan`, tags (`Books`, `Authors`, `AuctionHub`), and `bearerAuth` HTTP Bearer JWT scheme.
- **`BookController` & `AuthorController`:** Annotated with `@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`, `@Schema`, and `@ExampleObject`.
- **`AuctionHubController`:** Documents registration, login, product submission, admin review, auction scheduling, bid placement, auction results, and payments (with `@SecurityRequirement(name = "bearerAuth")` on secured endpoints).
- Note: These AuctionHub endpoints are standalone OpenAPI contract demonstrations separate from the Books API; the `login` endpoint returns a placeholder token string for Swagger testing.

## 7. Important Annotations
- `@Tag`, `@Operation`, `@ApiResponse`, `@ApiResponses`, `@Parameter`, `@Schema`, `@ExampleObject`, `@SecurityRequirement`

## 8. API Endpoints
### Books & Authors
- `GET /api/v1/books`
- `GET /api/v1/books/{id}`
- `POST /api/v1/books`
- `PUT /api/v1/books/{id}`
- `PATCH /api/v1/books/{id}`
- `DELETE /api/v1/books/{id}`
- `GET /api/v1/books/search?title=...`
- `GET /api/v1/authors/{authorId}/books`

### AuctionHub
- `POST /api/v1/auctionhub/auth/register` (Public)
- `POST /api/v1/auctionhub/auth/login` (Public)
- `POST /api/v1/auctionhub/products` (Bearer JWT, `SELLER`)
- `PATCH /api/v1/auctionhub/admin/products/{id}/review` (Bearer JWT, `ADMIN`)
- `POST /api/v1/auctionhub/auctions/schedule` (Bearer JWT, `SELLER`/`ADMIN`)
- `POST /api/v1/auctionhub/bids` (Bearer JWT, `BIDDER`)
- `GET /api/v1/auctionhub/auctions/{id}/results` (Public)
- `POST /api/v1/auctionhub/payments` (Bearer JWT, `BIDDER`)

## 9. Sample Request JSON
```json
{
  "authorId": 1,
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
  "id": 104,
  "authorId": 1,
  "title": "Domain-Driven Design",
  "author": "Eric Evans",
  "isbn": "9780321125217",
  "category": "Architecture",
  "price": 59.99,
  "publishedYear": 2003
}
```

## 11. Error Response Examples
Returns RFC 7807 `ProblemDetail` (`application/problem+json`) for `400`, `404`, `405`, `409`, and `500`.

## 12. How to Run the Application
```powershell
cd D:\hcl\Day-31\day31-api-documentation
mvn spring-boot:run
```
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

## 13. How to Test & Validate OpenAPI Specification
```powershell
mvn test
```
To validate `docs/openapi.json` externally (not pre-run by this repo):
- **Swagger Editor:** Paste `docs/openapi.json` into https://editor.swagger.io/
- **CLI (if Node.js is installed):** `npx @redocly/cli lint docs/openapi.json`

## 14. Common Errors and Solutions
- **Swagger UI returns 404:** Ensure `springdoc-openapi-starter-webmvc-ui` version matches Spring Boot 3.4.x (`2.8.x`).
- **Authorize button missing:** Define `SecurityScheme` inside `OpenAPI.components(...)` and attach `@SecurityRequirement(name = "bearerAuth")`.

## 15. Interview Questions and Answers
1. **Difference between OpenAPI and Swagger UI?** OpenAPI is the spec standard; Swagger UI is a tool that renders and executes requests from that spec.
2. **Code-first vs contract-first?** Code-first generates specs from Java annotations; contract-first designs the OpenAPI file before coding.

## 16. What I Learned
- Configuring SpringDoc OpenAPI 3.0 with tags, examples, `ProblemDetail` error schemas, and Bearer JWT authorization.

## Swagger Screenshots Checklist
- [ ] Swagger UI overview showing `Books`, `Authors`, and `AuctionHub` tags
- [ ] Expanded `POST /api/v1/books` showing request example and `201`/`400`/`409` responses
- [ ] **Authorize** dialog showing HTTP Bearer JWT input
- [ ] `/v3/api-docs` JSON output
