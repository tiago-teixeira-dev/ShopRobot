-- tests of fn_set_order_assigned (USLP17).

SET SERVEROUTPUT ON

-- a PENDING order becomes ASSIGNED and its empty sub-order without a robot is removed
DECLARE
    v_result NUMBER;
    v_status CUSTOMER_ORDER.order_status%TYPE;
    v_empty  NUMBER;
BEGIN
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');
    UPDATE ORDER_ITEM SET sub_order_id = 900 WHERE order_item_id = 1;

    v_result := fn_set_order_assigned('O00069');

    SELECT order_status INTO v_status FROM CUSTOMER_ORDER WHERE order_id = 'O00069';
    SELECT COUNT(*) INTO v_empty FROM SUB_ORDER WHERE sub_order_id = 1;

    IF v_result = 1 AND v_status = 'ASSIGNED' AND v_empty = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_set_order_assigned: ASSIGNED and empty sub-order removed');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_set_order_assigned: status ' || v_status || ', empty ' || v_empty);
    END IF;
    ROLLBACK;
END;
/

-- an order that is not PENDING raises -20004
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_set_order_assigned('O00080');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_set_order_assigned: no error for an order not PENDING');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_set_order_assigned: order not PENDING raises -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_set_order_assigned: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- an unknown order raises -20003
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_set_order_assigned('OXXXX');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_set_order_assigned: no error for an unknown order');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20003%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_set_order_assigned: unknown order raises -20003');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_set_order_assigned: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- a missing order id raises -20002
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_set_order_assigned(NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_set_order_assigned: no error for a missing order id');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_set_order_assigned: missing order id raises -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_set_order_assigned: ' || SQLERRM);
        END IF;
END;
/
