create database MySQLAssignemt;
use MySQLAssignemt;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    city VARCHAR(50) NOT NULL,
    created_at DATE NOT NULL
);

CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    amount DECIMAL(10,2),
    payment_date DATE,
    method VARCHAR(30),
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

INSERT INTO customers (full_name, email, city, created_at) VALUES
('Arjun Kumar', 'arjun@mail.com', 'Chennai', '2026-01-10'),
('Priya Sharma', 'priya@mail.com', 'Bengaluru', '2026-02-15'),
('Karthik Raja', 'karthik@mail.com', 'Chennai', '2026-03-01'),
('Meera Nair', 'meera@mail.com', 'Mumbai', '2026-04-20'); -- No orders

INSERT INTO products (product_name, category, unit_price) VALUES
('Laptop Pro', 'Electronics', 1200.00),
('Wireless Mouse', 'Accessories', 25.00),
('Mechanical Keyboard', 'Accessories', 85.00),
('4K Monitor', 'Electronics', 350.00),
('USB-C Hub', 'Accessories', 45.00),
('Desk Lamp', 'Home Office', 30.00);

INSERT INTO orders (customer_id, order_date, status) VALUES
(1, '2026-10-05', 'DELIVERED'),
(1, '2026-10-18', 'DELIVERED'),
(1, '2026-11-02', 'DELIVERED'),
(1, '2026-11-25', 'DELIVERED'), -- Customer 1 has > 3 orders
(2, '2026-11-10', 'DELIVERED'),
(3, '2026-12-01', 'PENDING');   -- Unpaid order

INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 1200.00), (1, 2, 2, 25.00),
(2, 3, 1, 85.00),
(3, 4, 2, 350.00),
(4, 5, 3, 45.00),
(5, 1, 1, 1200.00), (5, 6, 2, 30.00),
(6, 2, 4, 25.00);

INSERT INTO payments (order_id, amount, payment_date, method) VALUES
(1, 1250.00, '2026-10-05', 'CARD'),
(2, 85.00, '2026-10-18', 'UPI'),
(3, 700.00, '2026-11-02', 'CARD'),
(4, 135.00, '2026-11-25', 'UPI'),
(5, NULL, NULL, 'COD');


SELECT 
    p.product_name,
    ROUND(SUM(oi.quantity * oi.unit_price), 2) AS total_revenue
FROM products p
INNER JOIN order_items oi ON p.product_id = oi.product_id
GROUP BY p.product_id, p.product_name
ORDER BY total_revenue DESC
LIMIT 5;

SELECT 
    DATE_FORMAT(o.order_date, '%Y-%m') AS sales_month,
    UPPER(DATE_FORMAT(o.order_date, '%M %Y')) AS formatted_month,
    COUNT(DISTINCT o.order_id) AS total_orders,
    ROUND(SUM(oi.quantity * oi.unit_price), 2) AS monthly_revenue
FROM orders o
INNER JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY sales_month, formatted_month
ORDER BY sales_month;

SELECT 
    c.customer_id,
    CONCAT(UPPER(c.full_name), ' (', c.city, ')') AS customer_label,
    COUNT(o.order_id) AS order_count
FROM customers c
INNER JOIN orders o ON c.customer_id = o.customer_id
WHERE o.status <> 'CANCELLED'
GROUP BY c.customer_id, c.full_name, c.city
HAVING COUNT(o.order_id) > 3;

SELECT 
    c.city,
    ROUND(SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id), 2) AS avg_basket_value
FROM customers c
INNER JOIN orders o ON c.customer_id = o.customer_id
INNER JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.city
ORDER BY avg_basket_value DESC;

SELECT 
    o.order_id,
    o.customer_id,
    o.order_date,
    DATEDIFF(CURDATE(), o.order_date) AS days_unpaid
FROM orders o
LEFT JOIN payments p ON o.order_id = p.order_id
WHERE p.payment_id IS NULL;

SELECT 
    c.customer_id,
    c.full_name,
    c.email
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL;

SELECT 
    p.category,
    ROUND(SUM(oi.quantity * oi.unit_price), 2) AS category_revenue,
    ROUND(
        (SUM(oi.quantity * oi.unit_price) * 100.0) / 
        (SELECT SUM(quantity * unit_price) FROM order_items), 
    2) AS revenue_share_pct
FROM products p
INNER JOIN order_items oi ON p.product_id = oi.product_id
GROUP BY p.category
ORDER BY revenue_share_pct DESC;

SELECT 
    DATE(o.order_date) AS order_day,
    ROUND(SUM(oi.quantity * oi.unit_price), 2) AS daily_sales
FROM orders o
INNER JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY order_day
ORDER BY daily_sales DESC
LIMIT 1;

SELECT 
    COUNT(*) AS total_orders_counted,
    COUNT(p.amount) AS paid_orders_counted,
    SUM(p.amount) AS total_collected,
    ROUND(AVG(p.amount), 2) AS avg_ignoring_unpaid,
    ROUND(AVG(COALESCE(p.amount, 0)), 2) AS true_avg_including_unpaid
FROM orders o
LEFT JOIN payments p ON o.order_id = p.order_id;