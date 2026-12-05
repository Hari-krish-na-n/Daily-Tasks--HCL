# College Registration Normalization Workshop (0NF → 1NF → 2NF → 3NF)

**Module:** Day 18 — Main Lab  
**Dataset:** `college_registrations`  
**Original Attributes:** Student, Courses, Faculty, Fees

---

## Domain Assumptions (Clearly Documented)

Before normalizing, we define the business rules of the college so functional dependencies are exact and unambiguous:

1. **Course Fees (`course_id -> course_fee`):** Every course has a fixed standard fee (for example, `CS101` = ₹5,000, `CS102` = ₹6,000, `CS103` = ₹4,500, `CS104` = ₹5,500). Students pay the course's standard fee rather than an arbitrary custom amount.
2. **Faculty Assignment (`course_id -> faculty_id`):** Each course has **one assigned primary faculty member** for the term, while a faculty member can teach **multiple courses** (for example, `F201 Dr. Meera Rao` teaches both `CS101` and `CS104`).
3. **Faculty Profile (`faculty_id -> faculty_name, faculty_email, department`):** Each faculty member belongs to one department and has a unique college email.
4. **Student Registration Rule:** One student can enroll in multiple courses, and one course can have many students (**M:N** relationship). A student cannot enroll twice in the exact same course (`(student_id, course_id)` is unique).

---

## Part A — Initial Unnormalized Table (`college_registrations`)

In the initial flat table, course enrollments, faculty assignments, and fees are packed into comma-separated cells, and students who register in two batches also repeat their student details.

### Table: `college_registrations` (Unnormalized / 0NF)

| student_id | student_name | student_email | courses | faculty | fees | registration_date | fee_status |
|---|---|---|---|---|---|---|---|
| S101 | Aarav Sharma | aarav.sharma@college.edu | CS101 - DBMS, CS102 - Core Java | F201 Dr. Meera Rao (CSE), F202 Prof. Karthik Nair (IT) | 5000, 6000 | 2026-08-01 | PAID |
| S102 | Priya Nair | priya.nair@college.edu | CS101 - DBMS, CS103 - Web Development | F201 Dr. Meera Rao (CSE), F203 Prof. Ananya Das (IT) | 5000, 4500 | 2026-08-02 | PAID |
| S103 | Rohan Verma | rohan.verma@college.edu | CS102 - Core Java, CS104 - Data Structures | F202 Prof. Karthik Nair (IT), F201 Dr. Meera Rao (CSE) | 6000, 5500 | 2026-08-03 | PAID |
| S104 | Sneha Iyer | sneha.iyer@college.edu | CS101 - DBMS | F201 Dr. Meera Rao (CSE) | 5000 | 2026-08-04 | PENDING |
| S101 | Aarav Sharma | aarav.sharma@college.edu | CS104 - Data Structures | F201 Dr. Meera Rao (CSE) | 5500 | 2026-08-05 | PAID |

### Problems with the Initial Flat Table
1. **Repeating Groups / Multi-Valued Cells:** Columns `courses`, `faculty`, and `fees` pack multiple values separated by commas (`"CS101 - DBMS, CS102 - Core Java"` and `"5000, 6000"`). SQL `SUM(fees)` or `WHERE course_id = 'CS101'` cannot work cleanly on text lists.
2. **Positional Coupling Fragility:** You only know `5000` belongs to `CS101` and `6000` belongs to `CS102` by matching their comma order.
3. **Massive Redundancy:** `S101 Aarav Sharma` is duplicated across Row 1 and Row 5; `CS101 - DBMS` repeats in Rows 1, 2, and 4; `F201 Dr. Meera Rao (CSE)` repeats across all 5 rows!

---

## Part B — Convert to First Normal Form (1NF)

### 1NF Requirements Applied
1. Eliminate repeating groups and multi-valued cells so **every column stores one atomic value**.
2. Split combined strings (`CS101 - DBMS`, `F201 Dr. Meera Rao (CSE)`) into distinct atomic columns (`course_id`, `course_name`, `faculty_id`, `faculty_name`, `department`).
3. Define a clear unique identifier (Composite Key: `(student_id, course_id)`).

### Table: `college_registrations_1nf`
**Primary Key (Composite):** `(student_id, course_id)`

