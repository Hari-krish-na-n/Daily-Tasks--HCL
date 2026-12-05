-- =============================================================================
-- Day 18: Relational Database Concepts — Sample Data (3NF)
-- File: 02_insert_sample_data.sql
-- Target RDBMS: PostgreSQL 16+ (ANSI SQL compatible)
-- Description: Inserts normalized sample records matching NORMALIZATION-WORKSHEET.md.
--              Insert order respects parent-before-child Foreign Key rules.
-- =============================================================================

-- 1. Insert Faculty (Parents of courses)
INSERT INTO faculty (faculty_id, faculty_name, faculty_email, department) VALUES
    ('F201', 'Dr. Meera Rao',      'meera.rao@college.edu',    'Computer Science'),
    ('F202', 'Prof. Karthik Nair', 'karthik.nair@college.edu', 'Information Tech'),
    ('F203', 'Prof. Ananya Das',   'ananya.das@college.edu',   'Information Tech'),
    -- Demonstrates Insertion Anomaly Fix: faculty can exist before any course/student link
    ('F204', 'Prof. Vikram Sen',   'vikram.sen@college.edu',   'Cloud & DevOps');

-- 2. Insert Students (Parents of registrations)
INSERT INTO students (student_id, student_name, student_email) VALUES
    ('S101', 'Aarav Sharma', 'aarav.sharma@college.edu'),
    ('S102', 'Priya Nair',   'priya.nair@college.edu'),
    ('S103', 'Rohan Verma',  'rohan.verma@college.edu'),
    ('S104', 'Sneha Iyer',   'sneha.iyer@college.edu');

-- 3. Insert Courses (Each course references one assigned faculty member)
INSERT INTO courses (course_id, course_name, course_fee, faculty_id) VALUES
    ('CS101', 'DBMS',            5000.00, 'F201'),
    ('CS102', 'Core Java',       6000.00, 'F202'),
    ('CS103', 'Web Development', 4500.00, 'F203'),
    ('CS104', 'Data Structures', 5500.00, 'F201'),
    -- Demonstrates Insertion Anomaly Fix: a new course can be added with zero enrollments
    ('CS105', 'Cloud Computing', 6500.00, 'F204');

-- 4. Insert Registrations (Junction rows linking Students and Courses)
INSERT INTO registrations (student_id, course_id, registration_date, fee_status) VALUES
    ('S101', 'CS101', '2026-08-01', 'PAID'),
    ('S101', 'CS102', '2026-08-01', 'PAID'),
    ('S101', 'CS104', '2026-08-05', 'PAID'),
    ('S102', 'CS101', '2026-08-02', 'PAID'),
    ('S102', 'CS103', '2026-08-02', 'PAID'),
    ('S103', 'CS102', '2026-08-03', 'PAID'),
    ('S103', 'CS104', '2026-08-03', 'PAID'),
    ('S104', 'CS101', '2026-08-04', 'PENDING');
