# Relational Database Concepts — Beginner-Friendly Guide

**Module:** Day 18 — Relational Database Concepts  
**Author:** Hari Krishnan  
**Program:** HCL Java Training (Online Auction System Track)

---

## 1. Tables and Relationships

### What Is a Relational Database?
A **Relational Database (RDBMS)** stores data in structured **tables** (relations) made up of **rows** and **columns**, where tables are logically connected through shared identifier columns (**keys**). Instead of dumping everything into one giant spreadsheet with duplicated text, data is split into focused subject-specific tables (for example: `users`, `auctions`, `bids`) and joined together when needed using **SQL**.

### What Tables, Rows, and Columns Represent
| Concept | Formal Relational Term | Meaning | Online Auction Example |
|---|---|---|---|
| **Table** | Relation | A collection of records about one entity or subject | `bids` table stores all placed bids |
| **Row** | Tuple / Record | One single instance or entry in that table | One bid (`id = 5001`, `amount = 125000.00`) |
| **Column** | Attribute / Field | A named property with a specific data type | `amount NUMERIC(12,2)`, `bid_time TIMESTAMP` |

### How Tables Are Connected
Tables connect through matching key values:
- One table defines a unique identifier column (**Primary Key**), such as `users.id`.
- A related table stores a column pointing to that identifier (**Foreign Key**), such as `auctions.seller_id`.
- When you query an auction along with its seller's store name, the database matches `auctions.seller_id = users.id` using an SQL `JOIN`.

### Why Relationships Are Important
1. **Eliminates Data Redundancy:** A seller's `name`, `email`, and `store_name` are stored **once** in the seller table instead of repeating in every auction row.
2. **Preserves Data Consistency:** Updating a user's email in one place updates it for every auction, bid, and settlement automatically when joined.
3. **Prevents Orphaned or Broken Records:** Foreign key rules prevent inserting a bid for a nonexistent auction or deleting a user whose active records still depend on them.

---

## 2. Database Keys

Keys uniquely identify rows and link tables together safely.

### 1. Candidate Key
A **Candidate Key** is any single column (or minimal combination of columns) that **uniquely identifies every row** in a table and contains no unnecessary extra columns.

*Example (`users` table):*
- `id` is unique for every user → Candidate Key
- `username` is unique for every user → Candidate Key
- `email` (if enforced unique) → Candidate Key
- `(id, username)` is **not** minimal because `id` alone already identifies the row (it is a *superkey*, not a candidate key).

### 2. Primary Key (PK)
A **Primary Key** is the **one chosen Candidate Key** selected to serve as the main unique identifier for rows in a table.

**Rules for a Primary Key:**
1. **Unique:** No two rows can share the same PK value.
2. **NOT NULL:** Every row must have a value (missing identity is disallowed).
3. **Immutable (Best Practice):** Values should rarely or never change (which is why surrogate integer IDs like `id` or `student_id` are preferred over mutable fields like `email`).

**Why Primary Keys Must Be Unique:**
If two students shared `student_id = 101`, or two auctions shared `id = 1001`, a foreign key like `bids.auction_id = 1001` would be ambiguous — the database would not know which auction received the bid, breaking lookups, updates, and joins.

### 3. Foreign Key (FK)
A **Foreign Key** is a column (or group of columns) in a **child table** whose values must match an existing **Primary Key** (or `UNIQUE` key) value in a **parent table**.

*Example connecting `sellers` and `auctions`:*
```sql
CREATE TABLE sellers (
    user_id INT PRIMARY KEY,
    store_name VARCHAR(100) NOT NULL
);

CREATE TABLE auctions (
    id INT PRIMARY KEY,
    seller_id INT NOT NULL,
    product_name VARCHAR(150) NOT NULL,
    FOREIGN KEY (seller_id) REFERENCES sellers(user_id)
);
```

### How Referential Integrity Works
**Referential Integrity** is the RDBMS rule guaranteeing that every non-null Foreign Key value always points to an actual, existing row in the referenced parent table.

With referential integrity enforced:
- **Insert blocked:** Inserting an auction with `seller_id = 999` fails if seller `999` does not exist in `sellers`.
- **Update/Delete protected:** Deleting seller `101` fails (`ON DELETE RESTRICT`, the default) if `auctions` still has rows with `seller_id = 101` — or the database can explicitly handle it via `ON DELETE CASCADE` (delete child rows) or `ON DELETE SET NULL` where appropriate.

