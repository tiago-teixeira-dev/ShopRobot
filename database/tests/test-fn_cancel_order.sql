-- tests of fn_cancel_order (USLP17).

SET SERVEROUTPUT ON

-- a PENDING order becomes CANCELLED with the reason
DECLARE
    v_result NUMBER;
    v_status CUSTOMER_ORDER.order_status%TYPE;
    v_reason CUSTOMER_ORDER.cancel_reason%TYPE;
BEGIN
    v_result := fn_cancel_order('O00069', 'There is not enough stock of Televisor 55.');

    SELECT order_status, cancel_reason INTO v_status, v_reason
    FROM CUSTOMER_ORDER WHERE order_id = 'O00069';

    IF v_result = 1 AND v_status = 'CANCELLED' AND v_reason = 'There is not enough stock of Televisor 55.' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_cancel_order: CANCELLED with the reason');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_cancel_order: status ' || v_status || ', reason ' || v_reason);
    END IF;
    ROLLBACK;
END;
/

-- an order that is not PENDING raises -20004
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_cancel_order('O00080', 'Some reason.');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_cancel_order: no error for an order not PENDING');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_cancel_order: order not PENDING raises -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_cancel_order: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- an unknown order raises -20003
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_cancel_order('OXXXX', 'Some reason.');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_cancel_order: no error for an unknown order');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20003%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_cancel_order: unknown order raises -20003');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_cancel_order: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- a missing value raises -20002
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_cancel_order('O00069', NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_cancel_order: no error for a missing reason');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_cancel_order: missing value raises -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_cancel_order: ' || SQLERRM);
        END IF;
END;
/
