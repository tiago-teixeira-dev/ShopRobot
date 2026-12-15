-- Saves one level of the shopping location, used by JdbcShoppingImportDao.saveLevel (USLP06).
-- Finds the level by location and number, or creates it with no name. Returns its id.
-- -20002 location or level number missing. No COMMIT.
CREATE OR REPLACE FUNCTION fn_import_level(p_location_id  IN SHOPPING_LEVEL.location_id%TYPE,
                                           p_level_number IN SHOPPING_LEVEL.level_number%TYPE)
RETURN NUMBER
IS
    v_level_id SHOPPING_LEVEL.level_id%TYPE;
BEGIN
    IF p_location_id IS NULL OR p_level_number IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The location and the level number are required.');
    END IF;

    -- Lock first, so two imports at the same time cannot create the same level or get the same id
    LOCK TABLE SHOPPING_LEVEL IN EXCLUSIVE MODE;

    SELECT MIN(level_id) INTO v_level_id
    FROM SHOPPING_LEVEL
    WHERE location_id = p_location_id
      AND level_number = p_level_number;

    IF v_level_id IS NULL THEN
        SELECT NVL(MAX(level_id), 0) + 1 INTO v_level_id
        FROM SHOPPING_LEVEL;

        INSERT INTO SHOPPING_LEVEL (level_id, level_number, name, location_id)
        VALUES (v_level_id, p_level_number, NULL, p_location_id);
    END IF;

    RETURN v_level_id;
END fn_import_level;
/
