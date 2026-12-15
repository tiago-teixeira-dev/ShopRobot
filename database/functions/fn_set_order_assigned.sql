-- Marks a processed order as ASSIGNED (USLP17, AC7) after its sub-orders, lines and stops are saved,
-- and removes its old sub-orders without a robot that were left with no lines.
-- Returns 1. -20002 order id missing, -20003 order not found, -20004 order not PENDING. No COMMIT.
CREATE OR REPLACE FUNCTION fn_set_order_assigned(p_order_id IN CUSTOMER_ORDER.order_id%TYPE)
RETURN NUMBER
IS
    v_orders NUMBER;
    v_status CUSTOMER_ORDER.order_status%TYPE;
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

    SELECT order_status INTO v_status
    FROM CUSTOMER_ORDER
    WHERE order_id = p_order_id;
    IF v_status <> 'PENDING' THEN
        RAISE_APPLICATION_ERROR(-20004, 'The order is not in verification: ' || p_order_id);
    END IF;

    DELETE FROM SUB_ORDER s
    WHERE s.order_id = p_order_id
      AND s.robot_id IS NULL
      AND NOT EXISTS (SELECT 1 FROM ORDER_ITEM i WHERE i.sub_order_id = s.sub_order_id)
      AND NOT EXISTS (SELECT 1 FROM STOP st WHERE st.sub_order_id = s.sub_order_id);

    UPDATE CUSTOMER_ORDER
    SET order_status = 'ASSIGNED'
    WHERE order_id = p_order_id;

    RETURN 1;
END fn_set_order_assigned;
/