---

## 3. Relationship Cardinalities

**Cardinality** describes *how many* rows in Table A can link to *how many* rows in Table B.

### 1. One-to-One (1:1)
**Definition:** One record in Table A is associated with **at most one** record in Table B, and vice versa.

**Small Example (`users` ↔ `seller_profiles`):**
In the Online Auction System, not every user is a seller, and a user who *is* a seller has one store profile:
- `users`: `(id [PK], username, email, role)`
- `sellers`: `(user_id [PK, FK -> users.id], store_name, seller_rating, subscription_expiry_date)`

Making `user_id` **both Primary Key and Foreign Key** (or `UNIQUE NOT NULL FK`) guarantees that one `User` can have **at most one** `Seller` profile.

### 2. One-to-Many (1:N)
**Definition:** One record in Table A (parent) can associate with **zero, one, or many** records in Table B (child), while each record in Table B belongs to **at most one** record in Table A.

**Rule:** Always place the **Foreign Key on the "Many" (`N`) side**.

**Small Example (`sellers` → `auctions`):**
- One `Seller` can create many `Auction` listings.
- Each `Auction` belongs to exactly one `Seller` (`auctions.seller_id -> sellers.user_id`).

### 3. Many-to-Many (M:N)
**Definition:** Multiple records in Table A can relate to multiple records in Table B.

**Small Example (`students` ↔ `courses`):**
- One `Student` can enroll in many `Courses`.
- One `Course` can have many enrolled `Students`.

**Why a Junction Table Is Needed:**
A relational table cell should hold **only one atomic value** (First Normal Form). You **cannot** store a comma-separated list of `course_id`s inside `students`, nor can you add `course_1, course_2, course_3` columns cleanly without causing empty nulls and rigid limits.

**Solution — Junction (Associative / Bridge) Table (`registrations`):**
Create a third table containing Foreign Keys pointing to **both** parent tables, splitting `M:N` into two `1:N` relationships:
- `students (1)` ─── `(N) registrations (N)` ─── `(1) courses`

```sql
CREATE TABLE registrations (
    registration_id INT PRIMARY KEY,
    student_id VARCHAR(10) NOT NULL,
    course_id  VARCHAR(10) NOT NULL,
    registration_date DATE NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (course_id)  REFERENCES courses(course_id),
    UNIQUE (student_id, course_id)
);
```
Here, `registrations.student_id` links to `students`, `registrations.course_id` links to `courses`, and `UNIQUE (student_id, course_id)` prevents enrolling the same student in the exact same course twice.

---

## 4. Normalization

**Normalization** is the structured process of organizing columns and tables in a relational database to **minimize redundancy** and **prevent data anomalies** by respecting functional dependencies.

### Why Unnormalized Tables Cause Anomalies
1. **Insertion Anomaly:** Cannot add a valid new entity without faking unrelated data.  
   *Example:* Cannot add a brand-new course (`CS105 - Cloud Basics`, Fee ₹6,500) to a single `registrations` spreadsheet unless at least one student enrolls in it!
2. **Update Anomaly:** Updating one fact requires editing multiple duplicate rows; missing even one row leaves contradictory data.  
   *Example:* If `Dr. Meera Rao` moves from `CSE` to `Data Science` or changes her course fee from ₹5,000 to ₹5,500, you must update every single student row enrolled in `CS101`.
3. **Deletion Anomaly:** Deleting one record accidentally wipes out unrelated valuable facts.  
   *Example:* If the only student enrolled in `CS104` drops out and you delete their row, you also lose all information about `CS104` and its faculty member!

---

### First Normal Form (1NF)
- **Definition & Rules:**
  1. Every column holds **atomic (indivisible)** values — no comma-separated lists or arrays in a cell.
  2. No **repeating column groups** (e.g., `course1, course2, course3`).
  3. Each row is uniquely identifiable (has a Primary Key).
- **Problem Solved:** Repeating groups and multi-valued cells that break sorting, filtering, counting, and joins.
- **Before 1NF:**
  | student_id | student_name | courses |
  |---|---|---|
  | S101 | Aarav | CS101, CS102 |
