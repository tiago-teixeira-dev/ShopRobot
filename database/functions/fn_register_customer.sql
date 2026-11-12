-- Saves a new customer, used by JdbcCustomerDao.register (USLP10).
-- The new id is 'C' + the highest number in use + 1, with at least 4 digits (C0175 -> C0176).
-- Returns the new id. No COMMIT.
CREATE OR REPLACE FUNCTION fn_register_customer(p_email IN VARCHAR2,
                                                p_name  IN VARCHAR2)
RETURN VARCHAR2
IS
    v_exists      NUMBER;
    v_next        NUMBER;
    v_customer_id CUSTOMER.customer_id%TYPE;
BEGIN
    IF TRIM(p_email) IS NULL OR TRIM(p_name) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The email and the name are required.');
END IF;

SELECT COUNT(*) INTO v_exists FROM CUSTOMER WHERE email = p_email;

IF v_exists > 0 THEN
        RAISE_APPLICATION_ERROR(-20005, 'The email ' || p_email || ' is already registered.');
END IF;

SELECT NVL(MAX(TO_NUMBER(SUBSTR(customer_id, 2) DEFAULT NULL ON CONVERSION ERROR)), 0) + 1
INTO v_next
FROM CUSTOMER
WHERE customer_id LIKE 'C%';

v_customer_id := 'C' || LPAD(TO_CHAR(v_next), GREATEST(LENGTH(TO_CHAR(v_next)), 4), '0');

INSERT INTO CUSTOMER (customer_id, name, email, phone, address)
VALUES (v_customer_id, p_name, p_email, NULL, NULL);

RETURN v_customer_id;
END fn_register_customer;
/