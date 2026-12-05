# Day 18 — Expected SQL Sample Output (`college_registrations` 3NF)

**Target RDBMS:** PostgreSQL 16+ (ANSI SQL compatible)  
**Source Scripts:** [`01_create_tables.sql`](../sql/01_create_tables.sql), [`02_insert_sample_data.sql`](../sql/02_insert_sample_data.sql), [`03_select_queries.sql`](../sql/03_select_queries.sql), [`04_relationship_queries.sql`](../sql/04_relationship_queries.sql)

> **Environment Disclosure:**  
> No local PostgreSQL/MySQL/SQLite server or CLI (`psql`, `mysql`, `sqlite3`, or `docker`) is installed on this workstation. Therefore, the outputs below were **not captured from a live database run** — they represent the **exact deterministic expected result sets** computed directly from the DDL and sample rows in `01`–`04_*.sql` for verification when running manually in PostgreSQL.

---

## 1. Setup & Data Load (`01_create_tables.sql` & `02_insert_sample_data.sql`)

Expected PostgreSQL `psql` execution status responses:

```text
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
CREATE TABLE   -- faculty
CREATE TABLE   -- students
CREATE TABLE   -- courses
CREATE TABLE   -- registrations
INSERT 0 4     -- 4 faculty rows (F201..F204)
INSERT 0 4     -- 4 student rows (S101..S104)
INSERT 0 5     -- 5 course rows (CS101..CS105)
INSERT 0 8     -- 8 registration rows (registration_id 1..8)
```

---

## 2. Basic Queries (`03_select_queries.sql`)

### Q1 — All registered students sorted alphabetically (`ORDER BY student_name`)
| student_id | student_name | student_email |
|---|---|---|
| S101 | Aarav Sharma | aarav.sharma@college.edu |
| S102 | Priya Nair | priya.nair@college.edu |
| S103 | Rohan Verma | rohan.verma@college.edu |
| S104 | Sneha Iyer | sneha.iyer@college.edu |

### Q2 — All faculty sorted by department and name (`ORDER BY department, faculty_name`)
| faculty_id | faculty_name | department | faculty_email |
|---|---|---|---|
| F204 | Prof. Vikram Sen | Cloud & DevOps | vikram.sen@college.edu |
| F201 | Dr. Meera Rao | Computer Science | meera.rao@college.edu |
| F203 | Prof. Ananya Das | Information Tech | ananya.das@college.edu |
| F202 | Prof. Karthik Nair | Information Tech | karthik.nair@college.edu |

### Q3 — Courses sorted by highest fee (`ORDER BY course_fee DESC`)
| course_id | course_name | course_fee | faculty_id |
|---|---|---:|---|
| CS105 | Cloud Computing | 6500.00 | F204 |
| CS102 | Core Java | 6000.00 | F202 |
| CS104 | Data Structures | 5500.00 | F201 |
| CS101 | DBMS | 5000.00 | F201 |
| CS103 | Web Development | 4500.00 | F203 |

### Q4 — Registrations for Student `S101` (`Aarav Sharma`)
| registration_id | student_id | course_id | registration_date | fee_status |
|---:|---|---|---|---|
| 1 | S101 | CS101 | 2026-08-01 | PAID |
| 2 | S101 | CS102 | 2026-08-01 | PAID |
| 3 | S101 | CS104 | 2026-08-05 | PAID |

### Q5 — Registrations with `PENDING` fee status
| registration_id | student_id | course_id | registration_date | fee_status |
|---:|---|---|---|---|
| 8 | S104 | CS101 | 2026-08-04 | PENDING |

### Q6 — Registration count by `fee_status`
| fee_status | registration_count |
|---|---:|
| PAID | 7 |
| PENDING | 1 |

---

## 3. Relationship & JOIN Queries (`04_relationship_queries.sql`)

