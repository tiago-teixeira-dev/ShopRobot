-- tests of fn_save_product.

SET SERVEROUTPUT ON

-- a new product gives 1 and is saved with every value: price 10, stock 5, available
DECLARE
    v_result NUMBER;
    v_count  NUMBER;
BEGIN
    v_result := fn_save_product(1, 'Test product', 0.9, 1.4, 1, 10, 5);
    SELECT COUNT(*) INTO v_count
    FROM PRODUCT
    WHERE shop_id = 1 AND name = 'Test product'
      AND weight = 0.9 AND volume = 1.4 AND refrigerated = 1
      AND price = 10 AND stock = 5 AND available = 1;

    IF v_result = 1 AND v_count = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: a new product gives 1 and is saved with every value');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: result ' || v_result || ', rows ' || v_count);
    END IF;
    ROLLBACK;
END;
/

-- the same name again (other case) gives 0: weight, volume and cooling updated, price and stock kept
DECLARE
    v_first   NUMBER;
    v_second  NUMBER;
    v_count   NUMBER;
    v_weight  PRODUCT.weight%TYPE;
    v_volume  PRODUCT.volume%TYPE;
    v_cooling PRODUCT.refrigerated%TYPE;
    v_price   PRODUCT.price%TYPE;
    v_stock   PRODUCT.stock%TYPE;
BEGIN
    v_first := fn_save_product(1, 'Test product', 3.2, 5, 0, 10, 5);
    -- the Merchant changed the price and the stock after the first import
    UPDATE PRODUCT SET price = 25, stock = 2 WHERE shop_id = 1 AND name = 'Test product';

    v_second := fn_save_product(1, '  TEST PRODUCT ', 6.4, 10, 1, 10, 5);
    SELECT COUNT(*) INTO v_count FROM PRODUCT WHERE shop_id = 1 AND UPPER(name) = 'TEST PRODUCT';
    SELECT weight, volume, refrigerated, price, stock
    INTO v_weight, v_volume, v_cooling, v_price, v_stock
    FROM PRODUCT WHERE shop_id = 1 AND name = 'Test product';

    IF v_first = 1 AND v_second = 0 AND v_count = 1 AND v_weight = 6.4 AND v_volume = 10
       AND v_cooling = 1 AND v_price = 25 AND v_stock = 2 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: the same name gives 0, values updated, price and stock kept');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: results ' || v_first || '/' || v_second || ', rows ' || v_count
                             || ', ' || v_weight || ' kg, ' || v_volume || ' l, cooling ' || v_cooling
                             || ', price ' || v_price || ', stock ' || v_stock);
    END IF;
    ROLLBACK;
END;
/

-- the same name in another shop is another product (two products, two codes)
DECLARE
    v_first  NUMBER;
    v_second NUMBER;
    v_count  NUMBER;
BEGIN
    v_first := fn_save_product(1, 'Test product', 1, 1, 0, 10, 5);
    v_second := fn_save_product(3, 'Test product', 1, 1, 0, 10, 5);
    SELECT COUNT(DISTINCT product_id) INTO v_count FROM PRODUCT WHERE name = 'Test product';

    IF v_first = 1 AND v_second = 1 AND v_count = 2 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: the same name in two shops gives two products');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: results ' || v_first || '/' || v_second || ', products ' || v_count);
    END IF;
    ROLLBACK;
END;
/

-- a shop that does not exist gives -20006
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_save_product(999999, 'Test product', 1, 1, 0, 10, 5);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: unknown shop did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20006%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: unknown shop gives -20006');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a weight of 0 gives -20004
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_save_product(1, 'Test product', 0, 1, 0, 10, 5);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: weight 0 did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20004%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: weight 0 gives -20004');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a blank name gives -20002
DECLARE
    v_result NUMBER;
BEGIN
    v_result := fn_save_product(1, '   ', 1, 1, 0, 10, 5);
    DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: blank name did not give an error');
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        IF SQLERRM LIKE 'ORA-20002%' THEN
            DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: blank name gives -20002');
        ELSE
            DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: unexpected error ' || SQLERRM);
        END IF;
END;
/

