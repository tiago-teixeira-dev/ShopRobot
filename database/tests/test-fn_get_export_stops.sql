-- tests of fn_get_export_stops (USLP18). Every block ends with ROLLBACK, so the database is left as it was.
-- The test data is in 2031 and uses its own ids (O99.., T90.., 99..), so only its own rows are checked.

SET SERVEROUTPUT ON

-- the stops of the exported sub-orders, in order, the delivery last; an elevator has the name of the elevator
DECLARE
    v_rows      SYS_REFCURSOR;
    v_order_id  SUB_ORDER.order_id%TYPE;
    v_sub_order STOP.sub_order_id%TYPE;
    v_stop      STOP.sequence_number%TYPE;
    v_type      STOP.stop_type%TYPE;
    v_name      VARCHAR2(200);
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_lon       AREA.longitude%TYPE;
    v_lat       AREA.latitude%TYPE;
    v_time      STOP.estimated_arrival%TYPE;
    v_found     VARCHAR2(500);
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
    -- the exit of the lift is on level 1 but saved on the area of level 0, with level_number 1 (USLP17 D8)
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery, level_number)
    VALUES (9902, 2, TIMESTAMP '2031-03-10 13:55:00', 9901, 9904, 'elevator', 87, 1);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9903, 3, TIMESTAMP '2031-03-10 14:10:00', 9901, 9902, 'shop', 85);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9904, 4, TIMESTAMP '2031-03-10 15:00:00', 9901, 9903, 'delivery', 80);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9905, 1, TIMESTAMP '2031-03-10 16:00:00', 9904, 9903, 'delivery', 80);
    -- return stops of 9901 saved by USLP17 after the delivery (lift, levels 0 and 1): not exported
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9906, 5, TIMESTAMP '2031-03-10 15:10:00', 9901, 9904, 'elevator', 79);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery, level_number)
    VALUES (9907, 6, TIMESTAMP '2031-03-10 15:15:00', 9901, 9904, 'elevator', 78, 1);

    v_rows := fn_get_export_stops(DATE '2031-03-10', DATE '2031-03-11');
    LOOP
        FETCH v_rows INTO v_order_id, v_sub_order, v_stop, v_type, v_name, v_level, v_lon, v_lat, v_time;
        EXIT WHEN v_rows%NOTFOUND;
        IF v_order_id LIKE 'O99%' THEN
            v_found := v_found || v_stop || ':' || v_type || ':' || v_name || ':' || v_level || ';';
        END IF;
    END LOOP;
    CLOSE v_rows;

    IF v_found = '1:elevator:NorteShopping Lift:0;2:elevator:NorteShopping Lift:1;3:shop:Test shop:1;4:delivery:Test spot:0;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_export_stops: 4 stops of 9901 in order, elevator by its name and level of the stop, delivery last, return stops left out; pending order left out');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_export_stops: ' || v_found);
    END IF;
    ROLLBACK;
END;
/

-- a sub-order without a delivery stop gives no rows; one with a delivery stop gives its stops
DECLARE
    v_rows      SYS_REFCURSOR;
    v_order_id  SUB_ORDER.order_id%TYPE;
    v_sub_order STOP.sub_order_id%TYPE;
    v_stop      STOP.sequence_number%TYPE;
    v_type      STOP.stop_type%TYPE;
    v_name      VARCHAR2(200);
    v_level     SHOPPING_LEVEL.level_number%TYPE;
    v_lon       AREA.longitude%TYPE;
    v_lat       AREA.latitude%TYPE;
    v_time      STOP.estimated_arrival%TYPE;
    v_found     VARCHAR2(500);
BEGIN
    INSERT INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type, latitude, longitude)
    VALUES (9902, 'Test shop', 3, NULL, 2, NULL, NULL, 'Polygon', 41.1815000, -8.6539000);
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O9905', TIMESTAMP '2031-03-01 09:00:00', TIMESTAMP '2031-03-10 15:00:00', NULL, 'ASSIGNED', 9902, 'C9999');
    -- 9906 has a shop stop and no delivery stop; 9907 has a shop stop and a delivery stop
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9906, 0, 'O9905', NULL, NULL, NULL);
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (9907, 0, 'O9905', NULL, NULL, NULL);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9911, 1, TIMESTAMP '2031-03-10 14:10:00', 9906, 9902, 'shop', 85);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9912, 1, TIMESTAMP '2031-03-10 14:10:00', 9907, 9902, 'shop', 85);
    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id, stop_type, estimated_battery)
    VALUES (9913, 2, TIMESTAMP '2031-03-10 15:00:00', 9907, 9902, 'delivery', 80);

    v_rows := fn_get_export_stops(DATE '2031-03-10', DATE '2031-03-10');
    LOOP
        FETCH v_rows INTO v_order_id, v_sub_order, v_stop, v_type, v_name, v_level, v_lon, v_lat, v_time;
        EXIT WHEN v_rows%NOTFOUND;
        IF v_order_id = 'O9905' THEN
            v_found := v_found || v_sub_order || ':' || v_stop || ':' || v_type || ';';
        END IF;
    END LOOP;
    CLOSE v_rows;

    IF v_found = '9907:1:shop;9907:2:delivery;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_export_stops: a sub-order without a delivery stop gives no rows');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_export_stops: ' || v_found);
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
        v_rows := fn_get_export_stops(NULL, DATE '2031-03-11');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20002%' THEN v_codes := v_codes || '20002;'; ELSE v_codes := v_codes || 'other;'; END IF;
    END;
    BEGIN
        v_rows := fn_get_export_stops(DATE '2031-03-10', NULL);
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20002%' THEN v_codes := v_codes || '20002;'; ELSE v_codes := v_codes || 'other;'; END IF;
    END;
    BEGIN
        v_rows := fn_get_export_stops(DATE '2031-03-11', DATE '2031-03-10');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLERRM LIKE 'ORA-20004%' THEN v_codes := v_codes || '20004;'; ELSE v_codes := v_codes || 'other;'; END IF;
    END;

    IF v_codes = '20002;20002;20004;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_export_stops: missing date gives -20002, start after end gives -20004');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_export_stops: codes ' || v_codes);
    END IF;
    ROLLBACK;
END;
/