- **After 1NF:**
  | student_id (PK) | course_id (PK) | student_name |
  |---|---|---|
  | S101 | CS101 | Aarav |
  | S101 | CS102 | Aarav |

---

### Second Normal Form (2NF)
- **Definition & Rules:**
  1. The table must already be in **1NF**.
  2. There must be **no Partial Dependencies** — every non-key attribute must depend on the **entire** Primary Key, not just part of a composite key.
- **What Is a Partial Dependency?**
  When a table has a composite key `(student_id, course_id)`, and an attribute like `student_name` depends **only on `student_id`** (part of the key) while `course_name` depends **only on `course_id`** (the other part of the key).
- **Problem Solved:** Redundant duplication of parent entity fields on every composite-key row.
- **Before 2NF:**  
  `registrations_1nf(student_id [PK], course_id [PK], student_name, course_name, course_fee, registration_date)`  
  (`student_name` depends only on `student_id`; `course_name, course_fee` depend only on `course_id`).
- **After 2NF:** Split partial dependencies into their own tables:
  - `students(student_id [PK], student_name)`
  - `courses(course_id [PK], course_name, course_fee)`
  - `registrations(student_id [PK, FK], course_id [PK, FK], registration_date)`

---

### Third Normal Form (3NF)
- **Definition & Rules:**
  1. The table must already be in **2NF**.
  2. There must be **no Transitive Dependencies** — no non-key column may depend on another non-key column. Every non-key column must depend *"on the key, the whole key, and nothing but the key."*
- **What Is a Transitive Dependency?**
  When Key `A` determines Non-Key `B`, and Non-Key `B` determines Non-Key `C` (`A -> B -> C`).  
  *Example:* `course_id -> faculty_id` and `faculty_id -> faculty_name, department`. Because `faculty_name` and `department` depend on `faculty_id` (a non-key attribute in `courses`), they are transitively dependent on `course_id`.
- **Problem Solved:** Duplicating lookup/master attributes (e.g., faculty details) across every course row and exposing them to update/deletion anomalies.
- **Before 3NF:**  
  `courses_2nf(course_id [PK], course_name, course_fee, faculty_id, faculty_name, department)`
- **After 3NF:** Extract the non-key determinant (`faculty_id`) into its own table:
  - `faculty(faculty_id [PK], faculty_name, department)`
  - `courses(course_id [PK], course_name, course_fee, faculty_id [FK -> faculty.faculty_id])`

---

## 5. RDBMS vs NoSQL

| Criteria | Relational Database (RDBMS) | NoSQL Database |
|---|---|---|
| **Data Structure** | Structured tables with rows and typed columns | Key-value pairs, JSON documents, wide-columns, or graphs |
| **Schema** | Fixed, predefined schema enforced on write (DDL) | Flexible / dynamic schema (schema-less or schema-on-read) |
| **Relationships** | Native Foreign Keys, normalized tables, and SQL `JOIN`s | Typically embedded nested documents or application-level references (graph DBs are specialized for links) |
| **Transactions** | Full **ACID** transactions (Atomicity, Consistency, Isolation, Durability) across multiple rows/tables | Often **BASE** / eventual consistency (though modern document DBs offer limited multi-document transactions) |
| **Scalability** | Primarily vertical scaling (scale-up CPU/RAM), plus read replicas and sharding | Designed for horizontal scaling (scale-out across distributed commodity nodes) |
| **Consistency** | Strong consistency by default | Often tunable or eventual consistency for higher availability/partition tolerance |
| **Typical Use Cases** | Banking, e-commerce orders, Online Auction bidding & escrow settlements, ERP, college registration | Real-time telemetry/IoT logs, user session caches, social feeds, unstructured content catalogs |

### When to Choose RDBMS vs NoSQL
- **Choose an RDBMS (PostgreSQL / MySQL)** when data has clear relationships, strict integrity rules, and financial/transactional workflows requiring **ACID** guarantees — such as our **Online Auction System** (bids, minimum increment checks, seller listings, and 5% fee escrow settlements) and **College Course Registration**.
- **Choose NoSQL (MongoDB / Redis / Cassandra)** when handling massive unstructured or rapidly changing JSON schemas, ultra-high write throughput (e.g., IoT clickstreams), or low-latency ephemeral session caches where strict cross-entity joins and multi-table transactions are unnecessary.
