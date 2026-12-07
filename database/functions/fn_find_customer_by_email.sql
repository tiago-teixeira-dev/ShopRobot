-- Customer with the given email, used by JdbcCustomerDao.findByEmail (USLP10).
-- The email is already normalised by the application. No row if it is not registered.
-- SYS_REFCURSOR is a pointer to a query result, used here so the function can return zero, one or many rows to the caller.
CREATE OR REPLACE FUNCTION fn_find_customer_by_email(p_email IN CUSTOMER.email%TYPE)
RETURN SYS_REFCURSOR
IS
    v_customer SYS_REFCURSOR;
BEGIN
    IF TRIM(p_email) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The email is required.');
    END IF;

    OPEN v_customer FOR
        SELECT customer_id, email, name
        FROM CUSTOMER
        WHERE email = p_email;
    RETURN v_customer;
END fn_find_customer_by_email;
/