USE supplychain;

select * from Customer;
INSERT INTO User (id, user_name, password, role, isActive) VALUES
(3, 'gill', 'gill123', 'CUSTOMER', 1),
(4, 'head', 'head123', 'CUSTOMER', 1),
(5, 'brook', 'brook123', 'CUSTOMER', 1);


-- dispatcher
INSERT INTO User (id, user_name, password, role, isActive) VALUES
(1, 'sachin', 'sachin@123', 'DISPATCHER', 1);

-- Hub Operator
INSERT INTO User (id, user_name, password, role, isActive) VALUES
(2, 'kevin', 'kevin@123', 'HUB_OPERATOR', 1);

INSERT INTO Contact (Contact_id, phone, Email) VALUES
(1, '9000000001', 'shubman.gill@mail.com'),
(2, '9000000002', 'travis.head@mail.com'),
(3, '9000000003', 'harry.brook@mail.com'),
(4, '9000000004', 'hubs@supplychain.com'),
(5, '9000000005', 'carriers@supplychain.com');

INSERT INTO Address (Address_id, Address, City, State, pincode) VALUES
(1, 'Oak Street', 'Chennai', 'Tamil Nadu', '600001'),
(2, 'Maple Avenue', 'Mumbai', 'Maharashtra', '400001'),
(3, 'River Road', 'Delhi', 'Delhi', '110001'),
(4, 'Church Street', 'Chennai', 'Tamil Nadu', '600002'),
(5, 'Park Lane', 'Bengaluru', 'Karnataka', '560001');

INSERT INTO Customer (id, name, Address_Address_id, User_id, Contact_Contact_id) VALUES
(1, 'Shubman Gill', 4, 3, 1),
(2, 'Travis Head', 5, 4, 2),
(3, 'Harry Brook', 4, 5, 3);

INSERT INTO Carrier (carrier_id, carrier_name, Contact_Contact_id) VALUES
(1, 'CSK Express', 5),
(2, 'MI Express', 5),
(3, 'RCB Express', 5);


INSERT INTO Hub (Hub_id, Hub_name, Contact_Contact_id, Address_Address_id) VALUES
(1, 'Chennai Central Hub', 4, 1),
(2, 'Mumbai Hub', 4, 2),
(3, 'Delhi Hub', 4, 3);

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
(1, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 4 DAY, 2, 4, 1),
(2, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 1 DAY, '1900-01-01 00:00:00', 3, 2, 2),
(3, NOW() - INTERVAL 2 DAY, NOW() + INTERVAL 1 DAY, '1900-01-01 00:00:00', 1, 3, 3),
(4, NOW(), NOW() + INTERVAL 3 DAY, '1900-01-01 00:00:00', 3, 1, 1),
(5, NOW() - INTERVAL 4 DAY, NOW() + INTERVAL 1 DAY, '1900-01-01 00:00:00', 2, 5, 2);

INSERT INTO Orders (order_id, `item name`, isFragile, weight, order_date, Shipment_Shipmetn_id, Customer_id, Address_Address_id) VALUES
(1, 'Laptop', 1, 3, NOW() - INTERVAL 7 DAY, 1, 1, 5),
(2, 'Books', 0, 8, NOW() - INTERVAL 6 DAY, 2, 1, 2),
(3, 'Vase', 1, 2, NOW() - INTERVAL 2 DAY, 3, 2, 3),
(4, 'Shoes', 0, 1, NOW(), 4, 2, 4),
(5, 'Monitor', 1, 12, NOW() - INTERVAL 4 DAY, 5, 3, 5);

