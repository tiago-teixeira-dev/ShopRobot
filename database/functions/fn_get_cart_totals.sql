-- Totals of the shopping cart of a customer, always one row (USLP12, AC1): the price and the weight and
-- volume of the regular and of the refrigerated products (unit value x quantity of each line).
-- All the values are zero if the cart is empty or does not exist. -20002 customer missing.
CREATE OR REPLACE FUNCTION fn_get_cart_totals(p_customer_id IN SHOPPING_CART.customer_id%TYPE)
RETURN SYS_REFCURSOR
IS
    v_totals SYS_REFCURSOR;
BEGIN
    IF TRIM(p_customer_id) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer is required.');
    END IF;

    OPEN v_totals FOR
        SELECT NVL(SUM(p.price * ci.quantity), 0) AS total_price,
               NVL(SUM(CASE WHEN p.refrigerated = 0 THEN p.weight * ci.quantity END), 0) AS regular_weight,
               NVL(SUM(CASE WHEN p.refrigerated = 0 THEN p.volume * ci.quantity END), 0) AS regular_volume,
               NVL(SUM(CASE WHEN p.refrigerated = 1 THEN p.weight * ci.quantity END), 0) AS refrigerated_weight,
               NVL(SUM(CASE WHEN p.refrigerated = 1 THEN p.volume * ci.quantity END), 0) AS refrigerated_volume
        FROM SHOPPING_CART c
        JOIN CART_ITEM ci ON ci.cart_id = c.cart_id
        JOIN PRODUCT p    ON p.product_id = ci.product_id
        WHERE c.customer_id = p_customer_id;

    RETURN v_totals;
END fn_get_cart_totals;
/
