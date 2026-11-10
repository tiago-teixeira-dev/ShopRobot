-- Robots of the fleet imported by USLP08, used by JdbcRobotDao.findFleet.
CREATE OR REPLACE FUNCTION fn_get_fleet_robots
RETURN SYS_REFCURSOR
IS
    v_robots SYS_REFCURSOR;
BEGIN
    OPEN v_robots FOR
        SELECT robot_id, name, max_weight, max_volume, refrigerated,
               battery_level, robot_state
        FROM ROBOT
        WHERE name IS NOT NULL
        ORDER BY refrigerated, robot_id;
    RETURN v_robots;
END fn_get_fleet_robots;
/
