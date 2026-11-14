DROP DATABASE IF EXISTS payroll_db;
CREATE DATABASE payroll_db;
USE payroll_db;

CREATE TABLE employees (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    emp_type VARCHAR(10) NOT NULL,     -- FULLTIME, PARTTIME, MANAGER
    base_salary DOUBLE,
    bonus DOUBLE,
    hours_worked DOUBLE,
    hourly_rate DOUBLE,
    allowance DOUBLE
);

CREATE TABLE users (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(50) NOT NULL,
    role VARCHAR(10) NOT NULL,         -- ADMIN or EMPLOYEE
    employee_id INT NULL UNIQUE,       -- NULL for admin
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

INSERT INTO employees VALUES
(1, 'Ali',   'FULLTIME', 50000, 5000,  NULL, NULL, NULL),
(2, 'Sara',  'PARTTIME', NULL,  NULL,  80,   300,  NULL),
(3, 'Ahmed', 'MANAGER',  80000, 10000, NULL, NULL, 15000);

INSERT INTO users VALUES
('admin', '1234',    'ADMIN',    NULL),
('ali',   'ali123',  'EMPLOYEE', 1),
('sara',  'sara123', 'EMPLOYEE', 2),
('ahmed', 'ahmed123','EMPLOYEE', 3);

SELECT * FROM employees;
SELECT * FROM users;
