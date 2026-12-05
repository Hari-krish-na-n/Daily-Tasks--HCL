# Day 18: Relational Database Concepts & Normalization

**Author:** Hari Krishnan  
**Training Program:** HCL Java Training — Online Auction System Track  
**Module:** `Day-18/day18-relational-database-concepts`  
**Chosen RDBMS Syntax:** PostgreSQL 16+ (Standard ANSI SQL compatible)

---

## 1. Day 18 Objectives

- Understand core relational database building blocks: **tables, rows, columns, keys, and referential integrity**.
- Distinguish **1:1**, **1:N**, and **M:N** relationship cardinalities and resolve **M:N** relationships using a **junction table**.
- Normalize a flat dataset (`college_registrations`) step-by-step from **0NF → 1NF → 2NF → 3NF** while eliminating insertion, update, and deletion anomalies.
- Translate the normalized 3NF design into executable **PostgreSQL SQL DDL/DML/Query scripts** and a matching **Mermaid ER diagram**.
- Inspect the existing **Online Auction System** (`Day-01`–`Day-17`) and design an accurate **ER diagram** grounded strictly in the verified Java domain entities.

---

## 2. Relational Database Concepts

A **Relational Database (RDBMS)** organizes data into related **tables** instead of duplicating all attributes inside one flat spreadsheet:
- **Table (Relation):** Represents one entity type (e.g., `students`, `courses`, `auctions`).
- **Row (Tuple):** Represents one specific record (e.g., student `S101`).
- **Column (Attribute):** Stores one typed property (e.g., `course_fee NUMERIC(10, 2)`).

*Full beginner-friendly notes:* [`concepts/RELATIONAL-DATABASE-CONCEPTS.md`](concepts/RELATIONAL-DATABASE-CONCEPTS.md)

---

## 3. Database Keys

| Key Type | Definition | Example (`College` / `Auction`) |
|---|---|---|
| **Candidate Key** | Minimal column (or set) that uniquely identifies every row | `users.id`, `users.username`, `(registrations.student_id, registrations.course_id)` |
| **Primary Key (PK)** | Chosen Candidate Key (`UNIQUE` + `NOT NULL`) used as main row ID | `students.student_id`, `courses.course_id`, `auctions.id` |
| **Foreign Key (FK)** | Column referencing a parent table's PK to enforce **referential integrity** | `courses.faculty_id -> faculty.faculty_id`, `bids.auction_id -> auctions.id` |

Primary keys must be unique so that every parent-child FK link points to **one exact record** without ambiguity, and **referential integrity** (`ON DELETE RESTRICT`) blocks orphaned child records or invalid IDs.

---

## 4. Relationship Cardinalities

- **One-to-One (1:1):** One record maps to at most one record in another table.  
  *Auction example:* `USER ||--o| SELLER` (one `User` has at most one `Seller` storefront profile sharing `user_id` as PK & FK).
- **One-to-Many (1:N):** One parent record maps to zero or many child records (FK goes on the `N` side).  
  *College example:* `FACULTY ||--o{ COURSES` (`F201 Dr. Meera Rao` teaches both `CS101` and `CS104`).
- **Many-to-Many (M:N):** Multiple rows in Table A connect to multiple rows in Table B, resolved via a **junction table** holding FKs to both tables.  
  *College example:* `STUDENTS` ↔ `COURSES` resolved by `REGISTRATIONS (registration_id, student_id FK, course_id FK)`.  
  *Auction example:* `BIDDER` ↔ `AUCTION` auto-bidding limits resolved by `PROXY_BID (auction_id FK, bidder_id FK, max_proxy_amount)`.

---

## 5. Normalization Summary (1NF → 2NF → 3NF)

| Stage | Rule | Problem Removed |
|---|---|---|
| **1NF** | Atomic cell values, no repeating groups, clear PK | Comma-separated lists like `"CS101, CS102"` and `"5000, 6000"` |
| **2NF** | In 1NF + no **partial dependencies** on a composite PK | `student_name` depending only on `student_id` and `course_name` depending only on `course_id` |
| **3NF** | In 2NF + no **transitive dependencies** (`Key -> NonKey1 -> NonKey2`) | `faculty_name, department` depending on non-key `faculty_id` inside `courses` |

---

## 6. College Registration Normalization Workshop

Using the original attributes **(Student, Courses, Faculty, Fees)** in `college_registrations`:
- **Assumptions:** Each course has a fixed fee (`course_id -> course_fee`) and one assigned primary faculty member (`course_id -> faculty_id`), while a faculty member may teach multiple courses.
- **0NF (`college_registrations`):** Packed `"CS101 - DBMS, CS102 - Core Java"` and `"5000, 6000"` in single cells and repeated `S101 Aarav Sharma` and `F201 Dr. Meera Rao`.
- **1NF (`college_registrations_1nf`):** Atomic columns with Composite PK `(student_id, course_id)` (8 rows).
- **2NF:** Split partial dependencies into `students`, `courses_2nf`, and `registrations`.
- **3NF:** Extracted transitive dependency `course_id -> faculty_id -> (faculty_name, faculty_email, department)` into `faculty`.

*Complete step-by-step worksheet & anomaly proofs:* [`normalization/NORMALIZATION-WORKSHEET.md`](normalization/NORMALIZATION-WORKSHEET.md)

---

## 7. Final 3NF Schema

1. **`faculty`** (`faculty_id` [PK], `faculty_name`, `faculty_email` [UNIQUE], `department`)
2. **`students`** (`student_id` [PK], `student_name`, `student_email` [UNIQUE])
3. **`courses`** (`course_id` [PK], `course_name`, `course_fee`, `faculty_id` [FK → `faculty.faculty_id`])
4. **`registrations`** (`registration_id` [PK], `student_id` [FK → `students.student_id`], `course_id` [FK → `courses.course_id`], `registration_date`, `fee_status`, `UNIQUE(student_id, course_id)`)

