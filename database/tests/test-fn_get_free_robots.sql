-- tests of fn_get_free_robots. Every block ends with ROLLBACK, so the database is left as it was.
-- The stations of the base data have no place (area_id), so their robots are not returned;
-- each test creates its own place and station and only looks at its own robots (T90..).

SET SERVEROUTPUT ON

-- only READY robots (and CHARGING ones with at least 20%) of at most 30 kg and 80 l, with a station that has a place, are returned,
-- with the level and the point of the station
DECLARE
v_start    TIMESTAMP := TIMESTAMP '2030-01-10 13:55:00';
    v_end      TIMESTAMP := TIMESTAMP '2030-01-10 15:40:00';
    v_robots   SYS_REFCURSOR;
    v_robot_id ROBOT.robot_id%TYPE;
    v_battery  ROBOT.battery_level%TYPE;
    v_weight   ROBOT.max_weight%TYPE;
    v_volume   ROBOT.max_volume%TYPE;
    v_cold     ROBOT.refrigerated%TYPE;
    v_station  ROBOT.station_id%TYPE;
    v_level    SHOPPING_LEVEL.level_number%TYPE;
    v_lon      AREA.longitude%TYPE;
    v_lat      AREA.latitude%TYPE;
    v_found    VARCHAR2(200);
    v_point_ok BOOLEAN := TRUE;
BEGIN
INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type, latitude, longitude)
VALUES (9901, 'Test station place', 2, NULL, 2, NULL, NULL, 'Polygon', 41.1813050, -8.6548434);
INSERT INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y, area_id)
VALUES ('T901', 'Test station', 10, 2, NULL, NULL, 9901);

INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9001', 'Free regular', 80, 25, 0, 90, 'READY', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9002', 'Free cold', 80, 25, 1, 70, 'READY', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9003', 'Busy', 80, 25, 0, 90, 'BUSY', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9004', 'No station', 80, 25, 0, 90, 'READY', NULL);
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9005', 'Too heavy', 80, 35, 0, 90, 'READY', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9006', 'Too big', 90, 25, 0, 90, 'READY', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9007', 'Station without place', 80, 25, 0, 90, 'READY', 'S001');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9008', 'Charging enough', 80, 25, 0, 50, 'CHARGING', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9009', 'Charging low', 80, 25, 0, 10, 'CHARGING', 'T901');

v_robots := fn_get_free_robots(v_start, v_end);
    LOOP
FETCH v_robots INTO v_robot_id, v_battery, v_weight, v_volume, v_cold, v_station, v_level, v_lon, v_lat;
        EXIT WHEN v_robots%NOTFOUND;
        IF v_robot_id LIKE 'T90%' THEN
            v_found := v_found || v_robot_id || ';';
            IF v_level <> 0 OR v_lon <> -8.6548434 OR v_lat <> 41.1813050 OR v_station <> 'T901' THEN
                v_point_ok := FALSE;
END IF;
END IF;
END LOOP;
CLOSE v_robots;

IF v_found = 'T9001;T9002;T9008;' AND v_point_ok THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_free_robots: the two free robots and the charging one with enough battery, with the level and point of their station');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_free_robots: robots ' || v_found);
END IF;
ROLLBACK;
END;
/

-- a reservation of an ASSIGNED or IN_DELIVERY order that overlaps the window takes the robot;
-- one that only touches the window, one of a PENDING order and one on another day do not
DECLARE
v_start    TIMESTAMP := TIMESTAMP '2030-01-10 13:55:00';
    v_end      TIMESTAMP := TIMESTAMP '2030-01-10 15:40:00';
    v_robots   SYS_REFCURSOR;
    v_robot_id ROBOT.robot_id%TYPE;
    v_battery  ROBOT.battery_level%TYPE;
    v_weight   ROBOT.max_weight%TYPE;
    v_volume   ROBOT.max_volume%TYPE;
    v_cold     ROBOT.refrigerated%TYPE;
    v_station  ROBOT.station_id%TYPE;
    v_level    SHOPPING_LEVEL.level_number%TYPE;
    v_lon      AREA.longitude%TYPE;
    v_lat      AREA.latitude%TYPE;
    v_found    VARCHAR2(200);
BEGIN
INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type, latitude, longitude)
VALUES (9901, 'Test station place', 2, NULL, 2, NULL, NULL, 'Polygon', 41.1813050, -8.6548434);
INSERT INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y, area_id)
VALUES ('T901', 'Test station', 10, 2, NULL, NULL, 9901);

INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
VALUES ('O9901', TIMESTAMP '2030-01-10 09:00:00', TIMESTAMP '2030-01-10 15:00:00', NULL, 'ASSIGNED', 2, 'C9999');
INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
VALUES ('O9902', TIMESTAMP '2030-01-10 09:00:00', TIMESTAMP '2030-01-10 14:00:00', NULL, 'IN_DELIVERY', 2, 'C9999');
INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
VALUES ('O9903', TIMESTAMP '2030-01-10 09:00:00', TIMESTAMP '2030-01-10 15:00:00', NULL, 'PENDING', 2, 'C9999');

INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9001', 'Overlap assigned', 80, 25, 0, 90, 'READY', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9002', 'Overlap in delivery', 80, 25, 0, 90, 'READY', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9003', 'Touches the start', 80, 25, 0, 90, 'READY', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9004', 'Pending order', 80, 25, 0, 90, 'READY', 'T901');
INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
VALUES ('T9005', 'Other day', 80, 25, 0, 90, 'READY', 'T901');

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

v_robots := fn_get_free_robots(v_start, v_end);
    LOOP
FETCH v_robots INTO v_robot_id, v_battery, v_weight, v_volume, v_cold, v_station, v_level, v_lon, v_lat;
        EXIT WHEN v_robots%NOTFOUND;
        IF v_robot_id LIKE 'T90%' THEN
            v_found := v_found || v_robot_id || ';';
END IF;
END LOOP;
CLOSE v_robots;

IF v_found = 'T9003;T9004;T9005;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_free_robots: 2 robots reserved in the window; touching, pending and other day stay free');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_free_robots: free robots ' || v_found || ', expected T9003;T9004;T9005;');
END IF;
ROLLBACK;
END;
/

-- a missing value gives -20002; a start after the end gives -20004
DECLARE
v_robots SYS_REFCURSOR;
    v_codes  VARCHAR2(100);
BEGIN
BEGIN
        v_robots := fn_get_free_robots(NULL, TIMESTAMP '2030-01-10 15:40:00');
        v_codes := v_codes || 'none;';
EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20002%' THEN v_codes := v_codes || '20002;'; ELSE v_codes := v_codes || 'other;'; END IF;
END;
BEGIN
        v_robots := fn_get_free_robots(TIMESTAMP '2030-01-10 13:55:00', NULL);
        v_codes := v_codes || 'none;';
EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20002%' THEN v_codes := v_codes || '20002;'; ELSE v_codes := v_codes || 'other;'; END IF;
END;
BEGIN
        v_robots := fn_get_free_robots(TIMESTAMP '2030-01-10 15:40:00', TIMESTAMP '2030-01-10 13:55:00');
        v_codes := v_codes || 'none;';
EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20004%' THEN v_codes := v_codes || '20004;'; ELSE v_codes := v_codes || 'other;'; END IF;
END;

    IF v_codes = '20002;20002;20004;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_free_robots: missing values give -20002, start after end gives -20004');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_free_robots: codes ' || v_codes);
END IF;
ROLLBACK;
END;
/