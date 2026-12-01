-- tests of fn_get_orders_to_process (USLP17).

SET SERVEROUTPUT ON

-- only the PENDING orders are returned, one row each
DECLARE
v_orders         SYS_REFCURSOR;
    v_order_id       CUSTOMER_ORDER.order_id%TYPE;
    v_customer_name  CUSTOMER.name%TYPE;
    v_customer_email CUSTOMER.email%TYPE;
    v_created_at     CUSTOMER_ORDER.created_at%TYPE;
    v_delivery_time  CUSTOMER_ORDER.delivery_time%TYPE;
    v_spot_name      AREA.name%TYPE;
    v_spot_level     SHOPPING_LEVEL.level_number%TYPE;
    v_spot_longitude AREA.longitude%TYPE;
    v_spot_latitude  AREA.latitude%TYPE;
    v_status         CUSTOMER_ORDER.order_status%TYPE;
    v_rows           NUMBER := 0;
    v_not_pending    NUMBER := 0;
    v_pending        NUMBER;
BEGIN
SELECT COUNT(*) INTO v_pending FROM CUSTOMER_ORDER WHERE order_status = 'PENDING';

v_orders := fn_get_orders_to_process();
    LOOP
FETCH v_orders INTO v_order_id, v_customer_name, v_customer_email, v_created_at, v_delivery_time,
            v_spot_name, v_spot_level, v_spot_longitude, v_spot_latitude;
        EXIT WHEN v_orders%NOTFOUND;
        v_rows := v_rows + 1;
SELECT order_status INTO v_status FROM CUSTOMER_ORDER WHERE order_id = v_order_id;
IF v_status <> 'PENDING' THEN
            v_not_pending := v_not_pending + 1;
END IF;
END LOOP;
CLOSE v_orders;

IF v_rows = v_pending AND v_not_pending = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_orders_to_process: only the ' || v_pending || ' PENDING order(s)');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_orders_to_process: ' || v_rows || ' row(s), '
            || v_not_pending || ' not PENDING, expected ' || v_pending);
END IF;
END;
/

-- the row has the customer, the times and the delivery spot with its level
DECLARE
v_orders         SYS_REFCURSOR;
    v_order_id       CUSTOMER_ORDER.order_id%TYPE;
    v_customer_name  CUSTOMER.name%TYPE;
    v_customer_email CUSTOMER.email%TYPE;
    v_created_at     CUSTOMER_ORDER.created_at%TYPE;
    v_delivery_time  CUSTOMER_ORDER.delivery_time%TYPE;
    v_spot_name      AREA.name%TYPE;
    v_spot_level     SHOPPING_LEVEL.level_number%TYPE;
    v_spot_longitude AREA.longitude%TYPE;
    v_spot_latitude  AREA.latitude%TYPE;
    v_found          NUMBER := 0;
BEGIN
    v_orders := fn_get_orders_to_process();
    LOOP
FETCH v_orders INTO v_order_id, v_customer_name, v_customer_email, v_created_at, v_delivery_time,
            v_spot_name, v_spot_level, v_spot_longitude, v_spot_latitude;
        EXIT WHEN v_orders%NOTFOUND;
        IF v_order_id = 'O00069'
            AND v_customer_name = 'C0102'
            AND v_customer_email = 'c0102@test.invalid'
            AND v_created_at = TIMESTAMP '2026-10-12 09:15:00'
            AND v_delivery_time = TIMESTAMP '2026-10-12 10:15:00'
            AND v_spot_name = 'NorteShopping lift 0'
            AND v_spot_level = 0 THEN
            v_found := 1;
END IF;
END LOOP;
CLOSE v_orders;

IF v_found = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_orders_to_process: customer, times and spot of O00069');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_orders_to_process: O00069 not found with its data');
END IF;
END;
/

-- the orders come by delivery time, the earliest first
DECLARE
v_orders         SYS_REFCURSOR;
    v_order_id       CUSTOMER_ORDER.order_id%TYPE;
    v_customer_name  CUSTOMER.name%TYPE;
    v_customer_email CUSTOMER.email%TYPE;
    v_created_at     CUSTOMER_ORDER.created_at%TYPE;
    v_delivery_time  CUSTOMER_ORDER.delivery_time%TYPE;
    v_spot_name      AREA.name%TYPE;
    v_spot_level     SHOPPING_LEVEL.level_number%TYPE;
    v_spot_longitude AREA.longitude%TYPE;
    v_spot_latitude  AREA.latitude%TYPE;
BEGIN
INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, order_status, area_id, customer_id)
VALUES ('OTEST1', TIMESTAMP '2026-10-01 09:00:00', TIMESTAMP '2026-10-01 11:00:00', 'PENDING', 6, 'C0175');

v_orders := fn_get_orders_to_process();
FETCH v_orders INTO v_order_id, v_customer_name, v_customer_email, v_created_at, v_delivery_time,
    v_spot_name, v_spot_level, v_spot_longitude, v_spot_latitude;
CLOSE v_orders;

IF v_order_id = 'OTEST1' AND v_spot_name = 'FNAC' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_orders_to_process: earliest delivery time first');
ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_orders_to_process: first row ' || v_order_id);
END IF;
ROLLBACK;
END;
/
