-- Registers a robot station near a place of the mall, used by JdbcRobotStationDao.save (USLP14).
-- Returns 1 if the station was created, 0 if a station with that ID existed and was updated
-- (name, capacity and place; the ID never changes, forum 24/11). The station gets the level of the place.
-- Errors: -20002 missing value; -20004 ID not "S" and three digits, or capacity not an even number
-- from 6 to 12; -20003 the place does not exist or cannot have a station (no point, elevator, toilets,
-- food court, as in USLP13); -20009 the name is used by another station (forum 27/11); -20010 the
-- capacity is smaller than the robots of the station, or the spots of all the stations would be fewer
-- than the robots (forum 24/11). No COMMIT.
CREATE OR REPLACE FUNCTION fn_save_robot_station(p_station_id IN VARCHAR2,
                                                 p_name       IN VARCHAR2,
                                                 p_capacity   IN NUMBER,
                                                 p_area_id    IN NUMBER)
RETURN NUMBER
IS
    v_count        NUMBER;
    v_level_id     AREA.level_id%TYPE;
    v_old_capacity ROBOT_STATION.max_capacity%TYPE;
    v_robots       NUMBER;
    v_spots        NUMBER;
BEGIN
    IF TRIM(p_station_id) IS NULL OR TRIM(p_name) IS NULL OR p_capacity IS NULL OR p_area_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The ID, the name, the capacity and the place are required.');
    END IF;

    -- "S" and three digits: 4 characters, the first one S, the other three only digits
    IF LENGTH(p_station_id) <> 4 OR SUBSTR(p_station_id, 1, 1) <> 'S'
       OR TRANSLATE(SUBSTR(p_station_id, 2), 'X0123456789', 'X') IS NOT NULL THEN
        RAISE_APPLICATION_ERROR(-20004, 'The ID must be S followed by three digits, for example S007.');
    END IF;

    IF p_capacity < 6 OR p_capacity > 12 OR MOD(p_capacity, 2) <> 0 THEN
        RAISE_APPLICATION_ERROR(-20004, 'The capacity must be an even number from 6 to 12.');
    END IF;

    -- the place: a point of the map, not an elevator, toilets or the food court (as in USLP13)
    SELECT COUNT(*), MIN(a.level_id) INTO v_count, v_level_id
    FROM AREA a
             JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
             JOIN AREA_CATEGORY c ON c.category_id = t.category_id
    WHERE a.area_id = p_area_id
      AND a.latitude IS NOT NULL
      AND a.longitude IS NOT NULL
      AND c.name <> 'elevator'
      AND (c.name <> 'amenity' OR t.name NOT IN ('toilets', 'food_court'));
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'The place ' || p_area_id || ' does not exist or cannot have a station.');
    END IF;

    SELECT COUNT(*) INTO v_count
    FROM ROBOT_STATION
    WHERE UPPER(name) = UPPER(TRIM(p_name))
      AND station_id <> p_station_id;
    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20009, 'The name ' || TRIM(p_name) || ' is already used by another station.');
    END IF;

    SELECT COUNT(*), MIN(max_capacity) INTO v_count, v_old_capacity
    FROM ROBOT_STATION
    WHERE station_id = p_station_id;

    IF v_count = 0 THEN
        INSERT INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y, area_id)
        VALUES (p_station_id, TRIM(p_name), p_capacity, v_level_id, NULL, NULL, p_area_id);
        RETURN 1;
    END IF;

    -- an update must keep the data consistent (forum 24/11)
    SELECT COUNT(*) INTO v_robots FROM ROBOT WHERE station_id = p_station_id;
    IF p_capacity < v_robots THEN
        RAISE_APPLICATION_ERROR(-20010, 'The station ' || p_station_id || ' has ' || v_robots
            || ' robots, more than ' || p_capacity || ' spots.');
    END IF;

    SELECT COUNT(*) INTO v_robots FROM ROBOT;
    SELECT NVL(SUM(max_capacity), 0) - v_old_capacity + p_capacity INTO v_spots FROM ROBOT_STATION;
    IF v_spots < v_robots THEN
        RAISE_APPLICATION_ERROR(-20010, 'The stations would have ' || v_spots || ' spots for '
            || v_robots || ' robots.');
    END IF;

    UPDATE ROBOT_STATION
    SET name = TRIM(p_name),
        max_capacity = p_capacity,
        level_id = v_level_id,
        area_id = p_area_id
    WHERE station_id = p_station_id;
    RETURN 0;
END fn_save_robot_station;
/
