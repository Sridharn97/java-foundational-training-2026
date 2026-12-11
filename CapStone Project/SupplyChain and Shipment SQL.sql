USE supplychain;

INSERT INTO Contact (Contact_id, phone, Email) VALUES
(1, '9000000001', 'ravi@mail.com'),
(2, '9000000002', 'meena@mail.com'),
(4, '9000000004', 'chennai.hub@supplychain.com'),
(5, '9000000005', 'mumbai.hub@supplychain.com'),
(9, '9811111111', 'receiver1@mail.com'),
(14, '9866666666', 'receiver6@mail.com');

INSERT INTO Address (Address_id, Address, City, State, pincode) VALUES
(1, '12 Anna Salai', 'Chennai', 'Tamil Nadu', '600002'),
(2, '8 Gandhi Road', 'Coimbatore', 'Tamil Nadu', '641001'),
(3, '21 MG Road', 'Bengaluru', 'Karnataka', '560001'),
(4, 'Hub Road 1', 'Chennai', 'Tamil Nadu', '600001'),
(12, '14 Ring Road', 'Hyderabad', 'Telangana', '500001');

INSERT INTO User (id, user_name, password, role, isActive) VALUES
(1, 'admin', SHA1('admin123'), 'ADMIN', 1),
(2, 'staff1', SHA1('staff123'), 'HUB_STAFF', 1),
(3, 'ravi', SHA1('ravi123'), 'CUSTOMER', 1),
(4, 'meena', SHA1('meena123'), 'CUSTOMER', 1),
(5, 'kiran', SHA1('kiran123'), 'CUSTOMER', 1);

INSERT INTO Customer (id, name, Address_Address_id, User_id, Contact_Contact_id) VALUES
(1, 'Ravi Kumar', 1, 3, 1),
(2, 'Meena Iyer', 2, 4, 2),
(3, 'Kiran Rao', 3, 5, 3);

INSERT INTO Carrier (carrier_id, carrier_name, Contact_Contact_id) VALUES
(1, 'BlueDart Express', 7),
(2, 'DTDC Logistics', 8);

INSERT INTO Hub (Hub_id, Hub_name, Contact_Contact_id, Address_Address_id) VALUES
(1, 'Chennai Central Hub', 4, 4),
(2, 'Mumbai Hub', 5, 5),
(3, 'Delhi Hub', 6, 6);

INSERT INTO Shipment_Status (status_id, status_name) VALUES
(1, 'CREATED'),
(2, 'IN_TRANSIT'),
(3, 'OUT_FOR_DELIVERY'),
(4, 'DELIVERED'),
(5, 'EXCEPTION');

INSERT INTO Weight (Weight_id, Weight, Charge) VALUES
(1, 1, 50),
(2, 5, 120),
(3, 10, 200),
(4, 50, 500);

INSERT INTO Shipment (Shipmetn_id, created_date, Expected_Date, delivered_at, Contact_Contact_id, Shipment_Status_status_id, Carrier_carrier_id) VALUES
(1, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 4 DAY, 9, 4, 1),
(2, NOW() - INTERVAL 3 DAY, NOW() + INTERVAL 2 DAY, '1900-01-01 00:00:00', 10, 2, 1),
(3, NOW() - INTERVAL 2 DAY, NOW() + INTERVAL 1 DAY, '1900-01-01 00:00:00', 11, 3, 2),
(4, NOW(), NOW() + INTERVAL 3 DAY, '1900-01-01 00:00:00', 12, 1, 1),
(5, NOW() - INTERVAL 4 DAY, NOW() + INTERVAL 1 DAY, '1900-01-01 00:00:00', 13, 5, 2),
(6, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 1 DAY, '1900-01-01 00:00:00', 14, 2, 1);

INSERT INTO Orders (order_id, `item name`, isFragile, weight, order_date, Shipment_Shipmetn_id, Customer_id, Address_Address_id) VALUES
(1, 'Laptop', 1, 3, NOW() - INTERVAL 7 DAY, 1, 1, 7),
(2, 'Books', 0, 8, NOW() - INTERVAL 3 DAY, 2, 1, 8),
(3, 'Vase', 1, 2, NOW() - INTERVAL 2 DAY, 3, 2, 9),
(4, 'Shoes', 0, 1, NOW(), 4, 2, 10),
(5, 'Monitor', 1, 12, NOW() - INTERVAL 4 DAY, 5, 3, 11),
(6, 'Printer', 0, 20, NOW() - INTERVAL 6 DAY, 6, 3, 12);

