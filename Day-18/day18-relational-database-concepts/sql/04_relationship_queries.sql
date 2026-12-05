-- =============================================================================
-- Day 18: Relational Database Concepts — Relationship & JOIN Queries
-- File: 04_relationship_queries.sql
-- Target RDBMS: PostgreSQL 16+ (ANSI SQL compatible)
-- Description: Demonstrates 1:N joins (faculty -> courses) and M:N joins
--              through the registrations junction table.
-- =============================================================================

-- R1 (1:N): List every course along with its assigned faculty member and department
SELECT
    c.course_id,
    c.course_name,
    c.course_fee,
    f.faculty_id,
    f.faculty_name,
    f.department
FROM courses c
INNER JOIN faculty f ON c.faculty_id = f.faculty_id
ORDER BY c.course_id;

-- R2 (M:N via junction table): Reconstruct the complete student-course-faculty-fee view
-- Note how JOINing 3NF tables produces the full report without duplicating master data on disk.
SELECT
    r.registration_id,
    s.student_id,
    s.student_name,
    c.course_id,
    c.course_name,
    f.faculty_name,
    f.department,
    c.course_fee,
    r.registration_date,
    r.fee_status
FROM registrations r
INNER JOIN students s ON r.student_id = s.student_id
INNER JOIN courses c  ON r.course_id = c.course_id
INNER JOIN faculty f  ON c.faculty_id = f.faculty_id
ORDER BY s.student_id, c.course_id;

-- R3 (M:N Aggregation): Total courses enrolled and total fee payable per student
SELECT
    s.student_id,
    s.student_name,
    COUNT(r.registration_id) AS enrolled_courses,
    COALESCE(SUM(c.course_fee), 0.00) AS total_fee
FROM students s
LEFT JOIN registrations r ON s.student_id = r.student_id
LEFT JOIN courses c       ON r.course_id = c.course_id
GROUP BY s.student_id, s.student_name
ORDER BY total_fee DESC, s.student_id;

-- R4 (Course Enrollment Count & Total Fee Collected per Course — includes 0-enrollment CS105)
SELECT
    c.course_id,
    c.course_name,
    f.faculty_name,
    c.course_fee,
    COUNT(r.registration_id) AS student_count,
    COUNT(r.registration_id) * c.course_fee AS expected_revenue
FROM courses c
INNER JOIN faculty f      ON c.faculty_id = f.faculty_id
LEFT JOIN registrations r ON c.course_id = r.course_id
GROUP BY c.course_id, c.course_name, f.faculty_name, c.course_fee
ORDER BY student_count DESC, c.course_id;

-- R5 (Identify courses with zero enrolled students — proves Insertion Anomaly is solved)
SELECT
    c.course_id,
    c.course_name,
    c.course_fee,
    f.faculty_name
FROM courses c
INNER JOIN faculty f      ON c.faculty_id = f.faculty_id
LEFT JOIN registrations r ON c.course_id = r.course_id
WHERE r.registration_id IS NULL;

-- R6 (Faculty Workload Summary across 1:N courses and M:N student registrations)
SELECT
    f.faculty_id,
    f.faculty_name,
    f.department,
    COUNT(DISTINCT c.course_id) AS courses_taught,
    COUNT(r.registration_id)    AS total_student_enrollments
FROM faculty f
LEFT JOIN courses c       ON f.faculty_id = c.faculty_id
LEFT JOIN registrations r ON c.course_id = r.course_id
GROUP BY f.faculty_id, f.faculty_name, f.department
ORDER BY total_student_enrollments DESC, f.faculty_id;
