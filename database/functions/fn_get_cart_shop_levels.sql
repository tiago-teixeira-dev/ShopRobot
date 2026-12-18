-- Shops that have products in the cart of a customer, with the lowest level of their areas (USLP12, AC6).
-- One row per shop; the level is null if the shop has no area (it is still a visit).
-- -20002 customer missing.
CREATE OR REPLACE FUNCTION fn_get_cart_shop_levels(p_customer_id IN SHOPPING_CART.customer_id%TYPE)
RETURN SYS_REFCURSOR
IS
    v_shops SYS_REFCURSOR;
BEGIN
    IF TRIM(p_customer_id) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer is required.');
    END IF;

    OPEN v_shops FOR
        SELECT s.shop_id,
               s.name AS shop_name,
               MIN(l.level_number) AS level_number
        FROM SHOPPING_CART c
        JOIN CART_ITEM ci           ON ci.cart_id = c.cart_id
        JOIN PRODUCT p              ON p.product_id = ci.product_id
        JOIN SHOP s                 ON s.shop_id = p.shop_id
        LEFT JOIN AREA a            ON a.shop_id = s.shop_id
        LEFT JOIN SHOPPING_LEVEL l  ON l.level_id = a.level_id
        WHERE c.customer_id = p_customer_id
        GROUP BY s.shop_id, s.name
        ORDER BY s.name, s.shop_id;

    RETURN v_shops;
END fn_get_cart_shop_levels;
/
