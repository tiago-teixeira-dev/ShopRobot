-- tests of fn_get_product.

SET SERVEROUTPUT ON

DECLARE
    v_product      SYS_REFCURSOR;
    v_id           PRODUCT.product_id%TYPE;
    v_name         PRODUCT.name%TYPE;
    v_description  PRODUCT.description%TYPE;
    v_price        PRODUCT.price%TYPE;
    v_weight       PRODUCT.weight%TYPE;
    v_volume       PRODUCT.volume%TYPE;
    v_refrigerated PRODUCT.refrigerated%TYPE;
    v_stock        PRODUCT.stock%TYPE;
BEGIN
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9001, 'Livro', 'Romance', 10, 3.2, 6.4, 0, 1, 5, 9001);

    v_product := fn_get_product(9001, 9001);
    FETCH v_product INTO v_id, v_name, v_description, v_price, v_weight, v_volume, v_refrigerated, v_stock;

    IF v_product%FOUND AND v_name = 'Livro' AND v_description = 'Romance' AND v_price = 10
       AND v_weight = 3.2 AND v_volume = 6.4 AND v_refrigerated = 0 AND v_stock = 5 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_product: the code gives the details of the product');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_product: ' || v_name || ', ' || v_price || ', stock ' || v_stock);
    END IF;
    CLOSE v_product;
    ROLLBACK;
END;
/

DECLARE
    v_product      SYS_REFCURSOR;
    v_id           PRODUCT.product_id%TYPE;
    v_name         PRODUCT.name%TYPE;
    v_description  PRODUCT.description%TYPE;
    v_price        PRODUCT.price%TYPE;
    v_weight       PRODUCT.weight%TYPE;
    v_volume       PRODUCT.volume%TYPE;
    v_refrigerated PRODUCT.refrigerated%TYPE;
    v_stock        PRODUCT.stock%TYPE;
BEGIN
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9002, 'Other Shop', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, stock, shop_id)
    VALUES (9003, 'Caneta', NULL, 10, 0.05, 0.1, 0, 1, 5, 9002);

    v_product := fn_get_product(9001, 9003);
    FETCH v_product INTO v_id, v_name, v_description, v_price, v_weight, v_volume, v_refrigerated, v_stock;

    IF v_product%NOTFOUND THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_product: a product of another shop gives no row');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_product: found ' || v_name);
    END IF;
    CLOSE v_product;
    ROLLBACK;
END;
/

DECLARE
    v_product SYS_REFCURSOR;
BEGIN
    v_product := fn_get_product(9001, NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_get_product: no error for a null product');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_get_product: a null product gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_get_product: unexpected error ' || SQLERRM);
        END IF;
END;
/
