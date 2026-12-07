-- tests of fn_is_robot_free (USLP17). Every block ends with ROLLBACK, so the database is left as it was.

SET SERVEROUTPUT ON

-- a robot is reserved only by a sub-order of an ASSIGNED or IN_DELIVERY order that overlaps the window;
-- a trip earlier in the day, one that only touches the window and one of a PENDING order do not reserve it
DECLARE
    v_start TIMESTAMP := TIMESTAMP '2030-01-10 14:00:00';
    v_end   TIMESTAMP := TIMESTAMP '2030-01-10 16:30:00';
    v_free  VARCHAR2(100);
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9901', TIMESTAMP '2030-01-10 09:00:00', TIMESTAMP '2030-01-10 15:00:00', NULL, 'ASSIGNED', 2, 'C9999');
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9902', TIMESTAMP '2030-01-10 09:00:00', TIMESTAMP '2030-01-10 15:00:00', NULL, 'IN_DELIVERY', 2, 'C9999');
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9903', TIMESTAMP '2030-01-10 09:00:00', TIMESTAMP '2030-01-10 15:00:00', NULL, 'PENDING', 2, 'C9999');

    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9001', 'Overlap assigned', 80, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9002', 'Overlap in delivery', 80, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9003', 'Earlier trip', 80, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9004', 'Touches the start', 80, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9005', 'Pending order', 80, 25, 0, 90, 'READY', 'S001');

    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9901, 0, 'O9901', 'T9001', TIMESTAMP '2030-01-10 16:00:00', TIMESTAMP '2030-01-10 17:00:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9902, 0, 'O9902', 'T9002', TIMESTAMP '2030-01-10 13:00:00', TIMESTAMP '2030-01-10 14:30:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9903, 0, 'O9901', 'T9003', TIMESTAMP '2030-01-10 12:24:00', TIMESTAMP '2030-01-10 13:11:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9904, 0, 'O9901', 'T9004', TIMESTAMP '2030-01-10 12:00:00', TIMESTAMP '2030-01-10 14:00:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9905, 0, 'O9903', 'T9005', TIMESTAMP '2030-01-10 14:30:00', TIMESTAMP '2030-01-10 15:30:00');

    v_free := fn_is_robot_free('T9001', v_start, v_end) || fn_is_robot_free('T9002', v_start, v_end)
           || fn_is_robot_free('T9003', v_start, v_end) || fn_is_robot_free('T9004', v_start, v_end)
           || fn_is_robot_free('T9005', v_start, v_end);

    IF v_free = '00111' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_is_robot_free: overlapping trips reserve the robot; earlier, touching and pending trips do not');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_is_robot_free: ' || v_free || ', expected 00111');
    END IF;
    ROLLBACK;
END;
/

-- a missing value gives -20002; a start after the end gives -20004
DECLARE
    v_free  NUMBER;
    v_codes VARCHAR2(100);
BEGIN
    BEGIN
        v_free := fn_is_robot_free(NULL, TIMESTAMP '2030-01-10 14:00:00', TIMESTAMP '2030-01-10 16:30:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20002%' THEN v_codes := v_codes || '20002;'; ELSE v_codes := v_codes || 'other;'; END IF;
    END;
    BEGIN
        v_free := fn_is_robot_free('R0002', TIMESTAMP '2030-01-10 14:00:00', NULL);
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20002%' THEN v_codes := v_codes || '20002;'; ELSE v_codes := v_codes || 'other;'; END IF;
    END;
    BEGIN
        v_free := fn_is_robot_free('R0002', TIMESTAMP '2030-01-10 16:30:00', TIMESTAMP '2030-01-10 14:00:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20004%' THEN v_codes := v_codes || '20004;'; ELSE v_codes := v_codes || 'other;'; END IF;
    END;

    IF v_codes = '20002;20002;20004;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_is_robot_free: missing values give -20002, start after end gives -20004');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_is_robot_free: codes ' || v_codes);
    END IF;
    ROLLBACK;
END;
/
