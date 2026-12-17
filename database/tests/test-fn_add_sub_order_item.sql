-- tests of fn_add_sub_order_item (USLP17).

SET SERVEROUTPUT ON

-- the whole line moves to the sub-order and its quantity leaves the stock
DECLARE
    v_result       NUMBER;
    v_sub_order_id ORDER_ITEM.sub_order_id%TYPE;
    v_stock        PRODUCT.stock%TYPE;
BEGIN
    UPDATE PRODUCT SET stock = 5 WHERE product_id = 1;
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_result := fn_add_sub_order_item(900, 1, 1);

    SELECT sub_order_id INTO v_sub_order_id FROM ORDER_ITEM WHERE order_item_id = 1;
    SELECT stock INTO v_stock FROM PRODUCT WHERE product_id = 1;

    IF v_result = 1 AND v_sub_order_id = 900 AND v_stock = 4 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_add_sub_order_item: whole line moved and stock taken out');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: sub-order ' || v_sub_order_id || ', stock ' || v_stock);
    END IF;
    ROLLBACK;
END;
/

-- part of a line goes to a new line of the sub-order and the rest stays in the old line
DECLARE
    v_result       NUMBER;
    v_old_quantity ORDER_ITEM.quantity%TYPE;
    v_new_quantity ORDER_ITEM.quantity%TYPE;
    v_stock        PRODUCT.stock%TYPE;
BEGIN
    UPDATE PRODUCT SET stock = 10 WHERE product_id = 1;
    UPDATE ORDER_ITEM SET quantity = 3 WHERE order_item_id = 1;
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_result := fn_add_sub_order_item(900, 1, 2);

    SELECT quantity INTO v_old_quantity FROM ORDER_ITEM WHERE order_item_id = 1;
    SELECT SUM(quantity) INTO v_new_quantity FROM ORDER_ITEM WHERE sub_order_id = 900 AND product_id = 1;
    SELECT stock INTO v_stock FROM PRODUCT WHERE product_id = 1;

    IF v_result = 1 AND v_old_quantity = 1 AND v_new_quantity = 2 AND v_stock = 8 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_add_sub_order_item: part of a line split into a new line');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: old ' || v_old_quantity || ', new '
            || v_new_quantity || ', stock ' || v_stock);
    END IF;
    ROLLBACK;
END;
/

-- not enough stock raises -20006
DECLARE
    v_result NUMBER;
BEGIN
    UPDATE PRODUCT SET stock = 0 WHERE product_id = 1;
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_result := fn_add_sub_order_item(900, 1, 1);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: no error without stock');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20006%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_sub_order_item: not enough stock raises -20006');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- a quantity bigger than the line raises -20004
DECLARE
    v_result NUMBER;
BEGIN
    UPDATE PRODUCT SET stock = 10 WHERE product_id = 1;
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_result := fn_add_sub_order_item(900, 1, 5);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: no error for a quantity bigger than the line');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_sub_order_item: quantity bigger than the line raises -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- an unknown line raises -20003
DECLARE
    v_result NUMBER;
BEGIN
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, 'O00069', 'R0002');

    v_result := fn_add_sub_order_item(900, 9999, 1);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: no error for an unknown line');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20003%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_sub_order_item: unknown line raises -20003');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- a missing value raises -20002
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_add_sub_order_item(NULL, NULL, NULL);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: no error for missing values');
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_sub_order_item: missing value raises -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: ' || SQLERRM);
        END IF;
END;
/

-- a line of another order raises -20004
DECLARE
    v_result NUMBER;
BEGIN
    UPDATE PRODUCT SET stock = 10 WHERE product_id = 1;
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id)
    VALUES (900, 0, 'O00069', 'R0002');
    -- the sub-order is of another order than line 1
    UPDATE SUB_ORDER SET order_id = (SELECT MIN(order_id) FROM CUSTOMER_ORDER
                                     WHERE order_id <> (SELECT order_id FROM ORDER_ITEM WHERE order_item_id = 1))
    WHERE sub_order_id = 900;

    v_result := fn_add_sub_order_item(900, 1, 1);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: no error for a line of another order');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_sub_order_item: line of another order raises -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/

-- a line already in a sub-order raises -20004
DECLARE
    v_result NUMBER;
    v_order  ORDER_ITEM.order_id%TYPE;
BEGIN
    UPDATE PRODUCT SET stock = 10 WHERE product_id = 1;
    SELECT order_id INTO v_order FROM ORDER_ITEM WHERE order_item_id = 1;
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (900, 0, v_order, 'R0002');
    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (901, 0, v_order, 'R0002');
    UPDATE ORDER_ITEM SET sub_order_id = 900 WHERE order_item_id = 1;

    v_result := fn_add_sub_order_item(901, 1, 1);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: no error for a line already in a sub-order');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_add_sub_order_item: line already in a sub-order raises -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_add_sub_order_item: ' || SQLERRM);
        END IF;
        ROLLBACK;
END;
/
