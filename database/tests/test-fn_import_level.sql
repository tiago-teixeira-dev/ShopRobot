-- tests of fn_import_level.

SET SERVEROUTPUT ON

-- a new level number: creates the level, with no name, and returns its id
DECLARE
v_level_id NUMBER;
    v_number   SHOPPING_LEVEL.level_number%TYPE;
    v_name     SHOPPING_LEVEL.name%TYPE;
BEGIN
    v_level_id := fn_import_level(1, 9);

SELECT level_number, name INTO v_number, v_name
FROM SHOPPING_LEVEL
WHERE level_id = v_level_id AND location_id = 1;

IF v_number = 9 AND v_name IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_level: new level created');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_level: wrong level created');
END IF;
ROLLBACK;
END;
/

-- an existing level is reused: same id, no new row
DECLARE
v_first  NUMBER;
    v_second NUMBER;
    v_levels NUMBER;
BEGIN
    v_first := fn_import_level(1, 9);
    v_second := fn_import_level(1, 9);

SELECT COUNT(*) INTO v_levels FROM SHOPPING_LEVEL WHERE location_id = 1 AND level_number = 9;

IF v_first = v_second AND v_levels = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_level: existing level reused');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_level: level created again');
END IF;
ROLLBACK;
END;
/

-- a missing level number gives the error -20002
DECLARE
v_level_id NUMBER;
BEGIN
    v_level_id := fn_import_level(1, NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_import_level: no error for a missing level number');
ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_import_level: missing level number gives -20002');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_import_level: unexpected error ' || SQLERRM);
END IF;
END;
/