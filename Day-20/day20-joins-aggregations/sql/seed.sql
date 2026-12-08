-- =============================================================================
-- Day 20: Joins & Aggregations — E-Commerce Sample Data (MySQL 8.0+)
-- File: seed.sql
-- Dataset Summary:
--   - 10 customers (customers 9 & 10 intentionally have 0 orders)
--   - 5 categories
--   - 8 suppliers (supplier 8 intentionally supplies 0 products)
--   - 20 products (product 20 has NULL supplier_id; products 18-20 have 0 sales)
--   - 20 orders (multiple orders for several customers)
--   - 32 order_items (historical unit_price preserved per order line)
--   - 8 employees (employees 1 & 2 have NULL manager_id)
-- =============================================================================

USE hcl_day20_ecommerce;

-- 1. Insert 10 Customers
INSERT INTO customers (customer_id, customer_name, email, city, registration_date) VALUES
(1,  'Aarav Sharma',    'aarav.sharma@shopmail.com',    'Bengaluru', '2026-01-10'),
(2,  'Diya Nair',       'diya.nair@shopmail.com',       'Kochi',     '2026-01-18'),
(3,  'Rohan Verma',     'rohan.verma@shopmail.com',     'Hyderabad', '2026-02-05'),
(4,  'Sneha Iyer',      'sneha.iyer@shopmail.com',      'Chennai',   '2026-02-14'),
(5,  'Karthik Reddy',   'karthik.reddy@shopmail.com',   'Hyderabad', '2026-03-02'),
(6,  'Pooja Patel',     'pooja.patel@shopmail.com',     'Pune',      '2026-03-21'),
(7,  'Vikram Das',      'vikram.das@shopmail.com',      'Mumbai',    '2026-04-09'),
(8,  'Neha Gupta',      'neha.gupta@shopmail.com',      'Delhi',     '2026-04-27'),
(9,  'Meera Krishnan',  'meera.krishnan@shopmail.com',  'Chennai',   '2026-05-11'),
(10, 'Arjun Kulkarni',  'arjun.kulkarni@shopmail.com',  'Pune',      '2026-05-29');

-- 2. Insert 5 Categories
INSERT INTO categories (category_id, category_name) VALUES
(1, 'Electronics'),
(2, 'Home Appliances'),
(3, 'Books & Stationery'),
(4, 'Fashion & Accessories'),
(5, 'Sports & Fitness');

-- 3. Insert 8 Suppliers (Supplier 8 supplies 0 products)
INSERT INTO suppliers (supplier_id, supplier_name, city) VALUES
(1, 'Apex Tech Distributors',    'Bengaluru'),
(2, 'SouthHome Appliances',      'Chennai'),
(3, 'Deccan Book House',         'Hyderabad'),
(4, 'UrbanStyle Traders',        'Mumbai'),
(5, 'FitGear India',             'Pune'),
(6, 'Metro Digital Solutions',   'Delhi'),
(7, 'Kaveri Wholesale Mart',     'Bengaluru'),
(8, 'NorthStar Logistics Supply','Jaipur');

-- 4. Insert 20 Products (Product 20 has NULL supplier; Products 18-20 have 0 order_items)
INSERT INTO products (product_id, product_name, category_id, supplier_id, unit_price) VALUES
(1,  'Wireless Mouse',            1, 1, 1200.00),
(2,  'Mechanical Keyboard',       1, 1, 3500.00),
(3,  '27-Inch IPS Monitor',       1, 6, 16500.00),
(4,  'Bluetooth Headphones',      1, 6, 4200.00),
(5,  'Electric Kettle 1.5L',      2, 2, 1600.00),
(6,  'Air Fryer 4L',              2, 2, 6800.00),
(7,  'Mixer Grinder 750W',        2, 7, 4500.00),
(8,  'Steam Iron',                2, 2, 2100.00),
(9,  'Effective Java Book',       3, 3, 950.00),
(10, 'SQL Mastery Handbook',      3, 3, 750.00),
(11, 'Executive Notebook Set',    3, 7, 450.00),
(12, 'Fountain Pen Gift Box',     3, 3, 1100.00),
(13, 'Leather Laptop Backpack',   4, 4, 3200.00),
(14, 'Analog Chronograph Watch',  4, 4, 5400.00),
(15, 'Polarized Sunglasses',      4, 4, 1800.00),
(16, 'Yoga Mat 6mm',              5, 5, 900.00),
(17, 'Adjustable Dumbbell Pair',  5, 5, 4800.00),
(18, 'Resistance Band Kit',       5, 5, 1100.00),
(19, 'Stainless Steel Water Flask', 5, 7, 650.00),
(20, 'Generic USB-C Adapter',     1, NULL, 850.00);

