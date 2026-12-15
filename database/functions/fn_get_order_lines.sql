-- Returns the lines of an order (USLP17, AC2): the product with its weight, volume, cooling and stock,
-- and the shop with its level and point. -20002 order id missing, -20003 order not found. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_order_lines(p_order_id IN CUSTOMER_ORDER.order_id%TYPE)
RETURN SYS_REFCURSOR
IS
    v_lines  SYS_REFCURSOR;
    v_orders NUMBER;
BEGIN
    IF TRIM(p_order_id) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The order id is required.');
    END IF;

    SELECT COUNT(*) INTO v_orders
    FROM CUSTOMER_ORDER
    WHERE order_id = p_order_id;
    IF v_orders = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Order not found: ' || p_order_id);
    END IF;

    OPEN v_lines FOR
        SELECT i.order_item_id,
               p.product_id,
               p.name AS product_name,
               i.quantity,
               p.weight,
               p.volume,
               p.refrigerated,
               p.stock,
               s.name AS shop_name,
               l.level_number AS shop_level,
               a.longitude AS shop_longitude,
               a.latitude  AS shop_latitude
        FROM ORDER_ITEM i
                 JOIN PRODUCT p ON p.product_id = i.product_id
                 JOIN SHOP s ON s.shop_id = p.shop_id
                 JOIN AREA a ON a.shop_id = s.shop_id
                 JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
        WHERE i.order_id = p_order_id
        ORDER BY i.order_item_id;

    RETURN v_lines;
END fn_get_order_lines;
/
