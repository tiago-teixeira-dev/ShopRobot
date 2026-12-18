-- tests of fn_save_robot_station and fn_get_robot_stations (USLP14).
-- Each block creates its own places with fn_import_place (USLP07) and ends with ROLLBACK.

SET SERVEROUTPUT ON

-- a new station is saved near its place, with the level of the place and no pos_x / pos_y
DECLARE
    v_area     NUMBER;
    v_result   NUMBER;
    v_name     ROBOT_STATION.name%TYPE;
    v_capacity ROBOT_STATION.max_capacity%TYPE;
    v_area_id  ROBOT_STATION.area_id%TYPE;
    v_level    ROBOT_STATION.level_id%TYPE;
    v_place_lv AREA.level_id%TYPE;
    v_pos_x    ROBOT_STATION.pos_x%TYPE;
BEGIN
    v_area := fn_import_place(1, 'test/1', 'Test Place', 'shop', 'electronics', 0, 41.18, -8.65);
    v_result := fn_save_robot_station('S901', '  Test Station ', 8, v_area);

    SELECT name, max_capacity, area_id, level_id, pos_x INTO v_name, v_capacity, v_area_id, v_level, v_pos_x
    FROM ROBOT_STATION WHERE station_id = 'S901';
    SELECT level_id INTO v_place_lv FROM AREA WHERE area_id = v_area;

    IF v_result = 1 AND v_name = 'Test Station' AND v_capacity = 8 AND v_area_id = v_area
       AND v_level = v_place_lv AND v_pos_x IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_robot_station: a new station is saved near its place');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: result ' || v_result || ', ' || v_name || ', '
                             || v_capacity || ' spots, area ' || v_area_id || ', level ' || v_level);
    END IF;
    ROLLBACK;
END;
/

-- the ID of a station that exists updates it (name, capacity and place) and keeps its robots
DECLARE
    v_area     NUMBER;
    v_result   NUMBER;
    v_robots   NUMBER;
    v_after    NUMBER;
    v_name     ROBOT_STATION.name%TYPE;
    v_capacity ROBOT_STATION.max_capacity%TYPE;
    v_area_id  ROBOT_STATION.area_id%TYPE;
BEGIN
    v_area := fn_import_place(1, 'test/1', 'Test Place', 'shop', 'electronics', 0, 41.18, -8.65);
    SELECT COUNT(*) INTO v_robots FROM ROBOT WHERE station_id = 'S002';
    v_result := fn_save_robot_station('S002', 'Entrada Sul Nova', 12, v_area);

    SELECT name, max_capacity, area_id INTO v_name, v_capacity, v_area_id FROM ROBOT_STATION WHERE station_id = 'S002';
    SELECT COUNT(*) INTO v_after FROM ROBOT WHERE station_id = 'S002';

    IF v_result = 0 AND v_name = 'Entrada Sul Nova' AND v_capacity = 12 AND v_area_id = v_area
       AND v_after = v_robots THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_robot_station: an existing ID updates the station');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: result ' || v_result || ', ' || v_name
                             || ', area ' || v_area_id || ', robots ' || v_robots || ' then ' || v_after);
    END IF;
    ROLLBACK;
END;
/

-- an ID out of the pattern of stations.csv gives -20004
DECLARE
    v_area   NUMBER;
    v_result NUMBER;
BEGIN
    v_area := fn_import_place(1, 'test/1', 'Test Place', 'shop', 'electronics', 0, 41.18, -8.65);
    v_result := fn_save_robot_station('ST07', 'Test Station', 8, v_area);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: the ID ST07 did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_save_robot_station: an ID out of the pattern gives -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a capacity that is odd or out of 6 to 12 gives -20004
DECLARE
    v_area   NUMBER;
    v_result NUMBER;
    v_errors NUMBER := 0;
