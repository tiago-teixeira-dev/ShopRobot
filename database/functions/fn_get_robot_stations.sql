-- Robot stations of the mall, used by JdbcRobotStationDao.findAll (USLP14).
-- One row per station, ordered by station_id, with its level and the place it is near (USLP14): area_id,
-- place_name, category, type, longitude and latitude are null for a station without a place (the stations
-- of the base data, from stations.csv), which still has its level (forum 11/12: stations of a level). No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_robot_stations
RETURN SYS_REFCURSOR
IS
    v_stations SYS_REFCURSOR;
BEGIN
    OPEN v_stations FOR
        SELECT s.station_id,
               s.name,
               s.max_capacity,
               a.area_id,
               a.name AS place_name,
               c.name AS category,
               t.name AS type,
               l.level_number,
               a.longitude,
               a.latitude
        FROM ROBOT_STATION s
                 LEFT JOIN AREA a ON a.area_id = s.area_id
                 LEFT JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
                 LEFT JOIN AREA_CATEGORY c ON c.category_id = t.category_id
                 LEFT JOIN SHOPPING_LEVEL l ON l.level_id = s.level_id
        ORDER BY s.station_id;
    RETURN v_stations;
END fn_get_robot_stations;
/
