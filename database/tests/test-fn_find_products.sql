-- tests of fn_find_products.

SET SERVEROUTPUT ON

DECLARE
    v_products SYS_REFCURSOR;
    v_id       PRODUCT.product_id%TYPE;
    v_name     PRODUCT.name%TYPE;
    v_names    VARCHAR2(400);
BEGIN
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livro', 'Romance', 10, 3.2, 6.4, 0, 1, 5, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9002, 'Lindt', NULL, 10, 0.1, 0.2, 1, 1, 5, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9003, 'Caneta', NULL, 10, 0.05, 0.1, 0, 1, 5, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9004, 'Lapis', NULL, 10, 0.05, 0.1, 0, 0, 5, 9001);

    v_products := fn_find_products(9001, '');
    LOOP
        FETCH v_products INTO v_id, v_name;
        EXIT WHEN v_products%NOTFOUND;
        IF v_names IS NULL THEN
            v_names := v_name;
        ELSE
            v_names := v_names || ',' || v_name;
        END IF;
    END LOOP;
    CLOSE v_products;

    IF v_names = 'Caneta,Lindt,Livro' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_products: an empty prefix gives every available product by name');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_products: ' || v_names);
    END IF;
    ROLLBACK;
END;
/

DECLARE
    v_products SYS_REFCURSOR;
    v_id       PRODUCT.product_id%TYPE;
    v_name     PRODUCT.name%TYPE;
    v_names    VARCHAR2(400);
BEGIN
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livro', 'Romance', 10, 3.2, 6.4, 0, 1, 5, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9002, 'Lindt', NULL, 10, 0.1, 0.2, 1, 1, 5, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9003, 'Caneta', NULL, 10, 0.05, 0.1, 0, 1, 5, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9004, 'Lapis', NULL, 10, 0.05, 0.1, 0, 0, 5, 9001);

    v_products := fn_find_products(9001, ' li ');
    LOOP
        FETCH v_products INTO v_id, v_name;
        EXIT WHEN v_products%NOTFOUND;
        IF v_names IS NULL THEN
            v_names := v_name;
        ELSE
            v_names := v_names || ',' || v_name;
        END IF;
    END LOOP;
    CLOSE v_products;

    IF v_names = 'Lindt,Livro' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_products: "li" finds Lindt and Livro, not Caneta');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_products: ' || v_names);
    END IF;
    ROLLBACK;
END;
/

DECLARE
    v_products SYS_REFCURSOR;
    v_id       PRODUCT.product_id%TYPE;
    v_name     PRODUCT.name%TYPE;
    v_rows     NUMBER := 0;
BEGIN
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livro', 'Romance', 10, 3.2, 6.4, 0, 1, 5, 9001);

    v_products := fn_find_products(9001, 'xyz');
    LOOP
        FETCH v_products INTO v_id, v_name;
        EXIT WHEN v_products%NOTFOUND;
        v_rows := v_rows + 1;
    END LOOP;
    CLOSE v_products;

    IF v_rows = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_products: a prefix that matches nothing gives no row');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_products: ' || v_rows || ' rows');
    END IF;
    ROLLBACK;
END;
/

DECLARE
    v_products SYS_REFCURSOR;
BEGIN
    v_products := fn_find_products(-1, '');
    DBMS_OUTPUT.PUT_LINE('FAIL fn_find_products: no error for a shop that does not exist');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20006%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_find_products: a shop that does not exist gives -20006');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_find_products: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a % or _ in the prefix is a normal character, not a wildcard
DECLARE
    v_products SYS_REFCURSOR;
    v_id       PRODUCT.product_id%TYPE;
    v_name     PRODUCT.name%TYPE;
    v_names    VARCHAR2(400);
BEGIN
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Promo 50%', NULL, 10, 1, 1, 0, 1, 5, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9002, 'Promo 500', NULL, 10, 1, 1, 0, 1, 5, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9003, 'Lindt', NULL, 10, 1, 1, 0, 1, 5, 9001);

    v_products := fn_find_products(9001, 'promo 50%');
    LOOP
        FETCH v_products INTO v_id, v_name;
        EXIT WHEN v_products%NOTFOUND;
        IF v_names IS NULL THEN
            v_names := v_name;
        ELSE
            v_names := v_names || ',' || v_name;
        END IF;
    END LOOP;
    CLOSE v_products;

    v_products := fn_find_products(9001, 'L_');
    FETCH v_products INTO v_id, v_name;
    IF v_products%FOUND THEN
        v_names := v_names || ',' || v_name;
    END IF;
    CLOSE v_products;

    IF v_names = 'Promo 50%' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_find_products: % and _ in the prefix are normal characters');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_find_products: ' || v_names);
    END IF;
    ROLLBACK;
END;
/