| student_id (PK) | course_id (PK) | student_name | student_email | course_name | course_fee | faculty_id | faculty_name | faculty_email | department | registration_date | fee_status |
|---|---|---|---|---|---:|---|---|---|---|---|---|
| S101 | CS101 | Aarav Sharma | aarav.sharma@college.edu | DBMS | 5000.00 | F201 | Dr. Meera Rao | meera.rao@college.edu | Computer Science | 2026-08-01 | PAID |
| S101 | CS102 | Aarav Sharma | aarav.sharma@college.edu | Core Java | 6000.00 | F202 | Prof. Karthik Nair | karthik.nair@college.edu | Information Tech | 2026-08-01 | PAID |
| S101 | CS104 | Aarav Sharma | aarav.sharma@college.edu | Data Structures | 5500.00 | F201 | Dr. Meera Rao | meera.rao@college.edu | Computer Science | 2026-08-05 | PAID |
| S102 | CS101 | Priya Nair | priya.nair@college.edu | DBMS | 5000.00 | F201 | Dr. Meera Rao | meera.rao@college.edu | Computer Science | 2026-08-02 | PAID |
| S102 | CS103 | Priya Nair | priya.nair@college.edu | Web Development | 4500.00 | F203 | Prof. Ananya Das | ananya.das@college.edu | Information Tech | 2026-08-02 | PAID |
| S103 | CS102 | Rohan Verma | rohan.verma@college.edu | Core Java | 6000.00 | F202 | Prof. Karthik Nair | karthik.nair@college.edu | Information Tech | 2026-08-03 | PAID |
| S103 | CS104 | Rohan Verma | rohan.verma@college.edu | Data Structures | 5500.00 | F201 | Dr. Meera Rao | meera.rao@college.edu | Computer Science | 2026-08-03 | PAID |
| S104 | CS101 | Sneha Iyer | sneha.iyer@college.edu | DBMS | 5000.00 | F201 | Dr. Meera Rao | meera.rao@college.edu | Computer Science | 2026-08-04 | PENDING |

### What Changed and Why
Each row now represents **exactly one student registering for one course**, and every cell holds a single typed value (`course_fee` is now numeric `5000.00`). SQL filtering, counting, and summation now work reliably. However, notice how student details (`Aarav Sharma` × 3 rows) and course/faculty details (`CS101 / Dr. Meera Rao` × 3 rows) are still heavily duplicated!

---

## Part C — Convert to Second Normal Form (2NF)

### 1. Candidate & Composite Key Analysis
In `college_registrations_1nf`, no single column uniquely identifies a row:
- `student_id` repeats when a student takes multiple courses (`S101` appears 3 times).
- `course_id` repeats when multiple students take the same course (`CS101` appears 3 times).
- Therefore, the minimal **Composite Primary Key** is **`(student_id, course_id)`**.

### 2. Partial Dependencies Identified
A **Partial Dependency** occurs when a non-key column depends on **only part** of `(student_id, course_id)`:
1. **Depends only on `student_id`:**  
   `student_id -> student_name, student_email`
2. **Depends only on `course_id`:**  
   `course_id -> course_name, course_fee, faculty_id, faculty_name, faculty_email, department`
3. **Depends on the FULL composite key `(student_id, course_id)`:**  
   `(student_id, course_id) -> registration_date, fee_status`

### 3. Decomposition to 2NF Tables

1. **`students`** (`student_id` [PK], `student_name`, `student_email`)
2. **`courses_2nf`** (`course_id` [PK], `course_name`, `course_fee`, `faculty_id`, `faculty_name`, `faculty_email`, `department`)
3. **`registrations`** (`registration_id` [PK], `student_id` [FK], `course_id` [FK], `registration_date`, `fee_status`, `UNIQUE(student_id, course_id)`)

*(Note: Using surrogate `registration_id` as Primary Key alongside `UNIQUE(student_id, course_id)` keeps foreign-key references simple while enforcing the natural composite candidate key `(student_id, course_id)`.)*

### Why This Satisfies 2NF
- `students` has a single-column PK (`student_id`), so partial dependencies are impossible.
- `courses_2nf` has a single-column PK (`course_id`), so partial dependencies are impossible.
- `registrations` holds only `registration_date` and `fee_status`, which genuinely depend on **both** `student_id` and `course_id` together.