-- a new product above 30 kg or 80 l is saved but not available: customers do not see it (forum, 05/11)
DECLARE
    v_heavy     NUMBER;
    v_big       NUMBER;
    v_available NUMBER;
BEGIN
    v_heavy := fn_save_product(1, 'Test heavy product', 30.5, 10, 0, 10, 5);
    v_big := fn_save_product(1, 'Test big product', 10, 80.5, 0, 10, 5);
    SELECT SUM(available) INTO v_available
    FROM PRODUCT
    WHERE shop_id = 1 AND name IN ('Test heavy product', 'Test big product');

    IF v_heavy = 1 AND v_big = 1 AND v_available = 0 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: a product above 30 kg or 80 l is not available');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: results ' || v_heavy || '/' || v_big
                             || ', available ' || NVL(TO_CHAR(v_available), 'none'));
    END IF;
    ROLLBACK;
END;
/

-- a product of exactly 30 kg and 80 l is available
DECLARE
    v_result    NUMBER;
    v_available PRODUCT.available%TYPE;
BEGIN
    v_result := fn_save_product(1, 'Test product at the limit', 30, 80, 0, 10, 5);
    SELECT available INTO v_available FROM PRODUCT WHERE shop_id = 1 AND name = 'Test product at the limit';

    IF v_result = 1 AND v_available = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: a product of 30 kg and 80 l is available');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: result ' || v_result || ', available ' || v_available);
    END IF;
    ROLLBACK;
END;
/

-- an update that moves a product above the limits hides it, and one that moves it back shows it again
DECLARE
    v_first  NUMBER;
    v_second NUMBER;
    v_third  NUMBER;
    v_hidden PRODUCT.available%TYPE;
    v_shown  PRODUCT.available%TYPE;
BEGIN
    v_first := fn_save_product(1, 'Test product', 5, 10, 0, 10, 5);
    v_second := fn_save_product(1, 'Test product', 36, 280, 0, 10, 5);
    SELECT available INTO v_hidden FROM PRODUCT WHERE shop_id = 1 AND name = 'Test product';
    v_third := fn_save_product(1, 'Test product', 5, 10, 0, 10, 5);
    SELECT available INTO v_shown FROM PRODUCT WHERE shop_id = 1 AND name = 'Test product';

    IF v_first = 1 AND v_second = 0 AND v_third = 0 AND v_hidden = 0 AND v_shown = 1 THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: the update hides and shows the product with its new values');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: results ' || v_first || '/' || v_second || '/' || v_third
                             || ', available ' || v_hidden || ' then ' || v_shown);
    END IF;
    ROLLBACK;
END;
/

-- a product that is in an order keeps its weight, volume and cooling (-20007); the same values are accepted
DECLARE
    v_first  NUMBER;
    v_again  NUMBER;
    v_code   VARCHAR2(20);
    v_id     PRODUCT.product_id%TYPE;
    v_order  CUSTOMER_ORDER.order_id%TYPE;
BEGIN
    v_first := fn_save_product(1, 'Test used product', 5, 10, 0, 10, 5);
    SELECT product_id INTO v_id FROM PRODUCT WHERE shop_id = 1 AND name = 'Test used product';
    SELECT MIN(order_id) INTO v_order FROM CUSTOMER_ORDER;
    INSERT INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id)
    VALUES ((SELECT NVL(MAX(order_item_id), 0) + 1 FROM ORDER_ITEM), 1, 10, NULL, v_order, v_id);

    v_again := fn_save_product(1, 'Test used product', 5, 10, 0, 12, 7);
    BEGIN
        v_first := fn_save_product(1, 'Test used product', 8, 10, 0, 12, 7);
        v_code := 'none';
    EXCEPTION
        WHEN OTHERS THEN
            v_code := CASE WHEN SQLERRM LIKE 'ORA-20007%' THEN '-20007' ELSE SQLERRM END;
    END;

    IF v_again = 0 AND v_code = '-20007' THEN
        DBMS_OUTPUT.PUT_LINE('PASS fn_save_product: product in an order keeps its weight, volume and cooling (-20007)');
    ELSE
        DBMS_OUTPUT.PUT_LINE('FAIL fn_save_product: same values gave ' || v_again || ', other weight gave ' || v_code);
    END IF;
    ROLLBACK;
END;
/
