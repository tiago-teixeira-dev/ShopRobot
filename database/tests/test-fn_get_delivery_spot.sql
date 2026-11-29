-- tests of fn_get_delivery_spot (USLP13).

SET SERVEROUTPUT ON

-- a customer without a spot gets no row
DECLARE
v_spot        SYS_REFCURSOR;
    v_customer_id CUSTOMER.customer_id%TYPE;
    v_area_id     AREA.area_id%TYPE;
    v_name        AREA.name%TYPE;
    v_level       SHOPPING_LEVEL.level_number%TYPE;
    v_longitude   AREA.longitude%TYPE;
    v_latitude    AREA.latitude%TYPE;
    v_count       NUMBER := 0;
BEGIN
SELECT MIN(customer_id) INTO v_customer_id FROM CUSTOMER;
UPDATE CUSTOMER SET delivery_area_id = NULL WHERE customer_id = v_customer_id;

v_spot := fn_get_delivery_spot(v_customer_id);
    LOOP
FETCH v_spot INTO v_area_id, v_name, v_level, v_longitude, v_latitude;
        EXIT WHEN v_spot%NOTFOUND;
        v_count := v_count + 1;
END LOOP;
CLOSE v_spot;

IF v_count = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_delivery_spot: no spot gives no row');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_delivery_spot: ' || v_count || ' rows for a customer without spot');
END IF;
ROLLBACK;
END;
/

-- a customer with a spot gets one row with the data of the place
DECLARE
v_spot          SYS_REFCURSOR;
    v_customer_id   CUSTOMER.customer_id%TYPE;
    v_place_id      AREA.area_id%TYPE;
    v_place_name    AREA.name%TYPE;
    v_place_level   SHOPPING_LEVEL.level_number%TYPE;
    v_area_id       AREA.area_id%TYPE;
    v_name          AREA.name%TYPE;
    v_level         SHOPPING_LEVEL.level_number%TYPE;
    v_longitude     AREA.longitude%TYPE;
    v_latitude      AREA.latitude%TYPE;
    v_count         NUMBER := 0;
    v_same          BOOLEAN := FALSE;
BEGIN
SELECT MIN(customer_id) INTO v_customer_id FROM CUSTOMER;
SELECT MIN(area_id) INTO v_place_id FROM AREA WHERE latitude IS NOT NULL AND longitude IS NOT NULL;
SELECT a.name, l.level_number INTO v_place_name, v_place_level
FROM AREA a
         JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
WHERE a.area_id = v_place_id;

UPDATE CUSTOMER SET delivery_area_id = v_place_id WHERE customer_id = v_customer_id;

v_spot := fn_get_delivery_spot(v_customer_id);
    LOOP
FETCH v_spot INTO v_area_id, v_name, v_level, v_longitude, v_latitude;
        EXIT WHEN v_spot%NOTFOUND;
        v_count := v_count + 1;
        IF v_area_id = v_place_id AND v_name = v_place_name AND v_level = v_place_level
           AND v_longitude IS NOT NULL AND v_latitude IS NOT NULL THEN
            v_same := TRUE;
END IF;
END LOOP;
CLOSE v_spot;

IF v_count = 1 AND v_same THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_delivery_spot: one row with the place, level and point');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_delivery_spot: ' || v_count || ' rows, same place = '
                             || CASE WHEN v_same THEN 'yes' ELSE 'no' END);
END IF;
ROLLBACK;
END;
/

-- an unknown customer gets no row
DECLARE
v_spot      SYS_REFCURSOR;
    v_area_id   AREA.area_id%TYPE;
    v_name      AREA.name%TYPE;
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_longitude AREA.longitude%TYPE;
    v_latitude  AREA.latitude%TYPE;
    v_count     NUMBER := 0;
BEGIN
    v_spot := fn_get_delivery_spot('X9999');
    LOOP
FETCH v_spot INTO v_area_id, v_name, v_level, v_longitude, v_latitude;
        EXIT WHEN v_spot%NOTFOUND;
        v_count := v_count + 1;
END LOOP;
CLOSE v_spot;

IF v_count = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_delivery_spot: unknown customer gives no row');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_delivery_spot: ' || v_count || ' rows for an unknown customer');
END IF;
END;
/

-- a missing customer id raises -20002
DECLARE
v_spot SYS_REFCURSOR;
BEGIN
    v_spot := fn_get_delivery_spot(NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_get_delivery_spot: no error for a missing customer id');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_get_delivery_spot: missing customer id raises -20002');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_get_delivery_spot: ' || SQLERRM);
END IF;
END;
/
