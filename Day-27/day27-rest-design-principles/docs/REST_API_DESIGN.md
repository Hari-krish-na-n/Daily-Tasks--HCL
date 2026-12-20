# REST API Design Specification (Day 27)

This document establishes resource-oriented REST API design standards across two domains:
1. **Part A & Part B:** A **School Library REST API** design and a critique of 12 common REST anti-patterns.
2. **Part C:** The **AuctionHub REST API Design**, mapped transparently against what is currently **Implemented** in `ONLINE Auction System/backend` versus **Proposed (Not Yet Implemented)** endpoints.

---

## 1. Core REST Design Principles

### 1.1 Resource vs Action (Nouns, Not Verbs)
REST models a system as **resources** (nouns such as `/books`, `/auctions`, `/bids`) rather than RPC-style **actions** (`/getAllBooks`, `/createAuction`, `/placeBidNow`). The HTTP method (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) already expresses the verb/operation.

### 1.2 Safe Methods
A method is **safe** if calling it does not modify server state (read-only):
- **`GET`** (and `HEAD`, `OPTIONS`) — safe to cache, prefetch, and retry automatically.
- `POST`, `PUT`, `PATCH`, `DELETE` — **not safe**, because they create, replace, update, or remove state.

### 1.3 Idempotent Methods
A method is **idempotent** if executing the exact same request 1 time or $N$ times leaves the server in the **same final state** (ignoring response timestamps/codes):
- **`GET`**: Idempotent (always reads without changing state).
- **`PUT`**: Idempotent (replacing `/books/5` with the same full payload twice produces the same book state).
- **`DELETE`**: Idempotent (deleting `/books/5` once removes it; calling it again leaves it deleted — often returning `404 Not Found` on the second call, though server state does not change further).
- **`POST`**: **Not idempotent** (calling `POST /books` twice creates 2 separate book resources).
- **`PATCH`**: Not guaranteed idempotent in all cases (e.g., an increment operation would not be idempotent, whereas setting `"price": 450.00` is practically idempotent).

### 1.4 Statelessness
Every HTTP request from the client must carry all context required to understand and authenticate it (e.g., `Authorization: Bearer <JWT>`, query filters, `Accept` header). The server does not store conversational session state in memory between requests, allowing horizontal scaling across instances.

### 1.5 HATEOAS Awareness (Hypermedia as the Engine of Application State)
HATEOAS embeds hypermedia links (`_links`) inside responses so clients can discover valid next actions dynamically (e.g., returning `"next": "/api/v1/auctions/10/bids"` or `"self": "/api/v1/books/1"`). Even when building pragmatic JSON APIs without full HAL payloads, returning `Location` headers on `201 Created` follows this hypermedia mindset.

### 1.6 API Versioning
Public APIs evolve over time without breaking existing consumers. Common strategies:
- **URI Versioning (Adopted Here):** `/api/v1/books`, `/api/v1/auctions` — explicit, browser/Postman friendly, easy to route.
- **Query Parameter Versioning:** `/api/books?version=1`.
- **Custom Header Versioning:** `X-API-Version: 1`.
- **Media Type (Content Negotiation) Versioning:** `Accept: application/vnd.auctionhub.v1+json`.

---

## 2. Part A — School Library REST API Design (`/api/v1`)

### Resources Identified
- **Books** (`/api/v1/books`)
- **Authors** (`/api/v1/authors`)
- **Members** (`/api/v1/members`)
- **Borrowings** (`/api/v1/borrowings` + member-scoped `/api/v1/members/{memberId}/borrowings`)

### Design Table