BEGIN
    v_area := fn_import_place(1, 'test/1', 'Test Place', 'shop', 'electronics', 0, 41.18, -8.65);
    BEGIN
        v_result := fn_save_robot_station('S901', 'Test Station', 7, v_area);
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20004%' THEN
                v_errors := v_errors + 1;
            END IF;
    END;
    BEGIN
        v_result := fn_save_robot_station('S901', 'Test Station', 14, v_area);
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20004%' THEN
                v_errors := v_errors + 1;
            END IF;
    END;

    IF v_errors = 2 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_robot_station: capacities 7 and 14 give -20004');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: ' || v_errors || ' of 2 capacities refused');
    END IF;
    ROLLBACK;
END;
/

-- an elevator, toilets or a place that does not exist cannot have a station: -20003
DECLARE
    v_elevator NUMBER;
    v_toilets  NUMBER;
    v_result   NUMBER;
    v_errors   NUMBER := 0;
BEGIN
    v_elevator := fn_import_place(1, 'test/1', 'elevator 0', 'elevator', 'elevator', 0, 41.18, -8.65);
    v_toilets := fn_import_place(1, 'test/2', 'toilets 0', 'amenity', 'toilets', 0, 41.18, -8.65);
    BEGIN
        v_result := fn_save_robot_station('S901', 'Test Station', 8, v_elevator);
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20003%' THEN
                v_errors := v_errors + 1;
            END IF;
    END;
    BEGIN
        v_result := fn_save_robot_station('S901', 'Test Station', 8, v_toilets);
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20003%' THEN
                v_errors := v_errors + 1;
            END IF;
    END;
    BEGIN
        v_result := fn_save_robot_station('S901', 'Test Station', 8, 999999);
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20003%' THEN
                v_errors := v_errors + 1;
            END IF;
    END;

    IF v_errors = 3 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_robot_station: elevator, toilets and a missing place give -20003');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: ' || v_errors || ' of 3 places refused');
    END IF;
    ROLLBACK;
END;
/

-- the name of another station, whatever the case, gives -20009
DECLARE
    v_area   NUMBER;
    v_result NUMBER;
BEGIN
    v_area := fn_import_place(1, 'test/1', 'Test Place', 'shop', 'electronics', 0, 41.18, -8.65);
    v_result := fn_save_robot_station('S901', 'entrada NORTE', 8, v_area);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: the name of S001 did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20009%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_save_robot_station: the name of another station gives -20009');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a capacity smaller than the robots of the station gives -20010
DECLARE
    v_area   NUMBER;
    v_result NUMBER;
BEGIN
    v_area := fn_import_place(1, 'test/1', 'Test Place', 'shop', 'electronics', 0, 41.18, -8.65);
    v_result := fn_save_robot_station('S901', 'Test Station', 8, v_area);
    FOR i IN 1..7 LOOP
        INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
        VALUES ('R99' || LPAD(i, 2, '0'), 'Test robot', 80, 25, 0, 90, 'READY', 'S901');
    END LOOP;

    v_result := fn_save_robot_station('S901', 'Test Station', 6, v_area);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: 6 spots for 7 robots did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20010%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_save_robot_station: fewer spots than the robots of the station give -20010');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- fewer spots in all the stations than robots gives -20010
DECLARE
    v_area   NUMBER;
    v_result NUMBER;
    v_spots  NUMBER;
    v_robots NUMBER;
