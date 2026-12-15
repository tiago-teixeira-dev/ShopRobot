-- Robots of the sub-orders of the processed orders of a range (USLP18 AC6, export-robots.csv, D3),
-- used by JdbcOrderExportDao.findRobots. Each robot once, even if it is in several sub-orders.
-- Each robot is exported with the station it belongs to (USLP15), also when it is BUSY (A3, USAC04);
-- its level and point are the ones of that station (the place of the station, USLP14).
-- Returns robot_id, battery_level, robot_state, station_id, level_number, longitude, latitude,
-- max_weight, max_volume and refrigerated, by robot. -20002 date missing; -20004 from after to. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_export_robots(p_from IN DATE,
                                                p_to   IN DATE)
RETURN SYS_REFCURSOR
IS
    v_robots SYS_REFCURSOR;
BEGIN
    IF p_from IS NULL OR p_to IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The start and the end dates are required.');
    END IF;

    IF p_from > p_to THEN
        RAISE_APPLICATION_ERROR(-20004, 'The start date cannot be after the end date.');
    END IF;

    OPEN v_robots FOR
        SELECT r.robot_id,
               r.battery_level,
               r.robot_state,
               r.station_id,
               l.level_number,
               a.longitude,
               a.latitude,
               r.max_weight,
               r.max_volume,
               r.refrigerated
        FROM ROBOT r
                 JOIN ROBOT_STATION st      ON st.station_id = r.station_id
                 LEFT JOIN AREA a           ON a.area_id = st.area_id
                 LEFT JOIN SHOPPING_LEVEL l ON l.level_id = NVL(a.level_id, st.level_id)
        WHERE r.robot_id IN (SELECT so.robot_id
                             FROM SUB_ORDER so
                                      JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
                             WHERE o.order_status = 'ASSIGNED'
                               AND o.delivery_time >= p_from
                               AND o.delivery_time <  p_to + 1)
        ORDER BY r.robot_id;

    RETURN v_robots;
END fn_get_export_robots;
/
