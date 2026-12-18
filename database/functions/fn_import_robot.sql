-- Saves one robot of the initial fleet in its station, used by JdbcRobotDao.save (USLP08, station since USLP15).
-- Returns 1 if the robot was created, 0 if it existed and was updated. No COMMIT.
-- -20002 value missing; -20004 over 30 kg or 80 litres; -20005 station not registered;
-- -20006 station full (forum 30/11); -20007 the robot has deliveries and its cooling, weight or volume
-- changes (forum 25/11).
CREATE OR REPLACE FUNCTION fn_import_robot(p_robot_id      IN ROBOT.robot_id%TYPE,
                                           p_name          IN ROBOT.name%TYPE,
                                           p_max_weight    IN ROBOT.max_weight%TYPE,
                                           p_max_volume    IN ROBOT.max_volume%TYPE,
                                           p_refrigerated  IN ROBOT.refrigerated%TYPE,
                                           p_battery_level IN ROBOT.battery_level%TYPE,
                                           p_robot_state   IN ROBOT.robot_state%TYPE,
                                           p_station_id    IN ROBOT.station_id%TYPE)
RETURN NUMBER
IS
    v_stations NUMBER;
    v_capacity ROBOT_STATION.max_capacity%TYPE;
    v_robots   NUMBER;
    v_exists   NUMBER;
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

    -- Lock first, so two imports at the same time cannot both take the last place of a station
    LOCK TABLE ROBOT IN EXCLUSIVE MODE;

    SELECT COUNT(*), MAX(max_capacity) INTO v_stations, v_capacity
    FROM ROBOT_STATION
    WHERE station_id = p_station_id;
    IF v_stations = 0 THEN
        RAISE_APPLICATION_ERROR(-20005, 'The station ' || p_station_id || ' is not registered.');
    END IF;

    -- only the robots of the station count, not the robot itself if it is already there (forum)
    SELECT COUNT(*) INTO v_robots
    FROM ROBOT
    WHERE station_id = p_station_id
      AND robot_id <> p_robot_id;
    IF v_robots >= v_capacity THEN
        RAISE_APPLICATION_ERROR(-20006, 'The station ' || p_station_id || ' is full.');
    END IF;

    SELECT COUNT(*) INTO v_exists
    FROM ROBOT
    WHERE robot_id = p_robot_id;
    IF v_exists = 0 THEN
        INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated,
                           battery_level, robot_state, station_id)
        VALUES (p_robot_id, p_name, p_max_volume, p_max_weight, p_refrigerated,
                p_battery_level, p_robot_state, p_station_id);
        RETURN 1;
    END IF;

    -- a robot that already has deliveries keeps its cooling, weight and volume (forum 25/11)
    SELECT COUNT(*) INTO v_used
    FROM SUB_ORDER
    WHERE robot_id = p_robot_id;
    IF v_used > 0 THEN
        SELECT refrigerated, max_weight, max_volume INTO v_old_cold, v_old_wt, v_old_vol
        FROM ROBOT
        WHERE robot_id = p_robot_id;
        IF v_old_cold <> p_refrigerated OR v_old_wt <> p_max_weight OR v_old_vol <> p_max_volume THEN
            RAISE_APPLICATION_ERROR(-20007, 'Robot ' || p_robot_id
                || ' already has deliveries: its cooling, weight and volume cannot change.');
        END IF;
    END IF;

    UPDATE ROBOT
    SET name          = p_name,
        max_volume    = p_max_volume,
        max_weight    = p_max_weight,
        refrigerated  = p_refrigerated,
        battery_level = p_battery_level,
        robot_state   = p_robot_state,
        station_id    = p_station_id
    WHERE robot_id = p_robot_id;

    RETURN 0;
END fn_import_robot;
/
