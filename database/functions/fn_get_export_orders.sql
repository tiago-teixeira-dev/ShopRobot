-- Processed orders of a range of delivery dates (USLP18 AC1, AC2), used by JdbcOrderExportDao.findOrders.
-- An order is exported when it is ASSIGNED and delivered from p_from to the whole day of p_to (A1).
-- Returns order_id, delivery_time, customer_name and the number of robots (sub-orders with a robot, as in fn_get_export_sub_orders), by delivery time.
-- -20002 date missing; -20004 from after to. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_export_orders(p_from IN DATE,
                                                p_to   IN DATE)
RETURN SYS_REFCURSOR
IS
    v_orders SYS_REFCURSOR;
BEGIN
    IF p_from IS NULL OR p_to IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The start and the end dates are required.');
    END IF;

    IF p_from > p_to THEN
        RAISE_APPLICATION_ERROR(-20004, 'The start date cannot be after the end date.');
    END IF;

    OPEN v_orders FOR
        SELECT o.order_id,
               o.delivery_time,
               c.name AS customer_name,
               COUNT(so.sub_order_id) AS robots
        FROM CUSTOMER_ORDER o
                 JOIN CUSTOMER c ON c.customer_id = o.customer_id
                 LEFT JOIN SUB_ORDER so ON so.order_id = o.order_id AND so.robot_id IS NOT NULL
        WHERE o.order_status = 'ASSIGNED'
          AND o.delivery_time >= p_from
          AND o.delivery_time <  p_to + 1
        GROUP BY o.order_id, o.delivery_time, c.name
        ORDER BY o.delivery_time, o.order_id;

    RETURN v_orders;
END fn_get_export_orders;
/
