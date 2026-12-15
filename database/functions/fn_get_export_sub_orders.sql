-- Sub-orders of the processed orders of a range (USLP18 AC4, export-orders-robot.csv),
-- used by JdbcOrderExportDao.findSubOrders. Same range as fn_get_export_orders.
-- Returns order_id, sub_order_id, start_time, delivery_time, robot_id, customer_name and customer_email,
-- by order and sub-order. -20002 date missing; -20004 from after to. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_export_sub_orders(p_from IN DATE,
                                                    p_to   IN DATE)
RETURN SYS_REFCURSOR
IS
    v_sub_orders SYS_REFCURSOR;
BEGIN
    IF p_from IS NULL OR p_to IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The start and the end dates are required.');
    END IF;

    IF p_from > p_to THEN
        RAISE_APPLICATION_ERROR(-20004, 'The start date cannot be after the end date.');
    END IF;

    OPEN v_sub_orders FOR
        SELECT so.order_id,
               so.sub_order_id,
               so.start_time,
               o.delivery_time,
               so.robot_id,
               c.name  AS customer_name,
               c.email AS customer_email
        FROM SUB_ORDER so
                 JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
                 JOIN CUSTOMER c       ON c.customer_id = o.customer_id
        WHERE o.order_status = 'ASSIGNED'
          AND o.delivery_time >= p_from
          AND o.delivery_time <  p_to + 1
          AND so.robot_id IS NOT NULL
        ORDER BY so.order_id, so.sub_order_id;

    RETURN v_sub_orders;
END fn_get_export_sub_orders;
/
