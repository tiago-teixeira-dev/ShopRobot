-- tests of fn_get_cart_shop_levels. Every block ends with ROLLBACK, so the database is left as it was.

SET SERVEROUTPUT ON

-- one row for each distinct shop: the lowest level of the areas of the shop, and null for a shop without area
DECLARE
    v_shops      SYS_REFCURSOR;
    v_shop_id    SHOP.shop_id%TYPE;
    v_shop_name  SHOP.name%TYPE;
    v_level      SHOPPING_LEVEL.level_number%TYPE;
    v_location   SHOPPING_LEVEL.location_id%TYPE;
    v_area_type  AREA.area_type_id%TYPE;
    v_rows       NUMBER := 0;
    v_ok         BOOLEAN := TRUE;
BEGIN
    SELECT MIN(shopping_location_id) INTO v_location FROM SHOPPING_LOCATION;
    SELECT MIN(area_type_id) INTO v_area_type FROM AREA_TYPE;

    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9002, 'Shop B', NULL, 1, 0);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9003, 'Shop C', NULL, 1, 0);
    INSERT INTO SHOPPING_LEVEL (level_id, level_number, name, location_id) VALUES (9001, 2, 'Test level 2', v_location);
    INSERT INTO SHOPPING_LEVEL (level_id, level_number, name, location_id) VALUES (9002, -1, 'Test level -1', v_location);
    -- Shop A has two areas on two levels: the lowest (-1) is its level
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type)
    VALUES (9001, 'Shop A upstairs', 9001, NULL, v_area_type, 9001, NULL, 'Polygon');
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type)
    VALUES (9002, 'Shop A downstairs', 9002, NULL, v_area_type, 9001, NULL, 'Polygon');
    -- Shop B has one area on level 2; Shop C has no area at all
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type)
    VALUES (9003, 'Shop B area', 9001, NULL, v_area_type, 9002, NULL, 'Polygon');

    -- two products of the same shop and one of each other shop: still one row per shop
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9002, 'Teclado', NULL, 10, 1.0, 8, 0, 1, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9003, 'Casaco', NULL, 10, 1.5, 12, 0, 1, 9002);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9004, 'Gelado', NULL, 10, 0.5, 2, 1, 1, 9003);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 2, 9001, 9001);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9002, 1, 9001, 9002);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9003, 1, 9001, 9003);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9004, 4, 9001, 9004);

    v_shops := fn_get_cart_shop_levels('C9999');
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_level;
        EXIT WHEN v_shops%NOTFOUND;
        v_rows := v_rows + 1;
        IF v_shop_id = 9001 THEN
            v_ok := v_ok AND v_shop_name = 'Shop A' AND v_level = -1;
        ELSIF v_shop_id = 9002 THEN
            v_ok := v_ok AND v_shop_name = 'Shop B' AND v_level = 2;
        ELSIF v_shop_id = 9003 THEN
            v_ok := v_ok AND v_shop_name = 'Shop C' AND v_level IS NULL;
        ELSE
            v_ok := FALSE;
        END IF;
    END LOOP;
    CLOSE v_shops;

    IF v_rows = 3 AND v_ok THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_shop_levels: 3 shops, the lowest level of Shop A (-1), 2 for Shop B, null for Shop C');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_shop_levels: ' || v_rows || ' rows, values ok: '
                             || CASE WHEN v_ok THEN 'yes' ELSE 'no' END);
    END IF;
    ROLLBACK;
END;
/

-- a customer with no cart or an empty cart gets no rows
DECLARE
    v_shops     SYS_REFCURSOR;
    v_shop_id   SHOP.shop_id%TYPE;
    v_shop_name SHOP.name%TYPE;
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_rows      NUMBER := 0;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');

    FOR c IN (SELECT 'C9999' AS id FROM DUAL UNION ALL SELECT 'C9000' FROM DUAL) LOOP
        v_shops := fn_get_cart_shop_levels(c.id);
        LOOP
            FETCH v_shops INTO v_shop_id, v_shop_name, v_level;
            EXIT WHEN v_shops%NOTFOUND;
            v_rows := v_rows + 1;
        END LOOP;
        CLOSE v_shops;
    END LOOP;

    IF v_rows = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_shop_levels: an empty cart and an unknown customer give no rows');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_shop_levels: ' || v_rows || ' rows');
    END IF;
    ROLLBACK;
END;
/

-- a missing customer gives -20002
DECLARE
    v_shops SYS_REFCURSOR;
BEGIN
    BEGIN
        v_shops := fn_get_cart_shop_levels(NULL);
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_shop_levels: no error for a missing customer');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN
                DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_shop_levels: a missing customer gives -20002');
            ELSE
                DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_shop_levels: ' || SQLERRM);
            END IF;
    END;
    ROLLBACK;
END;
/
