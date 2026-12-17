-- Returns the details of one available product of a shop; no row if the shop does not have it (USLP11).
CREATE OR REPLACE FUNCTION fn_get_product(p_shop_id    IN SHOP.shop_id%TYPE,
                                          p_product_id IN PRODUCT.product_id%TYPE)
RETURN SYS_REFCURSOR
IS
    v_product SYS_REFCURSOR;
BEGIN
    IF p_shop_id IS NULL OR p_product_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The shop and the product are required.');
    END IF;

    OPEN v_product FOR
        SELECT product_id,
               name,
               description,
               price,
               weight,
               volume,
               refrigerated,
               stock
        FROM PRODUCT
        WHERE shop_id = p_shop_id
          AND product_id = p_product_id
          AND available = 1;

    RETURN v_product;
END fn_get_product;
/