INSERT INTO Scan_Event (Scan_id, event_type, Shipment_Shipmetn_id, scan_time, Hub_Hub_id) VALUES
(1, 'PICKED_UP', 1, NOW() - INTERVAL 168 HOUR, 1),
(2, 'DELIVERED', 1, NOW() - INTERVAL 96 HOUR, 2),
(3, 'PICKED_UP', 2, NOW() - INTERVAL 144 HOUR, 1),
(4, 'OUT_FOR_DELIVERY', 3, NOW() - INTERVAL 24 HOUR, 2),
(5, 'PICKED_UP', 5, NOW() - INTERVAL 96 HOUR, 1);
select * from Scan_Event;
INSERT INTO exception_case (case_id, reason, opened_at, resolved_at, case_status, Shipment_Shipmetn_id) VALUES
(1, 'Wrong address', NOW() - INTERVAL 2 DAY, '1900-01-01 00:00:00', 'OPEN', 5),
(2, 'Receiver unavailable', NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 5 DAY, 'RESOLVED', 1);

SELECT o.order_id, c.name AS customer_name, o.`item name`, o.weight, ss.status_name, s.Expected_Date
FROM Orders o
INNER JOIN Customer c ON c.id = o.Customer_id
INNER JOIN Shipment s ON s.Shipmetn_id = o.Shipment_Shipmetn_id
INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id
ORDER BY o.order_id;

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


SELECT order_id, `item name`, weight
FROM Orders
WHERE weight > (SELECT AVG(weight) FROM Orders)
ORDER BY weight DESC;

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

SELECT c.id, c.name,
       (SELECT COUNT(*) FROM Orders o WHERE o.Customer_id = c.id) AS total_orders
FROM Customer c;

CREATE VIEW viewshipmentdetails AS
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

CREATE VIEW viewordersummary AS
SELECT
    o.order_id,
    o.Customer_id AS customer_id,
    o.`item name` AS item_name,
    o.isFragile AS is_fragile,
    o.weight AS weight_kg,
    o.order_date AS ordered_at,
    o.Shipment_Shipmetn_id AS shipment_id,
    ss.status_name,
    (SELECT ROUND(w.Charge * IF(o.isFragile = 1, 1.25, 1), 2)
     FROM Weight w
     WHERE w.Weight >= o.weight
     ORDER BY w.Weight
     LIMIT 1) AS charge
FROM Orders o
INNER JOIN Shipment s ON s.Shipmetn_id = o.Shipment_Shipmetn_id
INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id;

CREATE VIEW viewscanhistory AS
SELECT
    se.Shipment_Shipmetn_id AS shipment_id,
    se.scan_time AS scanned_at,
    se.event_type,
    h.Hub_name AS hub_name
FROM Scan_Event se
INNER JOIN Hub h ON h.Hub_id = se.Hub_Hub_id;

CREATE VIEW viewhubactivity AS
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

CREATE VIEW viewopenexceptions AS
SELECT
    ec.case_id AS exception_case_id,
    ec.Shipment_Shipmetn_id AS shipment_id,
    ec.reason,
    ec.opened_at,
    ss.status_name AS shipment_status_name,
    TIMESTAMPDIFF(HOUR, ec.opened_at, NOW()) AS hours_open
FROM exception_case ec
INNER JOIN Shipment s ON s.Shipmetn_id = ec.Shipment_Shipmetn_id
INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id
WHERE ec.case_status = 'OPEN';

DELIMITER $$
CREATE TRIGGER triggerscaneventbeforeinsert
BEFORE INSERT ON Scan_Event
FOR EACH ROW
BEGIN
    DECLARE v_status_name VARCHAR(45);

    IF NEW.event_type NOT IN ('PICKED_UP', 'ARRIVED_AT_HUB', 'DEPARTED_HUB', 'OUT_FOR_DELIVERY', 'DELIVERED') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Scan rejected: unknown event type.';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM Hub WHERE Hub_id = NEW.Hub_Hub_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Scan rejected: hub not found.';
    END IF;

    SELECT ss.status_name
    INTO v_status_name
    FROM Shipment s
    INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id
    WHERE s.Shipmetn_id = NEW.Shipment_Shipmetn_id;

    IF v_status_name IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Scan rejected: shipment not found.';
    END IF;

    IF v_status_name = 'DELIVERED' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Scan rejected: shipment already delivered.';
    END IF;

    IF v_status_name = 'EXCEPTION' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Scan rejected: shipment has an open exception.';
    END IF;
