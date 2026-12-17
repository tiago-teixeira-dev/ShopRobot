-- Creates a PENDING order from the cart of a customer, empties the cart and returns the order id (USLP16).
CREATE OR REPLACE FUNCTION fn_create_order(p_customer_id   IN CUSTOMER.customer_id%TYPE,
                                           p_created_at    IN CUSTOMER_ORDER.created_at%TYPE,
                                           p_delivery_time IN CUSTOMER_ORDER.delivery_time%TYPE)
RETURN CUSTOMER_ORDER.order_id%TYPE
IS
    v_count    NUMBER;
    v_next     NUMBER;
    v_area_id  CUSTOMER.delivery_area_id%TYPE;
    v_cart_id  SHOPPING_CART.cart_id%TYPE;
    v_product  PRODUCT.name%TYPE;
    v_order_id CUSTOMER_ORDER.order_id%TYPE;
    v_item_id  ORDER_ITEM.order_item_id%TYPE;
BEGIN
    IF TRIM(p_customer_id) IS NULL OR p_created_at IS NULL OR p_delivery_time IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer, the creation time and the delivery time are required.');
    END IF;

    LOCK TABLE CUSTOMER_ORDER IN EXCLUSIVE MODE;
    LOCK TABLE ORDER_ITEM IN EXCLUSIVE MODE;

    SELECT COUNT(*), MIN(delivery_area_id) INTO v_count, v_area_id
    FROM CUSTOMER
    WHERE customer_id = p_customer_id;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'The customer ' || p_customer_id || ' does not exist.');
    END IF;
    IF v_area_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20004, 'The customer has no delivery spot.');
    END IF;

    IF p_delivery_time < p_created_at THEN
        RAISE_APPLICATION_ERROR(-20004, 'The delivery time cannot be before the creation time.');
    END IF;

    SELECT MIN(cart_id) INTO v_cart_id
    FROM SHOPPING_CART
    WHERE customer_id = p_customer_id;

    SELECT COUNT(*) INTO v_count
    FROM CART_ITEM
    WHERE cart_id = v_cart_id;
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

    -- Order id 'O' + 5 digits: number of orders + 1, moving on while that id is used
    SELECT COUNT(*) + 1 INTO v_next
    FROM CUSTOMER_ORDER;

    v_count := 1;
    WHILE v_count > 0 LOOP
        IF v_next > 99999 THEN
            RAISE_APPLICATION_ERROR(-20004, 'There are no more order ids available.');
        END IF;
        v_order_id := 'O' || TO_CHAR(v_next, 'FM00000');

        SELECT COUNT(*) INTO v_count
        FROM CUSTOMER_ORDER
        WHERE order_id = v_order_id;
        v_next := v_next + 1;
    END LOOP;

    INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES (v_order_id, p_created_at, p_delivery_time, NULL, 'PENDING', v_area_id, p_customer_id);

    SELECT NVL(MAX(order_item_id), 0) INTO v_item_id
    FROM ORDER_ITEM;

    FOR rec IN (SELECT ci.product_id,
                       ci.quantity,
                       p.price
                FROM CART_ITEM ci
                         JOIN PRODUCT p ON p.product_id = ci.product_id
                WHERE ci.cart_id = v_cart_id
                ORDER BY ci.cart_item_id) LOOP
        v_item_id := v_item_id + 1;

        INSERT INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id)
        VALUES (v_item_id, rec.quantity, rec.price, NULL, v_order_id, rec.product_id);
    END LOOP;

    DELETE FROM CART_ITEM
    WHERE cart_id = v_cart_id;

    UPDATE SHOPPING_CART
    SET updated_at = SYSDATE
    WHERE cart_id = v_cart_id;

    RETURN v_order_id;
END fn_create_order;
/
