-- tests of fn_add_to_cart.

SET SERVEROUTPUT ON

DECLARE
    v_result NUMBER;
    v_carts  NUMBER;
    v_lines  NUMBER;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livro', 'Romance', 10, 3.2, 6.4, 0, 1, 5, 9001);

    v_result := fn_add_to_cart('C9999', 9001, 2);
    SELECT COUNT(*) INTO v_carts FROM SHOPPING_CART WHERE customer_id = 'C9999';
    SELECT COUNT(*) INTO v_lines
    FROM CART_ITEM ci
    JOIN SHOPPING_CART c ON c.cart_id = ci.cart_id
    WHERE c.customer_id = 'C9999' AND ci.product_id = 9001 AND ci.quantity = 2;

    IF v_result = 2 AND v_carts = 1 AND v_lines = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_add_to_cart: the first product creates the cart and a line with 2 units');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: result ' || v_result || ', carts ' || v_carts || ', lines ' || v_lines);
    END IF;
    ROLLBACK;
END;
/

DECLARE
    v_first  NUMBER;
    v_second NUMBER;
    v_carts  NUMBER;
    v_lines  NUMBER;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livro', 'Romance', 10, 3.2, 6.4, 0, 1, 5, 9001);

    v_first := fn_add_to_cart('C9999', 9001, 2);
    v_second := fn_add_to_cart('C9999', 9001, 3);
    SELECT COUNT(*) INTO v_carts FROM SHOPPING_CART WHERE customer_id = 'C9999';
    SELECT COUNT(*) INTO v_lines
    FROM CART_ITEM ci
    JOIN SHOPPING_CART c ON c.cart_id = ci.cart_id
    WHERE c.customer_id = 'C9999';

    IF v_first = 2 AND v_second = 5 AND v_carts = 1 AND v_lines = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_add_to_cart: the same product adds to its line (2 + 3 = 5)');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: results ' || v_first || '/' || v_second
                             || ', carts ' || v_carts || ', lines ' || v_lines);
    END IF;
    ROLLBACK;
END;
/

DECLARE
    v_result NUMBER;
    v_carts  NUMBER;
    v_stock  PRODUCT.stock%TYPE;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livro', 'Romance', 10, 3.2, 6.4, 0, 1, 5, 9001);

    BEGIN
        v_result := fn_add_to_cart('C9999', 9001, 6);
        DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: no error for 6 units with a stock of 5');
    EXCEPTION
        WHEN OTHERS THEN
            SELECT COUNT(*) INTO v_carts FROM SHOPPING_CART WHERE customer_id = 'C9999';
            SELECT stock INTO v_stock FROM PRODUCT WHERE product_id = 9001;
            IF SQLERRM LIKE 'ORA-20004%' AND v_carts = 0 AND v_stock = 5 THEN
                DBMS_OUTPUT.PUT_LINE('PASS fn_add_to_cart: more than the stock gives -20004, no cart created');
            ELSE
                DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: ' || SQLERRM || ', carts ' || v_carts || ', stock ' || v_stock);
            END IF;
    END;
    ROLLBACK;
END;
/

DECLARE
    v_result NUMBER;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livro', 'Romance', 10, 3.2, 6.4, 0, 1, 5, 9001);

    v_result := fn_add_to_cart('C9999', 9001, 0);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: no error for a quantity of 0');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_to_cart: a quantity of 0 gives -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: unexpected error ' || SQLERRM);
        END IF;
END;
/

DECLARE
    v_result NUMBER;
BEGIN
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livro', 'Romance', 10, 3.2, 6.4, 0, 1, 5, 9001);

    v_result := fn_add_to_cart('C9998', 9001, 1);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: no error for a customer that does not exist');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20007%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_to_cart: a customer that does not exist gives -20007');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: unexpected error ' || SQLERRM);
        END IF;
END;
/

DECLARE
    v_result NUMBER;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9004, 'Lapis', NULL, 10, 0.05, 0.1, 0, 0, 5, 9001);

    v_result := fn_add_to_cart('C9999', 9004, 1);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: no error for an unavailable product');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20008%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_to_cart: an unavailable product gives -20008');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: unexpected error ' || SQLERRM);
        END IF;
END;
/

DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_add_to_cart(NULL, 9001, 1);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: no error for a null customer');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_to_cart: a null customer gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_to_cart: unexpected error ' || SQLERRM);
        END IF;
END;
/