END$$

DELIMITER $$
CREATE TRIGGER triggerscaneventafterinsert
AFTER INSERT ON Scan_Event
FOR EACH ROW
BEGIN
    UPDATE Shipment
    SET Shipment_Status_status_id = (
            SELECT status_id
            FROM Shipment_Status
            WHERE status_name = CASE NEW.event_type
                WHEN 'OUT_FOR_DELIVERY' THEN 'OUT_FOR_DELIVERY'
                WHEN 'DELIVERED' THEN 'DELIVERED'
                ELSE 'IN_TRANSIT'
            END),
        delivered_at = IF(NEW.event_type = 'DELIVERED', NEW.scan_time, delivered_at)
    WHERE Shipmetn_id = NEW.Shipment_Shipmetn_id;
END$$

DELIMITER $$
CREATE TRIGGER triggerexceptioncasebeforeinsert
BEFORE INSERT ON exception_case
FOR EACH ROW
BEGIN
    DECLARE v_status_name VARCHAR(45);

    SELECT ss.status_name
    INTO v_status_name
    FROM Shipment s
    INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id
    WHERE s.Shipmetn_id = NEW.Shipment_Shipmetn_id;

    IF v_status_name IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Exception rejected: shipment not found.';
    END IF;

    IF v_status_name = 'DELIVERED' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Exception rejected: shipment already delivered.';
    END IF;
END$$

DELIMITER $$
CREATE TRIGGER triggerexceptioncaseafterinsert
AFTER INSERT ON exception_case
FOR EACH ROW
BEGIN
    IF NEW.case_status = 'OPEN' THEN
        UPDATE Shipment
        SET Shipment_Status_status_id = (SELECT status_id FROM Shipment_Status WHERE status_name = 'EXCEPTION')
        WHERE Shipmetn_id = NEW.Shipment_Shipmetn_id;
    END IF;
END$$

CREATE TRIGGER triggerexceptioncaseafterupdate
AFTER UPDATE ON exception_case
FOR EACH ROW
BEGIN
    IF OLD.case_status = 'OPEN'
       AND NEW.case_status = 'RESOLVED'
       AND NOT EXISTS (SELECT 1
                       FROM exception_case
                       WHERE Shipment_Shipmetn_id = NEW.Shipment_Shipmetn_id
                         AND case_status = 'OPEN') THEN
        UPDATE Shipment
        SET Shipment_Status_status_id = (SELECT status_id FROM Shipment_Status WHERE status_name = 'IN_TRANSIT')
        WHERE Shipmetn_id = NEW.Shipment_Shipmetn_id;
    END IF;
END$$

DELIMITER $$
CREATE PROCEDURE login(
    IN p_user_name VARCHAR(45),
    IN p_password VARCHAR(45),
    OUT p_role VARCHAR(45)
)
BEGIN
    DECLARE v_is_active TINYINT;

    SELECT role, isActive
    INTO p_role, v_is_active
    FROM User
    WHERE user_name = p_user_name
      AND password = p_password;

    IF p_role IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Invalid Credentials';
    END IF;

    IF v_is_active = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Account is deactivated. Contact dispatcher.';
    END IF;
