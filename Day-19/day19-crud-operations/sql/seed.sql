-- =============================================================================
-- Day 19: CRUD Operations (MySQL 8.0+ / InnoDB)
-- File: seed.sql
-- Description: Inserts 6 departments and 32 realistic employee records with
--              varied salaries, hire dates, departments, statuses, and
--              intentional NULL phone numbers for IS NULL filtering queries.
-- =============================================================================

USE hcl_day19_crud;

-- 1. Insert 6 Departments (multi-row INSERT)
INSERT INTO departments (department_id, department_name, location) VALUES
    (101, 'Engineering',        'Bengaluru'),
    (102, 'Product Management', 'Hyderabad'),
    (103, 'Quality Assurance',  'Chennai'),
    (104, 'Human Resources',    'Pune'),
    (105, 'Finance & Accounts', 'Mumbai'),
    (106, 'DevOps & Cloud',     'Chennai');

-- 2. Insert 32 Employees (multi-row INSERT)
-- Covers varied departments (101..106), salaries (38,000..145,000),
-- names starting with A, names ending with n, substrings ('ar'), and NULL phones.
INSERT INTO employees
    (employee_id, employee_name, email, phone_number, salary, hire_date, department_id, employment_status, is_remote)
VALUES
    (1001, 'Aarav Sharma',        'aarav.sharma@hcldemo.com',        '+91-9876543201', 115000.00, '2021-03-15', 101, 'ACTIVE',    FALSE),
    (1002, 'Vikram Menon',        'vikram.menon@hcldemo.com',        '+91-9876543202', 132000.00, '2020-02-10', 101, 'ACTIVE',    FALSE),
    (1003, 'Priya Menon',         'priya.menon@hcldemo.com',         '+91-9876543203',  78000.00, '2022-06-20', 102, 'ACTIVE',    TRUE),
    (1004, 'Rohan Mehta',         'rohan.mehta@hcldemo.com',         '+91-9876543204',  64000.00, '2023-01-12', 103, 'ACTIVE',    FALSE),
    (1005, 'Sneha Joshi',         'sneha.joshi@hcldemo.com',         '+91-9876543205',  52000.00, '2024-02-05', 104, 'ACTIVE',    FALSE),
    (1006, 'Ananya Iyer',         'ananya.iyer@hcldemo.com',         '+91-9876543206', 142000.00, '2019-11-18', 101, 'ACTIVE',    TRUE),
    (1007, 'Karthik Subramanian', 'karthik.subramanian@hcldemo.com', '+91-9876543207', 124000.00, '2020-09-01', 106, 'ACTIVE',    FALSE),
    (1008, 'Meera Nair',          'meera.nair@hcldemo.com',          '+91-9876543208',  88000.00, '2021-08-24', 105, 'ACTIVE',    FALSE),
    (1009, 'Siddharth Rao',       'siddharth.rao@hcldemo.com',       '+91-9876543209',  95000.00, '2021-12-03', 101, 'ACTIVE',    TRUE),
    (1010, 'Divya Krishnan',      'divya.krishnan@hcldemo.com',      '+91-9876543210',  71000.00, '2022-04-14', 103, 'ACTIVE',    FALSE),
    (1011, 'Arjun Nair',          'arjun.nair@hcldemo.com',          NULL,             105000.00, '2022-01-10', 106, 'ACTIVE',    TRUE),
    (1012, 'Neha Tiwari',         'neha.tiwari@hcldemo.com',         '+91-9876543212',  58000.00, '2023-07-19', 104, 'ACTIVE',    FALSE),
    (1013, 'Varun Kapoor',        'varun.kapoor@hcldemo.com',        '+91-9876543213',  98000.00, '2021-05-11', 102, 'ACTIVE',    FALSE),
    (1014, 'Kavya Reddy',         'kavya.reddy@hcldemo.com',         '+91-9876543214',  69000.00, '2023-03-22', 105, 'ON_LEAVE',  FALSE),
    (1015, 'Nitin Rajan',         'nitin.rajan@hcldemo.com',         '+91-9876543215',  83000.00, '2022-10-07', 101, 'ACTIVE',    FALSE),
    (1016, 'Aditi Kulkarni',      'aditi.kulkarni@hcldemo.com',      '+91-9876543216',  92000.00, '2023-05-18', 102, 'ACTIVE',    TRUE),
    (1017, 'Manish Gupta',        'manish.gupta@hcldemo.com',        '+91-9876543217',  46000.00, '2025-01-15', 103, 'PROBATION', FALSE),
    (1018, 'Pooja Deshmukh',      'pooja.deshmukh@hcldemo.com',      '+91-9876543218',  74000.00, '2022-11-28', 105, 'ACTIVE',    FALSE),
    (1019, 'Rahul Bansal',        'rahul.bansal@hcldemo.com',        NULL,              61000.00, '2024-06-09', 104, 'ACTIVE',    TRUE),
    (1020, 'Kiran Das',           'kiran.das@hcldemo.com',           '+91-9876543220',  54000.00, '2024-09-02', 103, 'ACTIVE',    FALSE),
    (1021, 'Suresh Narayanan',    'suresh.narayanan@hcldemo.com',    '+91-9876543221', 145000.00, '2019-04-08', 101, 'ACTIVE',    FALSE),
    (1022, 'Shruti Bhat',         'shruti.bhat@hcldemo.com',         '+91-9876543222',  86000.00, '2022-08-16', 106, 'ACTIVE',    TRUE),
    (1023, 'Deepak Chatterjee',   'deepak.chatterjee@hcldemo.com',   '+91-9876543223',  79000.00, '2023-02-27', 102, 'ON_LEAVE',  FALSE),
    (1024, 'Akash Verma',         'akash.verma@hcldemo.com',         NULL,              48000.00, '2025-02-03', 103, 'PROBATION', FALSE),
    (1025, 'Lakshmi Sundaram',    'lakshmi.sundaram@hcldemo.com',    '+91-9876543225', 112000.00, '2020-12-14', 105, 'ACTIVE',    FALSE),
    (1026, 'Gaurav Saxena',       'gaurav.saxena@hcldemo.com',       '+91-9876543226',  67000.00, '2023-11-06', 106, 'ACTIVE',    FALSE),
    (1027, 'Ishita Bose',         'ishita.bose@hcldemo.com',         '+91-9876543227',  55000.00, '2024-04-22', 104, 'INACTIVE',  FALSE),
    (1028, 'Pranav Kulkarni',     'pranav.kulkarni@hcldemo.com',     NULL,              89000.00, '2022-03-30', 101, 'ACTIVE',    TRUE),
    (1029, 'Swati Agarwal',       'swati.agarwal@hcldemo.com',       '+91-9876543229',  76000.00, '2023-08-14', 105, 'ACTIVE',    FALSE),
    (1030, 'Tarun Malhotra',      'tarun.malhotra@hcldemo.com',      '+91-9876543230', 118000.00, '2020-05-25', 102, 'ACTIVE',    FALSE),
    (1031, 'Harish Srinivasan',   'harish.srinivasan@hcldemo.com',   '+91-9876543231',  91000.00, '2021-10-19', 106, 'ACTIVE',    FALSE),
    (1032, 'Nandini Sen',         'nandini.sen@hcldemo.com',         NULL,              39000.00, '2025-03-01', 104, 'PROBATION', TRUE);
