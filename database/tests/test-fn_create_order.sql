-- tests of fn_create_order. Every block ends with ROLLBACK, so the database is left as it was.

SET SERVEROUTPUT ON

-- the order is created PENDING at the delivery spot, with one item per cart line at the price of now, and the cart is emptied
DECLARE
    v_order_id   CUSTOMER_ORDER.order_id%TYPE;
    v_status     CUSTOMER_ORDER.order_status%TYPE;
    v_area_id    CUSTOMER_ORDER.area_id%TYPE;
    v_customer   CUSTOMER_ORDER.customer_id%TYPE;
    v_created    CUSTOMER_ORDER.created_at%TYPE;
    v_delivery   CUSTOMER_ORDER.delivery_time%TYPE;
    v_items      NUMBER;
    v_units      NUMBER;
    v_total      NUMBER;
    v_no_sub     NUMBER;
    v_cart_lines NUMBER;
    v_carts      NUMBER;
    v_stock      PRODUCT.stock%TYPE;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    UPDATE CUSTOMER SET delivery_area_id = 2 WHERE customer_id = 'C9999';
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 5, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9002, 'Gelado', NULL, 2.5, 0.5, 2, 1, 1, 3, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 2, 9001, 9001);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9002, 3, 9001, 9002);

    v_order_id := fn_create_order('C9999', TIMESTAMP '2030-01-10 13:30:00', TIMESTAMP '2030-01-10 15:30:00');

    SELECT order_status, area_id, customer_id, created_at, delivery_time
    INTO v_status, v_area_id, v_customer, v_created, v_delivery
    FROM CUSTOMER_ORDER WHERE order_id = v_order_id;
    SELECT COUNT(*), SUM(quantity), SUM(quantity * unit_price), COUNT(*) - COUNT(sub_order_id)
    INTO v_items, v_units, v_total, v_no_sub
    FROM ORDER_ITEM WHERE order_id = v_order_id;
    SELECT COUNT(*) INTO v_cart_lines FROM CART_ITEM WHERE cart_id = 9001;
    SELECT COUNT(*) INTO v_carts FROM SHOPPING_CART WHERE cart_id = 9001;
    SELECT stock INTO v_stock FROM PRODUCT WHERE product_id = 9001;

    IF v_order_id LIKE 'O_____' AND v_status = 'PENDING' AND v_area_id = 2 AND v_customer = 'C9999'
       AND v_created = TIMESTAMP '2030-01-10 13:30:00' AND v_delivery = TIMESTAMP '2030-01-10 15:30:00'
       AND v_items = 2 AND v_units = 5 AND v_total = 27.5 AND v_no_sub = 2
       AND v_cart_lines = 0 AND v_carts = 1 AND v_stock = 5 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_create_order: order ' || v_order_id || ' PENDING with 2 items (27.50), cart emptied, stock unchanged');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_create_order: ' || v_order_id || ' ' || v_status || ' area ' || v_area_id
                             || ', items ' || v_items || ', units ' || v_units || ', total ' || v_total
                             || ', without sub-order ' || v_no_sub || ', cart lines ' || v_cart_lines || ', stock ' || v_stock);
    END IF;
    ROLLBACK;
END;
/

-- the id is the number of orders + 1 with 5 digits, and moves on while that id is used
DECLARE
    v_next     NUMBER;
    v_used     CUSTOMER_ORDER.order_id%TYPE;
    v_order_id CUSTOMER_ORDER.order_id%TYPE;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    UPDATE CUSTOMER SET delivery_area_id = 2 WHERE customer_id = 'C9999';
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 5, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 1, 9001, 9001);

    -- the id that count + 1 would give is already used, so the next one must be chosen
    SELECT COUNT(*) + 2 INTO v_next FROM CUSTOMER_ORDER;
    v_used := 'O' || TO_CHAR(v_next, 'FM00000');
    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES (v_used, TIMESTAMP '2030-01-01 10:00:00', TIMESTAMP '2030-01-01 11:00:00', NULL, 'PENDING', 2, 'C9999');

    v_order_id := fn_create_order('C9999', TIMESTAMP '2030-01-10 13:30:00', TIMESTAMP '2030-01-10 15:30:00');

    IF v_order_id = 'O' || TO_CHAR(v_next + 1, 'FM00000') THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_create_order: ' || v_used || ' is used, so the new order is ' || v_order_id);
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_create_order: got ' || v_order_id || ', expected O' || TO_CHAR(v_next + 1, 'FM00000'));
    END IF;
    ROLLBACK;
END;
/

