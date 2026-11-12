-- Finds the customer with the given email, used by JdbcCustomerDao.findByEmail (USLP10).
-- Returns one row (customer_id, email, name), or no rows if the email is not registered.
CREATE OR REPLACE FUNCTION fn_find_customer_by_email(p_email IN VARCHAR2)
RETURN SYS_REFCURSOR
IS
    v_customer SYS_REFCURSOR;
BEGIN
    IF TRIM(p_email) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The email is required.');
END IF;

OPEN v_customer FOR
SELECT customer_id,
       email,
       name
FROM CUSTOMER
WHERE email = p_email;
RETURN v_customer;
END fn_find_customer_by_email;
/