INSERT INTO Scan_Event (Scan_id, event_type, Shipment_Shipmetn_id, scan_time, Hub_Hub_id) VALUES
(1, 'PICKED_UP', 1, NOW() - INTERVAL 168 HOUR, 1),
(2, 'ARRIVED_AT_HUB', 1, NOW() - INTERVAL 144 HOUR, 2),
(3, 'DEPARTED_HUB', 1, NOW() - INTERVAL 120 HOUR, 2),
(10, 'PICKED_UP', 5, NOW() - INTERVAL 96 HOUR, 1),
(11, 'PICKED_UP', 6, NOW() - INTERVAL 144 HOUR, 1);

INSERT INTO exception_case (case_id, reason, opened_at, resolved_at, case_status, Shipment_Shipmetn_id) VALUES
(1, 'Wrong address', NOW() - INTERVAL 2 DAY, '1900-01-01 00:00:00', 'OPEN', 5),
(2, 'Receiver unavailable', NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 5 DAY, 'RESOLVED', 1);

select*from contact;
select*from Address;

SELECT o.order_id, c.name AS customer_name, o.`item name`, o.weight, ss.status_name, s.Expected_Date
FROM Orders o
INNER JOIN Customer c ON c.id = o.Customer_id
INNER JOIN Shipment s ON s.Shipmetn_id = o.Shipment_Shipmetn_id
INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id
ORDER BY o.order_id;

SELECT order_id, `item name`, weight
FROM Orders
WHERE weight > (SELECT AVG(weight) FROM Orders)
ORDER BY weight DESC;

SELECT s.Shipmetn_id, ss.status_name, ca.carrier_name
FROM Shipment s
INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id
LEFT JOIN Carrier ca ON ca.carrier_id = s.Carrier_carrier_id
ORDER BY s.Shipmetn_id;

SELECT h.Hub_name, COUNT(se.Scan_id) AS total_scans
FROM Scan_Event se
RIGHT JOIN Hub h ON h.Hub_id = se.Hub_Hub_id
GROUP BY h.Hub_id, h.Hub_name
ORDER BY total_scans DESC;

SELECT c.id, c.name, ct.phone
FROM Customer c
INNER JOIN Contact ct ON ct.Contact_id = c.Contact_Contact_id
WHERE c.id IN (
    SELECT o.Customer_id
    FROM Orders o
    INNER JOIN exception_case ec ON ec.Shipment_Shipmetn_id = o.Shipment_Shipmetn_id
    WHERE ec.case_status = 'OPEN'
);
SELECT h.Hub_id, h.Hub_name
FROM Hub h
WHERE NOT EXISTS (
    SELECT 1
    FROM Scan_Event se
    WHERE se.Hub_Hub_id = h.Hub_id
);

CREATE  VIEW shipmentdetails AS
SELECT
    s.Shipmetn_id AS shipment_id,
    ss.status_name,
    ca.carrier_name,
    rc.phone AS receiver_phone,
    s.created_date AS created_at,
    s.Expected_Date AS expected_at,
    s.delivered_at,
    (s.delivered_at IS NULL AND s.Expected_Date < NOW()) AS is_overdue
FROM Shipment s
INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id
INNER JOIN Contact rc ON rc.Contact_id = s.Contact_Contact_id
LEFT JOIN Carrier ca ON ca.carrier_id = s.Carrier_carrier_id;

CREATE  VIEW ordersummary AS
SELECT
    o.order_id,
    o.Customer_id AS customer_id,
    o.`item name` AS item_name,
    o.isFragile AS is_fragile,
    o.weight AS weight_kg,
    o.order_date AS ordered_at,
    o.Shipment_Shipmetn_id AS shipment_id,
    ss.status_name,
    fn_calculate_charge(o.weight, o.isFragile) AS charge
FROM Orders o
INNER JOIN Shipment s ON s.Shipmetn_id = o.Shipment_Shipmetn_id
INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id;

select* from shipmentdetails;

CREATE VIEW scanhistory AS
SELECT
    se.Shipment_Shipmetn_id AS shipment_id,
    se.scan_time AS scanned_at,
    se.event_type,
    h.Hub_name AS hub_name
