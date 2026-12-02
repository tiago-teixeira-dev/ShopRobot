-- Creates the order of the cart of a customer (USLP16, AC8, D9), used by JdbcOrderDao.createOrder.
-- The order is saved in verification and processing (PENDING) at the customer's delivery spot, with one
-- ORDER_ITEM per cart line (price of the product now, no sub-order), and the cart is emptied (A3).
-- The stock is checked again but not taken out (A2).
-- The new id is 'O' + 5 digits: the number of orders + 1, moving on while that id is used (D3). Returns the new id.
-- -20002 value missing; -20003 customer not found or empty cart; -20004 no delivery spot or delivery time
-- before the creation time; -20006 not enough stock. No COMMIT: the DAO runs it in one transaction.
CREATE OR REPLACE FUNCTION fn_create_order(p_customer_id   IN VARCHAR2,
                                           p_created_at    IN TIMESTAMP,
                                           p_delivery_time IN TIMESTAMP)
RETURN VARCHAR2
IS
    v_count       NUMBER;
    v_next        NUMBER;
    v_area_id     CUSTOMER.delivery_area_id%TYPE;
    v_cart_id     SHOPPING_CART.cart_id%TYPE;
    v_product     PRODUCT.name%TYPE;
    v_order_id    CUSTOMER_ORDER.order_id%TYPE;
    v_cart_item   CART_ITEM.cart_item_id%TYPE;
    v_item_id     ORDER_ITEM.order_item_id%TYPE;
    v_product_id  PRODUCT.product_id%TYPE;
    v_quantity    CART_ITEM.quantity%TYPE;
    v_price       PRODUCT.price%TYPE;
BEGIN
    IF TRIM(p_customer_id) IS NULL OR p_created_at IS NULL OR p_delivery_time IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer, the creation time and the delivery time are required.');
    END IF;

    SELECT COUNT(*) INTO v_count FROM CUSTOMER WHERE customer_id = p_customer_id;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'The customer ' || p_customer_id || ' does not exist.');
    END IF;

    SELECT delivery_area_id INTO v_area_id FROM CUSTOMER WHERE customer_id = p_customer_id;
    IF v_area_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20004, 'The customer has no delivery spot.');
    END IF;

    IF p_delivery_time < p_created_at THEN
        RAISE_APPLICATION_ERROR(-20004, 'The delivery time cannot be before the creation time.');
    END IF;

    SELECT MIN(cart_id) INTO v_cart_id FROM SHOPPING_CART WHERE customer_id = p_customer_id;
    SELECT COUNT(*) INTO v_count FROM CART_ITEM WHERE cart_id = v_cart_id;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'The cart is empty.');
    END IF;

    SELECT COUNT(*), MIN(p.name) INTO v_count, v_product
    FROM CART_ITEM ci
    JOIN PRODUCT p ON p.product_id = ci.product_id
    WHERE ci.cart_id = v_cart_id
      AND ci.quantity > p.stock;
    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20006, 'There is not enough stock of ' || v_product || '.');
    END IF;

    -- Lock the tables so two checkouts at the same time cannot get the same ids
    LOCK TABLE CUSTOMER_ORDER IN EXCLUSIVE MODE;
    LOCK TABLE ORDER_ITEM IN EXCLUSIVE MODE;

    SELECT COUNT(*) INTO v_next FROM CUSTOMER_ORDER;
    v_next := v_next + 1;
    v_order_id := 'O' || TO_CHAR(v_next, 'FM00000');

    SELECT COUNT(*) INTO v_count FROM CUSTOMER_ORDER WHERE order_id = v_order_id;
    WHILE v_count > 0 LOOP
        v_next := v_next + 1;
        v_order_id := 'O' || TO_CHAR(v_next, 'FM00000');
        SELECT COUNT(*) INTO v_count FROM CUSTOMER_ORDER WHERE order_id = v_order_id;
    END LOOP;

    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES (v_order_id, p_created_at, p_delivery_time, NULL, 'PENDING', v_area_id, p_customer_id);

    -- One item per cart line, from the lowest cart line id to the highest
    SELECT NVL(MAX(order_item_id), 0) INTO v_item_id FROM ORDER_ITEM;
    SELECT MIN(cart_item_id) INTO v_cart_item FROM CART_ITEM WHERE cart_id = v_cart_id;
    WHILE v_cart_item IS NOT NULL LOOP
        SELECT ci.product_id, ci.quantity, p.price INTO v_product_id, v_quantity, v_price
        FROM CART_ITEM ci
        JOIN PRODUCT p ON p.product_id = ci.product_id
        WHERE ci.cart_item_id = v_cart_item;

        v_item_id := v_item_id + 1;
        INSERT INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id)
        VALUES (v_item_id, v_quantity, v_price, NULL, v_order_id, v_product_id);

        SELECT MIN(cart_item_id) INTO v_cart_item
        FROM CART_ITEM
        WHERE cart_id = v_cart_id AND cart_item_id > v_cart_item;
    END LOOP;

    DELETE FROM CART_ITEM WHERE cart_id = v_cart_id;
    UPDATE SHOPPING_CART SET updated_at = SYSDATE WHERE cart_id = v_cart_id;

    RETURN v_order_id;
END fn_create_order;
/
