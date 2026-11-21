-- tests of fn_empty_cart. Every block ends with ROLLBACK, so the database is left as it was.

SET SERVEROUTPUT ON

-- every line is removed and the number of lines is returned; the cart stays; other carts are not touched
DECLARE
    v_removed  NUMBER;
    v_lines    NUMBER;
    v_carts    NUMBER;
    v_other    NUMBER;
    v_again    NUMBER;
    v_updated  SHOPPING_CART.updated_at%TYPE;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9998', 'Other Customer', 'c9998@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9002, 'Teclado', NULL, 10, 1.0, 8, 0, 1, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (9001, TIMESTAMP '2020-01-01 10:00:00', TIMESTAMP '2020-01-01 10:00:00', 'C9999');
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9002, SYSDATE, SYSDATE, 'C9998');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 3, 9001, 9001);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9002, 1, 9001, 9002);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9003, 2, 9002, 9001);

    v_removed := fn_empty_cart('C9999');
    SELECT COUNT(*) INTO v_lines FROM CART_ITEM WHERE cart_id = 9001;
    SELECT COUNT(*) INTO v_carts FROM SHOPPING_CART WHERE cart_id = 9001;
    SELECT COUNT(*) INTO v_other FROM CART_ITEM WHERE cart_id = 9002;
    SELECT updated_at INTO v_updated FROM SHOPPING_CART WHERE cart_id = 9001;
    v_again := fn_empty_cart('C9999');

    IF v_removed = 2 AND v_lines = 0 AND v_carts = 1 AND v_other = 1
       AND v_updated > TIMESTAMP '2020-01-01 10:00:00' AND v_again = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_empty_cart: 2 lines removed, the cart stays, the other cart is untouched, a second call returns 0');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_empty_cart: returned ' || v_removed || ', lines ' || v_lines || ', carts ' || v_carts
                             || ', other ' || v_other || ', updated_at ' || v_updated || ', again ' || v_again);
    END IF;
    ROLLBACK;
END;
/

-- an unknown customer and a customer without cart return 0
DECLARE
    v_unknown NUMBER;
    v_no_cart NUMBER;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);

    v_unknown := fn_empty_cart('C9000');
    v_no_cart := fn_empty_cart('C9999');

    IF v_unknown = 0 AND v_no_cart = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_empty_cart: an unknown customer and a customer without cart return 0');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_empty_cart: returned ' || v_unknown || '/' || v_no_cart);
    END IF;
    ROLLBACK;
END;
/

-- a missing customer gives -20002
DECLARE
    v_result NUMBER;
BEGIN
    BEGIN
        v_result := fn_empty_cart(NULL);
        DBMS_OUTPUT.PUT_LINE('FAIL fn_empty_cart: no error for a missing customer');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN
                DBMS_OUTPUT.PUT_LINE('PASS fn_empty_cart: a missing customer gives -20002');
            ELSE
                DBMS_OUTPUT.PUT_LINE('FAIL fn_empty_cart: ' || SQLERRM);
            END IF;
    END;
    ROLLBACK;
END;
/
