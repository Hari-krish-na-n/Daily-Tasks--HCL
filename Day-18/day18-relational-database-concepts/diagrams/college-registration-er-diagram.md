# College Registration Database — ER Diagram (Final 3NF)

**Source Schema:** [`../sql/01_create_tables.sql`](../sql/01_create_tables.sql)  
**Target RDBMS:** PostgreSQL 16+

---

## Mermaid ER Diagram

```mermaid
erDiagram
    FACULTY {
        varchar faculty_id PK "Unique faculty code e.g. F201"
        varchar faculty_name "Instructor full name"
        varchar faculty_email UK "Unique college email"
        varchar department "Academic department"
    }

    STUDENTS {
        varchar student_id PK "Unique student code e.g. S101"
        varchar student_name "Student full name"
        varchar student_email UK "Unique student email"
    }

    COURSES {
        varchar course_id PK "Unique course code e.g. CS101"
        varchar course_name "Course title"
        numeric course_fee "Standard course fee"
        varchar faculty_id FK "References FACULTY.faculty_id"
    }

    REGISTRATIONS {
        int registration_id PK "Surrogate primary key"
        varchar student_id FK "References STUDENTS.student_id (Unique pair with course_id)"
        varchar course_id FK "References COURSES.course_id (Unique pair with student_id)"
        date registration_date "Date of enrollment"
        varchar fee_status "PAID, PENDING, or WAIVED"
    }

    FACULTY ||--o{ COURSES : "teaches (1:N)"
    STUDENTS ||--o{ REGISTRATIONS : "enrolls via (1:N)"
    COURSES ||--o{ REGISTRATIONS : "receives (1:N)"
```

---

## Cardinalities & Structural Verification

1. **`FACULTY` (1) ── (N) `COURSES` (`1:N`):**
   - One faculty member can be assigned to zero, one, or many courses (for example, `F201 Dr. Meera Rao` teaches both `CS101` and `CS104`).
   - Each course has **one** primary faculty member stored in `courses.faculty_id` (`FK -> faculty.faculty_id`).
2. **`STUDENTS` (M) ── (N) `COURSES` resolved via `REGISTRATIONS` (Junction Table):**
   - `STUDENTS` `(1)` ── `(N)` `REGISTRATIONS`: One student can have zero, one, or many registrations.
   - `COURSES` `(1)` ── `(N)` `REGISTRATIONS`: One course can appear in zero, one, or many registrations (e.g., `CS105` starts with `0` registrations).
   - `REGISTRATIONS` carries both `student_id` (`FK`) and `course_id` (`FK`) plus `UNIQUE (student_id, course_id)`, matching [`01_create_tables.sql`](../sql/01_create_tables.sql) line-for-line.
3. **No 1:1 relationship is invented** because every entity in the college registration schema naturally follows `1:N` or `M:N` semantics.
