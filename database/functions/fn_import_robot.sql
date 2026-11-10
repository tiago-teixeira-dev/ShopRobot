-- Saves one robot of the initial fleet, used by JdbcRobotDao.save.
CREATE OR REPLACE FUNCTION fn_import_robot(p_robot_id      IN VARCHAR2,
                                           p_name          IN VARCHAR2,
                                           p_max_weight    IN NUMBER,
                                           p_max_volume    IN NUMBER,
                                           p_refrigerated  IN NUMBER,
                                           p_battery_level IN NUMBER,
                                           p_robot_state   IN VARCHAR2)
RETURN NUMBER
IS
    v_exists NUMBER;
BEGIN
    IF TRIM(p_robot_id) IS NULL OR TRIM(p_name) IS NULL OR p_max_weight IS NULL
       OR p_max_volume IS NULL OR p_refrigerated IS NULL OR p_battery_level IS NULL
       OR TRIM(p_robot_state) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'Every robot field is required.');
    END IF;

    IF p_max_weight > 30 OR p_max_volume > 80 THEN
        RAISE_APPLICATION_ERROR(-20004, 'Robot ' || p_robot_id || ' supports more than 30 kg or 80 litres.');
    END IF;

    SELECT COUNT(*) INTO v_exists FROM ROBOT WHERE robot_id = p_robot_id;

    IF v_exists = 0 THEN
        INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated,
                           battery_level, robot_state, station_id)
        VALUES (p_robot_id, p_name, p_max_volume, p_max_weight, p_refrigerated,
                p_battery_level, p_robot_state, NULL);
        RETURN 1;
    END IF;

    UPDATE ROBOT
    SET name = p_name,
        max_volume = p_max_volume,
        max_weight = p_max_weight,
        refrigerated = p_refrigerated,
        battery_level = p_battery_level,
        robot_state = p_robot_state,
        station_id = NULL
    WHERE robot_id = p_robot_id;
    RETURN 0;
END fn_import_robot;
/
