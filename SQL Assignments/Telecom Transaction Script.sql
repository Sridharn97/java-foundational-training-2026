CREATE DATABASE telecom_proc_db;
USE telecom_proc_db;

CREATE TABLE subscribers (
    sub_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    msisdn VARCHAR(15) UNIQUE NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    balance DECIMAL(10,2) NOT NULL,
    plan_expiry_date DATE NOT NULL,
    kyc_id_sensitive VARCHAR(30) NOT NULL
);

CREATE TABLE plans (
    plan_id INT PRIMARY KEY AUTO_INCREMENT,
    plan_name VARCHAR(50) NOT NULL,
    validity_days INT NOT NULL,
    is_active TINYINT(1) NOT NULL
);

CREATE TABLE recharge_history (
    recharge_id INT PRIMARY KEY AUTO_INCREMENT,
    sub_id INT NOT NULL,
    plan_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    recharged_at DATETIME NOT NULL,
    FOREIGN KEY (sub_id) REFERENCES subscribers(sub_id),
    FOREIGN KEY (plan_id) REFERENCES plans(plan_id)
);

CREATE TABLE notifications (
    notif_id INT PRIMARY KEY AUTO_INCREMENT,
    sub_id INT NOT NULL,
    message VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (sub_id) REFERENCES subscribers(sub_id)
);

INSERT INTO subscribers (full_name, msisdn, account_type, balance, plan_expiry_date, kyc_id_sensitive) VALUES
('Aarav Patel', '9876543210', 'PREPAID', 25.00, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '[Aadhaar Redacted]'),
('Neha Sharma', '9876543211', 'PREPAID', 150.00, DATE_ADD(CURDATE(), INTERVAL 20 DAY), '[Aadhaar Redacted]'),
('Vikramaditya', '9876543212', 'POSTPAID', 0.00, DATE_ADD(CURDATE(), INTERVAL 30 DAY), '[Aadhaar Redacted]');

INSERT INTO plans (plan_name, validity_days, is_active) VALUES
('Smart 199', 28, 1),
('Legacy 99', 14, 0);

INSERT INTO recharge_history (sub_id, plan_id, amount, recharged_at) VALUES
(1, 1, 199.00, DATE_SUB(NOW(), INTERVAL 24 DAY)),
(2, 1, 199.00, DATE_SUB(NOW(), INTERVAL 8 DAY));

CREATE OR REPLACE VIEW vw_prepaid_subscribers AS
SELECT 
    sub_id,
    full_name,
    msisdn,
    balance,
    plan_expiry_date
FROM subscribers
WHERE account_type = 'PREPAID';

CREATE OR REPLACE VIEW vw_recharge_summary AS
SELECT 
    s.sub_id,
    s.full_name,
    s.msisdn,
    COUNT(rh.recharge_id) AS total_recharges,
    COALESCE(SUM(rh.amount), 0) AS total_recharged_amount,
    MAX(rh.recharged_at) AS last_recharge_date
FROM vw_prepaid_subscribers s
LEFT JOIN recharge_history rh ON s.sub_id = rh.sub_id
GROUP BY s.sub_id, s.full_name, s.msisdn;

DELIMITER $$

CREATE FUNCTION fn_validity_days_left(p_expiry_date DATE)
RETURNS INT
DETERMINISTIC
BEGIN
    RETURN GREATEST(DATEDIFF(p_expiry_date, CURDATE()), 0);
END$$

CREATE PROCEDURE sp_recharge(
    IN p_sub_id INT,
    IN p_plan_id INT,
    IN p_amount DECIMAL(10,2),
    OUT p_new_balance DECIMAL(10,2)
)
BEGIN
    DECLARE v_acct_type VARCHAR(20);
    DECLARE v_plan_active TINYINT DEFAULT 0;
    DECLARE v_validity_days INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF p_amount IS NULL OR p_amount <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Invalid recharge amount: Must be greater than zero.';
    END IF;

    SELECT is_active, validity_days
    INTO v_plan_active, v_validity_days
    FROM plans
    WHERE plan_id = p_plan_id;

    IF v_plan_active IS NULL OR v_plan_active = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Invalid plan: Selected plan does not exist or is inactive.';
    END IF;

    START TRANSACTION;

    SELECT account_type INTO v_acct_type
    FROM subscribers
    WHERE sub_id = p_sub_id
    FOR UPDATE;

    IF v_acct_type IS NULL OR v_acct_type <> 'PREPAID' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recharge failed: Subscriber not found or not PREPAID.';
    END IF;

    UPDATE subscribers
    SET balance = balance + p_amount,
        plan_expiry_date = DATE_ADD(GREATEST(plan_expiry_date, CURDATE()), INTERVAL v_validity_days DAY)
    WHERE sub_id = p_sub_id;

    INSERT INTO recharge_history (sub_id, plan_id, amount, recharged_at)
    VALUES (p_sub_id, p_plan_id, p_amount, NOW());

    SELECT balance INTO p_new_balance
    FROM subscribers
    WHERE sub_id = p_sub_id;

    COMMIT;
END$$

CREATE PROCEDURE sp_notify_low_balance_cursor()
BEGIN
    DECLARE v_done INT DEFAULT 0;
    DECLARE v_sub_id INT;
    DECLARE v_bal DECIMAL(10,2);

    DECLARE cur_low_bal CURSOR FOR
        SELECT sub_id, balance
        FROM subscribers
        WHERE account_type = 'PREPAID' AND balance < 50;

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    OPEN cur_low_bal;
    notify_loop: LOOP
        FETCH cur_low_bal INTO v_sub_id, v_bal;
        IF v_done = 1 THEN
            LEAVE notify_loop;
        END IF;

        INSERT INTO notifications (sub_id, message, created_at)
        VALUES (v_sub_id, CONCAT('Alert: Your prepaid balance is low (', v_bal, ' units).'), NOW());
    END LOOP;
    CLOSE cur_low_bal;
END$$

CREATE PROCEDURE sp_notify_low_balance_setbased()
BEGIN
    INSERT INTO notifications (sub_id, message, created_at)
    SELECT 
        sub_id,
        CONCAT('Alert: Your prepaid balance is low (', balance, ' units).'),
        NOW()
    FROM subscribers
    WHERE account_type = 'PREPAID' AND balance < 50;
END$$

DELIMITER ;