### R1 (`1:N`) — Courses with assigned faculty & department
| course_id | course_name | course_fee | faculty_id | faculty_name | department |
|---|---|---:|---|---|---|
| CS101 | DBMS | 5000.00 | F201 | Dr. Meera Rao | Computer Science |
| CS102 | Core Java | 6000.00 | F202 | Prof. Karthik Nair | Information Tech |
| CS103 | Web Development | 4500.00 | F203 | Prof. Ananya Das | Information Tech |
| CS104 | Data Structures | 5500.00 | F201 | Dr. Meera Rao | Computer Science |
| CS105 | Cloud Computing | 6500.00 | F204 | Prof. Vikram Sen | Cloud & DevOps |

### R2 (`M:N` via Junction Table) — Complete joined student-course-faculty-fee report
| registration_id | student_id | student_name | course_id | course_name | faculty_name | department | course_fee | registration_date | fee_status |
|---:|---|---|---|---|---|---|---:|---|---|
| 1 | S101 | Aarav Sharma | CS101 | DBMS | Dr. Meera Rao | Computer Science | 5000.00 | 2026-08-01 | PAID |
| 2 | S101 | Aarav Sharma | CS102 | Core Java | Prof. Karthik Nair | Information Tech | 6000.00 | 2026-08-01 | PAID |
| 3 | S101 | Aarav Sharma | CS104 | Data Structures | Dr. Meera Rao | Computer Science | 5500.00 | 2026-08-05 | PAID |
| 4 | S102 | Priya Nair | CS101 | DBMS | Dr. Meera Rao | Computer Science | 5000.00 | 2026-08-02 | PAID |
| 5 | S102 | Priya Nair | CS103 | Web Development | Prof. Ananya Das | Information Tech | 4500.00 | 2026-08-02 | PAID |
| 6 | S103 | Rohan Verma | CS102 | Core Java | Prof. Karthik Nair | Information Tech | 6000.00 | 2026-08-03 | PAID |
| 7 | S103 | Rohan Verma | CS104 | Data Structures | Dr. Meera Rao | Computer Science | 5500.00 | 2026-08-03 | PAID |
| 8 | S104 | Sneha Iyer | CS101 | DBMS | Dr. Meera Rao | Computer Science | 5000.00 | 2026-08-04 | PENDING |

### R3 — Enrolled courses & total payable fee per student
| student_id | student_name | enrolled_courses | total_fee |
|---|---|---:|---:|
| S101 | Aarav Sharma | 3 | 16500.00 |
| S103 | Rohan Verma | 2 | 11500.00 |
| S102 | Priya Nair | 2 | 9500.00 |
| S104 | Sneha Iyer | 1 | 5000.00 |

### R4 — Student count & expected revenue per course (including 0-enrollment `CS105`)
| course_id | course_name | faculty_name | course_fee | student_count | expected_revenue |
|---|---|---|---:|---:|---:|
| CS101 | DBMS | Dr. Meera Rao | 5000.00 | 3 | 15000.00 |
| CS102 | Core Java | Prof. Karthik Nair | 6000.00 | 2 | 12000.00 |
| CS104 | Data Structures | Dr. Meera Rao | 5500.00 | 2 | 11000.00 |
| CS103 | Web Development | Prof. Ananya Das | 4500.00 | 1 | 4500.00 |
| CS105 | Cloud Computing | Prof. Vikram Sen | 6500.00 | 0 | 0.00 |

### R5 — Courses with zero enrolled students (Insertion Anomaly proof)
| course_id | course_name | course_fee | faculty_name |
|---|---|---:|---|
| CS105 | Cloud Computing | 6500.00 | Prof. Vikram Sen |

### R6 — Faculty workload summary across `1:N` courses and `M:N` registrations
| faculty_id | faculty_name | department | courses_taught | total_student_enrollments |
|---|---|---|---:|---:|
| F201 | Dr. Meera Rao | Computer Science | 2 | 5 |
| F202 | Prof. Karthik Nair | Information Tech | 1 | 2 |
| F203 | Prof. Ananya Das | Information Tech | 1 | 1 |
| F204 | Prof. Vikram Sen | Cloud & DevOps | 1 | 0 |
