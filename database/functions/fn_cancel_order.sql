-- Cancels an order that cannot be fulfilled (USLP17, AC8, D13) and keeps the reason told to the customer.
-- Returns 1. -20002 value missing, -20003 order not found, -20004 order not PENDING. No COMMIT.
CREATE OR REPLACE FUNCTION fn_cancel_order(p_order_id IN CUSTOMER_ORDER.order_id%TYPE,
                                           p_reason   IN CUSTOMER_ORDER.cancel_reason%TYPE)
RETURN NUMBER
IS
    v_orders NUMBER;
    v_status CUSTOMER_ORDER.order_status%TYPE;
BEGIN
    IF TRIM(p_order_id) IS NULL OR TRIM(p_reason) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The order id and the reason are required.');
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

    UPDATE CUSTOMER_ORDER
    SET order_status = 'CANCELLED',
        cancel_reason = p_reason
    WHERE order_id = p_order_id;

    RETURN 1;
END fn_cancel_order;
/
