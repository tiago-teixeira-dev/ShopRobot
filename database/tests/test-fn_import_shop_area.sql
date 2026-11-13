-- tests of fn_import_shop_area.

SET SERVEROUTPUT ON

-- a new shop on an existing level: creates the shop (active, merchant 0) and its area on that level
DECLARE
    v_area_id   NUMBER;
    v_level     NUMBER;
    v_shop_name SHOP.name%TYPE;
    v_active    SHOP.active%TYPE;
    v_merchant  SHOP.merchant_id%TYPE;
    v_category  AREA_CATEGORY.name%TYPE;
BEGIN
    v_area_id := fn_import_shop_area(1, 'Test Shop', 'shop', 0);

    SELECT l.level_number, s.name, s.active, s.merchant_id, c.name
    INTO v_level, v_shop_name, v_active, v_merchant, v_category
    FROM AREA a
    JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
    JOIN SHOP s ON s.shop_id = a.shop_id
    JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
    JOIN AREA_CATEGORY c ON c.category_id = t.category_id
    WHERE a.area_id = v_area_id;

    IF v_level = 0 AND v_shop_name = 'Test Shop' AND v_active = 1
       AND v_merchant = 0 AND v_category = 'shop' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_shop_area: new shop and area created on level 0');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_shop_area: wrong area, shop or level');
    END IF;
    ROLLBACK;
END;
/

-- an existing shop, type and level are reused, only a new area is created
DECLARE
    v_area_id     NUMBER;
    v_shops_before  NUMBER;
    v_shops_after   NUMBER;
    v_types_before  NUMBER;
    v_types_after   NUMBER;
    v_levels_before NUMBER;
    v_levels_after  NUMBER;
    v_areas_before  NUMBER;
    v_areas_after   NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_shops_before FROM SHOP;
    SELECT COUNT(*) INTO v_types_before FROM AREA_TYPE;
    SELECT COUNT(*) INTO v_levels_before FROM SHOPPING_LEVEL;
    SELECT COUNT(*) INTO v_areas_before FROM AREA;

    v_area_id := fn_import_shop_area(1, 'Worten', 'shop', 0);

    SELECT COUNT(*) INTO v_shops_after FROM SHOP;
    SELECT COUNT(*) INTO v_types_after FROM AREA_TYPE;
    SELECT COUNT(*) INTO v_levels_after FROM SHOPPING_LEVEL;
    SELECT COUNT(*) INTO v_areas_after FROM AREA;

    IF v_shops_after = v_shops_before AND v_types_after = v_types_before
       AND v_levels_after = v_levels_before AND v_areas_after = v_areas_before + 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_shop_area: existing shop, type and level reused');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_shop_area: shop, type or level created again');
    END IF;
    ROLLBACK;
END;
/

-- a new level number and a new shop type are created
DECLARE
    v_area_id NUMBER;
    v_levels  NUMBER;
    v_types   NUMBER;
BEGIN
    v_area_id := fn_import_shop_area(1, 'Test Shop', 'test-type', 2);

    SELECT COUNT(*) INTO v_levels FROM SHOPPING_LEVEL WHERE location_id = 1 AND level_number = 2;
    SELECT COUNT(*) INTO v_types FROM AREA_TYPE WHERE name = 'test-type';

    IF v_levels = 1 AND v_types = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_import_shop_area: new level and new shop type created');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_import_shop_area: level ' || v_levels || ', type ' || v_types);
    END IF;
    ROLLBACK;
END;
/

-- a blank shop name gives the error -20002
DECLARE
    v_area_id NUMBER;
BEGIN
    v_area_id := fn_import_shop_area(1, ' ', 'shop', 0);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_import_shop_area: no error for a blank shop name');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_import_shop_area: blank shop name gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_import_shop_area: unexpected error ' || SQLERRM);
        END IF;
END;
/
