-- Free robots for a delivery window (USLP17 AC6), used by JdbcOrderProcessingDao.findFreeRobots.
-- READY, or CHARGING with at least 20% battery (forum, 07/12), with a station, at most 30 kg and 80 l, no reservation of an ASSIGNED or IN_DELIVERY
-- order overlapping [p_start, p_end]. The station point is the point of its place (area_id).
-- -20002 value missing; -20004 start after end. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_free_robots(p_start IN TIMESTAMP,
                                              p_end   IN TIMESTAMP)
RETURN SYS_REFCURSOR
IS
    v_robots SYS_REFCURSOR;
BEGIN
    IF p_start IS NULL OR p_end IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The start and the end of the window are required.');
    END IF;

    IF p_start > p_end THEN
        RAISE_APPLICATION_ERROR(-20004, 'The start of the window cannot be after its end.');
    END IF;

    OPEN v_robots FOR
        SELECT r.robot_id,
               r.battery_level  AS battery,
               r.max_weight,
               r.max_volume,
               r.refrigerated,
               r.station_id,
               l.level_number   AS station_level,
               a.longitude      AS station_longitude,
               a.latitude       AS station_latitude
        FROM ROBOT r
                 JOIN ROBOT_STATION st  ON st.station_id = r.station_id
                 JOIN AREA a            ON a.area_id = st.area_id
                 JOIN SHOPPING_LEVEL l  ON l.level_id = a.level_id
        WHERE (r.robot_state = 'READY' OR (r.robot_state = 'CHARGING' AND r.battery_level >= 20))
          AND r.max_weight <= 30
          AND r.max_volume <= 80
          AND NOT EXISTS (SELECT 1
                          FROM SUB_ORDER so
                                   JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
                          WHERE so.robot_id = r.robot_id
                            AND o.order_status IN ('ASSIGNED', 'IN_DELIVERY')
                            AND so.start_time < p_end
                            AND so.return_time > p_start)
        ORDER BY r.robot_id;

    RETURN v_robots;
END fn_get_free_robots;
/
