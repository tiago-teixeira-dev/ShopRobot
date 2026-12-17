-- Returns the levels of the shopping, lowest first (USLP04).
CREATE OR REPLACE FUNCTION fn_get_levels
RETURN SYS_REFCURSOR
IS
    v_levels SYS_REFCURSOR;
BEGIN
    OPEN v_levels FOR
        SELECT level_number,
               name
        FROM SHOPPING_LEVEL
        ORDER BY level_number;

    RETURN v_levels;
END fn_get_levels;
/
