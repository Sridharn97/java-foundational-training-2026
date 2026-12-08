CREATE DATABASE bank_loan_db;
USE bank_loan_db;

CREATE TABLE branches (
    branch_id INT PRIMARY KEY AUTO_INCREMENT,
    branch_name VARCHAR(50) NOT NULL,
    city VARCHAR(50) NOT NULL
);

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL
);

CREATE TABLE loans (
    loan_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    branch_id INT NOT NULL,
    principal_amount DECIMAL(12,2) NOT NULL,
    overdue_instalments INT DEFAULT 0,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (branch_id) REFERENCES branches(branch_id)
);

CREATE TABLE repayments (
    repayment_id INT PRIMARY KEY AUTO_INCREMENT,
    loan_id INT NOT NULL,
    amount_paid DECIMAL(10,2) NOT NULL,
    payment_date DATE NOT NULL,
    FOREIGN KEY (loan_id) REFERENCES loans(loan_id)
);

CREATE TABLE guarantors (
    guarantor_id INT PRIMARY KEY AUTO_INCREMENT,
    loan_id INT NOT NULL,
    customer_id INT NOT NULL,
    FOREIGN KEY (loan_id) REFERENCES loans(loan_id),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

INSERT INTO branches (branch_name, city) VALUES
('Anna Nagar Branch', 'Chennai'),
('Indiranagar Branch', 'Bengaluru'),
('Rural Empty Branch', 'Madurai'); -- Branch with no loans

INSERT INTO customers (full_name, phone) VALUES
('Harishankar R', '9840011111'), -- Loans in >1 branch + Guarantor
('Nandini Devi', '9840022222'),  -- Overdue >3 instalments, no repayment in 60 days
('Gautam Menon', '9840033333'),  -- High loan exceeding branch average
('Shruti Das', '9840044444');    -- Neither borrower nor guarantor

INSERT INTO loans (customer_id, branch_id, principal_amount, overdue_instalments, status) VALUES
(1, 1, 50000.00, 0, 'ACTIVE'),
(1, 2, 75000.00, 1, 'ACTIVE'),
(2, 1, 40000.00, 4, 'ACTIVE'),
(3, 1, 150000.00, 0, 'ACTIVE');

INSERT INTO repayments (loan_id, amount_paid, payment_date) VALUES
(1, 10000.00, DATE_SUB(CURDATE(), INTERVAL 15 DAY)),
(3, 5000.00, DATE_SUB(CURDATE(), INTERVAL 90 DAY)); -- > 60 days ago

INSERT INTO guarantors (loan_id, customer_id) VALUES
(3, 1), -- Customer 1 is both borrower and guarantor
(4, 1); -- Customer 1 guarantees two loans

-- Q1: Loans overdue by more than three instalments
SELECT l.loan_id, c.full_name, c.phone, l.overdue_instalments
FROM loans l
INNER JOIN customers c ON l.customer_id = c.customer_id
WHERE l.overdue_instalments > 3;

-- Q2: Customers with loans in more than one branch
SELECT c.customer_id, c.full_name, COUNT(DISTINCT l.branch_id) AS branch_count
FROM customers c
INNER JOIN loans l ON c.customer_id = l.customer_id
GROUP BY c.customer_id, c.full_name
HAVING COUNT(DISTINCT l.branch_id) > 1;

-- Q3: Guarantors who are also borrowers
SELECT DISTINCT c.customer_id, c.full_name
FROM customers c
INNER JOIN loans l ON c.customer_id = l.customer_id
INNER JOIN guarantors g ON c.customer_id = g.customer_id;

-- Q4: Branches with no loans
SELECT b.branch_id, b.branch_name
FROM branches b
LEFT JOIN loans l ON b.branch_id = l.branch_id
WHERE l.loan_id IS NULL;

-- Q5: Total repayments collected per loan
SELECT l.loan_id, l.principal_amount, COALESCE(SUM(r.amount_paid), 0) AS total_repaid
FROM loans l
LEFT JOIN repayments r ON l.loan_id = r.loan_id
GROUP BY l.loan_id, l.principal_amount;

-- Q6: Loans without any guarantor assigned
SELECT l.loan_id, l.principal_amount
FROM loans l
LEFT JOIN guarantors g ON l.loan_id = g.loan_id
WHERE g.guarantor_id IS NULL;

-- Q7: Branch-wise total portfolio exposure
SELECT b.branch_name, ROUND(SUM(l.principal_amount), 2) AS total_exposure
FROM branches b
INNER JOIN loans l ON b.branch_id = l.branch_id
GROUP BY b.branch_id, b.branch_name;

-- Q8: Borrowers sharing the same guarantor (SELF JOIN)
SELECT g1.loan_id AS loan_1, g2.loan_id AS loan_2, g1.customer_id AS shared_guarantor_id
FROM guarantors g1
INNER JOIN guarantors g2 ON g1.customer_id = g2.customer_id AND g1.loan_id < g2.loan_id;

-- Q9: Customers who are neither borrowers nor guarantors
SELECT c.customer_id, c.full_name
FROM customers c
LEFT JOIN loans l ON c.customer_id = l.customer_id
LEFT JOIN guarantors g ON c.customer_id = g.customer_id
WHERE l.loan_id IS NULL AND g.guarantor_id IS NULL;

-- Q10: Top 5 largest loans with branch and customer names
SELECT l.loan_id, c.full_name, b.branch_name, l.principal_amount
FROM loans l
INNER JOIN customers c ON l.customer_id = c.customer_id
INNER JOIN branches b ON l.branch_id = b.branch_id
ORDER BY l.principal_amount DESC
LIMIT 5;

-- TASK 2: Customers whose total loan exposure exceeds the branch average
-- Correlated Subquery:
SELECT l1.customer_id, l1.branch_id, SUM(l1.principal_amount) AS customer_exposure
FROM loans l1
GROUP BY l1.customer_id, l1.branch_id
HAVING SUM(l1.principal_amount) > (
    SELECT AVG(l2.principal_amount)
    FROM loans l2
    WHERE l2.branch_id = l1.branch_id
);

-- Uncorrelated Subquery:
SELECT customer_id, SUM(principal_amount) AS customer_exposure
FROM loans
GROUP BY customer_id
HAVING SUM(principal_amount) > (SELECT AVG(principal_amount) FROM loans);

-- TASK 3: EXISTS and NOT EXISTS - Customers with a loan but no repayment in last 60 days
SELECT c.customer_id, c.full_name
FROM customers c
WHERE EXISTS (
    SELECT 1 FROM loans l WHERE l.customer_id = c.customer_id AND l.status = 'ACTIVE'
)
AND NOT EXISTS (
    SELECT 1 
    FROM loans l
    INNER JOIN repayments r ON l.loan_id = r.loan_id
    WHERE l.customer_id = c.customer_id
      AND r.payment_date >= DATE_SUB(CURDATE(), INTERVAL 60 DAY)
);

-- TASK 4: Nested subquery - Branches whose highest loan > average of all branch maximums
SELECT branch_id, MAX(principal_amount) AS branch_max_loan
FROM loans
GROUP BY branch_id
HAVING MAX(principal_amount) > (
    SELECT AVG(max_per_branch)
    FROM (
        SELECT MAX(principal_amount) AS max_per_branch
        FROM loans
        GROUP BY branch_id
    ) branch_peaks
);