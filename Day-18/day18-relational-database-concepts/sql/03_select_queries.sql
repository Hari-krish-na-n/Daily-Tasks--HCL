-- =============================================================================
-- Day 18: Relational Database Concepts — Basic SELECT Queries
-- File: 03_select_queries.sql
-- Target RDBMS: PostgreSQL 16+ (ANSI SQL compatible)
-- Description: Retrieves single-table registration, student, course, and
--              faculty records using filtering, sorting, and grouping.
-- =============================================================================

-- Q1: View all registered students sorted alphabetically
SELECT student_id, student_name, student_email
FROM students
ORDER BY student_name;

-- Q2: View all faculty members grouped or sorted by department
SELECT faculty_id, faculty_name, department, faculty_email
FROM faculty
ORDER BY department, faculty_name;

-- Q3: View all available courses sorted from highest fee to lowest fee
SELECT course_id, course_name, course_fee, faculty_id
FROM courses
ORDER BY course_fee DESC;

-- Q4: Retrieve all registration records for Student S101 (Aarav Sharma)
SELECT registration_id, student_id, course_id, registration_date, fee_status
FROM registrations
WHERE student_id = 'S101'
ORDER BY registration_date, course_id;

-- Q5: Find all registrations with PENDING fee status
SELECT registration_id, student_id, course_id, registration_date, fee_status
FROM registrations
WHERE fee_status = 'PENDING';

-- Q6: Count registrations by fee status
SELECT fee_status, COUNT(*) AS registration_count
FROM registrations
GROUP BY fee_status
ORDER BY registration_count DESC;
