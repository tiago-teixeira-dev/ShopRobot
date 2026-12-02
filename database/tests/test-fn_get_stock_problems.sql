-- tests of fn_get_stock_problems. Every block ends with ROLLBACK, so the database is left as it was.

SET SERVEROUTPUT ON

-- only the line whose quantity is greater than the stock is returned; a quantity equal to the stock is enough
DECLARE
    v_problems     SYS_REFCURSOR;
    v_product_id   PRODUCT.product_id%TYPE;
    v_product_name PRODUCT.name%TYPE;
    v_quantity     CART_ITEM.quantity%TYPE;
    v_stock        PRODUCT.stock%TYPE;
    v_rows         NUMBER := 0;
    v_ok           BOOLEAN := TRUE;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 1, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9002, 'Teclado', NULL, 10, 1.0, 8, 0, 1, 2, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9003, 'Caneta', NULL, 1, 0.1, 0.1, 0, 1, 50, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 3, 9001, 9001);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9002, 2, 9001, 9002);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9003, 5, 9001, 9003);

    v_problems := fn_get_stock_problems('C9999');
    LOOP
        FETCH v_problems INTO v_product_id, v_product_name, v_quantity, v_stock;
        EXIT WHEN v_problems%NOTFOUND;
        v_rows := v_rows + 1;
        v_ok := v_ok AND v_product_id = 9001 AND v_product_name = 'Livros' AND v_quantity = 3 AND v_stock = 1;
    END LOOP;
    CLOSE v_problems;

    IF v_rows = 1 AND v_ok THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_stock_problems: only Livros (cart 3, stock 1) is returned');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_stock_problems: ' || v_rows || ' rows, values ok: '
                             || CASE WHEN v_ok THEN 'yes' ELSE 'no' END);
    END IF;
    ROLLBACK;
END;
/

-- several products without stock come ordered by name; another customer's cart is not read
DECLARE
    v_problems     SYS_REFCURSOR;
    v_product_id   PRODUCT.product_id%TYPE;
    v_product_name PRODUCT.name%TYPE;
    v_quantity     CART_ITEM.quantity%TYPE;
    v_stock        PRODUCT.stock%TYPE;
    v_names        VARCHAR2(200);
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9998', 'Other Customer', 'c9998@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Teclado', NULL, 10, 1.0, 8, 0, 1, 0, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9002, 'Livros', NULL, 10, 3.2, 5, 0, 1, 0, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9002, SYSDATE, SYSDATE, 'C9998');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 1, 9001, 9001);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9002, 1, 9001, 9002);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9003, 4, 9002, 9001);

    v_problems := fn_get_stock_problems('C9999');
    LOOP
        FETCH v_problems INTO v_product_id, v_product_name, v_quantity, v_stock;
        EXIT WHEN v_problems%NOTFOUND;
        v_names := v_names || v_product_name || ' ' || v_quantity || ';';
    END LOOP;
    CLOSE v_problems;

    IF v_names = 'Livros 1;Teclado 1;' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_stock_problems: Livros then Teclado, only the lines of the customer');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_stock_problems: got ' || v_names);
    END IF;
    ROLLBACK;
END;
/

-- a customer without cart and an unknown customer get no rows
DECLARE
    v_problems     SYS_REFCURSOR;
    v_product_id   PRODUCT.product_id%TYPE;
    v_product_name PRODUCT.name%TYPE;
    v_quantity     CART_ITEM.quantity%TYPE;
    v_stock        PRODUCT.stock%TYPE;
    v_rows         NUMBER := 0;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);

    v_problems := fn_get_stock_problems('C9999');
    LOOP
        FETCH v_problems INTO v_product_id, v_product_name, v_quantity, v_stock;
        EXIT WHEN v_problems%NOTFOUND;
        v_rows := v_rows + 1;
    END LOOP;
    CLOSE v_problems;

    v_problems := fn_get_stock_problems('C9000');
    LOOP
        FETCH v_problems INTO v_product_id, v_product_name, v_quantity, v_stock;
        EXIT WHEN v_problems%NOTFOUND;
        v_rows := v_rows + 1;
    END LOOP;
    CLOSE v_problems;

    IF v_rows = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_stock_problems: no cart and unknown customer give no rows');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_stock_problems: ' || v_rows || ' rows');
    END IF;
    ROLLBACK;
END;
/

-- a missing customer gives -20002
DECLARE
    v_problems SYS_REFCURSOR;
BEGIN
    BEGIN
        v_problems := fn_get_stock_problems(' ');
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_stock_problems: no error for a missing customer');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN
                DBMS_OUTPUT.PUT_LINE('PASS fn_get_stock_problems: a missing customer gives -20002');
            ELSE
                DBMS_OUTPUT.PUT_LINE('FAIL fn_get_stock_problems: ' || SQLERRM);
            END IF;
    END;
    ROLLBACK;
END;
/
