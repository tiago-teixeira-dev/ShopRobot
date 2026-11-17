-- tests of fn_get_browse_shops.

SET SERVEROUTPUT ON

DECLARE
    v_shops    SYS_REFCURSOR;
    v_id       SHOP.shop_id%TYPE;
    v_name     SHOP.name%TYPE;
    v_level    SHOPPING_LEVEL.level_number%TYPE;
    v_source   AREA.source_id%TYPE;
    v_active   NUMBER := 0;
    v_inactive NUMBER := 0;
BEGIN
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9002, 'Closed Shop', NULL, 0, 0);

    v_shops := fn_get_browse_shops;
    LOOP
        FETCH v_shops INTO v_id, v_name, v_level, v_source;
        EXIT WHEN v_shops%NOTFOUND;
        IF v_id = 9001 THEN
            v_active := v_active + 1;
        END IF;
        IF v_id = 9002 THEN
            v_inactive := v_inactive + 1;
        END IF;
    END LOOP;
    CLOSE v_shops;

    IF v_active = 1 AND v_inactive = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_browse_shops: the active shop is listed, the inactive one is not');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_browse_shops: active ' || v_active || ', inactive ' || v_inactive);
    END IF;
    ROLLBACK;
END;
/
