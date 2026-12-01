-- tests of fn_create_sub_order (USLP17).

SET SERVEROUTPUT ON

-- the sub-order is saved with the robot, the cooling and the trip times, and its new id is returned
DECLARE
    v_id           SUB_ORDER.sub_order_id%TYPE;
    v_max          SUB_ORDER.sub_order_id%TYPE;
    v_robot_id     SUB_ORDER.robot_id%TYPE;
    v_refrigerated SUB_ORDER.refrigerated%TYPE;
    v_start        SUB_ORDER.start_time%TYPE;
    v_return       SUB_ORDER.return_time%TYPE;
    v_order_id     SUB_ORDER.order_id%TYPE;
BEGIN
    SELECT MAX(sub_order_id) INTO v_max FROM SUB_ORDER;

    v_id := fn_create_sub_order('O00069', 'R0002', 0,
        TIMESTAMP '2026-10-12 09:30:00', TIMESTAMP '2026-10-12 10:40:00');

    SELECT robot_id, refrigerated, start_time, return_time, order_id
    INTO v_robot_id, v_refrigerated, v_start, v_return, v_order_id
    FROM SUB_ORDER WHERE sub_order_id = v_id;

    IF v_id = v_max + 1 AND v_robot_id = 'R0002' AND v_refrigerated = 0 AND v_order_id = 'O00069'
        AND v_start = TIMESTAMP '2026-10-12 09:30:00' AND v_return = TIMESTAMP '2026-10-12 10:40:00' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_create_sub_order: sub-order saved with robot and times');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_create_sub_order: id ' || v_id || ', robot ' || v_robot_id);
    END IF;
    ROLLBACK;
END;
/

-- an unknown robot raises -20003
DECLARE
    v_id NUMBER;
BEGIN
    v_id := fn_create_sub_order('O00069', 'RXXXX', 0,
        TIMESTAMP '2026-10-12 09:30:00', TIMESTAMP '2026-10-12 10:40:00');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_create_sub_order: no error for an unknown robot');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20003%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_create_sub_order: unknown robot raises -20003');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_create_sub_order: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- an unknown order raises -20003
DECLARE
    v_id NUMBER;
BEGIN
    v_id := fn_create_sub_order('OXXXX', 'R0002', 0,
        TIMESTAMP '2026-10-12 09:30:00', TIMESTAMP '2026-10-12 10:40:00');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_create_sub_order: no error for an unknown order');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20003%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_create_sub_order: unknown order raises -20003');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_create_sub_order: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- a return before the start raises -20004
DECLARE
    v_id NUMBER;
BEGIN
    v_id := fn_create_sub_order('O00069', 'R0002', 0,
        TIMESTAMP '2026-10-12 10:40:00', TIMESTAMP '2026-10-12 09:30:00');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_create_sub_order: no error for a return before the start');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_create_sub_order: return before start raises -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_create_sub_order: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- a missing value raises -20002
DECLARE
    v_id NUMBER;
BEGIN
    v_id := fn_create_sub_order(NULL, NULL, NULL, NULL, NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_create_sub_order: no error for missing values');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_create_sub_order: missing value raises -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_create_sub_order: ' || SQLERRM);
        END IF;
END;
/