END$$
SHOW PROCEDURE STATUS WHERE Db = 'supplychain';
drop procedure login;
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
    DECLARE v_contact_id INT;
    DECLARE v_address_id INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF NOT EXISTS (SELECT 1 FROM Customer WHERE id = p_customer_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Order rejected: customer not found.';
    END IF;

    IF p_weight <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Order rejected: weight must be greater than zero.';
    END IF;

    SET p_charge = (SELECT ROUND(Charge * IF(p_is_fragile = 1, 1.25, 1), 2)
                    FROM Weight
                    WHERE Weight >= p_weight
                    ORDER BY Weight
                    LIMIT 1);

    IF p_charge IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Order rejected: weight exceeds the maximum slab.';
    END IF;

    START TRANSACTION;

    INSERT INTO Contact (phone, Email) VALUES (p_receiver_phone, p_receiver_email);
    SET v_contact_id = LAST_INSERT_ID();

    INSERT INTO Address (Address, City, State, pincode)
    VALUES (p_address, p_city, p_state, p_pincode);
    SET v_address_id = LAST_INSERT_ID();

    INSERT INTO Shipment (created_date, Expected_Date, Contact_Contact_id, Shipment_Status_status_id)
    VALUES (
        NOW(),
        DATE_ADD(NOW(), INTERVAL IF(p_is_fragile = 1, 5, 3) DAY),
        v_contact_id,
        (SELECT status_id FROM Shipment_Status WHERE status_name = 'CREATED')
    );
    SET p_shipment_id = LAST_INSERT_ID();

    INSERT INTO Orders (`item name`, isFragile, weight, order_date, Shipment_Shipmetn_id, Customer_id, Address_Address_id)
    VALUES (p_item_name, p_is_fragile, p_weight, NOW(), p_shipment_id, p_customer_id, v_address_id);
    SET p_order_id = LAST_INSERT_ID();

    COMMIT;
END$$

DELIMITER $$
CREATE PROCEDURE escalateoverdueshipments(INOUT p_processed_count INT)
BEGIN
    DECLARE v_shipment_id INT;
    DECLARE v_done TINYINT DEFAULT 0;

    DECLARE overdue_cursor CURSOR FOR
        SELECT s.Shipmetn_id
        FROM Shipment s
        INNER JOIN Shipment_Status ss ON ss.status_id = s.Shipment_Status_status_id
        WHERE s.delivered_at IS NULL
          AND s.Expected_Date < NOW()
          AND ss.status_name NOT IN ('DELIVERED', 'EXCEPTION');

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET p_processed_count = COALESCE(p_processed_count, 0);

    START TRANSACTION;

    OPEN overdue_cursor;

    read_loop: LOOP
        FETCH overdue_cursor INTO v_shipment_id;

        IF v_done = 1 THEN
            LEAVE read_loop;
        END IF;

        INSERT INTO exception_case (reason, opened_at, case_status, Shipment_Shipmetn_id)
        VALUES ('Overdue shipment', NOW(), 'OPEN', v_shipment_id);

        SET p_processed_count = p_processed_count + 1;
    END LOOP;

    CLOSE overdue_cursor;

    COMMIT;
END$$

START TRANSACTION;

UPDATE Shipment
SET Carrier_carrier_id = 2
WHERE Shipmetn_id = 4;

INSERT INTO Scan_Event (event_type, Shipment_Shipmetn_id, scan_time, Hub_Hub_id)
VALUES ('PICKED_UP', 4, NOW(), 1);

COMMIT;

SELECT Shipmetn_id, Shipment_Status_status_id FROM Shipment WHERE Shipmetn_id = 4;

START TRANSACTION;

UPDATE Hub
SET Hub_name = 'Mumbai Central Hub'
WHERE Hub_id = 2;

SAVEPOINT after_hub_rename;

UPDATE Weight
SET Charge = Charge * 1.10;

SELECT Weight_id, Weight, Charge FROM Weight;

ROLLBACK TO SAVEPOINT after_hub_rename;

COMMIT;

SET @escalated = 0;
CALL escalateoverdueshipments(@escalated);
SELECT @escalated AS escalated;

SELECT * FROM viewopenexceptions;

SELECT trigger_name, action_timing, event_manipulation, event_object_table
FROM information_schema.triggers
WHERE trigger_schema = 'supplychain'
ORDER BY event_object_table, action_timing;
