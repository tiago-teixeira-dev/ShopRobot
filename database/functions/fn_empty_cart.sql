-- Removes every line of the cart of a customer (USLP12, AC3); the cart itself stays.
-- Returns the number of lines removed (0 if the cart is empty or does not exist).
-- -20002 customer missing. No COMMIT.
CREATE OR REPLACE FUNCTION fn_empty_cart(p_customer_id IN SHOPPING_CART.customer_id%TYPE)
RETURN NUMBER
IS
    v_removed NUMBER;
BEGIN
    IF TRIM(p_customer_id) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer is required.');
    END IF;

    DELETE FROM CART_ITEM
    WHERE cart_id IN (SELECT cart_id
                      FROM SHOPPING_CART
                      WHERE customer_id = p_customer_id);
    v_removed := SQL%ROWCOUNT;

    IF v_removed > 0 THEN
        UPDATE SHOPPING_CART
        SET updated_at = SYSDATE
        WHERE customer_id = p_customer_id;
    END IF;

    RETURN v_removed;
END fn_empty_cart;
/
