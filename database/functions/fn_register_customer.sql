-- Saves a new customer, used by JdbcCustomerDao.register (USLP10).
-- The new id is 'C' + 4 digits: the number of customers + 1, moving on while that id is used
-- (175 customers -> C0176). Returns the new id.
-- -20002 email or name missing; -20005 email already registered. No COMMIT.
CREATE OR REPLACE FUNCTION fn_register_customer(p_email IN CUSTOMER.email%TYPE,
                                                p_name  IN CUSTOMER.name%TYPE)
RETURN CUSTOMER.customer_id%TYPE
IS
    v_count       NUMBER;
    v_next        NUMBER;
    v_customer_id CUSTOMER.customer_id%TYPE;
BEGIN
    IF TRIM(p_email) IS NULL OR TRIM(p_name) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The email and the name are required.');
    END IF;

    -- Lock first, so two registrations at the same time cannot pass the checks below together
    LOCK TABLE CUSTOMER IN EXCLUSIVE MODE;

    SELECT COUNT(*) INTO v_count
    FROM CUSTOMER
    WHERE email = p_email;
    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20005, 'The email ' || p_email || ' is already registered.');
    END IF;

    SELECT COUNT(*) + 1 INTO v_next
    FROM CUSTOMER;
    v_customer_id := 'C' || TO_CHAR(v_next, 'FM0000');

    SELECT COUNT(*) INTO v_count
    FROM CUSTOMER
    WHERE customer_id = v_customer_id;
    WHILE v_count > 0 LOOP
        v_next := v_next + 1;
        v_customer_id := 'C' || TO_CHAR(v_next, 'FM0000');

        SELECT COUNT(*) INTO v_count
        FROM CUSTOMER
        WHERE customer_id = v_customer_id;
    END LOOP;

    INSERT INTO CUSTOMER (customer_id, name, email, phone, address)
    VALUES (v_customer_id, p_name, p_email, NULL, NULL);

    RETURN v_customer_id;
END fn_register_customer;
/
