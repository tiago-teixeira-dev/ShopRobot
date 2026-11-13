-- tests of fn_import_robot and fn_get_fleet_robots.

SET SERVEROUTPUT ON

-- a new robot is inserted, with its name and without a station
DECLARE
    v_result  NUMBER;
    v_name    ROBOT.name%TYPE;
    v_station ROBOT.station_id%TYPE;
BEGIN
    v_result := fn_import_robot('R9001', 'ShopRobot 9001', 25, 80, 0, 90, 'READY');

    SELECT name, station_id INTO v_name, v_station FROM ROBOT WHERE robot_id = 'R9001';

    IF v_result = 1 AND v_name = 'ShopRobot 9001' AND v_station IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: new robot inserted');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_robot: new robot not inserted correctly');
    END IF;
    ROLLBACK;
END;
/

-- an existing robot is updated: name set and station removed
DECLARE
    v_result  NUMBER;
    v_name    ROBOT.name%TYPE;
    v_station ROBOT.station_id%TYPE;
BEGIN
    v_result := fn_import_robot('R0002', 'ShopRobot 2', 25, 80, 0, 72, 'READY');

    SELECT name, station_id INTO v_name, v_station FROM ROBOT WHERE robot_id = 'R0002';

    IF v_result = 0 AND v_name = 'ShopRobot 2' AND v_station IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_robot: existing robot updated');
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
    v_result := fn_import_robot('R9002', 'ShopRobot 9002', 60, 220, 0, 90, 'READY');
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

-- the fleet lists the regular robots first, then the refrigerated ones
DECLARE
    v_robots       SYS_REFCURSOR;
    v_id           ROBOT.robot_id%TYPE;
    v_name         ROBOT.name%TYPE;
    v_weight       ROBOT.max_weight%TYPE;
    v_volume       ROBOT.max_volume%TYPE;
    v_refrigerated ROBOT.refrigerated%TYPE;
    v_battery      ROBOT.battery_level%TYPE;
    v_state        ROBOT.robot_state%TYPE;
    v_ids          VARCHAR2(200) := NULL;
    v_result       NUMBER;
BEGIN
    v_result := fn_import_robot('R0007', 'ShopRobot 7', 25, 80, 1, 47, 'CHARGING');
    v_result := fn_import_robot('R0002', 'ShopRobot 2', 25, 80, 0, 72, 'READY');

    v_robots := fn_get_fleet_robots;
    LOOP
        FETCH v_robots INTO v_id, v_name, v_weight, v_volume, v_refrigerated, v_battery, v_state;
        EXIT WHEN v_robots%NOTFOUND;
        IF v_ids IS NULL THEN
            v_ids := v_id;
        ELSE
            v_ids := v_ids || ',' || v_id;
        END IF;
    END LOOP;
    CLOSE v_robots;

    IF v_ids = 'R0002,R0007' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_fleet_robots: regular first, then refrigerated');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_fleet_robots: returned ' || NVL(v_ids, '(nothing)'));
    END IF;
    ROLLBACK;
END;
/
