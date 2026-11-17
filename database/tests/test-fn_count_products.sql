-- tests of fn_count_products.

SET SERVEROUTPUT ON

DECLARE
    v_count NUMBER;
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

    v_count := fn_count_products(9001);

    IF v_count = 3 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_count_products: 3 available products, the unavailable one is not counted');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_count_products: ' || v_count || ' products');
    END IF;
    ROLLBACK;
END;
/

DECLARE
    v_count NUMBER;
BEGIN
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Test Shop', NULL, 1, 0);

    v_count := fn_count_products(9001);

    IF v_count = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_count_products: a shop without products gives 0');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_count_products: ' || v_count || ' products');
    END IF;
    ROLLBACK;
END;
/

DECLARE
    v_count NUMBER;
BEGIN
    v_count := fn_count_products(-1);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_count_products: no error for a shop that does not exist');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20006%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_count_products: a shop that does not exist gives -20006');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_count_products: unexpected error ' || SQLERRM);
        END IF;
END;
/

DECLARE
    v_count NUMBER;
BEGIN
    v_count := fn_count_products(NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_count_products: no error for a null shop');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_count_products: a null shop gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_count_products: unexpected error ' || SQLERRM);
        END IF;
END;
/
