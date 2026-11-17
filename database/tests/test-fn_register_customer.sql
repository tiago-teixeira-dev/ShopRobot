-- tests of fn_register_customer. Every block ends with ROLLBACK, so nothing is kept.

SET SERVEROUTPUT ON

-- a new customer is saved with a new id 'C' + 4 digits
DECLARE
v_customer_id CUSTOMER.customer_id%TYPE;
    v_name        CUSTOMER.name%TYPE;
BEGIN
    v_customer_id := fn_register_customer('ana@mail.com', 'Ana Silva');

SELECT name INTO v_name FROM CUSTOMER WHERE customer_id = v_customer_id AND email = 'ana@mail.com';

IF v_customer_id LIKE 'C____' AND v_name = 'Ana Silva' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_register_customer: new customer saved as ' || v_customer_id);
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_register_customer: saved as ' || v_customer_id || ' with name ' || v_name);
END IF;
ROLLBACK;
END;
/

-- an email already registered gives the error -20005 and saves nothing
DECLARE
v_customer_id CUSTOMER.customer_id%TYPE;
BEGIN
    v_customer_id := fn_register_customer('c0102@test.invalid', 'Ana Silva');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_register_customer: no error for an email already registered');
ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20005%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_register_customer: email already registered gives -20005');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_register_customer: unexpected error ' || SQLERRM);
END IF;
END;
/

-- a missing name gives the error -20002 and saves nothing
DECLARE
v_customer_id CUSTOMER.customer_id%TYPE;
BEGIN
    v_customer_id := fn_register_customer('ana@mail.com', '   ');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_register_customer: no error for a missing name');
ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_register_customer: missing name gives -20002');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_register_customer: unexpected error ' || SQLERRM);
END IF;
END;
/