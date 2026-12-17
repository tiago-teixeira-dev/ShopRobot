-- Saves the area of one imported shop, creating its level, type and shop if missing (USLP06).
CREATE OR REPLACE FUNCTION fn_import_shop_area(p_location_id  IN SHOPPING_LEVEL.location_id%TYPE,
                                               p_shop_name    IN SHOP.name%TYPE,
                                               p_shop_type    IN AREA_TYPE.name%TYPE,
                                               p_level_number IN SHOPPING_LEVEL.level_number%TYPE)
RETURN AREA.area_id%TYPE
IS
    v_level_id    SHOPPING_LEVEL.level_id%TYPE;
    v_category_id AREA_CATEGORY.category_id%TYPE;
    v_type_id     AREA_TYPE.area_type_id%TYPE;
    v_shop_id     SHOP.shop_id%TYPE;
    v_area_id     AREA.area_id%TYPE;
BEGIN
    IF p_location_id IS NULL OR p_level_number IS NULL
       OR TRIM(p_shop_name) IS NULL OR TRIM(p_shop_type) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The location, the shop name, the shop type and the level number are required.');
    END IF;

    LOCK TABLE SHOPPING_LEVEL IN EXCLUSIVE MODE;
    LOCK TABLE AREA_CATEGORY IN EXCLUSIVE MODE;
    LOCK TABLE AREA_TYPE IN EXCLUSIVE MODE;
    LOCK TABLE SHOP IN EXCLUSIVE MODE;
    LOCK TABLE AREA IN EXCLUSIVE MODE;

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

    SELECT MIN(category_id) INTO v_category_id
    FROM AREA_CATEGORY
    WHERE name = 'shop';
    IF v_category_id IS NULL THEN
        SELECT NVL(MAX(category_id), 0) + 1 INTO v_category_id
        FROM AREA_CATEGORY;

        INSERT INTO AREA_CATEGORY (category_id, name)
        VALUES (v_category_id, 'shop');
    END IF;

    SELECT MIN(area_type_id) INTO v_type_id
    FROM AREA_TYPE
    WHERE name = p_shop_type
      AND category_id = v_category_id;
    IF v_type_id IS NULL THEN
        SELECT NVL(MAX(area_type_id), 0) + 1 INTO v_type_id
        FROM AREA_TYPE;

        INSERT INTO AREA_TYPE (area_type_id, name, category_id)
        VALUES (v_type_id, p_shop_type, v_category_id);
    END IF;

    SELECT MIN(shop_id) INTO v_shop_id
    FROM SHOP
    WHERE name = p_shop_name;
    IF v_shop_id IS NULL THEN
        SELECT NVL(MAX(shop_id), 0) + 1 INTO v_shop_id
        FROM SHOP;

        INSERT INTO SHOP (shop_id, name, description, active, merchant_id)
        VALUES (v_shop_id, p_shop_name, NULL, 1, 0);
    END IF;

    SELECT NVL(MAX(area_id), 0) + 1 INTO v_area_id
    FROM AREA;

    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id)
    VALUES (v_area_id, p_shop_name, v_level_id, NULL, v_type_id, v_shop_id);

    RETURN v_area_id;
END fn_import_shop_area;
/