*Full schema dictionary:* [`normalization/FINAL-3NF-SCHEMA.md`](normalization/FINAL-3NF-SCHEMA.md)

---

## 8. SQL Scripts & Execution Instructions

All scripts are in [`sql/`](sql/) using **PostgreSQL 16+** (ANSI SQL compatible):
- [`sql/01_create_tables.sql`](sql/01_create_tables.sql) — DDL with PK, FK, `UNIQUE`, and `CHECK` constraints
- [`sql/02_insert_sample_data.sql`](sql/02_insert_sample_data.sql) — Parent-first sample inserts (including `CS105` / `F204` proving insertion-anomaly prevention)
- [`sql/03_select_queries.sql`](sql/03_select_queries.sql) — Single-table `SELECT`, filtering, sorting, and grouping
- [`sql/04_relationship_queries.sql`](sql/04_relationship_queries.sql) — `1:N` and `M:N` `INNER JOIN` / `LEFT JOIN` queries and aggregations
- [`results/sample-output.md`](results/sample-output.md) — Expected query output tables for `03_select_queries.sql` and `04_relationship_queries.sql` (computed from dataset; not live-executed locally)

> **Environment Note:** No local RDBMS server or CLI (`psql`, `mysql`, `sqlite3`) is installed on this workstation, so scripts were verified by manual schema/constraint inspection rather than live execution. Run them in order in PostgreSQL:

```bash
psql -U postgres -d college_db -f sql/01_create_tables.sql
psql -U postgres -d college_db -f sql/02_insert_sample_data.sql
psql -U postgres -d college_db -f sql/03_select_queries.sql
psql -U postgres -d college_db -f sql/04_relationship_queries.sql
```

*(Alternatively, paste `01` → `02` → `03`/`04` sequentially into [DB Fiddle (PostgreSQL 16)](https://www.db-fiddle.com/) or a local PostgreSQL Docker container.)*

---

## 9. College Registration ER Diagram

```mermaid
erDiagram
    FACULTY {
        varchar faculty_id PK
        varchar faculty_name
        varchar faculty_email UK
        varchar department
    }
    STUDENTS {
        varchar student_id PK
        varchar student_name
        varchar student_email UK
    }
    COURSES {
        varchar course_id PK
        varchar course_name
        numeric course_fee
        varchar faculty_id FK
    }
    REGISTRATIONS {
        int registration_id PK
        varchar student_id FK
        varchar course_id FK
        date registration_date
        varchar fee_status
    }

    FACULTY ||--o{ COURSES : "teaches (1:N)"
    STUDENTS ||--o{ REGISTRATIONS : "enrolls via (1:N)"
    COURSES ||--o{ REGISTRATIONS : "receives (1:N)"
```

*Detailed notes:* [`diagrams/college-registration-er-diagram.md`](diagrams/college-registration-er-diagram.md)

---

## 10. Online Auction System ER Diagram

**Inspection Finding:** No pre-existing `Core DB Entities` document exists in `Day-01`–`Day-17` (all persistence up to Day 17 is in-memory). The ER diagram below models the **verified Java entities and service relationships** in `Day-17/day17-java-9-21-features` (`User`, `Admin`, `Seller`, `Bidder`, `Auction`, `Bid`, `BiddingService.proxyBidMap`, `Settlement`).

```mermaid
erDiagram
    USER ||--o| ADMIN : "1:1"
    USER ||--o| SELLER : "1:1"
    USER ||--o| BIDDER : "1:1"
    SELLER ||--o{ AUCTION : "lists (1:N)"
    AUCTION ||--o{ BID : "receives (1:N)"
    BIDDER ||--o{ BID : "places (1:N)"
    AUCTION ||--o{ PROXY_BID : "1:N"
    BIDDER ||--o{ PROXY_BID : "1:N"
    AUCTION ||--o| SETTLEMENT : "1:0..1"
    BIDDER ||--o{ SETTLEMENT : "1:N"
    SELLER ||--o{ SETTLEMENT : "1:N"
```

*Full attribute-level Mermaid diagram, Core DB Entities audit, and FR1–FR8 relational analysis:* [`diagrams/auction-system-er-diagram.md`](diagrams/auction-system-er-diagram.md)

---

## 11. RDBMS vs NoSQL Comparison

| Feature | RDBMS (PostgreSQL / MySQL) | NoSQL (MongoDB / Redis) |
|---|---|---|
| **Data Model** | Normalized tables & typed columns | JSON documents, key-value, wide-column, graph |
| **Schema** | Fixed predefined DDL | Dynamic / flexible |
| **Joins & FKs** | Native foreign keys & SQL `JOIN` | Embedded documents / app-level links |
| **Transactions** | Full ACID across multiple tables | BASE / eventual consistency (primary focus) |
| **Best Fit** | Auction bidding, escrow settlements, student registrations | Session caches, telemetry streams, unstructured logs |

---

## 12. Learning Outcomes

1. Designed a clean **3NF relational schema** eliminating insertion, update, and deletion anomalies through explicit functional dependency decomposition.
2. Resolved a real **M:N** relationship (`students` ↔ `courses`, and `BIDDER` ↔ `AUCTION` proxy bidding) using **junction tables**.
3. Authored constraint-checked **PostgreSQL DDL/DML/JOIN scripts** matching the ER diagram one-to-one.
4. Mapped the existing Core Java **Online Auction System** into a normalized relational model ready for future **JDBC / JPA** persistence without altering existing Day 1–17 business rules.
