CREATE DATABASE insurance_proc_db;
USE insurance_proc_db;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    ssn_pan_sensitive VARCHAR(20) NOT NULL,
    bank_account_sensitive VARCHAR(30) NOT NULL
);

CREATE TABLE policies (
    policy_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    base_premium DECIMAL(10,2) NOT NULL,
    current_premium DECIMAL(10,2) NOT NULL,
    claim_free_years INT DEFAULT 0,
    due_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE claims (
    claim_id INT PRIMARY KEY AUTO_INCREMENT,
    policy_id INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (policy_id) REFERENCES policies(policy_id)
);

CREATE TABLE policy_audit (
    audit_id INT PRIMARY KEY AUTO_INCREMENT,
    policy_id INT NOT NULL,
    action_taken VARCHAR(50) NOT NULL,
    old_premium DECIMAL(10,2) NOT NULL,
    new_premium DECIMAL(10,2) NOT NULL,
    logged_at DATETIME NOT NULL
);

INSERT INTO customers (full_name, email, phone, ssn_pan_sensitive, bank_account_sensitive) VALUES
('Karan Malhotra', 'karan@mail.com', '9811122233', 'ABCDE1234F', 'HDFC000998877'),
('Sunita Reddy', 'sunita@mail.com', '9822233344', 'XYZPQ9876L', 'ICIC000554433');

INSERT INTO policies (customer_id, base_premium, current_premium, claim_free_years, due_date, status) VALUES
(1, 2000.00, 1900.00, 1, DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'ACTIVE'),
(1, 1500.00, 1500.00, 0, DATE_ADD(CURDATE(), INTERVAL 20 DAY), 'ACTIVE'),
(2, 1800.00, 1800.00, 2, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'ACTIVE');

INSERT INTO claims (policy_id, status) VALUES
(2, 'PENDING');

CREATE OR REPLACE VIEW vw_policy_due AS
SELECT 
    p.policy_id,
    p.due_date,
    p.current_premium,
    p.status,
    c.customer_id,
    c.full_name,
    c.email,
    c.phone
FROM policies p
INNER JOIN customers c ON p.customer_id = c.customer_id
WHERE p.status = 'ACTIVE'
  AND p.due_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY);

DELIMITER $$

CREATE FUNCTION fn_premium_with_no_claim_discount(
    p_base_premium DECIMAL(10,2),
    p_claim_free_years INT
) 
RETURNS DECIMAL(10,2)
DETERMINISTIC
BEGIN
    DECLARE v_discount_rate DECIMAL(5,2);
    SET v_discount_rate = LEAST(COALESCE(p_claim_free_years, 0) * 0.05, 0.25);
    RETURN ROUND(p_base_premium * (1 - v_discount_rate), 2);
END$$

CREATE PROCEDURE sp_renew_policy(IN p_policy_id INT)
BEGIN
    DECLARE v_status VARCHAR(20);
    DECLARE v_pending_claims INT DEFAULT 0;
    DECLARE v_base_prem DECIMAL(10,2);
    DECLARE v_old_prem DECIMAL(10,2);
    DECLARE v_new_prem DECIMAL(10,2);
    DECLARE v_ncd_years INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT status, base_premium, current_premium, claim_free_years
    INTO v_status, v_base_prem, v_old_prem, v_ncd_years
    FROM policies
    WHERE policy_id = p_policy_id
    FOR UPDATE;

    IF v_status IS NULL OR v_status <> 'ACTIVE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Renewal rejected: Policy is not ACTIVE.';
    END IF;

    SELECT COUNT(*) INTO v_pending_claims
    FROM claims
    WHERE policy_id = p_policy_id AND status = 'PENDING';

    IF v_pending_claims > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Renewal rejected: Policy has pending claims.';
    END IF;

    SET v_new_prem = fn_premium_with_no_claim_discount(v_base_prem, v_ncd_years + 1);

    UPDATE policies
    SET current_premium = v_new_prem,
        claim_free_years = v_ncd_years + 1,
        due_date = DATE_ADD(due_date, INTERVAL 1 YEAR)
    WHERE policy_id = p_policy_id;

    INSERT INTO policy_audit (policy_id, action_taken, old_premium, new_premium, logged_at)
    VALUES (p_policy_id, 'RENEWED', v_old_prem, v_new_prem, NOW());

    COMMIT;
END$$

CREATE PROCEDURE sp_lapse_overdue_policies_cursor(INOUT p_processed_count INT)
BEGIN
    DECLARE v_done INT DEFAULT 0;
    DECLARE v_policy_id INT;
    DECLARE v_curr_prem DECIMAL(10,2);

    DECLARE cur_lapsed CURSOR FOR
        SELECT policy_id, current_premium
        FROM policies
        WHERE status = 'ACTIVE' AND due_date < CURDATE();

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    SET p_processed_count = COALESCE(p_processed_count, 0);

    OPEN cur_lapsed;
    read_loop: LOOP
        FETCH cur_lapsed INTO v_policy_id, v_curr_prem;
        IF v_done = 1 THEN
            LEAVE read_loop;
        END IF;

        UPDATE policies
        SET status = 'LAPSED'
        WHERE policy_id = v_policy_id;

        INSERT INTO policy_audit (policy_id, action_taken, old_premium, new_premium, logged_at)
        VALUES (v_policy_id, 'MARKED_LAPSED', v_curr_prem, v_curr_prem, NOW());

        SET p_processed_count = p_processed_count + 1;
    END LOOP;
    CLOSE cur_lapsed;
END$$

CREATE PROCEDURE sp_lapse_overdue_policies_setbased(INOUT p_processed_count INT)
BEGIN
    SET p_processed_count = COALESCE(p_processed_count, 0);

    INSERT INTO policy_audit (policy_id, action_taken, old_premium, new_premium, logged_at)
    SELECT policy_id, 'MARKED_LAPSED', current_premium, current_premium, NOW()
    FROM policies
    WHERE status = 'ACTIVE' AND due_date < CURDATE();

    UPDATE policies
    SET status = 'LAPSED'
    WHERE status = 'ACTIVE' AND due_date < CURDATE();

    SET p_processed_count = p_processed_count + ROW_COUNT();
END$$

DELIMITER ;