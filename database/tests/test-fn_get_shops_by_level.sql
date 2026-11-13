-- tests of fn_get_shops_by_level.

SET SERVEROUTPUT ON

-- level 0 returns Continente, FNAC and Worten, ordered by name
DECLARE
    v_shops        SYS_REFCURSOR;
    v_shop_id      SHOP.shop_id%TYPE;
    v_shop_name    SHOP.name%TYPE;
    v_description  SHOP.description%TYPE;
    v_active       SHOP.active%TYPE;
    v_area_id      AREA.area_id%TYPE;
    v_area_name    AREA.name%TYPE;
    v_level_number SHOPPING_LEVEL.level_number%TYPE;
    v_level_name   SHOPPING_LEVEL.name%TYPE;
    v_names        VARCHAR2(400) := NULL;
BEGIN
    v_shops := fn_get_shops_by_level(0);
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_description, v_active,
                           v_area_id, v_area_name, v_level_number, v_level_name;
        EXIT WHEN v_shops%NOTFOUND;
        IF v_names IS NULL THEN
            v_names := v_shop_name;
        ELSE
            v_names := v_names || ',' || v_shop_name;
        END IF;
    END LOOP;
    CLOSE v_shops;

    IF v_names = 'Continente,FNAC,Worten' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_shops_by_level: level 0 returns ' || v_names);
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_shops_by_level: level 0 returns ' || NVL(v_names, '(nothing)'));
    END IF;
END;
/

-- a level with no shops and an unknown level return nothing
DECLARE
    v_shops        SYS_REFCURSOR;
    v_shop_id      SHOP.shop_id%TYPE;
    v_shop_name    SHOP.name%TYPE;
    v_description  SHOP.description%TYPE;
    v_active       SHOP.active%TYPE;
    v_area_id      AREA.area_id%TYPE;
    v_area_name    AREA.name%TYPE;
    v_level_number SHOPPING_LEVEL.level_number%TYPE;
    v_level_name   SHOPPING_LEVEL.name%TYPE;
    v_count        NUMBER := 0;
BEGIN
    v_shops := fn_get_shops_by_level(-2);
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_description, v_active,
                           v_area_id, v_area_name, v_level_number, v_level_name;
        EXIT WHEN v_shops%NOTFOUND;
        v_count := v_count + 1;
    END LOOP;
    CLOSE v_shops;

    v_shops := fn_get_shops_by_level(99);
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_description, v_active,
                           v_area_id, v_area_name, v_level_number, v_level_name;
        EXIT WHEN v_shops%NOTFOUND;
        v_count := v_count + 1;
    END LOOP;
    CLOSE v_shops;

    IF v_count = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_shops_by_level: no shops on level -2 and on an unknown level');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_shops_by_level: ' || v_count || ' rows where none were expected');
    END IF;
END;
/

-- an inactive shop is not returned
DECLARE
    v_shops        SYS_REFCURSOR;
    v_shop_id      SHOP.shop_id%TYPE;
    v_shop_name    SHOP.name%TYPE;
    v_description  SHOP.description%TYPE;
    v_active       SHOP.active%TYPE;
    v_area_id      AREA.area_id%TYPE;
    v_area_name    AREA.name%TYPE;
    v_level_number SHOPPING_LEVEL.level_number%TYPE;
    v_level_name   SHOPPING_LEVEL.name%TYPE;
    v_found        BOOLEAN := FALSE;
BEGIN
    UPDATE SHOP SET active = 0 WHERE name = 'FNAC';

    v_shops := fn_get_shops_by_level(0);
    LOOP
        FETCH v_shops INTO v_shop_id, v_shop_name, v_description, v_active,
                           v_area_id, v_area_name, v_level_number, v_level_name;
        EXIT WHEN v_shops%NOTFOUND;
        IF v_shop_name = 'FNAC' THEN
            v_found := TRUE;
        END IF;
    END LOOP;
    CLOSE v_shops;

    IF NOT v_found THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_shops_by_level: inactive shop not returned');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_shops_by_level: inactive shop returned');
    END IF;
    ROLLBACK;
END;
/

-- a null level gives error
DECLARE
    v_shops SYS_REFCURSOR;
BEGIN
    v_shops := fn_get_shops_by_level(NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_get_shops_by_level: no error for a null level');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_get_shops_by_level: null level gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_get_shops_by_level: unexpected error ' || SQLERRM);
        END IF;
END;
/
