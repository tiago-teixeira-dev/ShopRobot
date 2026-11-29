-- tests of fn_set_delivery_spot (USLP13).

SET SERVEROUTPUT ON

-- a shop is saved as the spot of the customer
DECLARE
v_customer_id CUSTOMER.customer_id%TYPE;
    v_place_id    AREA.area_id%TYPE;
    v_saved       CUSTOMER.delivery_area_id%TYPE;
    v_result      NUMBER;
BEGIN
SELECT MIN(customer_id) INTO v_customer_id FROM CUSTOMER;
SELECT MIN(a.area_id) INTO v_place_id
FROM AREA a
         JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
         JOIN AREA_CATEGORY c ON c.category_id = t.category_id
WHERE c.name = 'shop' AND a.latitude IS NOT NULL AND a.longitude IS NOT NULL;

v_result := fn_set_delivery_spot(v_customer_id, v_place_id);
SELECT delivery_area_id INTO v_saved FROM CUSTOMER WHERE customer_id = v_customer_id;

IF v_result = 1 AND v_saved = v_place_id THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_set_delivery_spot: shop saved as the spot');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: result ' || v_result || ', saved ' || v_saved);
END IF;
ROLLBACK;
END;
/

-- a new spot replaces the old one
DECLARE
v_customer_id CUSTOMER.customer_id%TYPE;
    v_first_id    AREA.area_id%TYPE;
    v_second_id   AREA.area_id%TYPE;
    v_saved       CUSTOMER.delivery_area_id%TYPE;
    v_result      NUMBER;
BEGIN
SELECT MIN(customer_id) INTO v_customer_id FROM CUSTOMER;
SELECT MIN(a.area_id), MAX(a.area_id) INTO v_first_id, v_second_id
FROM AREA a
         JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
         JOIN AREA_CATEGORY c ON c.category_id = t.category_id
WHERE c.name = 'shop' AND a.latitude IS NOT NULL AND a.longitude IS NOT NULL;

v_result := fn_set_delivery_spot(v_customer_id, v_first_id);
    v_result := fn_set_delivery_spot(v_customer_id, v_second_id);
SELECT delivery_area_id INTO v_saved FROM CUSTOMER WHERE customer_id = v_customer_id;

IF v_saved = v_second_id THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_set_delivery_spot: new spot replaces the old one');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: saved ' || v_saved || ', expected ' || v_second_id);
END IF;
ROLLBACK;
END;
/

-- an unknown customer raises -20003
DECLARE
v_place_id AREA.area_id%TYPE;
    v_result   NUMBER;
BEGIN
SELECT MIN(a.area_id) INTO v_place_id
FROM AREA a
         JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
         JOIN AREA_CATEGORY c ON c.category_id = t.category_id
WHERE c.name = 'shop' AND a.latitude IS NOT NULL AND a.longitude IS NOT NULL;

v_result := fn_set_delivery_spot('X9999', v_place_id);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: no error for an unknown customer');
ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20003%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_set_delivery_spot: unknown customer raises -20003');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: ' || SQLERRM);
END IF;
ROLLBACK;
END;
/

-- an elevator cannot be a spot (-20004)
DECLARE
v_customer_id CUSTOMER.customer_id%TYPE;
    v_place_id    AREA.area_id%TYPE;
    v_result      NUMBER;
BEGIN
SELECT MIN(customer_id) INTO v_customer_id FROM CUSTOMER;
SELECT MIN(a.area_id) INTO v_place_id
FROM AREA a
         JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
         JOIN AREA_CATEGORY c ON c.category_id = t.category_id
WHERE c.name = 'elevator';

v_result := fn_set_delivery_spot(v_customer_id, v_place_id);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: an elevator was saved');
ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_set_delivery_spot: elevator raises -20004');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: ' || SQLERRM);
END IF;
ROLLBACK;
END;
/

-- toilets cannot be a spot (-20004)
DECLARE
v_customer_id CUSTOMER.customer_id%TYPE;
    v_place_id    AREA.area_id%TYPE;
    v_result      NUMBER;
BEGIN
SELECT MIN(customer_id) INTO v_customer_id FROM CUSTOMER;
SELECT MIN(a.area_id) INTO v_place_id
FROM AREA a
         JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
WHERE t.name = 'toilets';

v_result := fn_set_delivery_spot(v_customer_id, v_place_id);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: toilets were saved');
ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_set_delivery_spot: toilets raise -20004');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: ' || SQLERRM);
END IF;
ROLLBACK;
END;
/

-- a place without a point or an unknown place cannot be a spot (-20004)
DECLARE
v_customer_id CUSTOMER.customer_id%TYPE;
    v_level_id    SHOPPING_LEVEL.level_id%TYPE;
    v_type_id     AREA_TYPE.area_type_id%TYPE;
    v_new_id      AREA.area_id%TYPE;
    v_result      NUMBER;
    v_passes      NUMBER := 0;
BEGIN
SELECT MIN(customer_id) INTO v_customer_id FROM CUSTOMER;
SELECT MIN(level_id) INTO v_level_id FROM SHOPPING_LEVEL WHERE level_number = 0;
SELECT MIN(area_type_id) INTO v_type_id FROM AREA_TYPE WHERE name = 'fast_food';
SELECT MAX(area_id) + 1 INTO v_new_id FROM AREA;

INSERT INTO AREA (area_id, name, level_id, area_type_id, latitude, longitude)
VALUES (v_new_id, 'Test place without point', v_level_id, v_type_id, NULL, NULL);

BEGIN
        v_result := fn_set_delivery_spot(v_customer_id, v_new_id);
EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20004%' THEN
                v_passes := v_passes + 1;
END IF;
END;

BEGIN
        v_result := fn_set_delivery_spot(v_customer_id, v_new_id + 1000);
EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20004%' THEN
                v_passes := v_passes + 1;
END IF;
END;

    IF v_passes = 2 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_set_delivery_spot: no point and unknown place raise -20004');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: ' || v_passes || ' of 2 raised -20004');
END IF;
ROLLBACK;
END;
/

-- a missing value raises -20002
DECLARE
v_result NUMBER;
BEGIN
    v_result := fn_set_delivery_spot(NULL, NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: no error for missing values');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_set_delivery_spot: missing value raises -20002');
ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_set_delivery_spot: ' || SQLERRM);
END IF;
END;
/