| Resource | Method | URI | Purpose | Request Body | Success Response | Error Codes |
|---|---|---|---|---|---|---|
| Books | `GET` | `/api/v1/books?category={cat}&page={p}&size={s}` | List/filter books | None | `200 OK` (paged list) | `400`, `500` |
| Books | `GET` | `/api/v1/books/search?title={kw}` | Search books by title | None | `200 OK` (matching books) | `400`, `500` |
| Books | `GET` | `/api/v1/books/{bookId}` | Get single book details | None | `200 OK` (book object) | `404`, `500` |
| Books | `POST` | `/api/v1/books` | Register new book | Full book JSON | `201 Created` + `Location` | `400`, `409` (duplicate ISBN), `422`, `500` |
| Books | `PUT` | `/api/v1/books/{bookId}` | Full replacement of book | Complete book JSON | `200 OK` (updated book) | `400`, `404`, `422`, `500` |
| Books | `PATCH` | `/api/v1/books/{bookId}` | Partial update (e.g., `price`) | Partial fields JSON | `200 OK` (updated book) | `400`, `404`, `422`, `500` |
| Books | `DELETE` | `/api/v1/books/{bookId}` | Remove a book | None | `204 No Content` | `404`, `409` (active loan), `500` |
| Authors | `GET` | `/api/v1/authors` | List all authors | None | `200 OK` | `500` |
| Authors | `POST` | `/api/v1/authors` | Create a new author | Author JSON | `201 Created` + `Location` | `400`, `422`, `500` |
| Authors → Books *(Nested)* | `GET` | `/api/v1/authors/{authorId}/books` | Get all books by an author | None | `200 OK` (list) | `404` (author missing), `500` |
| Authors → Books *(Nested)* | `GET` | `/api/v1/authors/{authorId}/books/{bookId}` | Get specific book of author | None | `200 OK` (book) | `404` (author/book mismatch), `500` |
| Members | `GET` | `/api/v1/members/{memberId}` | Retrieve member profile | None | `200 OK` | `401`, `403`, `404` |
| Members | `POST` | `/api/v1/members` | Enroll new library member | Member registration JSON | `201 Created` + `Location` | `400`, `409` (email exists) |
| Members | `PATCH` | `/api/v1/members/{memberId}` | Update phone or status | `{ "status": "SUSPENDED" }` | `200 OK` | `400`, `403`, `404` |
| Members → Borrowings *(Nested)* | `GET` | `/api/v1/members/{memberId}/borrowings?status=ACTIVE` | List borrowings of member | None | `200 OK` | `404` |
| Members → Borrowings *(Nested)* | `POST` | `/api/v1/members/{memberId}/borrowings` | Issue book to member | `{ "bookId": 12, "dueDate": "2027-01-05" }` | `201 Created` + `Location` | `404`, `409` (book out of stock), `422` |
| Borrowings | `PATCH` | `/api/v1/borrowings/{borrowingId}` | Mark borrowing returned | `{ "status": "RETURNED", "returnedAt": "..." }` | `200 OK` | `404`, `409` (already returned) |

---

## 3. Part B — Critique of 12 Badly Designed REST APIs

| # | Bad Endpoint | Corrected REST Endpoint | Why the Corrected Version Is Better |
|---|---|---|---|
| 1 | `GET /deleteBook?id=5` | `DELETE /api/v1/books/5` | `GET` is supposed to be safe and read-only; bots or caches prefetching `GET` URLs could delete data. Using `DELETE` with a path resource ID `/books/5` and `/api/v1` follows HTTP semantics. |
| 2 | `POST /getBookDetails` | `GET /api/v1/books/5` | Reading data should use safe, cacheable `GET`, not `POST` with an RPC verb in the URI. |
| 3 | `GET /createNewUser?name=Abi` | `POST /api/v1/users` *(JSON body)* | Creation changes server state (non-safe, non-idempotent), and query params leak sensitive attributes into server logs/browser history. Use `POST` + JSON request body. |
| 4 | `PUT /api/v1/book` *(singular)* | `PUT /api/v1/books/{id}` *(plural + ID)* | Collection nouns must be plural (`/books`), and `PUT` targets a specific identifiable resource (`/books/{id}`) rather than an ambiguous singular collection. |
| 5 | `POST /api/v1/books/5/updatePrice` | `PATCH /api/v1/books/5` | Action verbs like `updatePrice` break resource orientation. `PATCH` natively represents partial modification of `/books/5` (`{ "price": 450.00 }`). |
| 6 | `GET /api/v1/books/getAllByAuthorId?authorId=3` | `GET /api/v1/authors/3/books` | Expressing parent-child ownership through nested URIs (`/authors/3/books`) cleanly models the `1:N` relationship without verb clutter. |
| 7 | `POST /api/v1/auctions/10/place_bid_action` | `POST /api/v1/auctions/10/bids` | Replace snake_case action names with the sub-resource collection `/bids`. `POST` onto `/bids` clearly means "create a new bid on auction 10." |
| 8 | `GET /api/v1/books/5` returning `200 OK` with `{ "error": "Not found" }` | `GET /api/v1/books/5` returning `404 Not Found` | Never mask errors inside `200 OK`. HTTP clients, API gateways, and Postman tests rely on semantic `4xx` codes (`404 Not Found`). |
| 9 | `POST /api/v1/books` returning `200 OK` without `Location` | `POST /api/v1/books` returning `201 Created` + `Location: /api/v1/books/11` | `201 Created` explicitly signals resource creation and the `Location` header gives the client the canonical URL of the new resource. |
| 10 | `DELETE /api/v1/books/5` returning `200 OK` with verbose text | `DELETE /api/v1/books/5` returning `204 No Content` | When deletion succeeds and no payload needs to be returned, `204 No Content` is the standard minimal response. |
| 11 | `GET /api/books` *(unversioned)* | `GET /api/v1/books` | Without a version prefix, introducing breaking schema changes breaks all existing frontend and mobile consumers simultaneously. |
| 12 | `PUT /api/v1/users/9/password` with `{ "password": "secret" }` *(partial)* | `PATCH /api/v1/users/9` or `POST /api/v1/auth/reset-password` | `PUT` implies replacing the *entire* target state; for partial password/status changes, use `PATCH` or a dedicated security token flow returning `200`/`204`. |

