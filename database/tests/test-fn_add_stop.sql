-- tests of fn_add_stop (USLP17).

SET SERVEROUTPUT ON

-- a shop stop is saved on the area of the shop, with its type, time and battery
DECLARE
    v_id        STOP.stop_id%TYPE;
    v_area_id   STOP.area_id%TYPE;
    v_type      STOP.stop_type%TYPE;
    v_sequence  STOP.sequence_number%TYPE;
    v_arrival   STOP.estimated_arrival%TYPE;
    v_battery   STOP.estimated_battery%TYPE;
BEGIN
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_id := fn_add_stop(900, 1, 'shop', 'Worten', 0, TIMESTAMP '2026-10-12 09:40:00', 79.5);

    SELECT area_id, stop_type, sequence_number, estimated_arrival, estimated_battery
    INTO v_area_id, v_type, v_sequence, v_arrival, v_battery
    FROM STOP WHERE stop_id = v_id;

    IF v_area_id = 4 AND v_type = 'shop' AND v_sequence = 1
        AND v_arrival = TIMESTAMP '2026-10-12 09:40:00' AND v_battery = 79.5 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_add_stop: shop stop saved on the shop area');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_add_stop: area ' || v_area_id || ', type ' || v_type);
    END IF;
    ROLLBACK;
END;
/

-- an elevator stop is saved on the elevator area of its level
DECLARE
    v_id      STOP.stop_id%TYPE;
    v_area_id STOP.area_id%TYPE;
BEGIN
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_id := fn_add_stop(900, 1, 'elevator', 'NorteShopping Lift', 1, TIMESTAMP '2026-10-12 09:45:00', 78);
    SELECT area_id INTO v_area_id FROM STOP WHERE stop_id = v_id;

    IF v_area_id = 3 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_add_stop: elevator stop on the area of its level');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_add_stop: area ' || v_area_id || ', expected 3');
    END IF;
    ROLLBACK;
END;
/

-- an elevator with no area on the level of the stop uses another area of the same elevator (A4),
-- and the stop keeps its own level
DECLARE
    v_id      STOP.stop_id%TYPE;
    v_area_id STOP.area_id%TYPE;
    v_level   STOP.level_number%TYPE;
BEGIN
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_id := fn_add_stop(900, 1, 'elevator', 'NorteShopping Lift', 1.5, TIMESTAMP '2026-10-12 09:45:00', 78);
    SELECT area_id, level_number INTO v_area_id, v_level FROM STOP WHERE stop_id = v_id;

    IF v_area_id = 1 AND v_level = 1.5 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_add_stop: elevator without an area on the level uses another area of it, level 1.5 kept');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_add_stop: area ' || v_area_id || ', level ' || v_level || ', expected area 1 and level 1.5');
    END IF;
    ROLLBACK;
END;
/

-- an unknown place raises -20003
DECLARE
    v_id NUMBER;
BEGIN
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_id := fn_add_stop(900, 1, 'shop', 'No such shop', 0, TIMESTAMP '2026-10-12 09:40:00', 79.5);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_stop: no error for an unknown place');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20003%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_stop: unknown place raises -20003');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_stop: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- an invalid type raises -20004
DECLARE
    v_id NUMBER;
BEGIN
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_id := fn_add_stop(900, 1, 'station', 'Worten', 0, TIMESTAMP '2026-10-12 09:40:00', 79.5);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_stop: no error for an invalid type');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_stop: invalid type raises -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_stop: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- a missing value raises -20002
DECLARE
    v_id NUMBER;
BEGIN
    v_id := fn_add_stop(NULL, NULL, NULL, NULL, NULL, NULL, NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_stop: no error for missing values');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_stop: missing value raises -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_stop: ' || SQLERRM);
        END IF;
END;
/
