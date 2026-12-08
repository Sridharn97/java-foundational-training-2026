CREATE DATABASE insurance_reporting_db;
USE insurance_reporting_db;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    dob DATE NOT NULL
);

CREATE TABLE agents (
    agent_id INT PRIMARY KEY AUTO_INCREMENT,
    agent_name VARCHAR(100) NOT NULL
);

CREATE TABLE policies (
    policy_id INT PRIMARY KEY AUTO_INCREMENT,
    policy_number VARCHAR(20) UNIQUE NOT NULL,
    customer_id INT NOT NULL,
    agent_id INT NOT NULL,
    product_name VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (agent_id) REFERENCES agents(agent_id)
);

CREATE TABLE premiums (
    premium_id INT PRIMARY KEY AUTO_INCREMENT,
    policy_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    paid_date DATE NOT NULL,
    FOREIGN KEY (policy_id) REFERENCES policies(policy_id)
);

CREATE TABLE claims (
    claim_id INT PRIMARY KEY AUTO_INCREMENT,
    policy_id INT NOT NULL,
    claim_amount DECIMAL(10,2) NOT NULL,
    claim_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (policy_id) REFERENCES policies(policy_id)
);

INSERT INTO customers (full_name, dob) VALUES
('Vikram Seth', '1999-05-12'),   -- Age ~27 (18-30)
('Ananya Rao', '1984-08-22'),    -- Age ~42 (31-50)
('Suresh Menon', '1965-02-10');  -- Age ~61 (51+)

INSERT INTO agents (agent_name) VALUES
('Ravi Verma'), ('Sneha Kapoor'), ('Deepak Joshi'),
('Neha Gupta'), ('Amit Shah'), ('Kiran Bedi');

INSERT INTO policies (policy_number, customer_id, agent_id, product_name, start_date, end_date, status) VALUES
('POL-2025-8841', 1, 1, 'Motor Shield', '2025-12-20', DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'ACTIVE'),
('POL-2025-8842', 1, 2, 'Health Plus', '2025-06-01', '2026-06-01', 'ACTIVE'), -- Customer 1 has 2 active policies
('POL-2025-8843', 2, 3, 'Motor Shield', '2025-12-25', DATE_ADD(CURDATE(), INTERVAL 25 DAY), 'ACTIVE'),
('POL-2025-8844', 3, 4, 'Life Secure', '2025-09-15', '2026-09-15', 'ACTIVE'),
('POL-2025-8845', 2, 5, 'Travel Safe', '2025-10-01', '2026-10-01', 'ACTIVE');

INSERT INTO premiums (policy_id, amount, paid_date) VALUES
(1, 1000.00, '2025-12-20'),
(2, 2000.00, '2025-06-01'),
(3, 1500.00, '2025-12-25'),
(4, 3000.00, '2025-09-15'),
(5, 500.00, '2025-10-01');

INSERT INTO claims (policy_id, claim_amount, claim_date, status) VALUES
(1, 1800.00, '2026-03-10', 'APPROVED'), -- Motor Shield claims: 1800 / 2500 = 72% (>60%)
(2, 400.00, '2026-04-05', 'APPROVED');  -- Health Plus claims: 400 / 2000 = 20%

SELECT 
    CONCAT('XXXX-', SUBSTRING(p.policy_number, -4)) AS masked_policy_no,
    c.full_name,
    p.product_name,
    p.end_date,
    DATEDIFF(p.end_date, CURDATE()) AS days_to_expiry
FROM policies p
INNER JOIN customers c ON p.customer_id = c.customer_id
WHERE p.status = 'ACTIVE'
  AND p.end_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY);

SELECT 
    p.product_name,
    ROUND(SUM(pr.amount), 2) AS total_premium
FROM policies p
INNER JOIN premiums pr ON p.policy_id = pr.policy_id
GROUP BY p.product_name;

SELECT 
    c.customer_id,
    c.full_name,
    COUNT(p.policy_id) AS active_policies
FROM customers c
INNER JOIN policies p ON c.customer_id = p.customer_id
WHERE p.status = 'ACTIVE'
GROUP BY c.customer_id, c.full_name
HAVING COUNT(p.policy_id) > 1;


SELECT 
    p.product_name,
    ROUND(SUM(pr.amount), 2) AS total_premium,
    ROUND(COALESCE(SUM(cl.claim_amount), 0), 2) AS total_claims,
    ROUND((COALESCE(SUM(cl.claim_amount), 0) / SUM(pr.amount)) * 100, 2) AS claim_ratio_pct
FROM policies p
INNER JOIN premiums pr ON p.policy_id = pr.policy_id
LEFT JOIN claims cl ON p.policy_id = cl.policy_id
GROUP BY p.product_name
HAVING claim_ratio_pct > 60;

SELECT 
    p.policy_id,
    p.policy_number,
    p.product_name
FROM policies p
LEFT JOIN claims cl ON p.policy_id = cl.policy_id
WHERE cl.claim_id IS NULL;

SELECT 
    CASE 
        WHEN FLOOR(DATEDIFF(CURDATE(), c.dob) / 365.25) BETWEEN 18 AND 30 THEN '18-30'
        WHEN FLOOR(DATEDIFF(CURDATE(), c.dob) / 365.25) BETWEEN 31 AND 50 THEN '31-50'
        ELSE '51+'
    END AS age_band,
    ROUND(AVG(pr.amount), 2) AS avg_premium
FROM customers c
INNER JOIN policies p ON c.customer_id = p.customer_id
INNER JOIN premiums pr ON p.policy_id = pr.policy_id
GROUP BY age_band
ORDER BY age_band;

SELECT 
    DATE_FORMAT(start_date, '%Y-%m') AS issue_month,
    COUNT(policy_id) AS new_policies_count
FROM policies
GROUP BY issue_month
ORDER BY issue_month;


SELECT 
    a.agent_id,
    a.agent_name,
    ROUND(SUM(pr.amount), 2) AS total_premium_sold
FROM agents a
INNER JOIN policies p ON a.agent_id = p.agent_id
INNER JOIN premiums pr ON p.policy_id = pr.policy_id
GROUP BY a.agent_id, a.agent_name
ORDER BY total_premium_sold DESC
LIMIT 5;


SELECT 
    prod.product_name,
    tiers.tier_name
FROM (SELECT DISTINCT product_name FROM policies) prod
CROSS JOIN (SELECT 'Standard' AS tier_name UNION ALL SELECT 'Gold') tiers;