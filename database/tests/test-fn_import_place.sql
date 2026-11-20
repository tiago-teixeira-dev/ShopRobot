-- tests of fn_import_place (USLP07).

SET SERVEROUTPUT ON

-- a new shop: area with its point, level, type shop and category electronics, and a new active shop
DECLARE
    v_area_id  NUMBER;
    v_level    SHOPPING_LEVEL.level_number%TYPE;
    v_category AREA_CATEGORY.name%TYPE;
    v_type     AREA_TYPE.name%TYPE;
    v_lat      AREA.latitude%TYPE;
    v_lon      AREA.longitude%TYPE;
    v_shop     SHOP.name%TYPE;
    v_active   SHOP.active%TYPE;
    v_merchant SHOP.merchant_id%TYPE;
BEGIN
    v_area_id := fn_import_place(1, 'test/1', 'Test Shop', 'shop', 'electronics', 0, 41.1803, -8.6561);

    SELECT l.level_number, c.name, t.name, a.latitude, a.longitude, s.name, s.active, s.merchant_id
    INTO v_level, v_category, v_type, v_lat, v_lon, v_shop, v_active, v_merchant
    FROM AREA a
    JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
    JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
    JOIN AREA_CATEGORY c ON c.category_id = t.category_id
    JOIN SHOP s ON s.shop_id = a.shop_id
    WHERE a.area_id = v_area_id AND a.source_id = 'test/1';

    IF v_level = 0 AND v_category = 'shop' AND v_type = 'electronics' AND v_lat = 41.1803
       AND v_lon = -8.6561 AND v_shop = 'Test Shop' AND v_active = 1 AND v_merchant = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_place: a new shop is saved with its point and an active shop');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: level ' || v_level || ', ' || v_category || '/' || v_type
                             || ', point ' || v_lat || ' ' || v_lon || ', shop ' || v_shop
                             || ' active ' || v_active || ' merchant ' || v_merchant);
    END IF;
    ROLLBACK;
END;
/

-- two shops with the same name are two shops (USLP09, the two Worten)
DECLARE
    v_first  NUMBER;
    v_second NUMBER;
    v_shops  NUMBER;
BEGIN
    v_first := fn_import_place(1, 'test/1', 'Test Twin', 'shop', 'electronics', 0, 41.18, -8.65);
    v_second := fn_import_place(1, 'test/2', 'Test Twin', 'shop', 'electronics', 1, 41.18, -8.65);
    SELECT COUNT(DISTINCT a.shop_id) INTO v_shops
    FROM AREA a
    WHERE a.source_id IN ('test/1', 'test/2');

    IF v_first <> v_second AND v_shops = 2 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_place: two shops with the same name are two shops');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: areas ' || v_first || '/' || v_second || ', shops ' || v_shops);
    END IF;
    ROLLBACK;
END;
/

-- a craft and an amenity have no shop; the category craft is created
DECLARE
    v_craft   NUMBER;
    v_amenity NUMBER;
    v_shops   NUMBER;
    v_crafts  NUMBER;
BEGIN
    v_craft := fn_import_place(1, 'test/1', 'Test Clinic', 'craft', 'electronics_repair', 0, 41.18, -8.65);
    v_amenity := fn_import_place(1, 'test/2', 'Test Bank', 'amenity', 'bank', 0, 41.18, -8.65);
    SELECT COUNT(shop_id) INTO v_shops FROM AREA WHERE area_id IN (v_craft, v_amenity);
    SELECT COUNT(*) INTO v_crafts
    FROM AREA a
    JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
    JOIN AREA_CATEGORY c ON c.category_id = t.category_id
    WHERE a.area_id = v_craft AND c.name = 'craft' AND t.name = 'electronics_repair';

    IF v_shops = 0 AND v_crafts = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_place: a craft and an amenity have no shop');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: shops ' || v_shops || ', crafts ' || v_crafts);
    END IF;
    ROLLBACK;
