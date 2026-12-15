-- Returns the orders in verification and processing (USLP17, AC1): the PENDING orders,
-- with the customer, the times and the delivery spot (its name, level and point),
-- the earliest delivery time first. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_orders_to_process
RETURN SYS_REFCURSOR
IS
    v_orders SYS_REFCURSOR;
BEGIN
    OPEN v_orders FOR
        SELECT o.order_id,
               cu.name  AS customer_name,
               cu.email AS customer_email,
               o.created_at,
               o.delivery_time,
               a.name   AS spot_name,
               l.level_number AS spot_level,
               a.longitude AS spot_longitude,
               a.latitude  AS spot_latitude
        FROM CUSTOMER_ORDER o
                 JOIN CUSTOMER cu ON cu.customer_id = o.customer_id
                 JOIN AREA a ON a.area_id = o.area_id
                 JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
        WHERE o.order_status = 'PENDING'
        ORDER BY o.delivery_time, o.order_id;

    RETURN v_orders;
END fn_get_orders_to_process;
/