-- 5. Insert 20 Orders (Customers 1-8; Customers 9 & 10 have zero orders)
INSERT INTO orders (order_id, customer_id, order_date, order_status) VALUES
(101, 1, '2026-10-02', 'DELIVERED'),
(102, 1, '2026-10-15', 'DELIVERED'),
(103, 1, '2026-11-08', 'SHIPPED'),
(104, 2, '2026-10-04', 'DELIVERED'),
(105, 2, '2026-10-22', 'DELIVERED'),
(106, 2, '2026-11-18', 'PROCESSING'),
(107, 3, '2026-10-07', 'DELIVERED'),
(108, 3, '2026-11-01', 'DELIVERED'),
(109, 4, '2026-10-10', 'DELIVERED'),
(110, 4, '2026-10-28', 'CANCELLED'),
(111, 4, '2026-11-12', 'DELIVERED'),
(112, 5, '2026-10-14', 'DELIVERED'),
(113, 5, '2026-11-04', 'SHIPPED'),
(114, 6, '2026-10-19', 'DELIVERED'),
(115, 6, '2026-11-15', 'DELIVERED'),
(116, 7, '2026-10-25', 'DELIVERED'),
(117, 7, '2026-11-20', 'SHIPPED'),
(118, 8, '2026-10-30', 'DELIVERED'),
(119, 8, '2026-11-22', 'PROCESSING'),
(120, 1, '2026-11-26', 'DELIVERED');

-- 6. Insert 32 Order Items (products 1-17; some historical unit_price values differ from catalog)
INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price) VALUES
(1001, 101, 1,  2, 1150.00),
(1002, 101, 9,  1, 950.00),
(1003, 102, 3,  1, 16000.00),
(1004, 102, 2,  1, 3400.00),
(1005, 103, 4,  1, 4200.00),
(1006, 104, 6,  1, 6500.00),
(1007, 104, 5,  2, 1550.00),
(1008, 105, 13, 1, 3200.00),
(1009, 105, 10, 2, 750.00),
(1010, 106, 16, 2, 900.00),
(1011, 107, 7,  1, 4500.00),
(1012, 107, 11, 3, 420.00),
(1013, 108, 14, 1, 5200.00),
(1014, 108, 15, 1, 1800.00),
(1015, 109, 2,  1, 3500.00),
(1016, 109, 1,  1, 1200.00),
(1017, 110, 8,  1, 2100.00),
(1018, 111, 17, 1, 4800.00),
(1019, 111, 16, 1, 900.00),
(1020, 112, 4,  2, 4000.00),
(1021, 112, 12, 1, 1100.00),
(1022, 113, 6,  1, 6800.00),
(1023, 114, 13, 1, 3100.00),
(1024, 114, 9,  2, 900.00),
(1025, 115, 3,  1, 16500.00),
(1026, 116, 7,  1, 4400.00),
(1027, 116, 5,  1, 1600.00),
(1028, 117, 14, 1, 5400.00),
(1029, 118, 17, 1, 4700.00),
(1030, 118, 10, 1, 750.00),
(1031, 119, 8,  2, 2000.00),
(1032, 120, 15, 2, 1750.00);

-- 7. Insert 8 Employees (Employees 1 & 2 have NULL manager_id)
INSERT INTO employees (employee_id, employee_name, manager_id, department, salary) VALUES
(1, 'Vikram Sethi',   NULL, 'Engineering', 160000.00),
(2, 'Anita Nair',     NULL, 'Operations',  150000.00),
(3, 'Rajesh Khanna',  1,    'Engineering', 110000.00),
(4, 'Priya Menon',    2,    'Operations',  105000.00),
(5, 'Suresh Babu',    3,    'Engineering',  78000.00),
(6, 'Kavya Iyer',     3,    'Engineering',  82000.00),
(7, 'Deepak Verma',   4,    'Operations',   68000.00),
(8, 'Nandini Rao',    4,    'Operations',   72000.00);
