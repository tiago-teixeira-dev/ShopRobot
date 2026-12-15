-- Stops of the sub-orders of the processed orders of a range (USLP18 AC5, export-route.csv),
-- used by JdbcOrderExportDao.findStops. Same range as fn_get_export_orders.
-- The name of an elevator stop is the name of the elevator; the others the name of the area.
-- The level is the level saved in the stop (USLP17); an old stop without it has the level of its area.
-- Returns order_id, sub_order_id, stop_order, location_type, location_name, level_number, longitude,
-- latitude and expected_time, by order, sub-order and stop (up to the delivery: the return stops
-- saved by USLP17 are left out; a sub-order without a delivery stop gives no rows).
-- -20002 date missing; -20004 from after to. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_export_stops(p_from IN DATE,
                                               p_to   IN DATE)
RETURN SYS_REFCURSOR
IS
    v_stops SYS_REFCURSOR;
BEGIN
    IF p_from IS NULL OR p_to IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The start and the end dates are required.');
    END IF;

    IF p_from > p_to THEN
        RAISE_APPLICATION_ERROR(-20004, 'The start date cannot be after the end date.');
    END IF;

    OPEN v_stops FOR
        SELECT so.order_id,
               s.sub_order_id,
               s.sequence_number    AS stop_order,
               s.stop_type          AS location_type,
               NVL(e.name, a.name)  AS location_name,
               NVL(s.level_number, l.level_number) AS level_number,
               a.longitude,
               a.latitude,
               s.estimated_arrival  AS expected_time
        FROM STOP s
                 JOIN SUB_ORDER so     ON so.sub_order_id = s.sub_order_id
                 JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
                 JOIN AREA a           ON a.area_id = s.area_id
                 JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
                 LEFT JOIN ELEVATOR e  ON e.elevator_id = a.elevator_id
                                      AND s.stop_type = 'elevator'
                 -- the last stop of each sub-order is its delivery stop
                 JOIN (SELECT sub_order_id,
                              MAX(sequence_number) AS last_sequence
                       FROM STOP
                       WHERE stop_type = 'delivery'
                       GROUP BY sub_order_id) d ON d.sub_order_id = s.sub_order_id
        WHERE o.order_status = 'ASSIGNED'
          AND o.delivery_time >= p_from
          AND o.delivery_time <  p_to + 1
          AND s.sequence_number <= d.last_sequence
        ORDER BY so.order_id, s.sub_order_id, s.sequence_number;

    RETURN v_stops;
END fn_get_export_stops;
/
