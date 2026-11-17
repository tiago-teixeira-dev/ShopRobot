-- tests of fn_find_customer_by_email.

SET SERVEROUTPUT ON

-- a registered email returns that customer
DECLARE
v_customer    SYS_REFCURSOR;
    v_customer_id CUSTOMER.customer_id%TYPE;
    v_email       CUSTOMER.email%TYPE;
    v_name        CUSTOMER.name%TYPE;
    v_count       NUMBER := 0;
BEGIN
    v_customer := fn_find_customer_by_email('c0102@test.invalid');
    LOOP
FETCH v_customer INTO v_customer_id, v_email, v_name;
        EXIT WHEN v_customer%NOTFOUND;
        v_count := v_count + 1;
END LOOP;
CLOSE v_customer;

IF v_count = 1 AND v_customer_id = 'C0102' AND v_email = 'c0102@test.invalid' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_customer_by_email: registered email returns C0102');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_customer_by_email: ' || v_count || ' rows for a registered email');
END IF;
END;
/

-- an email that is not registered returns no rows
DECLARE
v_customer    SYS_REFCURSOR;
    v_customer_id CUSTOMER.customer_id%TYPE;
    v_email       CUSTOMER.email%TYPE;
    v_name        CUSTOMER.name%TYPE;
    v_count       NUMBER := 0;
BEGIN
    v_customer := fn_find_customer_by_email('nobody@mail.com');
    LOOP
FETCH v_customer INTO v_customer_id, v_email, v_name;
        EXIT WHEN v_customer%NOTFOUND;
        v_count := v_count + 1;
END LOOP;
CLOSE v_customer;

IF v_count = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_customer_by_email: unknown email returns no rows');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_customer_by_email: ' || v_count || ' rows for an unknown email');
END IF;
END;
/

-- a missing email gives the error -20002
DECLARE
v_customer SYS_REFCURSOR;
BEGIN
    v_customer := fn_find_customer_by_email(NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_find_customer_by_email: no error for a missing email');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_find_customer_by_email: missing email gives -20002');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_find_customer_by_email: unexpected error ' || SQLERRM);
END IF;
END;
/