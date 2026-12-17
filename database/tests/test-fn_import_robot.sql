-- tests of fn_import_robot and fn_get_fleet_robots (USLP08, station and full station since USLP15).
-- Every block ends with ROLLBACK. Needs the base data: stations S001 to S006.

SET SERVEROUTPUT ON

-- a new robot is inserted in its station, with its name
DECLARE
    v_result  NUMBER;
    v_name    ROBOT.name%TYPE;
    v_station ROBOT.station_id%TYPE;
BEGIN
    v_result := fn_import_robot('R9001', 'ShopRobot 9001', 25, 80, 0, 90, 'READY', 'S005');

    SELECT name, station_id INTO v_name, v_station FROM ROBOT WHERE robot_id = 'R9001';

    IF v_result = 1 AND v_name = 'ShopRobot 9001' AND v_station = 'S005' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: new robot inserted in its station');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: new robot not inserted correctly');
    END IF;
    ROLLBACK;
END;
/

-- an existing robot is updated, moved to the station of the file and not duplicated
DECLARE
    v_result  NUMBER;
    v_station ROBOT.station_id%TYPE;
    v_count   NUMBER;
BEGIN
    v_result := fn_import_robot('R0002', 'ShopRobot 2', 25, 80, 0, 72, 'READY', 'S001');

    SELECT station_id INTO v_station FROM ROBOT WHERE robot_id = 'R0002';
    SELECT COUNT(*) INTO v_count FROM ROBOT WHERE robot_id = 'R0002';

    IF v_result = 0 AND v_station = 'S001' AND v_count = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: existing robot updated, not duplicated');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: existing robot not updated correctly');
    END IF;
    ROLLBACK;
END;
/

-- a robot over the limits gives the error -20004
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_import_robot('R9002', 'ShopRobot 9002', 60, 220, 0, 90, 'READY', 'S001');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: no error for 60 kg and 220 l');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: robot over the limits gives -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a robot without station gives the error -20002
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_import_robot('R9002', 'ShopRobot 9002', 25, 80, 0, 90, 'READY', NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: no error for a missing station');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: missing station gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a station that is not registered gives the error -20005 and the robot is not saved
DECLARE
    v_result NUMBER;
    v_count  NUMBER;
BEGIN
    v_result := fn_import_robot('R9002', 'ShopRobot 9002', 25, 80, 0, 90, 'READY', 'S999');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: no error for station S999');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        SELECT COUNT(*) INTO v_count FROM ROBOT WHERE robot_id = 'R9002';
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20005%' AND v_count = 0 THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: unregistered station gives -20005');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a full station refuses a new robot with -20006, but accepts the update of a robot already in it
DECLARE
    v_result NUMBER;
    v_count  NUMBER;
BEGIN
    INSERT INTO ROBOT_STATION (station_id, name, max_capacity, pos_x, pos_y)
    VALUES ('S998', 'Test station', 1, 0, 0);
    v_result := fn_import_robot('R9001', 'ShopRobot 9001', 25, 80, 0, 90, 'READY', 'S998');

    -- the robot already in the station can be imported again
    v_result := fn_import_robot('R9001', 'ShopRobot 9001', 25, 80, 0, 80, 'READY', 'S998');
    IF v_result = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: robot already in a full station is updated');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: update in a full station returned ' || v_result);
    END IF;

    -- another robot does not fit
    BEGIN
        v_result := fn_import_robot('R9002', 'ShopRobot 9002', 25, 80, 0, 90, 'READY', 'S998');
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: no error for a full station');
    EXCEPTION
        WHEN OTHERS THEN
            SELECT COUNT(*) INTO v_count FROM ROBOT WHERE robot_id = 'R9002';
            IF SQLERRM LIKE 'ORA-20006%' AND v_count = 0 THEN
                DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: full station gives -20006');
            ELSE
                DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: unexpected error ' || SQLERRM);
            END IF;
    END;
    ROLLBACK;
END;
/

-- the fleet lists the regular robots first, then by station and id, with the station
DECLARE
    v_robots       SYS_REFCURSOR;
    v_id           ROBOT.robot_id%TYPE;
    v_name         ROBOT.name%TYPE;
    v_weight       ROBOT.max_weight%TYPE;
    v_volume       ROBOT.max_volume%TYPE;
    v_refrigerated ROBOT.refrigerated%TYPE;
    v_battery      ROBOT.battery_level%TYPE;
    v_state        ROBOT.robot_state%TYPE;
    v_station      ROBOT.station_id%TYPE;
    v_ids          VARCHAR2(200) := NULL;
    v_result       NUMBER;
BEGIN
    v_result := fn_import_robot('R9003', 'ShopRobot 9003', 25, 80, 1, 47, 'CHARGING', 'S001');
    v_result := fn_import_robot('R9004', 'ShopRobot 9004', 25, 80, 0, 72, 'READY', 'S002');
    v_result := fn_import_robot('R9005', 'ShopRobot 9005', 25, 80, 0, 72, 'READY', 'S001');

    v_robots := fn_get_fleet_robots;
    LOOP
        FETCH v_robots INTO v_id, v_name, v_weight, v_volume, v_refrigerated, v_battery, v_state, v_station;
        EXIT WHEN v_robots%NOTFOUND;
        IF v_id IN ('R9003', 'R9004', 'R9005') THEN
            v_ids := CASE WHEN v_ids IS NULL THEN '' ELSE v_ids || ',' END || v_id || '@' || v_station;
        END IF;
    END LOOP;
    CLOSE v_robots;

    IF v_ids = 'R9005@S001,R9004@S002,R9003@S001' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_fleet_robots: regular first, then station, with the station');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_fleet_robots: returned ' || NVL(v_ids, '(nothing)'));
    END IF;
    ROLLBACK;
END;
/

-- a robot with deliveries cannot change its cooling (-20007) but can change its battery and state
DECLARE
    v_result  NUMBER;
    v_battery ROBOT.battery_level%TYPE;
    v_code    VARCHAR2(20);
BEGIN
    v_result := fn_import_robot('R9010', 'ShopRobot 9010', 25, 80, 0, 90, 'READY', 'S005');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id)
    VALUES (950, 0, (SELECT MIN(order_id) FROM CUSTOMER_ORDER), 'R9010');

    v_result := fn_import_robot('R9010', 'ShopRobot 9010', 25, 80, 0, 55, 'CHARGING', 'S005');
    SELECT battery_level INTO v_battery FROM ROBOT WHERE robot_id = 'R9010';

    BEGIN
        v_result := fn_import_robot('R9010', 'ShopRobot 9010', 25, 80, 1, 55, 'CHARGING', 'S005');
        v_code := 'none';
    EXCEPTION
        WHEN OTHERS THEN
            v_code := CASE WHEN SQLERRM LIKE 'ORA-20007%' THEN '-20007' ELSE SQLERRM END;
    END;

    IF v_battery = 55 AND v_code = '-20007' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: robot with deliveries keeps its cooling (-20007), battery updated');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: battery ' || v_battery || ', cooling change gave ' || v_code);
    END IF;
    ROLLBACK;
END;
/
