-- Lines of the shopping cart of a customer, with the unit price, weight and volume of each product (USLP12, AC1).
-- Ordered by shop name and product code; no row if the customer has no cart or it is empty.
-- -20002 customer missing.
CREATE OR REPLACE FUNCTION fn_get_cart_lines(p_customer_id IN SHOPPING_CART.customer_id%TYPE)
RETURN SYS_REFCURSOR
IS
    v_lines SYS_REFCURSOR;
BEGIN
    IF TRIM(p_customer_id) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer is required.');
    END IF;

    OPEN v_lines FOR
        SELECT p.product_id,
               p.name AS product_name,
               s.shop_id,
               s.name AS shop_name,
               ci.quantity,
               p.price,
               p.weight,
               p.volume,
               p.refrigerated
        FROM SHOPPING_CART c
        JOIN CART_ITEM ci ON ci.cart_id = c.cart_id
        JOIN PRODUCT p    ON p.product_id = ci.product_id
        JOIN SHOP s       ON s.shop_id = p.shop_id
        WHERE c.customer_id = p_customer_id
        ORDER BY s.name, s.shop_id, p.product_id;

    RETURN v_lines;
END fn_get_cart_lines;
/
