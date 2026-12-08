CREATE DATABASE telecom_billing_db;
USE telecom_billing_db;

CREATE TABLE plans (
    plan_id INT PRIMARY KEY AUTO_INCREMENT,
    plan_name VARCHAR(50) NOT NULL,
    monthly_fee DECIMAL(10,2) NOT NULL,
    data_limit_mb INT NOT NULL
);

CREATE TABLE subscribers (
    sub_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    circle VARCHAR(50) NOT NULL,
    plan_id INT NOT NULL,
    FOREIGN KEY (plan_id) REFERENCES plans(plan_id)
);

CREATE TABLE call_records (
    call_id INT PRIMARY KEY AUTO_INCREMENT,
    sub_id INT NOT NULL,
    call_date DATE NOT NULL,
    duration_mins INT,
    data_used_mb INT,
    FOREIGN KEY (sub_id) REFERENCES subscribers(sub_id)
);

CREATE TABLE invoices (
    invoice_id INT PRIMARY KEY AUTO_INCREMENT,
    sub_id INT NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    due_date DATE NOT NULL,
    paid_status VARCHAR(20) NOT NULL,
    FOREIGN KEY (sub_id) REFERENCES subscribers(sub_id)
);

INSERT INTO plans (plan_name, monthly_fee, data_limit_mb) VALUES
('Basic 299', 299.00, 1500),
('Super 599', 599.00, 5000),
('Ultra 999', 999.00, 15000);

INSERT INTO subscribers (full_name, circle, plan_id) VALUES
('Rohan Das', 'Chennai', 1),
('Kavita Iyer', 'Chennai', 2),
('Manoj Tiwari', 'Mumbai', 3),
('Divya Pillai', 'Delhi', 1); -- No usage rows

INSERT INTO call_records (sub_id, call_date, duration_mins, data_used_mb) VALUES
(1, '2026-11-10', 120, 1800), -- Exceeds Basic 299 limit (1500 MB)
(2, '2026-11-12', 300, 4200),
(3, '2026-11-15', 450, 12000);

INSERT INTO invoices (sub_id, billing_month, amount, due_date, paid_status) VALUES
(1, '2026-10', 299.00, DATE_SUB(CURDATE(), INTERVAL 25 DAY), 'UNPAID'), -- Overdue > 15 days
(2, '2026-10', 599.00, DATE_SUB(CURDATE(), INTERVAL 20 DAY), 'PAID'),
(3, '2026-11', 999.00, DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'UNPAID'),
(4, '2026-11', 299.00, DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'UNPAID');

SELECT 
    pl.plan_name,
    COALESCE(SUM(cr.duration_mins), 0) AS total_call_minutes
FROM plans pl
LEFT JOIN subscribers s ON pl.plan_id = s.plan_id
LEFT JOIN call_records cr ON s.sub_id = cr.sub_id
GROUP BY pl.plan_id, pl.plan_name;


SELECT 
    s.sub_id,
    s.full_name,
    pl.plan_name,
    pl.data_limit_mb,
    SUM(cr.data_used_mb) AS total_data_used
FROM subscribers s
INNER JOIN plans pl ON s.plan_id = pl.plan_id
INNER JOIN call_records cr ON s.sub_id = cr.sub_id
GROUP BY s.sub_id, s.full_name, pl.plan_name, pl.data_limit_mb
HAVING SUM(cr.data_used_mb) > pl.data_limit_mb;

SELECT 
    billing_month,
    ROUND(SUM(amount), 2) AS monthly_revenue
FROM invoices
GROUP BY billing_month
ORDER BY billing_month;

SELECT 
    CONCAT('INV-', LPAD(invoice_id, 5, '0')) AS formatted_invoice_no,
    sub_id,
    due_date,
    DATEDIFF(CURDATE(), due_date) AS days_overdue,
    CASE 
        WHEN paid_status = 'PAID' THEN 'Settled'
        WHEN DATEDIFF(CURDATE(), due_date) > 15 THEN 'Critically Overdue'
        WHEN CURDATE() > due_date THEN 'Overdue'
        ELSE 'Within Due Date'
    END AS due_date_status
FROM invoices
WHERE paid_status <> 'PAID'
  AND DATEDIFF(CURDATE(), due_date) > 15;

-- ----------------------------------------------------------------------------
-- TASK 1.5: Subscribers with no usage
-- Expected Output: Divya Pillai (sub_id 4).
-- ----------------------------------------------------------------------------
SELECT 
    s.sub_id,
    s.full_name,
    s.circle
FROM subscribers s
LEFT JOIN call_records cr ON s.sub_id = cr.sub_id
WHERE cr.call_id IS NULL;

-- ----------------------------------------------------------------------------
-- TASK 1.6: ARPU (Average Revenue Per User) by circle
-- Expected Output: Mumbai (999.00), Chennai (449.00), Delhi (299.00).
-- ----------------------------------------------------------------------------
SELECT 
    s.circle,
    ROUND(COALESCE(SUM(i.amount), 0) / COUNT(DISTINCT s.sub_id), 2) AS arpu
FROM subscribers s
LEFT JOIN invoices i ON s.sub_id = i.sub_id
GROUP BY s.circle;

SELECT 
    pl.plan_name,
    COUNT(s.sub_id) AS subscriber_count
FROM plans pl
LEFT JOIN subscribers s ON pl.plan_id = s.plan_id
GROUP BY pl.plan_id, pl.plan_name
ORDER BY subscriber_count DESC;


SELECT 
    s.sub_id,
    s.full_name,
    SUM(cr.data_used_mb) AS total_mb_used
FROM subscribers s
INNER JOIN call_records cr ON s.sub_id = cr.sub_id
GROUP BY s.sub_id, s.full_name
ORDER BY total_mb_used DESC
LIMIT 10;

-- ----------------------------------------------------------------------------
-- TASK 3: Effect of NULL on SUM and AVG & fix with IFNULL / COALESCE
-- Answer in Comment:
--   Divya Pillai has no call_records, yielding NULL in LEFT JOIN.
--   AVG(cr.duration_mins) = 290.00 (870 / 3 active users), inflating the mean.
--   AVG(COALESCE(cr.duration_mins, 0)) = 217.50 (870 / 4 total users).
-- ----------------------------------------------------------------------------
SELECT 
    ROUND(AVG(cr.duration_mins), 2) AS inflated_avg_ignoring_nulls,
    ROUND(AVG(COALESCE(cr.duration_mins, 0)), 2) AS accurate_avg_with_coalesce,
    SUM(IFNULL(cr.duration_mins, 0)) AS safe_total_minutes
FROM subscribers s
LEFT JOIN call_records cr ON s.sub_id = cr.sub_id;

SELECT 
    s.circle,
    pl.plan_name,
    ROUND(SUM(i.amount), 2) AS total_revenue
FROM subscribers s
INNER JOIN plans pl ON s.plan_id = pl.plan_id
INNER JOIN invoices i ON s.sub_id = i.sub_id
GROUP BY s.circle, pl.plan_name
ORDER BY s.circle, total_revenue DESC;