---

## 4. Part C — AuctionHub API Design Table

> **Accuracy Note:** Implementation status below was verified directly against `ONLINE Auction System/backend/src/main/java/com/auctionhub/controller/`. Endpoints marked **Implemented** reflect the existing Spring Boot backend routes (currently rooted at `/api/...`); **Proposed (v1 Target)** marks normalized `/api/v1/...` routes and unimplemented modules (Bidding, Watchlist, Escrow Payments, User Admin endpoints).

| Resource | Status | Method | URL | Purpose | Request Body | Response Body | Success | Possible Errors | Auth / Role |
|---|---|---|---|---|---|---|---|---|---|
| Authentication | Implemented (`/api/auth/...`) | `POST` | `/api/v1/auth/register/buyer` *(current: `/api/auth/register/buyer`)* | Register new buyer account | `{ fullName, email, phoneNumber, address, password }` | `{ token, userId, role, email, fullName }` | `201 Created` *(or `200`)* | `400`, `409` (duplicate email), `500` | Public |
| Authentication | Implemented (`/api/auth/...`) | `POST` | `/api/v1/auth/register/seller` *(current: `/api/auth/register/seller`)* | Register seller + verification profile | JSON or `multipart/form-data` (profile + docs) | `{ token, userId, role, verificationStatus }` | `201 Created` | `400`, `409`, `415`, `500` | Public |
| Authentication | Implemented (`/api/auth/...`) | `POST` | `/api/v1/auth/login` *(current: `/api/auth/login`)* | Authenticate buyer/seller/admin & issue JWT | `{ email, password, role }` | `{ token, userId, role, fullName }` | `200 OK` | `400`, `401` (bad credentials), `403` (wrong role/suspended), `500` | Public |
| Authentication | Implemented (`/api/auth/me`) | `GET` | `/api/v1/auth/me` *(current: `/api/auth/me`)* | Retrieve currently authenticated user context | None | `{ userId, email, fullName, role }` | `200 OK` | `401`, `500` | Authenticated (`BUYER` / `SELLER` / `ADMIN`) |
| Users | **Proposed (Not Yet Implemented)** | `GET` | `/api/v1/users?role=SELLER&page=0&size=20` | Admin lists/searches platform users | None | Paged list of user summary DTOs (no password hashes) | `200 OK` | `401`, `403`, `400`, `500` | `ADMIN` |
| Users | **Proposed (Not Yet Implemented)** | `PATCH` | `/api/v1/users/{userId}` | Admin activates/suspends a user account | `{ "accountStatus": "SUSPENDED" }` | Updated user summary DTO | `200 OK` | `400`, `401`, `403`, `404`, `422`, `500` | `ADMIN` |
| Products | Implemented (`/api/seller/products`) | `POST` | `/api/v1/seller/products` *(current: `/api/seller/products`)* | Seller creates product draft or submission | `{ name, categoryId, description, startingPrice, reservePrice, ... }` | Product DTO (`DRAFT` status + reference number) | `201 Created` | `400`, `401`, `403`, `422`, `500` | `SELLER` |
| Products | Implemented (`/api/seller/products`) | `GET` | `/api/v1/seller/products` *(current: `/api/seller/products`)* | Seller lists own product submissions | None | Array of seller's product DTOs | `200 OK` | `401`, `403`, `500` | `SELLER` |
| Products | Implemented (`/api/seller/products/{id}`) | `PUT` | `/api/v1/seller/products/{productId}` *(current: `/api/seller/products/{productId}`)* | Seller updates editable draft/info-requested product | Complete editable product JSON | Updated product DTO | `200 OK` | `400`, `401`, `403`, `404`, `409` (locked after approval), `500` | `SELLER` (owner) |
| Products | Implemented (`/api/seller/products/{id}/submit`) | `POST` | `/api/v1/seller/products/{productId}/submit` | Transition draft to `SUBMITTED` for review | None | Updated product DTO (`SUBMITTED`) | `200 OK` | `401`, `403`, `404`, `422` (missing required docs), `500` | `SELLER` (owner) |
| Admin Review | Implemented (`/api/admin/products/...`) | `GET` | `/api/v1/admin/products/pending` *(current: `/api/admin/products/pending`)* | Admin fetches queue of submitted products | None | List of pending product submissions | `200 OK` | `401`, `403`, `500` | `ADMIN` |
| Admin Review | Implemented (`/api/admin/products/...`) | `POST` | `/api/v1/admin/products/{productId}/approve` | Approve product for auction scheduling | `{ "remarks": "Verified invoice and images" }` | Updated product (`APPROVED`) + review timestamp | `200 OK` | `400`, `401`, `403`, `404`, `409`, `500` | `ADMIN` |
| Admin Review | Implemented (`/api/admin/products/...`) | `POST` | `/api/v1/admin/products/{productId}/reject` | Reject product with mandatory remarks | `{ "remarks": "Ownership proof missing" }` | Updated product (`REJECTED`) | `200 OK` | `400`, `401`, `403`, `404`, `422` (blank reason), `500` | `ADMIN` |
| Auctions | Implemented (`/api/admin/auctions/schedule`) | `POST` | `/api/v1/admin/auctions/schedule` *(current: `/api/admin/auctions/schedule`)* | Admin schedules approved product (7-day minimum rule) | `{ productId, title, startTime, endTime, startingPrice, reservePrice, minIncrement }` | Scheduled auction DTO (`UPCOMING`) | `201 Created` | `400`, `401`, `403`, `404`, `409` (already scheduled), `422` (< 7 days advance), `500` | `ADMIN` |
| Auctions | Implemented (`/api/auctions`) | `GET` | `/api/v1/auctions?status=LIVE&category=...` *(current: `/api/auctions`)* | Public discovery of upcoming/live/completed auctions | None | Paged list of auction DTOs | `200 OK` | `400`, `500` | Public |
| Auctions | Implemented (`/api/admin/auctions/{id}/cancel`) | `POST` | `/api/v1/admin/auctions/{auctionId}/cancel` | Admin cancels scheduled/live auction | `{ "reason": "..." }` | Updated auction (`CANCELLED`) | `200 OK` | `401`, `403`, `404`, `409` (already closed), `500` | `ADMIN` |
| Bids | **Proposed (Not Yet Implemented)** | `POST` | `/api/v1/auctions/{auctionId}/bids` | Buyer places manual or max proxy bid | `{ "bidAmount": 55000.00, "maxAutoBid": 70000.00 }` | Created bid DTO + updated highest bid + endTime (anti-sniping) | `201 Created` | `400`, `401`, `403`, `404`, `409` (auction not `LIVE`/outbid), `422` (below min increment), `500` | `BUYER` |
| Bids | **Proposed (Not Yet Implemented)** | `GET` | `/api/v1/auctions/{auctionId}/bids` | View anonymized bid history of an auction | None | Ordered list of bid DTOs | `200 OK` | `404`, `500` | Public / `BUYER` |
| Watchlist | **Proposed (Not Yet Implemented)** | `POST` | `/api/v1/watchlist/{auctionId}` | Add auction to buyer's watchlist | None | `{ watchlistId, auctionId, addedAt }` | `201 Created` | `401`, `403`, `404`, `409` (already watched), `500` | `BUYER` |
| Watchlist | **Proposed (Not Yet Implemented)** | `GET` | `/api/v1/watchlist` | List auctions watched by logged-in buyer | None | List of watched auction summaries | `200 OK` | `401`, `403`, `500` | `BUYER` |
| Watchlist | **Proposed (Not Yet Implemented)** | `DELETE` | `/api/v1/watchlist/{auctionId}` | Remove auction from buyer's watchlist | None | Empty body | `204 No Content` | `401`, `403`, `404`, `500` | `BUYER` |
| Payments | **Proposed (Not Yet Implemented)** | `POST` | `/api/v1/auctions/{auctionId}/payments` | Winning buyer initiates simulated escrow payment (`HELD`) | `{ "paymentMethod": "SIMULATED_ESCROW" }` | `{ paymentId, auctionId, amount, status: "HELD" }` | `201 Created` | `400`, `401`, `403` (not winner), `404`, `409` (already paid), `422`, `500` | `BUYER` (winner) |
| Payments | **Proposed (Not Yet Implemented)** | `PATCH` | `/api/v1/payments/{paymentId}` | Release escrow (`RELEASED`) upon delivery confirmation or refund (`REFUNDED`) | `{ "paymentStatus": "RELEASED" }` | Updated payment DTO | `200 OK` | `400`, `401`, `403`, `404`, `409` (invalid state transition), `500` | `BUYER` / `ADMIN` |
