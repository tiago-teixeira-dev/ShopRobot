-- Tells if a robot is free for a whole trip (USLP17 AC6, D3), used by JdbcOrderProcessingDao.isRobotFree.
-- The robot is free when no sub-order of an ASSIGNED or IN_DELIVERY order uses it in a window that overlaps
-- [p_start, p_end]: two windows overlap when each one starts before the other ends.
-- Returns 1 (free) or 0 (reserved). -20002 value missing; -20004 start after end. No COMMIT.
CREATE OR REPLACE FUNCTION fn_is_robot_free(p_robot_id IN ROBOT.robot_id%TYPE,
                                            p_start    IN TIMESTAMP,
                                            p_end      IN TIMESTAMP)
RETURN NUMBER
IS
    v_trips NUMBER;
BEGIN
    IF TRIM(p_robot_id) IS NULL OR p_start IS NULL OR p_end IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The robot, the start and the end are required.');
    END IF;

    IF p_start > p_end THEN
        RAISE_APPLICATION_ERROR(-20004, 'The start of the window cannot be after its end.');
    END IF;

    SELECT COUNT(*) INTO v_trips
    FROM SUB_ORDER so
             JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
    WHERE so.robot_id = p_robot_id
      AND o.order_status IN ('ASSIGNED', 'IN_DELIVERY')
      AND so.start_time < p_end
      AND so.return_time > p_start;

    IF v_trips = 0 THEN
        RETURN 1;
    END IF;
    RETURN 0;
END fn_is_robot_free;
/
