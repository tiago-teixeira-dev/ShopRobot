-- tests of fn_get_elevators (USLP17).

SET SERVEROUTPUT ON

-- an elevator with points on its levels gives one row with the average point
DECLARE
    v_elevators SYS_REFCURSOR;
    v_name      ELEVATOR.name%TYPE;
    v_longitude AREA.longitude%TYPE;
    v_latitude  AREA.latitude%TYPE;
    v_rows      NUMBER := 0;
    v_ok        NUMBER := 0;
BEGIN
    UPDATE AREA SET longitude = -8.6557000, latitude = 41.1810000 WHERE area_id = 1;
    UPDATE AREA SET longitude = -8.6559000, latitude = 41.1812000 WHERE area_id = 2;

    v_elevators := fn_get_elevators();
    LOOP
        FETCH v_elevators INTO v_name, v_longitude, v_latitude;
        EXIT WHEN v_elevators%NOTFOUND;
        v_rows := v_rows + 1;
        IF v_name = 'NorteShopping Lift' AND v_longitude = -8.6558 AND v_latitude = 41.1811 THEN
            v_ok := 1;
        END IF;
    END LOOP;
    CLOSE v_elevators;

    IF v_rows = 1 AND v_ok = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_elevators: one row with the average point');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_elevators: ' || v_rows || ' row(s), data ok ' || v_ok);
    END IF;
    ROLLBACK;
END;
/

-- an elevator without any point is not returned
DECLARE
    v_elevators SYS_REFCURSOR;
    v_name      ELEVATOR.name%TYPE;
    v_longitude AREA.longitude%TYPE;
    v_latitude  AREA.latitude%TYPE;
    v_rows      NUMBER := 0;
BEGIN
    UPDATE AREA SET longitude = NULL, latitude = NULL WHERE elevator_id IS NOT NULL;

    v_elevators := fn_get_elevators();
    LOOP
        FETCH v_elevators INTO v_name, v_longitude, v_latitude;
        EXIT WHEN v_elevators%NOTFOUND;
        v_rows := v_rows + 1;
    END LOOP;
    CLOSE v_elevators;

    IF v_rows = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_elevators: elevator without a point is not returned');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_elevators: ' || v_rows || ' row(s), expected 0');
    END IF;
    ROLLBACK;
END;
/