FROM Scan_Event se
INNER JOIN Hub h ON h.Hub_id = se.Hub_Hub_id;
select* from scanhistory;

CREATE  VIEW hubactivity AS
SELECT
    h.Hub_id AS hub_id,
    h.Hub_name AS hub_name,
    a.City AS city,
    COUNT(se.Scan_id) AS total_scans,
    COUNT(DISTINCT se.Shipment_Shipmetn_id) AS shipments_handled,
    MAX(se.scan_time) AS last_scan_at
FROM Hub h
INNER JOIN Address a ON a.Address_id = h.Address_Address_id
LEFT JOIN Scan_Event se ON se.Hub_Hub_id = h.Hub_id
GROUP BY h.Hub_id, h.Hub_name, a.City;
select* from hubactivity;

DELIMITER $$
CREATE PROCEDURE sp_login(
    IN p_user_name VARCHAR(45),
    IN p_password VARCHAR(45),
    OUT p_user_id INT,
    OUT p_role VARCHAR(45)
)
BEGIN
    DECLARE v_is_active TINYINT;

    SELECT id, role, isActive
    INTO p_user_id, p_role, v_is_active
    FROM User
    WHERE user_name = p_user_name
      AND password = SHA1(p_password);

    IF p_user_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Invalid Credentials';
    END IF;

    IF v_is_active = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Account is deactivated. Contact admin.';
    END IF;
END$$

DELIMITER $$
CREATE PROCEDURE addcarrierr(
    IN p_carrier_name VARCHAR(45),
    IN p_phone VARCHAR(45),
    IN p_email VARCHAR(45),
    OUT p_carrier_id INT
)
BEGIN
    DECLARE v_contact_id INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    INSERT INTO Contact (phone, Email) VALUES (p_phone, p_email);
    SET v_contact_id = LAST_INSERT_ID();

    INSERT INTO Carrier (carrier_name, Contact_Contact_id) VALUES (p_carrier_name, v_contact_id);
    SET p_carrier_id = LAST_INSERT_ID();

    COMMIT;
END$$

DELIMITER $$
CREATE PROCEDURE placeorder(
    IN p_customer_id INT,
    IN p_item_name VARCHAR(45),
    IN p_is_fragile TINYINT,
    IN p_weight DECIMAL(10,2),
    IN p_receiver_phone VARCHAR(45),
    IN p_receiver_email VARCHAR(45),
    IN p_address VARCHAR(100),
    IN p_city VARCHAR(45),
    IN p_state VARCHAR(45),
    IN p_pincode VARCHAR(10),
    OUT p_order_id INT,
    OUT p_shipment_id INT,
    OUT p_charge DECIMAL(10,2)
)
BEGIN
    DECLARE v_customer_count INT DEFAULT 0;
    DECLARE v_contact_id INT;
    DECLARE v_address_id INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SELECT COUNT(*) INTO v_customer_count FROM Customer WHERE id = p_customer_id;

    IF v_customer_count = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Order rejected: customer not found.';
    END IF;

    IF p_weight <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Order rejected: weight must be greater than zero.';
    END IF;

    SET p_charge = fn_calculate_charge(p_weight, p_is_fragile);

    START TRANSACTION;

    INSERT INTO Contact (phone, Email) VALUES (p_receiver_phone, p_receiver_email);
    SET v_contact_id = LAST_INSERT_ID();

    INSERT INTO Address (Address, City, State, pincode)
    VALUES (p_address, p_city, p_state, p_pincode);
    SET v_address_id = LAST_INSERT_ID();

    INSERT INTO Shipment (created_date, Expected_Date, Contact_Contact_id, Shipment_Status_status_id)
    VALUES (
        NOW(),
        DATE_ADD(NOW(), INTERVAL fn_expected_days(p_is_fragile) DAY),
        v_contact_id,
        (SELECT status_id FROM Shipment_Status WHERE status_name = 'CREATED')
    );
    SET p_shipment_id = LAST_INSERT_ID();

    INSERT INTO Orders (`item name`, isFragile, weight, order_date, Shipment_Shipmetn_id, Customer_id, Address_Address_id)
    VALUES (p_item_name, p_is_fragile, p_weight, NOW(), p_shipment_id, p_customer_id, v_address_id);
    SET p_order_id = LAST_INSERT_ID();

    COMMIT;
END$$

show procedure status where db='supplychain';