-- a product without enough stock gives -20006 with its name, and nothing is saved
DECLARE
    v_order_id   CUSTOMER_ORDER.order_id%TYPE;
    v_orders     NUMBER;
    v_after      NUMBER;
    v_cart_lines NUMBER;
    v_message    VARCHAR2(400);
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    UPDATE CUSTOMER SET delivery_area_id = 2 WHERE customer_id = 'C9999';
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 1, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 3, 9001, 9001);
    SELECT COUNT(*) INTO v_orders FROM CUSTOMER_ORDER;

    BEGIN
        v_order_id := fn_create_order('C9999', TIMESTAMP '2030-01-10 13:30:00', TIMESTAMP '2030-01-10 15:30:00');
        v_message := 'no error';
    EXCEPTION
        WHEN OTHERS THEN v_message := SQLERRM;
    END;
    SELECT COUNT(*) INTO v_after FROM CUSTOMER_ORDER;
    SELECT COUNT(*) INTO v_cart_lines FROM CART_ITEM WHERE cart_id = 9001;

    IF v_message LIKE 'ORA-20006%There is not enough stock of Livros.%' AND v_after = v_orders AND v_cart_lines = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_create_order: not enough stock of Livros gives -20006 and nothing is saved');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_create_order: ' || v_message || ', orders ' || v_orders || ' -> ' || v_after
                             || ', cart lines ' || v_cart_lines);
    END IF;
    ROLLBACK;
END;
/

-- unknown customer and empty cart give -20003; no spot and delivery before creation give -20004; missing values give -20002
DECLARE
    v_order_id CUSTOMER_ORDER.order_id%TYPE;
    v_codes    VARCHAR2(100);
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'With spot', 'c9999@test.invalid', NULL, NULL);
    UPDATE CUSTOMER SET delivery_area_id = 2 WHERE customer_id = 'C9999';
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9998', 'Without spot', 'c9998@test.invalid', NULL, NULL);

    BEGIN
        v_order_id := fn_create_order('C9000', TIMESTAMP '2030-01-10 13:30:00', TIMESTAMP '2030-01-10 15:30:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;
    BEGIN
        -- C9999 has no cart
        v_order_id := fn_create_order('C9999', TIMESTAMP '2030-01-10 13:30:00', TIMESTAMP '2030-01-10 15:30:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;
    BEGIN
        v_order_id := fn_create_order('C9998', TIMESTAMP '2030-01-10 13:30:00', TIMESTAMP '2030-01-10 15:30:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;
    BEGIN
        v_order_id := fn_create_order('C9999', TIMESTAMP '2030-01-10 15:30:00', TIMESTAMP '2030-01-10 13:30:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;
    BEGIN
        v_order_id := fn_create_order(NULL, TIMESTAMP '2030-01-10 13:30:00', TIMESTAMP '2030-01-10 15:30:00');
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;
    BEGIN
        v_order_id := fn_create_order('C9999', TIMESTAMP '2030-01-10 13:30:00', NULL);
        v_codes := v_codes || 'none;';
    EXCEPTION
        WHEN OTHERS THEN v_codes := v_codes || SQLCODE || ';';
    END;

    IF v_codes = '-20003;-20003;-20004;-20004;-20002;-20002;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_create_order: unknown customer and no cart -20003, no spot and time before creation -20004, missing -20002');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_create_order: codes ' || v_codes);
    END IF;
    ROLLBACK;
END;
/

-- with 99 999 orders there are no more ids with 5 digits: -20004 and not an endless loop
DECLARE
    v_order_id CUSTOMER_ORDER.order_id%TYPE;
    v_orders   NUMBER;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    UPDATE CUSTOMER SET delivery_area_id = 2 WHERE customer_id = 'C9999';
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 5, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 1, 9001, 9001);

    SELECT COUNT(*) INTO v_orders FROM CUSTOMER_ORDER;
    FOR i IN 1 .. 99999 - v_orders LOOP
        INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
        VALUES ('T' || i, TIMESTAMP '2030-01-10 13:30:00', TIMESTAMP '2030-01-10 15:30:00', NULL, 'PENDING', 2, 'C9999');
    END LOOP;

    v_order_id := fn_create_order('C9999', TIMESTAMP '2030-01-10 13:30:00', TIMESTAMP '2030-01-10 15:30:00');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_create_order: order ' || v_order_id || ' created with 99 999 orders');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_create_order: with 99 999 orders there are no more ids (-20004)');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_create_order: unexpected error ' || SQLERRM);
        END IF;
END;
/
