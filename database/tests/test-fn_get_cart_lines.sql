-- tests of fn_get_cart_lines. Every block ends with ROLLBACK, so the database is left as it was.

SET SERVEROUTPUT ON

-- a cart with 2 lines of 2 shops: ordered by shop name, with the unit values and the quantity
DECLARE
    v_lines         SYS_REFCURSOR;
    v_product_id    PRODUCT.product_id%TYPE;
    v_product_name  PRODUCT.name%TYPE;
    v_shop_id       SHOP.shop_id%TYPE;
    v_shop_name     SHOP.name%TYPE;
    v_quantity      CART_ITEM.quantity%TYPE;
    v_price         PRODUCT.price%TYPE;
    v_weight        PRODUCT.weight%TYPE;
    v_volume        PRODUCT.volume%TYPE;
    v_refrigerated  PRODUCT.refrigerated%TYPE;
    v_rows          NUMBER := 0;
    v_ok            BOOLEAN := TRUE;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop Z', NULL, 1, 0);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9002, 'Shop A', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9002, 'Gelado', NULL, 2.5, 0.5, 2, 1, 1, 9002);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 2, 9001, 9001);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9002, 4, 9001, 9002);

    v_lines := fn_get_cart_lines('C9999');
    LOOP
        FETCH v_lines INTO v_product_id, v_product_name, v_shop_id, v_shop_name, v_quantity,
                           v_price, v_weight, v_volume, v_refrigerated;
        EXIT WHEN v_lines%NOTFOUND;
        v_rows := v_rows + 1;
        IF v_rows = 1 THEN
            -- Shop A comes first, although its product has the higher id
            v_ok := v_ok AND v_shop_name = 'Shop A' AND v_product_id = 9002 AND v_shop_id = 9002
                    AND v_quantity = 4 AND v_price = 2.5 AND v_weight = 0.5 AND v_volume = 2 AND v_refrigerated = 1
                    AND v_product_name = 'Gelado';
        ELSE
            v_ok := v_ok AND v_shop_name = 'Shop Z' AND v_product_id = 9001 AND v_quantity = 2
                    AND v_price = 10 AND v_weight = 3.2 AND v_volume = 5 AND v_refrigerated = 0;
        END IF;
    END LOOP;
    CLOSE v_lines;

    IF v_rows = 2 AND v_ok THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_lines: 2 lines ordered by shop name with the unit values');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_lines: ' || v_rows || ' rows, values ok: '
                             || CASE WHEN v_ok THEN 'yes' ELSE 'no' END);
    END IF;
    ROLLBACK;
END;
/

-- a customer with no cart, and a customer with an empty cart, get no rows
DECLARE
    v_lines      SYS_REFCURSOR;
    v_product_id PRODUCT.product_id%TYPE;
    v_name       PRODUCT.name%TYPE;
    v_shop_id    SHOP.shop_id%TYPE;
    v_shop_name  SHOP.name%TYPE;
    v_quantity   CART_ITEM.quantity%TYPE;
    v_price      PRODUCT.price%TYPE;
    v_weight     PRODUCT.weight%TYPE;
    v_volume     PRODUCT.volume%TYPE;
    v_cooling    PRODUCT.refrigerated%TYPE;
    v_no_cart    NUMBER := 0;
    v_empty_cart NUMBER := 0;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    v_lines := fn_get_cart_lines('C9999');
    LOOP
        FETCH v_lines INTO v_product_id, v_name, v_shop_id, v_shop_name, v_quantity, v_price, v_weight, v_volume, v_cooling;
        EXIT WHEN v_lines%NOTFOUND;
        v_no_cart := v_no_cart + 1;
    END LOOP;
    CLOSE v_lines;

    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    v_lines := fn_get_cart_lines('C9999');
    LOOP
        FETCH v_lines INTO v_product_id, v_name, v_shop_id, v_shop_name, v_quantity, v_price, v_weight, v_volume, v_cooling;
        EXIT WHEN v_lines%NOTFOUND;
        v_empty_cart := v_empty_cart + 1;
    END LOOP;
    CLOSE v_lines;

    IF v_no_cart = 0 AND v_empty_cart = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_lines: no cart and an empty cart give no rows');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_lines: rows ' || v_no_cart || ' (no cart), ' || v_empty_cart || ' (empty cart)');
    END IF;
    ROLLBACK;
END;
/

-- the cart of another customer is not returned
DECLARE
    v_lines      SYS_REFCURSOR;
    v_product_id PRODUCT.product_id%TYPE;
    v_name       PRODUCT.name%TYPE;
    v_shop_id    SHOP.shop_id%TYPE;
    v_shop_name  SHOP.name%TYPE;
    v_quantity   CART_ITEM.quantity%TYPE;
    v_price      PRODUCT.price%TYPE;
    v_weight     PRODUCT.weight%TYPE;
    v_volume     PRODUCT.volume%TYPE;
    v_cooling    PRODUCT.refrigerated%TYPE;
    v_rows       NUMBER := 0;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9998', 'Other Customer', 'c9998@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop Z', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 9001);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9998');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 2, 9001, 9001);

    v_lines := fn_get_cart_lines('C9999');
    LOOP
        FETCH v_lines INTO v_product_id, v_name, v_shop_id, v_shop_name, v_quantity, v_price, v_weight, v_volume, v_cooling;
        EXIT WHEN v_lines%NOTFOUND;
        v_rows := v_rows + 1;
    END LOOP;
    CLOSE v_lines;

    IF v_rows = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_lines: the cart of another customer is not returned');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_lines: ' || v_rows || ' rows of another customer');
    END IF;
    ROLLBACK;
END;
/

-- a missing customer gives -20002
DECLARE
    v_lines SYS_REFCURSOR;
BEGIN
    BEGIN
        v_lines := fn_get_cart_lines(NULL);
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_lines: no error for a missing customer');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN
                DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_lines: a missing customer gives -20002');
            ELSE
                DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_lines: ' || SQLERRM);
            END IF;
    END;
    ROLLBACK;
END;
/
