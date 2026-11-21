-- Removes the whole line of a product from the cart of a customer (USLP12, AC2).
-- Returns 1 if the line was removed, 0 if the product was not in the cart. It does not commit.
CREATE OR REPLACE FUNCTION fn_remove_cart_item(p_customer_id IN VARCHAR2,
                                               p_product_id  IN NUMBER)
RETURN NUMBER
IS
    v_removed NUMBER;
BEGIN
    IF TRIM(p_customer_id) IS NULL OR p_product_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer and the product are required.');
    END IF;

    DELETE FROM CART_ITEM
    WHERE product_id = p_product_id
      AND cart_id IN (SELECT cart_id FROM SHOPPING_CART WHERE customer_id = p_customer_id);
    v_removed := SQL%ROWCOUNT;

    IF v_removed > 0 THEN
        UPDATE SHOPPING_CART SET updated_at = SYSDATE WHERE customer_id = p_customer_id;
        RETURN 1;
    END IF;
    RETURN 0;
END fn_remove_cart_item;
/
