CREATE DATABASE logistics_db;
USE logistics_db;

CREATE TABLE hubs (
    hub_id INT PRIMARY KEY AUTO_INCREMENT,
    hub_name VARCHAR(50) NOT NULL,
    city VARCHAR(50) NOT NULL
);

CREATE TABLE carriers (
    carrier_id INT PRIMARY KEY AUTO_INCREMENT,
    carrier_name VARCHAR(50) NOT NULL
);

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL
);

CREATE TABLE employees (
    emp_id INT PRIMARY KEY AUTO_INCREMENT,
    emp_name VARCHAR(100) NOT NULL,
    supervisor_id INT NULL,
    FOREIGN KEY (supervisor_id) REFERENCES employees(emp_id)
);

CREATE TABLE shipments (
    shipment_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    origin_hub_id INT NOT NULL,
    dest_hub_id INT NOT NULL,
    carrier_id INT NOT NULL,
    shipping_cost DECIMAL(10,2) NOT NULL,
    expected_days INT NOT NULL,
    actual_days INT NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (origin_hub_id) REFERENCES hubs(hub_id),
    FOREIGN KEY (dest_hub_id) REFERENCES hubs(hub_id),
    FOREIGN KEY (carrier_id) REFERENCES carriers(carrier_id)
);

INSERT INTO hubs (hub_name, city) VALUES
('North Hub', 'Delhi'),
('South Hub', 'Chennai'),
('West Hub', 'Mumbai'),
('East Hub', 'Kolkata'); -- No outbound shipments

INSERT INTO carriers (carrier_name) VALUES
('BlueDart Express'),
('Delhivery Fast'),
('Idle Freight'); -- No shipments

INSERT INTO customers (customer_name) VALUES
('Acme Corp'),       -- Ships to all 4 hubs
('Globex Ltd'),
('Inactive Client'); -- Zero shipments

INSERT INTO employees (emp_name, supervisor_id) VALUES
('Rajesh Nair', NULL),
('Sonia Verma', 1),
('Amitabh Roy', 1);

INSERT INTO shipments (customer_id, origin_hub_id, dest_hub_id, carrier_id, shipping_cost, expected_days, actual_days) VALUES
(1, 1, 1, 1, 600.00, 2, 2),
(1, 1, 2, 1, 450.00, 3, 6), 
(1, 2, 3, 2, 300.00, 2, 2),
(1, 3, 4, 2, 750.00, 4, 5),
(2, 1, 2, 1, 200.00, 3, 7); 

-- Q1: Shipments delayed by more than 2 days with carrier names (INNER JOIN)
SELECT s.shipment_id, c.carrier_name, (s.actual_days - s.expected_days) AS delay_days
FROM shipments s
INNER JOIN carriers c ON s.carrier_id = c.carrier_id
WHERE (s.actual_days - s.expected_days) > 2;

-- Q2: Hubs with no outbound shipments (LEFT JOIN)
SELECT h.hub_id, h.hub_name
FROM hubs h
LEFT JOIN shipments s ON h.hub_id = s.origin_hub_id
WHERE s.shipment_id IS NULL;

-- Q3: Employees with their supervisors (SELF JOIN)
SELECT e.emp_name AS employee, COALESCE(sup.emp_name, 'Director') AS supervisor
FROM employees e
LEFT JOIN employees sup ON e.supervisor_id = sup.emp_id;

-- Q4: All carriers and their shipment counts, including idle carriers (RIGHT JOIN)
SELECT c.carrier_name, COUNT(s.shipment_id) AS total_shipments
FROM shipments s
RIGHT JOIN carriers c ON s.carrier_id = c.carrier_id
GROUP BY c.carrier_id, c.carrier_name;

-- Q5: Complete shipment route details (Multiple INNER JOINs)
SELECT s.shipment_id, cu.customer_name, h1.hub_name AS origin, h2.hub_name AS destination
FROM shipments s
INNER JOIN customers cu ON s.customer_id = cu.customer_id
INNER JOIN hubs h1 ON s.origin_hub_id = h1.hub_id
INNER JOIN hubs h2 ON s.dest_hub_id = h2.hub_id;

-- Q6: Customers who have never booked a shipment (LEFT JOIN)
SELECT cu.customer_id, cu.customer_name
FROM customers cu
LEFT JOIN shipments s ON cu.customer_id = s.customer_id
WHERE s.shipment_id IS NULL;

-- Q7: Hubs with no inbound shipments (RIGHT JOIN)
SELECT h.hub_id, h.hub_name
FROM shipments s
RIGHT JOIN hubs h ON s.dest_hub_id = h.hub_id
WHERE s.shipment_id IS NULL;

-- Q8: Total shipping spend per customer (INNER JOIN)
SELECT cu.customer_name, ROUND(SUM(s.shipping_cost), 2) AS total_spend
FROM customers cu
INNER JOIN shipments s ON cu.customer_id = s.customer_id
GROUP BY cu.customer_id, cu.customer_name;

-- Q9: Average delay per carrier including carriers with no delays (LEFT JOIN)
SELECT c.carrier_name, ROUND(AVG(COALESCE(s.actual_days - s.expected_days, 0)), 2) AS avg_delay
FROM carriers c
LEFT JOIN shipments s ON c.carrier_id = s.carrier_id
GROUP BY c.carrier_id, c.carrier_name;

-- Q10: Peers working under the same supervisor (SELF JOIN)
SELECT e1.emp_name AS employee_1, e2.emp_name AS employee_2, e1.supervisor_id
FROM employees e1
INNER JOIN employees e2 ON e1.supervisor_id = e2.supervisor_id AND e1.emp_id < e2.emp_id;

SELECT cu.customer_id, cu.customer_name
FROM customers cu
WHERE NOT EXISTS (
    SELECT 1 FROM hubs h
    WHERE NOT EXISTS (
        SELECT 1 FROM shipments s
        WHERE s.customer_id = cu.customer_id AND s.dest_hub_id = h.hub_id
    )
);

SELECT c.carrier_id, c.carrier_name, ROUND(AVG(s.actual_days - s.expected_days), 2) AS carrier_avg_delay
FROM carriers c
INNER JOIN shipments s ON c.carrier_id = s.carrier_id
GROUP BY c.carrier_id, c.carrier_name
HAVING AVG(s.actual_days - s.expected_days) > ALL (
    SELECT AVG(actual_days - expected_days) FROM shipments
);


SELECT shipment_id, carrier_id, shipping_cost
FROM shipments
WHERE carrier_id IN (SELECT carrier_id FROM shipments WHERE (actual_days - expected_days) > 3)
  AND shipping_cost > ANY (SELECT shipping_cost FROM shipments WHERE origin_hub_id = 1);

SELECT DISTINCT cu.customer_id, cu.customer_name
FROM customers cu
INNER JOIN shipments s ON cu.customer_id = s.customer_id
WHERE s.shipping_cost > 500;

-- Rewrite 2: Hubs with no outbound shipments
SELECT h.hub_id, h.hub_name
FROM hubs h
LEFT JOIN shipments s ON h.hub_id = s.origin_hub_id
WHERE s.shipment_id IS NULL;

-- TASK 4: Nested subquery returning second-highest shipping cost per hub
SELECT s1.origin_hub_id, MAX(s1.shipping_cost) AS second_highest_cost
FROM shipments s1
WHERE s1.shipping_cost < (
    SELECT MAX(s2.shipping_cost)
    FROM shipments s2
    WHERE s2.origin_hub_id = s1.origin_hub_id
)
GROUP BY s1.origin_hub_id;