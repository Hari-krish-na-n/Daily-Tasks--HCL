# Day 27: REST Design Principles

## 1. Day Number and Title
**Day 27 — REST Design Principles (School Library API, Anti-Pattern Critique & AuctionHub API Contract)**

## 2. Learning Objectives
- Design predictable, resource-oriented REST APIs using plural nouns, HTTP verbs, and `/api/v1` URI versioning.
- Distinguish **safe** vs **idempotent** HTTP methods and understand **statelessness** and **HATEOAS**.
- Select accurate HTTP status codes (`200`, `201`, `204`, `400`, `401`, `403`, `404`, `409`, `422`, `500`).
- Spot and refactor poorly designed RPC-style endpoints into clean RESTful routes.
- Document both **implemented** and **proposed** REST endpoints for **AuctionHub** without inventing backend behavior.

## 3. Concepts Covered
- Resource vs Action naming (nouns vs verbs)
- Safe (`GET`) vs Idempotent (`GET`, `PUT`, `DELETE`) vs Non-Idempotent (`POST`)
- Stateless client-server communication with JWT headers
- HATEOAS awareness (`Location` header and link relations)
- URI, query parameter, custom header, and media-type versioning
- Nested resources for `1:N` ownership (`/authors/{authorId}/books`, `/members/{memberId}/borrowings`)
- Semantic `4xx`/`5xx` error responses (`409 Conflict` vs `422 Unprocessable Content`)

## 4. Project Structure

```text
Day-27/day27-rest-design-principles/
├── README.md
└── docs/
    └── REST_API_DESIGN.md
```

*(Day 27 is a design and specification exercise; executable Spring Boot code begins in Day 26 and continues in Day 28–29.)*

## 5. Implementation Explanation
The full design tables and explanations live in [docs/REST_API_DESIGN.md](./docs/REST_API_DESIGN.md):
- **Part A (School Library API):** Covers `Books`, `Authors`, `Members`, and `Borrowings` with pagination, search, filtering, and nested endpoints (`/api/v1/authors/{authorId}/books`, `/api/v1/members/{memberId}/borrowings`).
- **Part B (Critique of 12 Bad APIs):** Refactors anti-patterns such as `GET /deleteBook?id=5` -> `DELETE /api/v1/books/5`, `POST /getBookDetails` -> `GET /api/v1/books/5`, and `200 OK` error wrappers -> `404 Not Found`.
- **Part C (AuctionHub API Design):** Maps **Authentication**, **Users**, **Products**, **Admin Review**, **Auctions**, **Bids**, **Watchlist**, and **Payments**, transparently marking which endpoints already exist in `ONLINE Auction System/backend` and which are **Proposed (Not Yet Implemented)**.

## 6. Important HTTP Semantics & Status Codes
- `200 OK`: Successful `GET`, `PUT`, or `PATCH` returning a representation.
- `201 Created`: Resource successfully created by `POST` (accompanied by `Location` header).
- `204 No Content`: Successful `DELETE` with an empty response body.
- `400 Bad Request`: Malformed JSON or missing required field format.
- `401 Unauthorized` vs `403 Forbidden`: `401` = missing/invalid JWT; `403` = valid JWT, insufficient role (`BUYER` calling `/api/v1/admin/...`).
- `404 Not Found`: Resource ID or nested parent-child relation does not exist.
- `409 Conflict`: Duplicate unique field (email/ISBN) or invalid lifecycle state (bidding on closed auction).
- `422 Unprocessable Content`: Syntactically valid JSON violating domain rules (e.g., auction scheduled < 7 days ahead, bid below minimum increment).

## 7. API Endpoint Table (Quick Preview)
See full tables in [docs/REST_API_DESIGN.md](./docs/REST_API_DESIGN.md):
- School Library: `GET/POST /api/v1/books`, `GET/PUT/PATCH/DELETE /api/v1/books/{id}`, `GET /api/v1/authors/{authorId}/books`, `POST /api/v1/members/{memberId}/borrowings`.
- AuctionHub: `/api/v1/auth/*`, `/api/v1/seller/products/*`, `/api/v1/admin/products/*`, `/api/v1/admin/auctions/schedule`, `/api/v1/auctions`, plus proposed `/api/v1/auctions/{auctionId}/bids`, `/api/v1/watchlist/*`, and `/api/v1/payments/*`.

## 8. Sample Request & Response JSON

### Create Book (`POST /api/v1/books`)
Request:
```json
{
  "title": "Modern Java Architecture",
  "author": "Ananya Rao",
  "isbn": "978-0-1000-0001-1",
  "category": "Programming",
  "price": 650.00,
  "publishedYear": 2024
}
```
Response (`201 Created`, `Location: /api/v1/books/1`):
```json
{
  "id": 1,
  "title": "Modern Java Architecture",
  "author": "Ananya Rao",
  "isbn": "978-0-1000-0001-1",
  "category": "Programming",
  "price": 650.00,
  "publishedYear": 2024
}
```

### AuctionHub Scheduling Business Rule Error (`422 Unprocessable Content`)
```json
{
  "status": 422,
  "error": "Unprocessable Content",
  "message": "Auction start time must be at least 7 full days after scheduling timestamp",
  "path": "/api/v1/admin/auctions/schedule"
}
```

## 9. How to Review / Validate
Because Day 27 is a design specification:
1. Open [docs/REST_API_DESIGN.md](./docs/REST_API_DESIGN.md).
2. Verify every endpoint uses plural nouns, `/api/v1`, appropriate HTTP verbs, and exact status codes.
3. Cross-check AuctionHub endpoints against `ONLINE Auction System/backend/src/main/java/com/auctionhub/controller/`.

## 10. How to Use With Postman (Design Contract)
Import or mirror these contracts directly in Postman when testing **Day 28** and **Day 29** (which implement the School Library Books API and AuctionHub in-memory Product API designed here).

## 11. Common Mistakes and Solutions
| Mistake | Fix |
|---|---|
| Using `GET` for delete/create operations | Restrict `GET` strictly to read-only safe queries; use `POST`/`DELETE`. |
| Returning `200 OK` with `"success": false` | Return real `4xx`/`5xx` HTTP status codes so clients and gateways detect failures. |
| Mixing `PUT` and `PATCH` | Use `PUT` for full replacement and `PATCH` for partial field updates. |
| Returning `401` when role is forbidden | Return `401` for unauthenticated requests and `403` when authenticated without permission. |

## 12. Interview Questions and Answers
1. **What is the difference between safe and idempotent HTTP methods?**  
   *Safe* means zero server-state mutation (`GET`). *Idempotent* means repeating the exact same request $N$ times produces the same final server state as executing it once (`GET`, `PUT`, `DELETE`, unlike `POST`).
2. **When should you return `409 Conflict` vs `422 Unprocessable Content`?**  
   Use `409` for state/uniqueness collisions (duplicate ISBN/email, auction already closed) and `422` when syntax/JSON types are valid but domain validation fails (e.g., auction scheduled fewer than 7 days in advance).
3. **Why use nested URIs like `/api/v1/authors/{authorId}/books`?**  
   They make `1:N` parent-child ownership explicit in the URL and let the API return `404` when the parent author doesn't exist or doesn't own the child book.

## 13. What I Learned
- Clean REST contracts separate *what* the resource is (URI noun) from *what operation* happens (HTTP verb).
- Designing the contract upfront (Day 27) eliminates ambiguous routes before writing a single Spring controller in Day 28 and Day 29.
