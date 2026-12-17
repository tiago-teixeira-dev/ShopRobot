-- Returns the available products of a shop whose name starts with the prefix, ignoring case (USLP11).
CREATE OR REPLACE FUNCTION fn_find_products(p_shop_id IN SHOP.shop_id%TYPE,
                                            p_prefix  IN PRODUCT.name%TYPE)
RETURN SYS_REFCURSOR
IS
    v_count    NUMBER;
    v_products SYS_REFCURSOR;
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

    OPEN v_products FOR
        SELECT product_id,
               name
        FROM PRODUCT
        WHERE shop_id = p_shop_id
          AND available = 1
          -- SUBSTR and not LIKE, so a % or _ in the prefix is a normal character
          AND (TRIM(p_prefix) IS NULL
               OR UPPER(SUBSTR(name, 1, LENGTH(TRIM(p_prefix)))) = UPPER(TRIM(p_prefix)))
        ORDER BY name, product_id;

    RETURN v_products;
END fn_find_products;
/