---

## Part D — Convert to Third Normal Form (3NF)

### 1. Transitive Dependencies Identified
Inspecting the three 2NF tables:
- In `students`: `student_name` and `student_email` depend directly on `student_id`. (No transitive dependency.)
- In `registrations`: `registration_date` and `fee_status` depend directly on the registration key `(student_id, course_id)`. Neither determines the other. (No transitive dependency.)
- In **`courses_2nf`**: Look at the faculty columns!
  - `course_id -> faculty_id` *(the course determines which faculty teaches it)*
  - `faculty_id -> faculty_name, faculty_email, department` *(a **non-key** column determines other non-key columns!)*
  - Therefore: **`course_id -> faculty_id -> (faculty_name, faculty_email, department)`** is a **Transitive Dependency**.

### 2. Why `courses_2nf` Still Has Problems
If `F201 Dr. Meera Rao` teaches both `CS101` and `CS104`, her name, email, and department are stored twice in `courses_2nf`. If she updates her email or moves departments, changing only `CS101` creates inconsistent faculty data!

### 3. Final 3NF Schema (4 Normalized Tables)

Extract the non-key determinant `faculty_id` into its own **`faculty`** table and link `courses` to `faculty` via a Foreign Key:

1. **`faculty`**  
   `(faculty_id [PK], faculty_name, faculty_email [UNIQUE], department)`
2. **`students`**  
   `(student_id [PK], student_name, student_email [UNIQUE])`
3. **`courses`**  
   `(course_id [PK], course_name, course_fee, faculty_id [FK -> faculty.faculty_id])`
4. **`registrations`** *(Junction Table resolving Students M:N Courses)*  
   `(registration_id [PK], student_id [FK -> students.student_id], course_id [FK -> courses.course_id], registration_date, fee_status, UNIQUE(student_id, course_id))`

### Why This Final Schema Satisfies 3NF
Every table is in **2NF**, and in every table, **all non-key columns depend strictly and directly on that table's Primary Key** — zero partial dependencies and zero transitive dependencies remain.

---

## Part E — Comparison of Normalization Stages

| Stage | Design (Tables Created) | Main Problem Addressed |
|---|---|---|
| **Unnormalized** | `college_registrations` (original flat table) | Repeating groups, comma-separated cells, positional coupling, and heavy redundancy |
| **1NF** | `college_registrations_1nf` (atomic values, composite PK `(student_id, course_id)`) | Repeating groups eliminated; every cell holds one atomic value |
| **2NF** | `students`, `courses_2nf`, `registrations` | Partial dependencies removed (`student_*` separated from `course_*` and enrollment facts) |
| **3NF** | `students`, `faculty`, `courses`, `registrations` | Transitive dependency removed (`faculty_*` attributes separated from `courses` via `faculty_id` FK) |

---

## Part F — How Normalization Eliminates Anomalies

| Anomaly Type | Problem in Original Flat `college_registrations` | Resolution in Final 3NF Schema |
|---|---|---|
| **Insertion Anomaly** | Cannot add a new course (`CS105 Cloud Computing`, ₹6,500) or hire a new faculty member (`F204`) until a student enrolls in that course. | Insert `F204` directly into `faculty` and `CS105` directly into `courses` independently — zero dummy student rows required. |
| **Update Anomaly** | Changing `CS101` fee from ₹5,000 to ₹5,500 or updating `Dr. Meera Rao`'s email requires editing 3–4 duplicated rows; missing one row corrupts data. | Update `courses.course_fee` in **1 row** (`WHERE course_id = 'CS101'`) or `faculty.faculty_email` in **1 row** (`WHERE faculty_id = 'F201'`). All joined queries reflect the change immediately. |
| **Deletion Anomaly** | Deleting `Priya Nair`'s enrollment in `CS103` (the only student in `CS103`) deletes `CS103` and `Prof. Ananya Das` completely from the database! | Deleting the row from `registrations` removes **only** Priya's enrollment. `CS103` in `courses` and `F203 Prof. Ananya Das` in `faculty` remain safely preserved. |
