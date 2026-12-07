-- Stations of the robots exported by fn_get_export_robots (USLP18 AC7, export-stations.csv, D3),
-- used by JdbcOrderExportDao.findStations. Each station once.
-- Its level and point are the ones of its place (USLP14); a station without a place has its own level.
-- Returns station_id, name, level_number, longitude, latitude and max_capacity, by station.
-- -20002 date missing; -20004 from after to. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_export_stations(p_from IN DATE,
                                                  p_to   IN DATE)
RETURN SYS_REFCURSOR
IS
    v_stations SYS_REFCURSOR;
BEGIN
    IF p_from IS NULL OR p_to IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The start and the end dates are required.');
    END IF;

    IF p_from > p_to THEN
        RAISE_APPLICATION_ERROR(-20004, 'The start date cannot be after the end date.');
    END IF;

    OPEN v_stations FOR
        SELECT st.station_id,
               st.name,
               l.level_number,
               a.longitude,
               a.latitude,
               st.max_capacity
        FROM ROBOT_STATION st
        LEFT JOIN AREA a           ON a.area_id = st.area_id
        LEFT JOIN SHOPPING_LEVEL l ON l.level_id = NVL(a.level_id, st.level_id)
        WHERE st.station_id IN (SELECT r.station_id
                                FROM ROBOT r
                                WHERE r.robot_id IN (SELECT so.robot_id
                                                     FROM SUB_ORDER so
                                                     JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
                                                     WHERE o.order_status = 'ASSIGNED'
          AND o.delivery_time >= p_from
          AND o.delivery_time <  p_to + 1))
        ORDER BY st.station_id;
    RETURN v_stations;
END fn_get_export_stations;
/
