-- Returns the lines of the cart of a customer whose quantity is greater than the stock (USLP16).
CREATE OR REPLACE FUNCTION fn_get_stock_problems(p_customer_id IN CUSTOMER.customer_id%TYPE)
RETURN SYS_REFCURSOR
IS
    v_problems SYS_REFCURSOR;
BEGIN
    IF TRIM(p_customer_id) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer is required.');
    END IF;

    OPEN v_problems FOR
        SELECT p.product_id,
               p.name AS product_name,
               ci.quantity,
               p.stock
        FROM SHOPPING_CART c
                 JOIN CART_ITEM ci ON ci.cart_id = c.cart_id
                 JOIN PRODUCT p ON p.product_id = ci.product_id
        WHERE c.customer_id = p_customer_id
          AND ci.quantity > p.stock
        ORDER BY p.name, p.product_id;

    RETURN v_problems;
END fn_get_stock_problems;
/
