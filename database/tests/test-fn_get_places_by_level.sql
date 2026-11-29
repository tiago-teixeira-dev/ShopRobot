-- tests of fn_get_places_by_level (USLP13).

SET SERVEROUTPUT ON

-- level 0 has places and none of them is an elevator, toilets or the food court
DECLARE
v_places    SYS_REFCURSOR;
    v_area_id   AREA.area_id%TYPE;
    v_name      AREA.name%TYPE;
    v_category  AREA_CATEGORY.name%TYPE;
    v_type      AREA_TYPE.name%TYPE;
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_longitude AREA.longitude%TYPE;
    v_latitude  AREA.latitude%TYPE;
    v_count     NUMBER := 0;
    v_excluded  NUMBER := 0;
BEGIN
    v_places := fn_get_places_by_level(0);
    LOOP
FETCH v_places INTO v_area_id, v_name, v_category, v_type, v_level, v_longitude, v_latitude;
        EXIT WHEN v_places%NOTFOUND;
        v_count := v_count + 1;
        IF v_category = 'elevator' OR v_type IN ('toilets', 'food_court') THEN
            v_excluded := v_excluded + 1;
END IF;
END LOOP;
CLOSE v_places;

IF v_count > 0 AND v_excluded = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_places_by_level: ' || v_count || ' places on level 0, none excluded');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_places_by_level: ' || v_count || ' places, ' || v_excluded || ' excluded found');
END IF;
END;
/

-- every place has a point and is on the level asked
DECLARE
v_places    SYS_REFCURSOR;
    v_area_id   AREA.area_id%TYPE;
    v_name      AREA.name%TYPE;
    v_category  AREA_CATEGORY.name%TYPE;
    v_type      AREA_TYPE.name%TYPE;
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_longitude AREA.longitude%TYPE;
    v_latitude  AREA.latitude%TYPE;
    v_wrong     NUMBER := 0;
BEGIN
    v_places := fn_get_places_by_level(0);
    LOOP
FETCH v_places INTO v_area_id, v_name, v_category, v_type, v_level, v_longitude, v_latitude;
        EXIT WHEN v_places%NOTFOUND;
        IF v_longitude IS NULL OR v_latitude IS NULL OR v_level <> 0 THEN
            v_wrong := v_wrong + 1;
END IF;
END LOOP;
CLOSE v_places;

IF v_wrong = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_places_by_level: every place has a point and is on level 0');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_places_by_level: ' || v_wrong || ' places without point or on another level');
END IF;
END;
/

-- the places are ordered by name
DECLARE
v_places    SYS_REFCURSOR;
    v_area_id   AREA.area_id%TYPE;
    v_name      AREA.name%TYPE;
    v_category  AREA_CATEGORY.name%TYPE;
    v_type      AREA_TYPE.name%TYPE;
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_longitude AREA.longitude%TYPE;
    v_latitude  AREA.latitude%TYPE;
    v_previous  AREA.name%TYPE := NULL;
    v_ordered   BOOLEAN := TRUE;
BEGIN
    v_places := fn_get_places_by_level(0);
    LOOP
FETCH v_places INTO v_area_id, v_name, v_category, v_type, v_level, v_longitude, v_latitude;
        EXIT WHEN v_places%NOTFOUND;
        IF v_previous IS NOT NULL AND v_name < v_previous THEN
            v_ordered := FALSE;
END IF;
        v_previous := v_name;
END LOOP;
CLOSE v_places;

IF v_ordered THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_places_by_level: ordered by name');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_places_by_level: not ordered by name');
END IF;
END;
/

-- a new fast food place with a point is listed; the same place without a point is not
DECLARE
v_places    SYS_REFCURSOR;
    v_area_id   AREA.area_id%TYPE;
    v_name      AREA.name%TYPE;
    v_category  AREA_CATEGORY.name%TYPE;
    v_type      AREA_TYPE.name%TYPE;
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_longitude AREA.longitude%TYPE;
    v_latitude  AREA.latitude%TYPE;
    v_level_id  SHOPPING_LEVEL.level_id%TYPE;
    v_type_id   AREA_TYPE.area_type_id%TYPE;
    v_with      BOOLEAN := FALSE;
    v_without   BOOLEAN := FALSE;
BEGIN
SELECT MIN(level_id) INTO v_level_id FROM SHOPPING_LEVEL WHERE level_number = 0;
SELECT MIN(area_type_id) INTO v_type_id FROM AREA_TYPE WHERE name = 'fast_food';

INSERT INTO AREA (area_id, name, level_id, area_type_id, latitude, longitude)
VALUES ((SELECT MAX(area_id) + 1 FROM AREA), 'Test place with point', v_level_id, v_type_id,
        41.1810000, -8.6550000);
INSERT INTO AREA (area_id, name, level_id, area_type_id, latitude, longitude)
VALUES ((SELECT MAX(area_id) + 1 FROM AREA), 'Test place without point', v_level_id, v_type_id,
        NULL, NULL);

v_places := fn_get_places_by_level(0);
    LOOP
FETCH v_places INTO v_area_id, v_name, v_category, v_type, v_level, v_longitude, v_latitude;
        EXIT WHEN v_places%NOTFOUND;
        IF v_name = 'Test place with point' THEN
            v_with := TRUE;
END IF;
        IF v_name = 'Test place without point' THEN
            v_without := TRUE;
END IF;
END LOOP;
CLOSE v_places;

IF v_with AND NOT v_without THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_places_by_level: place with point listed, without point left out');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_places_by_level: with point listed = '
                             || CASE WHEN v_with THEN 'yes' ELSE 'no' END
                             || ', without point listed = '
                             || CASE WHEN v_without THEN 'yes' ELSE 'no' END);
END IF;
ROLLBACK;
END;
/

-- a missing level raises -20002
DECLARE
v_places SYS_REFCURSOR;
BEGIN
    v_places := fn_get_places_by_level(NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_get_places_by_level: no error for a missing level');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_get_places_by_level: missing level raises -20002');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_get_places_by_level: ' || SQLERRM);
END IF;
END;
/