END;
/

-- an elevator gets a new elevator of the location and no shop
DECLARE
    v_area_id  NUMBER;
    v_elevator AREA.elevator_id%TYPE;
    v_shop     AREA.shop_id%TYPE;
    v_count    NUMBER;
BEGIN
    v_area_id := fn_import_place(1, 'test/1', 'elevator -2', 'elevator', 'elevator', -2, 41.18, -8.65);
    SELECT elevator_id, shop_id INTO v_elevator, v_shop FROM AREA WHERE area_id = v_area_id;
    SELECT COUNT(*) INTO v_count
    FROM ELEVATOR
    WHERE elevator_id = v_elevator AND shopping_location_id = 1 AND name = 'elevator -2';

    IF v_elevator IS NOT NULL AND v_shop IS NULL AND v_count = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_place: an elevator gets a new elevator');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: elevator ' || v_elevator || ', shop ' || v_shop || ', rows ' || v_count);
    END IF;
    ROLLBACK;
END;
/

-- a decimal level such as 1.25 is valid and is created once
DECLARE
    v_first  NUMBER;
    v_second NUMBER;
    v_levels NUMBER;
BEGIN
    v_first := fn_import_place(1, 'test/1', 'Test Restaurant', 'amenity', 'restaurant', 1.25, 41.18, -8.65);
    v_second := fn_import_place(1, 'test/2', 'Test Cafe', 'amenity', 'cafe', 1.25, 41.18, -8.65);
    SELECT COUNT(*) INTO v_levels FROM SHOPPING_LEVEL WHERE location_id = 1 AND level_number = 1.25;

    IF v_first IS NOT NULL AND v_second IS NOT NULL AND v_levels = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_place: level 1.25 is created once');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: levels 1.25 found ' || v_levels);
    END IF;
    ROLLBACK;
END;
/

-- the same source id again updates the area and keeps its shop: the import can run again
DECLARE
    v_first  NUMBER;
    v_second NUMBER;
    v_areas  NUMBER;
    v_shops  NUMBER;
    v_lat    AREA.latitude%TYPE;
    v_level  SHOPPING_LEVEL.level_number%TYPE;
BEGIN
    v_first := fn_import_place(1, 'test/1', 'Test Shop', 'shop', 'clothes', 0, 41.18, -8.65);
    SELECT COUNT(*) INTO v_shops FROM SHOP;
    v_second := fn_import_place(1, 'test/1', 'Test Shop', 'shop', 'clothes', 1, 41.19, -8.65);
    SELECT COUNT(*) INTO v_areas FROM AREA WHERE source_id = 'test/1';
    SELECT COUNT(*) - v_shops INTO v_shops FROM SHOP;
    SELECT a.latitude, l.level_number INTO v_lat, v_level
    FROM AREA a JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
    WHERE a.area_id = v_first;

    IF v_first = v_second AND v_areas = 1 AND v_shops = 0 AND v_lat = 41.19 AND v_level = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_place: the same source id updates the area and keeps its shop');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: areas ' || v_first || '/' || v_second || ', rows ' || v_areas
                             || ', new shops ' || v_shops || ', point ' || v_lat || ', level ' || v_level);
    END IF;
    ROLLBACK;
END;
/

-- a place without a name gives -20002
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_import_place(1, 'test/1', '  ', 'shop', 'clothes', 0, 41.18, -8.65);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: a missing name did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_import_place: a missing name gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- an unknown type gives -20004
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_import_place(1, 'test/1', 'Test Wall', 'wall', 'wall', 0, 41.18, -8.65);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: an unknown type did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_import_place: an unknown type gives -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a latitude out of range gives -20004
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_import_place(1, 'test/1', 'Test Shop', 'shop', 'clothes', 0, 95, -8.65);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: a latitude of 95 did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_import_place: a latitude out of range gives -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_import_place: unexpected error ' || SQLERRM);
        END IF;
END;
/
