-- tests of fn_get_order_lines (USLP17).

SET SERVEROUTPUT ON

-- the line of O00069 has the product, its weight, volume, stock and the shop with its level
DECLARE
    v_lines          SYS_REFCURSOR;
    v_order_item_id  ORDER_ITEM.order_item_id%TYPE;
    v_product_id     PRODUCT.product_id%TYPE;
    v_product_name   PRODUCT.name%TYPE;
    v_quantity       ORDER_ITEM.quantity%TYPE;
    v_weight         PRODUCT.weight%TYPE;
    v_volume         PRODUCT.volume%TYPE;
    v_refrigerated   PRODUCT.refrigerated%TYPE;
    v_stock          PRODUCT.stock%TYPE;
    v_shop_name      SHOP.name%TYPE;
    v_shop_level     SHOPPING_LEVEL.level_number%TYPE;
    v_shop_longitude AREA.longitude%TYPE;
    v_shop_latitude  AREA.latitude%TYPE;
    v_rows           NUMBER := 0;
    v_ok             NUMBER := 0;
BEGIN
    v_lines := fn_get_order_lines('O00069');
    LOOP
        FETCH v_lines INTO v_order_item_id, v_product_id, v_product_name, v_quantity, v_weight, v_volume,
            v_refrigerated, v_stock, v_shop_name, v_shop_level, v_shop_longitude, v_shop_latitude;
        EXIT WHEN v_lines%NOTFOUND;
        v_rows := v_rows + 1;
        IF v_order_item_id = 1 AND v_product_id = 1 AND v_product_name = 'Televisor 55'
            AND v_quantity = 1 AND v_weight = 18 AND v_volume = 145 AND v_refrigerated = 0
            AND v_stock = 0 AND v_shop_name = 'Worten' AND v_shop_level = 0 THEN
            v_ok := 1;
        END IF;
    END LOOP;
    CLOSE v_lines;

    IF v_rows = 1 AND v_ok = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_order_lines: line of O00069 with product, stock and shop');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_order_lines: ' || v_rows || ' row(s), data ok ' || v_ok);
    END IF;
END;
/

-- an order with two products gives two lines
DECLARE
    v_lines          SYS_REFCURSOR;
    v_order_item_id  ORDER_ITEM.order_item_id%TYPE;
    v_product_id     PRODUCT.product_id%TYPE;
    v_product_name   PRODUCT.name%TYPE;
    v_quantity       ORDER_ITEM.quantity%TYPE;
    v_weight         PRODUCT.weight%TYPE;
    v_volume         PRODUCT.volume%TYPE;
    v_refrigerated   PRODUCT.refrigerated%TYPE;
    v_stock          PRODUCT.stock%TYPE;
    v_shop_name      SHOP.name%TYPE;
    v_shop_level     SHOPPING_LEVEL.level_number%TYPE;
    v_shop_longitude AREA.longitude%TYPE;
    v_shop_latitude  AREA.latitude%TYPE;
    v_rows           NUMBER := 0;
BEGIN
    INSERT INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id)
    VALUES (99, 2, 0, NULL, 'O00069', 4);

    v_lines := fn_get_order_lines('O00069');
    LOOP
        FETCH v_lines INTO v_order_item_id, v_product_id, v_product_name, v_quantity, v_weight, v_volume,
            v_refrigerated, v_stock, v_shop_name, v_shop_level, v_shop_longitude, v_shop_latitude;
        EXIT WHEN v_lines%NOTFOUND;
        v_rows := v_rows + 1;
    END LOOP;
    CLOSE v_lines;

    IF v_rows = 2 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_order_lines: two products give two lines');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_order_lines: ' || v_rows || ' row(s), expected 2');
    END IF;
    ROLLBACK;
END;
/

-- an unknown order raises -20003
DECLARE
    v_lines SYS_REFCURSOR;
BEGIN
    v_lines := fn_get_order_lines('OXXXX');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_get_order_lines: no error for an unknown order');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20003%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_get_order_lines: unknown order raises -20003');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_get_order_lines: ' || SQLERRM);
        END IF;
END;
/

-- a missing order id raises -20002
DECLARE
    v_lines SYS_REFCURSOR;
BEGIN
    v_lines := fn_get_order_lines(NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_get_order_lines: no error for a missing order id');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_get_order_lines: missing order id raises -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_get_order_lines: ' || SQLERRM);
        END IF;
END;
/
