-- Returns the number of available products of a shop (USLP11).
CREATE OR REPLACE FUNCTION fn_count_products(p_shop_id IN SHOP.shop_id%TYPE)
RETURN NUMBER
IS
    v_count NUMBER;
BEGIN
    IF p_shop_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The shop is required.');
    END IF;

    SELECT COUNT(*) INTO v_count
    FROM SHOP
    WHERE shop_id = p_shop_id;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20006, 'The shop ' || p_shop_id || ' does not exist.');
    END IF;

    SELECT COUNT(*) INTO v_count
    FROM PRODUCT
    WHERE shop_id = p_shop_id
      AND available = 1;

    RETURN v_count;
END fn_count_products;
/
