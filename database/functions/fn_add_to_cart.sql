-- Adds a quantity of a product to the cart of a customer and returns the quantity now in the cart (USLP11, AC5).
CREATE OR REPLACE FUNCTION fn_add_to_cart(p_customer_id IN VARCHAR2,
                                          p_product_id  IN NUMBER,
                                          p_quantity    IN NUMBER)
RETURN NUMBER
IS
    v_count    NUMBER;
    v_stock    PRODUCT.stock%TYPE;
    v_cart_id  SHOPPING_CART.cart_id%TYPE;
    v_item_id  CART_ITEM.cart_item_id%TYPE;
    v_quantity CART_ITEM.quantity%TYPE;
BEGIN
    IF TRIM(p_customer_id) IS NULL OR p_product_id IS NULL OR p_quantity IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer, the product and the quantity are required.');
    END IF;

    IF p_quantity <= 0 THEN
        RAISE_APPLICATION_ERROR(-20004, 'The quantity must be greater than 0.');
    END IF;

    SELECT COUNT(*) INTO v_count FROM CUSTOMER WHERE customer_id = p_customer_id;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20007, 'The customer ' || p_customer_id || ' does not exist.');
    END IF;

    SELECT COUNT(*) INTO v_count FROM PRODUCT WHERE product_id = p_product_id AND available = 1;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20008, 'The product ' || p_product_id || ' does not exist.');
    END IF;

    SELECT stock INTO v_stock FROM PRODUCT WHERE product_id = p_product_id;

    SELECT MIN(cart_id) INTO v_cart_id FROM SHOPPING_CART WHERE customer_id = p_customer_id;
    SELECT MIN(cart_item_id) INTO v_item_id
    FROM CART_ITEM
    WHERE cart_id = v_cart_id AND product_id = p_product_id;

    IF v_item_id IS NULL THEN
        v_quantity := p_quantity;
    ELSE
        SELECT quantity INTO v_quantity FROM CART_ITEM WHERE cart_item_id = v_item_id;
        v_quantity := v_quantity + p_quantity;
    END IF;

    IF v_quantity > v_stock THEN
        RAISE_APPLICATION_ERROR(-20004, 'Only ' || v_stock || ' units in stock.');
    END IF;

    IF v_cart_id IS NULL THEN
        SELECT NVL(MAX(cart_id), 0) + 1 INTO v_cart_id FROM SHOPPING_CART;
        INSERT INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
        VALUES (v_cart_id, SYSDATE, SYSDATE, p_customer_id);
    END IF;

    IF v_item_id IS NULL THEN
        SELECT NVL(MAX(cart_item_id), 0) + 1 INTO v_item_id FROM CART_ITEM;
        INSERT INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id)
        VALUES (v_item_id, v_quantity, v_cart_id, p_product_id);
    ELSE
        UPDATE CART_ITEM SET quantity = v_quantity WHERE cart_item_id = v_item_id;
    END IF;

    UPDATE SHOPPING_CART SET updated_at = SYSDATE WHERE cart_id = v_cart_id;
    RETURN v_quantity;
END fn_add_to_cart;
/
