-- tests of fn_count_free_robots. Every block ends with ROLLBACK, so the database is left as it was.
-- The robots of the base data also count, so each test compares the count before and after its own robots.

SET SERVEROUTPUT ON

-- only READY robots with a station, of at most 30 kg and 80 l and of the class asked, are counted
DECLARE
    v_start   TIMESTAMP := TIMESTAMP '2030-01-10 13:55:00';
    v_end     TIMESTAMP := TIMESTAMP '2030-01-10 15:40:00';
    v_regular NUMBER;
    v_cold    NUMBER;
BEGIN
    v_regular := fn_count_free_robots(0, v_start, v_end);
    v_cold := fn_count_free_robots(1, v_start, v_end);

    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9001', 'Free regular', 80, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9002', 'Free cold', 80, 25, 1, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9003', 'Busy', 80, 25, 0, 90, 'BUSY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9004', 'No station', 80, 25, 0, 90, 'READY', NULL);
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9005', 'Too heavy', 80, 35, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9006', 'Too big', 90, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9007', 'Charging enough', 80, 25, 0, 50, 'CHARGING', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9008', 'Charging low', 80, 25, 0, 10, 'CHARGING', 'S001');

    v_regular := fn_count_free_robots(0, v_start, v_end) - v_regular;
    v_cold := fn_count_free_robots(1, v_start, v_end) - v_cold;

    IF v_regular = 2 AND v_cold = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_count_free_robots: two regular (one READY, one CHARGING with 50%) and one refrigerated robot more; CHARGING with 10%, busy, no station, too heavy and too big not counted');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_count_free_robots: regular +' || v_regular || ', refrigerated +' || v_cold);
    END IF;
    ROLLBACK;
END;
/

-- a reservation of an ASSIGNED or IN_DELIVERY order that overlaps the window takes the robot;
-- one that only touches the window, one of a PENDING order and one at another time do not
DECLARE
    v_start  TIMESTAMP := TIMESTAMP '2030-01-10 13:55:00';
    v_end    TIMESTAMP := TIMESTAMP '2030-01-10 15:40:00';
    v_before NUMBER;
    v_after  NUMBER;
BEGIN
    v_before := fn_count_free_robots(0, v_start, v_end);

    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9901', TIMESTAMP '2030-01-10 09:00:00', TIMESTAMP '2030-01-10 15:00:00', NULL, 'ASSIGNED', 2, 'C9999');
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9902', TIMESTAMP '2030-01-10 09:00:00', TIMESTAMP '2030-01-10 14:00:00', NULL, 'IN_DELIVERY', 2, 'C9999');
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9903', TIMESTAMP '2030-01-10 09:00:00', TIMESTAMP '2030-01-10 15:00:00', NULL, 'PENDING', 2, 'C9999');

    -- 5 free robots
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9001', 'Overlap assigned', 80, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9002', 'Overlap in delivery', 80, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9003', 'Touches the start', 80, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9004', 'Pending order', 80, 25, 0, 90, 'READY', 'S001');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9005', 'Other day', 80, 25, 0, 90, 'READY', 'S001');

    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9901, 0, 'O9901', 'T9001', TIMESTAMP '2030-01-10 15:30:00', TIMESTAMP '2030-01-10 16:30:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9902, 0, 'O9902', 'T9002', TIMESTAMP '2030-01-10 12:00:00', TIMESTAMP '2030-01-10 14:00:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9903, 0, 'O9901', 'T9003', TIMESTAMP '2030-01-10 12:00:00', TIMESTAMP '2030-01-10 13:55:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9904, 0, 'O9903', 'T9004', TIMESTAMP '2030-01-10 14:00:00', TIMESTAMP '2030-01-10 15:00:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9905, 0, 'O9901', 'T9005', TIMESTAMP '2030-01-11 14:00:00', TIMESTAMP '2030-01-11 15:00:00');

    v_after := fn_count_free_robots(0, v_start, v_end);

    IF v_after - v_before = 3 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_count_free_robots: 2 robots reserved in the window; touching, pending and other day stay free');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_count_free_robots: ' || (v_after - v_before) || ' free robots more, expected 3');
    END IF;
    ROLLBACK;
END;
/

-- a missing value gives -20002; a class other than 0/1 and a start after the end give -20004
DECLARE
    v_result NUMBER;
    v_codes  VARCHAR2(100);
BEGIN
    BEGIN
        v_result := fn_count_free_robots(NULL, TIMESTAMP '2030-01-10 13:55:00', TIMESTAMP '2030-01-10 15:40:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;
    BEGIN
        v_result := fn_count_free_robots(0, NULL, TIMESTAMP '2030-01-10 15:40:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;
    BEGIN
        v_result := fn_count_free_robots(2, TIMESTAMP '2030-01-10 13:55:00', TIMESTAMP '2030-01-10 15:40:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;
    BEGIN
        v_result := fn_count_free_robots(0, TIMESTAMP '2030-01-10 15:40:00', TIMESTAMP '2030-01-10 13:55:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;

    IF v_codes = '-20002;-20002;-20004;-20004;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_count_free_robots: missing values give -20002, bad class and start after end give -20004');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_count_free_robots: codes ' || v_codes);
    END IF;
    ROLLBACK;
END;
/
