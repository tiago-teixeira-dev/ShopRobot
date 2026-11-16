-- tests of fn_find_shops_by_name.

SET SERVEROUTPUT ON

-- worten (lower case) returns shop 1 with level 0 and its identifier in the map
DECLARE
    v_shops        SYS_REFCURSOR;
    v_shop_id      SHOP.shop_id%TYPE;
    v_shop_name    SHOP.name%TYPE;
    v_level_number SHOPPING_LEVEL.level_number%TYPE;
    v_source_id    AREA.source_id%TYPE;
    v_count        NUMBER := 0;
    v_found        VARCHAR2(400) := NULL;
BEGIN
    v_shops := fn_find_shops_by_name('worten');
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_level_number, v_source_id;
        EXIT WHEN v_shops%NOTFOUND;
        v_count := v_count + 1;
        v_found := v_shop_id || ' ' || v_shop_name || ' ' || v_level_number || ' ' || v_source_id;
    END LOOP;
    CLOSE v_shops;

    IF v_count = 1 AND v_found = '1 Worten 0 way/1368168053' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_shops_by_name: worten returns ' || v_found);
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_shops_by_name: worten returns ' || v_count
                             || ' row(s), last ' || NVL(v_found, '(nothing)'));
    END IF;
END;
/

-- two shops with the same name (the two Worten of level 0) are both returned, ordered by identifier
DECLARE
    v_shops        SYS_REFCURSOR;
    v_shop_id      SHOP.shop_id%TYPE;
    v_shop_name    SHOP.name%TYPE;
    v_level_number SHOPPING_LEVEL.level_number%TYPE;
    v_source_id    AREA.source_id%TYPE;
    v_new_shop     SHOP.shop_id%TYPE;
    v_sources      VARCHAR2(400) := NULL;
BEGIN
    SELECT MAX(shop_id) + 1 INTO v_new_shop FROM SHOP;
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id)
    VALUES (v_new_shop, 'Worten', NULL, 1, 1);
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type)
    VALUES ((SELECT MAX(area_id) + 1 FROM AREA), 'Worten', 2, NULL, 1, v_new_shop, 'way/1368388223', 'Polygon');

    v_shops := fn_find_shops_by_name('Worten');
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_level_number, v_source_id;
        EXIT WHEN v_shops%NOTFOUND;
        IF v_sources IS NULL THEN
            v_sources := v_source_id;
        ELSE
            v_sources := v_sources || ',' || v_source_id;
        END IF;
    END LOOP;
    CLOSE v_shops;

    IF v_sources = 'way/1368168053,way/1368388223' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_shops_by_name: two Worten returned, ' || v_sources);
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_shops_by_name: two Worten returned ' || NVL(v_sources, '(nothing)'));
    END IF;
    ROLLBACK;
END;
/

-- the name is compared without the spaces around it: '  FNAC  ' returns shop 3
DECLARE
    v_shops        SYS_REFCURSOR;
    v_shop_id      SHOP.shop_id%TYPE;
    v_shop_name    SHOP.name%TYPE;
    v_level_number SHOPPING_LEVEL.level_number%TYPE;
    v_source_id    AREA.source_id%TYPE;
    v_ids          VARCHAR2(400) := NULL;
BEGIN
    v_shops := fn_find_shops_by_name('  FNAC  ');
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_level_number, v_source_id;
        EXIT WHEN v_shops%NOTFOUND;
        v_ids := v_ids || v_shop_id;
    END LOOP;
    CLOSE v_shops;

    IF v_ids = '3' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_shops_by_name: ''  FNAC  '' returns shop 3');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_shops_by_name: ''  FNAC  '' returns ' || NVL(v_ids, '(nothing)'));
    END IF;
END;
/

-- an unknown shop and an inactive shop return nothing
DECLARE
    v_shops        SYS_REFCURSOR;
    v_shop_id      SHOP.shop_id%TYPE;
    v_shop_name    SHOP.name%TYPE;
    v_level_number SHOPPING_LEVEL.level_number%TYPE;
    v_source_id    AREA.source_id%TYPE;
    v_count        NUMBER := 0;
BEGIN
    v_shops := fn_find_shops_by_name('Pingo Doce');
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_level_number, v_source_id;
        EXIT WHEN v_shops%NOTFOUND;
        v_count := v_count + 1;
    END LOOP;
    CLOSE v_shops;

    UPDATE SHOP SET active = 0 WHERE shop_id = 2;
    v_shops := fn_find_shops_by_name('Continente');
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_level_number, v_source_id;
        EXIT WHEN v_shops%NOTFOUND;
        v_count := v_count + 1;
    END LOOP;
    CLOSE v_shops;

    IF v_count = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_shops_by_name: unknown and inactive shops return nothing');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_shops_by_name: unknown and inactive shops return ' || v_count || ' row(s)');
    END IF;
    ROLLBACK;
END;
/

-- a blank name gives -20002
DECLARE
    v_shops SYS_REFCURSOR;
BEGIN
    v_shops := fn_find_shops_by_name('   ');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_find_shops_by_name: blank name did not give an error');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_find_shops_by_name: blank name gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_find_shops_by_name: unexpected error ' || SQLERRM);
        END IF;
END;
/
