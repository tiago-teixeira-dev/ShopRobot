-- tests of fn_get_export_sub_orders (USLP18). Every block ends with ROLLBACK, so the database is left as it was.
-- The test data is in 2031 and uses its own ids (O99.., T90.., 99..), so only its own rows are checked.

SET SERVEROUTPUT ON

-- the sub-orders of the exported orders, by order and sub-order, with the robot and the customer
DECLARE
    v_rows       SYS_REFCURSOR;
    v_order_id   SUB_ORDER.order_id%TYPE;
    v_sub_order  SUB_ORDER.sub_order_id%TYPE;
    v_start      SUB_ORDER.start_time%TYPE;
    v_delivery   CUSTOMER_ORDER.delivery_time%TYPE;
    v_robot_id   SUB_ORDER.robot_id%TYPE;
    v_customer   CUSTOMER.name%TYPE;
    v_email      CUSTOMER.email%TYPE;
    v_found      VARCHAR2(300);
    v_first_ok   BOOLEAN := FALSE;
BEGIN
    -- places: station (level 0), shop (level 1), delivery spot (level 0), the lift on levels 0 and 1
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type, latitude, longitude)
    VALUES (9901, 'Test station place', 2, NULL, 2, NULL, NULL, 'Polygon', 41.1800000, -8.6560000);
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type, latitude, longitude)
    VALUES (9902, 'Test shop', 3, NULL, 2, NULL, NULL, 'Polygon', 41.1815000, -8.6539000);
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type, latitude, longitude)
    VALUES (9903, 'Test spot', 2, NULL, 2, NULL, NULL, 'Polygon', 41.1813050, -8.6548434);
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type, latitude, longitude)
    VALUES (9904, 'Test lift level 0', 2, 1, 4, NULL, NULL, 'Polygon', 41.1812000, -8.6547000);
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type, latitude, longitude)
    VALUES (9905, 'Test lift level 1', 3, 1, 4, NULL, NULL, 'Polygon', 41.1812000, -8.6547000);
    INSERT INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y, area_id)
    VALUES ('T901', 'Test station', 10, 2, NULL, NULL, 9901);
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9001', 'Test robot 1', 80, 25, 0, 90, 'READY', 'T901');
    INSERT INTO ROBOT (robot_id, name, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id)
    VALUES ('T9002', 'Test robot 2', 80, 25, 1, 70, 'READY', 'T901');
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    -- O9901 and O9902 are exported (O9902 on the last day of the range);
    -- O9903 is PENDING and O9904 is after the range: not exported
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9901', TIMESTAMP '2031-03-01 09:00:00', TIMESTAMP '2031-03-10 15:00:00', NULL, 'ASSIGNED', 9903, 'C9999');
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9902', TIMESTAMP '2031-03-01 09:00:00', TIMESTAMP '2031-03-11 22:00:00', NULL, 'ASSIGNED', 9903, 'C9999');
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9903', TIMESTAMP '2031-03-01 09:00:00', TIMESTAMP '2031-03-10 16:00:00', NULL, 'PENDING', 9903, 'C9999');
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9904', TIMESTAMP '2031-03-01 09:00:00', TIMESTAMP '2031-03-12 10:00:00', NULL, 'ASSIGNED', 9903, 'C9999');
    -- O9901 has two robots; T9001 is also in O9902
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9901, 0, 'O9901', 'T9001', TIMESTAMP '2031-03-10 13:40:00', TIMESTAMP '2031-03-10 15:30:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9902, 1, 'O9901', 'T9002', TIMESTAMP '2031-03-10 14:00:00', TIMESTAMP '2031-03-10 15:30:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9903, 0, 'O9902', 'T9001', TIMESTAMP '2031-03-11 20:40:00', TIMESTAMP '2031-03-11 22:30:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9904, 0, 'O9903', 'T9002', TIMESTAMP '2031-03-10 14:40:00', TIMESTAMP '2031-03-10 16:30:00');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9905, 0, 'O9904', 'T9002', TIMESTAMP '2031-03-12 08:40:00', TIMESTAMP '2031-03-12 10:30:00');
    -- stops of 9901: lift on level 0, lift on level 1, shop, delivery; one stop of the PENDING order
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9901, 1, TIMESTAMP '2031-03-10 13:50:00', 9901, 9904, 'elevator', 88);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9902, 2, TIMESTAMP '2031-03-10 13:55:00', 9901, 9905, 'elevator', 87);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9903, 3, TIMESTAMP '2031-03-10 14:10:00', 9901, 9902, 'shop', 85);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9904, 4, TIMESTAMP '2031-03-10 15:00:00', 9901, 9903, 'delivery', 80);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9905, 1, TIMESTAMP '2031-03-10 16:00:00', 9904, 9903, 'delivery', 80);

    v_rows := fn_get_export_sub_orders(DATE '2031-03-10', DATE '2031-03-11');
    LOOP
        FETCH v_rows INTO v_order_id, v_sub_order, v_start, v_delivery, v_robot_id, v_customer, v_email;
        EXIT WHEN v_rows%NOTFOUND;
        IF v_order_id LIKE 'O99%' THEN
            v_found := v_found || v_sub_order || ':' || v_robot_id || ';';
            IF v_sub_order = 9901 AND v_start = TIMESTAMP '2031-03-10 13:40:00'
               AND v_delivery = TIMESTAMP '2031-03-10 15:00:00' AND v_email = 'c9999@test.invalid' THEN
                v_first_ok := TRUE;
            END IF;
        END IF;
    END LOOP;
    CLOSE v_rows;

    IF v_found = '9901:T9001;9902:T9002;9903:T9001;' AND v_first_ok THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_export_sub_orders: 3 sub-orders in order, with start, delivery, robot and customer');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_export_sub_orders: ' || v_found);
    END IF;
    ROLLBACK;
END;
/

-- a missing date gives -20002; a start after the end gives -20004
DECLARE
    v_rows  SYS_REFCURSOR;
    v_codes VARCHAR2(100);
BEGIN
    BEGIN
        v_rows := fn_get_export_sub_orders(NULL, DATE '2031-03-11');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20002%' THEN v_codes := v_codes || '20002;'; ELSE v_codes := v_codes || 'other;'; END IF;
    END;
    BEGIN
        v_rows := fn_get_export_sub_orders(DATE '2031-03-10', NULL);
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20002%' THEN v_codes := v_codes || '20002;'; ELSE v_codes := v_codes || 'other;'; END IF;
    END;
    BEGIN
        v_rows := fn_get_export_sub_orders(DATE '2031-03-11', DATE '2031-03-10');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20004%' THEN v_codes := v_codes || '20004;'; ELSE v_codes := v_codes || 'other;'; END IF;
    END;

    IF v_codes = '20002;20002;20004;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_export_sub_orders: missing date gives -20002, start after end gives -20004');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_export_sub_orders: codes ' || v_codes);
    END IF;
    ROLLBACK;
END;
/