BEGIN
    v_area := fn_import_place(1, 'test/1', 'Test Place', 'shop', 'electronics', 0, 41.18, -8.65);
    v_result := fn_save_robot_station('S901', 'Test Station', 12, v_area);
    SELECT NVL(SUM(max_capacity), 0) INTO v_spots FROM ROBOT_STATION;
    SELECT COUNT(*) INTO v_robots FROM ROBOT;
    -- robots without a station until there are 2 spots left in the mall
    FOR i IN 1..(v_spots - v_robots - 2) LOOP
        INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
        VALUES ('R' || LPAD(9000 + i, 4, '0'), 'Test robot', 80, 25, 0, 90, 'READY', NULL);
    END LOOP;

    -- S901 from 12 to 6 spots: 6 spots fewer, only 2 were left
    v_result := fn_save_robot_station('S901', 'Test Station', 6, v_area);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: fewer spots than robots did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20010%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_save_robot_station: fewer spots in the mall than robots give -20010');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a missing value gives -20002
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_save_robot_station('S901', '   ', 8, 1);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: a missing name did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_save_robot_station: a missing name gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_save_robot_station: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- the stations are listed by ID, a new one with its place and level
DECLARE
    v_area      NUMBER;
    v_result    NUMBER;
    v_stations  SYS_REFCURSOR;
    v_id        ROBOT_STATION.station_id%TYPE;
    v_name      ROBOT_STATION.name%TYPE;
    v_capacity  ROBOT_STATION.max_capacity%TYPE;
    v_area_id   AREA.area_id%TYPE;
    v_place     AREA.name%TYPE;
    v_category  AREA_CATEGORY.name%TYPE;
    v_type      AREA_TYPE.name%TYPE;
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_longitude AREA.longitude%TYPE;
    v_latitude  AREA.latitude%TYPE;
    v_previous  ROBOT_STATION.station_id%TYPE := NULL;
    v_ordered   NUMBER := 1;
    v_found     NUMBER := 0;
BEGIN
    v_area := fn_import_place(1, 'test/1', 'Test Place', 'shop', 'electronics', 0.5, 41.18, -8.65);
    v_result := fn_save_robot_station('S901', 'Test Station', 8, v_area);

    v_stations := fn_get_robot_stations;
    LOOP
        FETCH v_stations INTO v_id, v_name, v_capacity, v_area_id, v_place, v_category, v_type,
                              v_level, v_longitude, v_latitude;
        EXIT WHEN v_stations%NOTFOUND;
        IF v_previous IS NOT NULL AND v_id < v_previous THEN
            v_ordered := 0;
        END IF;
        v_previous := v_id;
        IF v_id = 'S901' AND v_place = 'Test Place' AND v_category = 'shop' AND v_level = 0.5
           AND v_latitude = 41.18 AND v_longitude = -8.65 THEN
            v_found := 1;
        END IF;
    END LOOP;
    CLOSE v_stations;

    IF v_ordered = 1 AND v_found = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_robot_stations: stations by ID, with their place and level');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_robot_stations: ordered ' || v_ordered || ', S901 found ' || v_found);
    END IF;
    ROLLBACK;
END;
/

-- a station without a place (as in stations.csv) still has its level (forum 11/12: stations of a level)
DECLARE
    v_stations  SYS_REFCURSOR;
    v_id        ROBOT_STATION.station_id%TYPE;
    v_name      ROBOT_STATION.name%TYPE;
    v_capacity  ROBOT_STATION.max_capacity%TYPE;
    v_area_id   AREA.area_id%TYPE;
    v_place     AREA.name%TYPE;
    v_category  AREA_CATEGORY.name%TYPE;
    v_type      AREA_TYPE.name%TYPE;
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_longitude AREA.longitude%TYPE;
    v_latitude  AREA.latitude%TYPE;
    v_level_id  SHOPPING_LEVEL.level_id%TYPE;
    v_found     NUMBER := 0;
BEGIN
    SELECT MIN(level_id) INTO v_level_id
    FROM SHOPPING_LEVEL
    WHERE level_number = 1;
    INSERT INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y, area_id)
    VALUES ('S902', 'Test No Place', 8, v_level_id, NULL, NULL, NULL);

    v_stations := fn_get_robot_stations;
    LOOP
        FETCH v_stations INTO v_id, v_name, v_capacity, v_area_id, v_place, v_category, v_type,
                              v_level, v_longitude, v_latitude;
        EXIT WHEN v_stations%NOTFOUND;
        IF v_id = 'S902' AND v_area_id IS NULL AND v_place IS NULL AND v_level = 1 THEN
            v_found := 1;
        END IF;
    END LOOP;
    CLOSE v_stations;

    IF v_found = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_robot_stations: a station without a place keeps its level');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_robot_stations: S902 without a place, level not returned');
    END IF;
    ROLLBACK;
END;
/
