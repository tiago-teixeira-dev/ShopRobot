-- tests of fn_get_levels.

SET SERVEROUTPUT ON

-- returns the three levels of the base data, ordered by level number
DECLARE
    v_levels       SYS_REFCURSOR;
    v_level_number SHOPPING_LEVEL.level_number%TYPE;
    v_name         SHOPPING_LEVEL.name%TYPE;
    v_count        NUMBER := 0;
    v_previous     NUMBER := NULL;
    v_ordered      BOOLEAN := TRUE;
BEGIN
    v_levels := fn_get_levels;
    LOOP
        FETCH v_levels INTO v_level_number, v_name;
        EXIT WHEN v_levels%NOTFOUND;
        v_count := v_count + 1;
        IF v_previous IS NOT NULL AND v_level_number < v_previous THEN
            v_ordered := FALSE;
        END IF;
        v_previous := v_level_number;
    END LOOP;
    CLOSE v_levels;

    IF v_count = 3 AND v_ordered THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_levels: 3 levels, ordered by level number');
    ELSE
        IF v_ordered THEN
            DBMS_OUTPUT.PUT_LINE('FAIL fn_get_levels: ' || v_count || ' levels, ordered = yes');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_get_levels: ' || v_count || ' levels, ordered = no');
        END IF;
    END IF;
END;
/

-- new level appears in the result
DECLARE
    v_levels       SYS_REFCURSOR;
    v_level_number SHOPPING_LEVEL.level_number%TYPE;
    v_name         SHOPPING_LEVEL.name%TYPE;
    v_found        BOOLEAN := FALSE;
BEGIN
    INSERT INTO SHOPPING_LEVEL (level_id, level_number, name, location_id)
    VALUES ((SELECT MAX(level_id) + 1 FROM SHOPPING_LEVEL), 2, 'Test level', 1);

    v_levels := fn_get_levels;
    LOOP
        FETCH v_levels INTO v_level_number, v_name;
        EXIT WHEN v_levels%NOTFOUND;
        IF v_level_number = 2 AND v_name = 'Test level' THEN
            v_found := TRUE;
        END IF;
    END LOOP;
    CLOSE v_levels;

    IF v_found THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_levels: a new level is returned');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_levels: the new level is missing');
    END IF;
    ROLLBACK;
END;
/
