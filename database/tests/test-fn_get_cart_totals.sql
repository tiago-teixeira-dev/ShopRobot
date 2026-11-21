-- tests of fn_get_cart_totals. Every block ends with ROLLBACK, so the database is left as it was.

SET SERVEROUTPUT ON

-- regular and refrigerated sums: the unit values are multiplied by the quantity of each line
DECLARE
    v_totals      SYS_REFCURSOR;
    v_price       NUMBER;
    v_reg_weight  NUMBER;
    v_reg_volume  NUMBER;
    v_ref_weight  NUMBER;
    v_ref_volume  NUMBER;
    v_rows        NUMBER := 0;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9001, 'Shop A', NULL, 1, 0);
    INSERT INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9002, 'Shop B', NULL, 1, 0);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9001, 'Livros', NULL, 10, 3.2, 5, 0, 1, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9002, 'Teclado', NULL, 10, 1.0, 8, 0, 1, 9001);
    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9003, 'Gelado', NULL, 10, 0.5, 2, 1, 1, 9002);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9001, 2, 9001, 9001);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9002, 1, 9001, 9002);
    INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (9003, 4, 9001, 9003);

    v_totals := fn_get_cart_totals('C9999');
    LOOP
        FETCH v_totals INTO v_price, v_reg_weight, v_reg_volume, v_ref_weight, v_ref_volume;
        EXIT WHEN v_totals%NOTFOUND;
        v_rows := v_rows + 1;
    END LOOP;
    CLOSE v_totals;

    -- price 20 + 10 + 40 = 70; regular 6.4 + 1.0 = 7.4 kg and 10 + 8 = 18 l; refrigerated 2.0 kg and 8 l
    IF v_rows = 1 AND v_price = 70 AND v_reg_weight = 7.4 AND v_reg_volume = 18
       AND v_ref_weight = 2 AND v_ref_volume = 8 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_totals: price and the regular and refrigerated sums, with the quantity');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_totals: ' || v_rows || ' rows, price ' || v_price || ', regular '
                             || v_reg_weight || ' kg/' || v_reg_volume || ' l, refrigerated '
                             || v_ref_weight || ' kg/' || v_ref_volume || ' l');
    END IF;
    ROLLBACK;
END;
/

-- an empty cart and an unknown customer give one row of zeros each
DECLARE
    v_totals      SYS_REFCURSOR;
    v_price       NUMBER;
    v_reg_weight  NUMBER;
    v_reg_volume  NUMBER;
    v_ref_weight  NUMBER;
    v_ref_volume  NUMBER;
    v_rows        NUMBER := 0;
    v_zeros       NUMBER := 0;
BEGIN
    INSERT INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C9999', 'Test Customer', 'c9999@test.invalid', NULL, NULL);
    INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id) VALUES (9001, SYSDATE, SYSDATE, 'C9999');

    FOR c IN (SELECT 'C9999' AS id FROM DUAL UNION ALL SELECT 'C9000' FROM DUAL) LOOP
        v_totals := fn_get_cart_totals(c.id);
        LOOP
            FETCH v_totals INTO v_price, v_reg_weight, v_reg_volume, v_ref_weight, v_ref_volume;
            EXIT WHEN v_totals%NOTFOUND;
            v_rows := v_rows + 1;
            IF v_price = 0 AND v_reg_weight = 0 AND v_reg_volume = 0 AND v_ref_weight = 0 AND v_ref_volume = 0 THEN
                v_zeros := v_zeros + 1;
            END IF;
        END LOOP;
        CLOSE v_totals;
    END LOOP;

    IF v_rows = 2 AND v_zeros = 2 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_totals: an empty cart and an unknown customer give one row of zeros each');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_totals: ' || v_rows || ' rows, ' || v_zeros || ' of zeros');
    END IF;
    ROLLBACK;
END;
/

-- a missing customer gives -20002
DECLARE
    v_totals SYS_REFCURSOR;
BEGIN
    BEGIN
        v_totals := fn_get_cart_totals('  ');
        DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_totals: no error for a missing customer');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN
                DBMS_OUTPUT.PUT_LINE('PASS fn_get_cart_totals: a missing customer gives -20002');
            ELSE
                DBMS_OUTPUT.PUT_LINE('FAIL fn_get_cart_totals: ' || SQLERRM);
            END IF;
    END;
    ROLLBACK;
END;
/
