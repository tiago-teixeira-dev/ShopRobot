-- tests of fn_remove_cart_item. Every block ends with ROLLBACK, so the database is left as it was.

SET SERVEROUTPUT ON

-- the line of the product is removed, the other line stays and the cart gets a new updated_at
DECLARE
    v_removed  NUMBER;
    v_lines    NUMBER;
    v_other    NUMBER;
    v_updated  SHOPPING_CART.updated_at%TYPE;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9002, 'Teclado', NULL, 10, 1.0, 8, 0, 1, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (9001, TIMESTAMP '2020-01-01 10:00:00', TIMESTAMP '2020-01-01 10:00:00', 'C9999');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 3, 9001, 9001);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9002, 1, 9001, 9002);

    v_removed := fn_remove_cart_item('C9999', 9001);
    SELECT COUNT(*) INTO v_lines FROM CART_ITEM WHERE cart_id = 9001 AND product_id = 9001;
    SELECT COUNT(*) INTO v_other FROM CART_ITEM WHERE cart_id = 9001 AND product_id = 9002;
    SELECT updated_at INTO v_updated FROM SHOPPING_CART WHERE cart_id = 9001;

    IF v_removed = 1 AND v_lines = 0 AND v_other = 1 AND v_updated > TIMESTAMP '2020-01-01 10:00:00' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_remove_cart_item: the whole line is removed, the other stays, updated_at changes');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_remove_cart_item: returned ' || v_removed || ', lines ' || v_lines
                             || ', other ' || v_other || ', updated_at ' || v_updated);
    END IF;
    ROLLBACK;
END;
/

-- a product that is not in the cart returns 0 and changes nothing; the cart of another customer is not touched
DECLARE
    v_removed  NUMBER;
    v_not_in   NUMBER;
    v_lines    NUMBER;
    v_updated  SHOPPING_CART.updated_at%TYPE;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9998', 'Other Customer', 'c9998@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (9001, TIMESTAMP '2020-01-01 10:00:00', TIMESTAMP '2020-01-01 10:00:00', 'C9999');
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (9002, TIMESTAMP '2020-01-01 10:00:00', TIMESTAMP '2020-01-01 10:00:00', 'C9998');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 3, 9002, 9001);

    -- C9999 has a cart but not the product; C9998 has the product
    v_not_in := fn_remove_cart_item('C9999', 9001);
    v_removed := fn_remove_cart_item('C9000', 9001);
    SELECT COUNT(*) INTO v_lines FROM CART_ITEM WHERE cart_id = 9002 AND product_id = 9001;
    SELECT updated_at INTO v_updated FROM SHOPPING_CART WHERE cart_id = 9001;

    IF v_not_in = 0 AND v_removed = 0 AND v_lines = 1 AND v_updated = TIMESTAMP '2020-01-01 10:00:00' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_remove_cart_item: a product not in the cart returns 0 and nothing changes');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_remove_cart_item: returned ' || v_not_in || '/' || v_removed
                             || ', lines of the other cart ' || v_lines || ', updated_at ' || v_updated);
    END IF;
    ROLLBACK;
END;
/

-- a missing customer or a missing product gives -20002
DECLARE
    v_result NUMBER;
    v_errors NUMBER := 0;
BEGIN
    BEGIN
        v_result := fn_remove_cart_item(NULL, 9001);
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN v_errors := v_errors + 1; END IF;
    END;
    BEGIN
        v_result := fn_remove_cart_item('C9999', NULL);
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN v_errors := v_errors + 1; END IF;
    END;

    IF v_errors = 2 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_remove_cart_item: a missing customer or product gives -20002');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_remove_cart_item: ' || v_errors || ' of 2 errors were -20002');
    END IF;
    ROLLBACK;
END;
/
