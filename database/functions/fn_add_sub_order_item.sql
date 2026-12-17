-- Puts p_quantity units of an order line in a sub-order and takes them out of the stock
-- (USLP17, AC7, D12). The whole line moves to the sub-order; part of a line (an item split
-- between robots) becomes a new line of the sub-order and the rest stays in the old line.
-- Returns 1. -20002 value missing, -20003 sub-order or line not found,
-- -20004 quantity not between 1 and the quantity of the line, the line belongs to another order than the
-- sub-order, or the line is already in a sub-order; -20006 not enough stock. No COMMIT.
CREATE OR REPLACE FUNCTION fn_add_sub_order_item(p_sub_order_id  IN SUB_ORDER.sub_order_id%TYPE,
                                                 p_order_item_id IN ORDER_ITEM.order_item_id%TYPE,
                                                 p_quantity      IN ORDER_ITEM.quantity%TYPE)
RETURN NUMBER
IS
    v_sub_orders NUMBER;
    v_items      NUMBER;
    v_quantity   ORDER_ITEM.quantity%TYPE;
    v_price      ORDER_ITEM.unit_price%TYPE;
    v_order_id   ORDER_ITEM.order_id%TYPE;
    v_product_id ORDER_ITEM.product_id%TYPE;
    v_stock      PRODUCT.stock%TYPE;
    v_new_id     ORDER_ITEM.order_item_id%TYPE;
    v_current_sub ORDER_ITEM.sub_order_id%TYPE;
    v_sub_order_of SUB_ORDER.order_id%TYPE;
BEGIN
    IF p_sub_order_id IS NULL OR p_order_item_id IS NULL OR p_quantity IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The sub-order, the line and the quantity are required.');
    END IF;

    SELECT COUNT(*) INTO v_sub_orders
    FROM SUB_ORDER
    WHERE sub_order_id = p_sub_order_id;
    IF v_sub_orders = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Sub-order not found: ' || p_sub_order_id);
    END IF;

    SELECT COUNT(*) INTO v_items
    FROM ORDER_ITEM
    WHERE order_item_id = p_order_item_id;
    IF v_items = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Order line not found: ' || p_order_item_id);
    END IF;

    SELECT quantity, unit_price, order_id, product_id, sub_order_id
    INTO v_quantity, v_price, v_order_id, v_product_id, v_current_sub
    FROM ORDER_ITEM
    WHERE order_item_id = p_order_item_id;

    SELECT order_id INTO v_sub_order_of
    FROM SUB_ORDER
    WHERE sub_order_id = p_sub_order_id;

    IF p_quantity < 1 OR p_quantity > v_quantity THEN
        RAISE_APPLICATION_ERROR(-20004, 'The quantity must be between 1 and ' || v_quantity || '.');
    END IF;

    IF v_order_id <> v_sub_order_of THEN
        RAISE_APPLICATION_ERROR(-20004, 'The line belongs to another order.');
    END IF;

    IF v_current_sub IS NOT NULL THEN
        RAISE_APPLICATION_ERROR(-20004, 'The line is already in a sub-order.');
    END IF;

    SELECT stock INTO v_stock
    FROM PRODUCT
    WHERE product_id = v_product_id;
    IF v_stock < p_quantity THEN
        RAISE_APPLICATION_ERROR(-20006, 'Not enough stock of product ' || v_product_id || '.');
    END IF;

    IF p_quantity = v_quantity THEN
        UPDATE ORDER_ITEM
        SET sub_order_id = p_sub_order_id
        WHERE order_item_id = p_order_item_id;
    ELSE
        UPDATE ORDER_ITEM
        SET quantity = quantity - p_quantity
        WHERE order_item_id = p_order_item_id;

        LOCK TABLE ORDER_ITEM IN EXCLUSIVE MODE;
        SELECT NVL(MAX(order_item_id), 0) + 1 INTO v_new_id FROM ORDER_ITEM;

        INSERT INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id)
        VALUES (v_new_id, p_quantity, v_price, p_sub_order_id, v_order_id, v_product_id);
    END IF;

    UPDATE PRODUCT
    SET stock = stock - p_quantity
    WHERE product_id = v_product_id;

    RETURN 1;
END fn_add_sub_order_item;
/
