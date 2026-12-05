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

INSERT INTO employees VALUES
(4,  'Fatima',  'FULLTIME', 55000, 4000, NULL, NULL, NULL),
(5,  'Usman',   'FULLTIME', 60000, 5000, NULL, NULL, NULL),
(6,  'Hina',    'PARTTIME', NULL, NULL, 60,  350, NULL),
(7,  'Bilal',   'FULLTIME', 48000, 3000, NULL, NULL, NULL),
(8,  'Zara',    'PARTTIME', NULL, NULL, 90,  300, NULL),
(9,  'Hamza',   'MANAGER',  85000, 12000, NULL, NULL, 18000),
(10, 'Maria',   'FULLTIME', 52000, 4500, NULL, NULL, NULL),
(11, 'Danish',  'PARTTIME', NULL, NULL, 70,  400, NULL),
(12, 'Noor',    'FULLTIME', 58000, 5500, NULL, NULL, NULL),
(13, 'Kamran',  'MANAGER',  90000, 15000, NULL, NULL, 20000),
(14, 'Sana',    'FULLTIME', 47000, 2500, NULL, NULL, NULL),
(15, 'Faisal',  'PARTTIME', NULL, NULL, 85,  320, NULL),
(16, 'Iqra',    'FULLTIME', 53000, 3500, NULL, NULL, NULL),
(17, 'Rizwan',  'FULLTIME', 62000, 6000, NULL, NULL, NULL),
(18, 'Mehwish', 'PARTTIME', NULL, NULL, 50,  450, NULL),
(19, 'Asad',    'MANAGER',  95000, 14000, NULL, NULL, 22000),
(20, 'Laiba',   'FULLTIME', 45000, 2000, NULL, NULL, NULL),
(21, 'Tariq',   'FULLTIME', 56000, 4000, NULL, NULL, NULL),
(22, 'Anum',    'PARTTIME', NULL, NULL, 110, 280, NULL),
(23, 'Junaid',  'FULLTIME', 59000, 5000, NULL, NULL, NULL),
(24, 'Rabia',   'FULLTIME', 51000, 3000, NULL, NULL, NULL),
(25, 'Imran',   'MANAGER',  88000, 11000, NULL, NULL, 17000);

INSERT INTO users VALUES
('fatima',  'fatima123',  'EMPLOYEE', 4),
('usman',   'usman123',   'EMPLOYEE', 5),
('hina',    'hina123',    'EMPLOYEE', 6),
('bilal',   'bilal123',   'EMPLOYEE', 7),
('zara',    'zara123',    'EMPLOYEE', 8),
('hamza',   'hamza123',   'EMPLOYEE', 9),
('maria',   'maria123',   'EMPLOYEE', 10),
('danish',  'danish123',  'EMPLOYEE', 11),
('noor',    'noor123',    'EMPLOYEE', 12),
('kamran',  'kamran123',  'EMPLOYEE', 13),
('sana',    'sana123',    'EMPLOYEE', 14),
('faisal',  'faisal123',  'EMPLOYEE', 15),
('iqra',    'iqra123',    'EMPLOYEE', 16),
('rizwan',  'rizwan123',  'EMPLOYEE', 17),
('mehwish', 'mehwish123', 'EMPLOYEE', 18),
('asad',    'asad123',    'EMPLOYEE', 19),
('laiba',   'laiba123',   'EMPLOYEE', 20),
('tariq',   'tariq123',   'EMPLOYEE', 21),
('anum',    'anum123',    'EMPLOYEE', 22),
('junaid',  'junaid123',  'EMPLOYEE', 23),
('rabia',   'rabia123',   'EMPLOYEE', 24),
('imran',   'imran123',   'EMPLOYEE', 25);

SELECT * FROM employees;
SELECT * FROM users;
