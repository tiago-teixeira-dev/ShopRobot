-- Saves one shop, craft, amenity or elevator of the map file, used by JdbcMallPlaceDao.savePlace (USLP07).
-- p_type is shop, craft, amenity or elevator (saved as the AREA_CATEGORY) and p_category is the value
-- of the file, for example electronics or bank (saved as the AREA_TYPE of that category).
-- Finds or creates the level, the category and the type. The place is found by its source id:
--   * new place: creates the area with its point; a shop gets a new active shop (merchant 0), so two
--     shops with the same name are two shops; an elevator gets a new elevator;
--   * place already imported: updates the name, level, type and point of its area and keeps its shop
--     (with its name and products) or elevator, so the import can run again.
-- Returns the id of the area. -20002 missing value, -20004 unknown type or point out of range. No COMMIT.
CREATE OR REPLACE FUNCTION fn_import_place(p_location_id  IN NUMBER,
                                           p_source_id    IN VARCHAR2,
                                           p_name         IN VARCHAR2,
                                           p_type         IN VARCHAR2,
                                           p_category     IN VARCHAR2,
                                           p_level_number IN NUMBER,
                                           p_latitude     IN NUMBER,
                                           p_longitude    IN NUMBER)
RETURN NUMBER
IS
    v_level_id    SHOPPING_LEVEL.level_id%TYPE;
    v_category_id AREA_CATEGORY.category_id%TYPE;
    v_type_id     AREA_TYPE.area_type_id%TYPE;
    v_area_id     AREA.area_id%TYPE;
    v_shop_id     AREA.shop_id%TYPE;
    v_elevator_id AREA.elevator_id%TYPE;
BEGIN
    IF p_location_id IS NULL OR TRIM(p_source_id) IS NULL OR TRIM(p_name) IS NULL
       OR TRIM(p_type) IS NULL OR TRIM(p_category) IS NULL OR p_level_number IS NULL
       OR p_latitude IS NULL OR p_longitude IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The location, source id, name, type, category, level and point are required.');
    END IF;
    IF p_type NOT IN ('shop', 'craft', 'amenity', 'elevator') THEN
        RAISE_APPLICATION_ERROR(-20004, 'The type must be shop, craft, amenity or elevator: ' || p_type);
    END IF;
    IF p_latitude NOT BETWEEN -90 AND 90 OR p_longitude NOT BETWEEN -180 AND 180 THEN
        RAISE_APPLICATION_ERROR(-20004, 'The latitude must be between -90 and 90 and the longitude between -180 and 180.');
    END IF;

    -- the level
    SELECT MIN(level_id) INTO v_level_id
    FROM SHOPPING_LEVEL
    WHERE location_id = p_location_id AND level_number = p_level_number;
    IF v_level_id IS NULL THEN
        SELECT NVL(MAX(level_id), 0) + 1 INTO v_level_id FROM SHOPPING_LEVEL;
        INSERT INTO SHOPPING_LEVEL (level_id, level_number, name, location_id)
        VALUES (v_level_id, p_level_number, NULL, p_location_id);
    END IF;

    -- the type of the statement (shop, craft, amenity, elevator) is the area category
    SELECT MIN(category_id) INTO v_category_id
    FROM AREA_CATEGORY
    WHERE name = p_type;
    IF v_category_id IS NULL THEN
        SELECT NVL(MAX(category_id), 0) + 1 INTO v_category_id FROM AREA_CATEGORY;
        INSERT INTO AREA_CATEGORY (category_id, name) VALUES (v_category_id, p_type);
    END IF;

    -- the category of the statement (electronics, bank...) is the area type of that category
    SELECT MIN(area_type_id) INTO v_type_id
    FROM AREA_TYPE
    WHERE name = p_category AND category_id = v_category_id;
    IF v_type_id IS NULL THEN
        SELECT NVL(MAX(area_type_id), 0) + 1 INTO v_type_id FROM AREA_TYPE;
        INSERT INTO AREA_TYPE (area_type_id, name, category_id)
        VALUES (v_type_id, p_category, v_category_id);
    END IF;

    -- a place already imported (same source id) is updated
    SELECT MIN(area_id) INTO v_area_id
    FROM AREA
    WHERE source_id = TRIM(p_source_id);
    IF v_area_id IS NOT NULL THEN
        UPDATE AREA
        SET name = p_name, level_id = v_level_id, area_type_id = v_type_id,
            latitude = p_latitude, longitude = p_longitude
        WHERE area_id = v_area_id;
        RETURN v_area_id;
    END IF;

    -- a new shop is always a new shop, active so it can sell products (forum 13/11)
    IF p_type = 'shop' THEN
        SELECT NVL(MAX(shop_id), 0) + 1 INTO v_shop_id FROM SHOP;
        INSERT INTO SHOP (shop_id, name, description, active, merchant_id)
        VALUES (v_shop_id, SUBSTR(p_name, 1, 100), NULL, 1, 0);
    END IF;

    IF p_type = 'elevator' THEN
        SELECT NVL(MAX(elevator_id), 0) + 1 INTO v_elevator_id FROM ELEVATOR;
        INSERT INTO ELEVATOR (elevator_id, name, shopping_location_id)
        VALUES (v_elevator_id, SUBSTR(p_name, 1, 50), p_location_id);
    END IF;

    SELECT NVL(MAX(area_id), 0) + 1 INTO v_area_id FROM AREA;
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id,
                      geometry_type, latitude, longitude)
    VALUES (v_area_id, p_name, v_level_id, v_elevator_id, v_type_id, v_shop_id, TRIM(p_source_id),
            NULL, p_latitude, p_longitude);

    RETURN v_area_id;
END fn_import_place;
/
