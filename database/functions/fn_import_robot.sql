-- Saves one robot of the initial fleet in its station, used by JdbcRobotDao.save (USLP08, station since USLP15).
-- Returns 1 if the robot was created, 0 if it existed and was updated. No COMMIT.
-- Errors: -20002 missing value, -20004 over 30 kg or 80 litres,
--         -20005 the station is not registered, -20006 the station is full (forum, 30/11/2026),
--         -20007 the robot already has deliveries and the file changes its cooling, weight or volume (forum, 25/11/2026).
CREATE OR REPLACE FUNCTION fn_import_robot(p_robot_id      IN VARCHAR2,
                                           p_name          IN VARCHAR2,
                                           p_max_weight    IN NUMBER,
                                           p_max_volume    IN NUMBER,
                                           p_refrigerated  IN NUMBER,
                                           p_battery_level IN NUMBER,
                                           p_robot_state   IN VARCHAR2,
                                           p_station_id    IN VARCHAR2)
RETURN NUMBER
IS
    v_exists   NUMBER;
    v_capacity ROBOT_STATION.max_capacity%TYPE;
    v_robots   NUMBER;
    v_used     NUMBER;
    v_old_cold ROBOT.refrigerated%TYPE;
    v_old_wt   ROBOT.max_weight%TYPE;
    v_old_vol  ROBOT.max_volume%TYPE;
BEGIN
    IF TRIM(p_robot_id) IS NULL OR TRIM(p_name) IS NULL OR p_max_weight IS NULL
       OR p_max_volume IS NULL OR p_refrigerated IS NULL OR p_battery_level IS NULL
       OR TRIM(p_robot_state) IS NULL OR TRIM(p_station_id) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'Every robot field is required.');
    END IF;

    IF p_max_weight > 30 OR p_max_volume > 80 THEN
        RAISE_APPLICATION_ERROR(-20004, 'Robot ' || p_robot_id || ' supports more than 30 kg or 80 litres.');
    END IF;

    SELECT COUNT(*) INTO v_exists FROM ROBOT_STATION WHERE station_id = p_station_id;
    IF v_exists = 0 THEN
        RAISE_APPLICATION_ERROR(-20005, 'The station ' || p_station_id || ' is not registered.');
    END IF;

    -- only the robots of the station count, not the robot itself if it is already there (forum)
    SELECT max_capacity INTO v_capacity FROM ROBOT_STATION WHERE station_id = p_station_id;
    SELECT COUNT(*) INTO v_robots FROM ROBOT
    WHERE station_id = p_station_id AND robot_id <> p_robot_id;
    IF v_robots >= v_capacity THEN
        RAISE_APPLICATION_ERROR(-20006, 'The station ' || p_station_id || ' is full.');
    END IF;

    SELECT COUNT(*) INTO v_exists FROM ROBOT WHERE robot_id = p_robot_id;

    IF v_exists = 0 THEN
        INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated,
                           battery_level, robot_state, station_id)
        VALUES (p_robot_id, p_name, p_max_volume, p_max_weight, p_refrigerated,
                p_battery_level, p_robot_state, p_station_id);
        RETURN 1;
    END IF;

    -- a robot that already has deliveries keeps its cooling, weight and volume (forum, 25/11)
    SELECT COUNT(*) INTO v_used FROM SUB_ORDER WHERE robot_id = p_robot_id;
    IF v_used > 0 THEN
        SELECT refrigerated, max_weight, max_volume INTO v_old_cold, v_old_wt, v_old_vol
        FROM ROBOT WHERE robot_id = p_robot_id;
        IF v_old_cold <> p_refrigerated OR v_old_wt <> p_max_weight OR v_old_vol <> p_max_volume THEN
            RAISE_APPLICATION_ERROR(-20007, 'Robot ' || p_robot_id
                || ' already has deliveries: its cooling, weight and volume cannot change.');
        END IF;
    END IF;

    UPDATE ROBOT
    SET name = p_name,
        max_volume = p_max_volume,
        max_weight = p_max_weight,
        refrigerated = p_refrigerated,
        battery_level = p_battery_level,
        robot_state = p_robot_state,
        station_id = p_station_id
    WHERE robot_id = p_robot_id;
    RETURN 0;
END fn_import_robot;
/
