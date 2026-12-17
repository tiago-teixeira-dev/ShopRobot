-- Returns the number of READY robots (or CHARGING with at least 20% battery, forum 07/12) of one class with no delivery in the window (USLP16).
CREATE OR REPLACE FUNCTION fn_count_free_robots(p_refrigerated IN ROBOT.refrigerated%TYPE,
                                                p_start        IN SUB_ORDER.start_time%TYPE,
                                                p_end          IN SUB_ORDER.return_time%TYPE)
RETURN NUMBER
IS
    v_free NUMBER;
BEGIN
    IF p_refrigerated IS NULL OR p_start IS NULL OR p_end IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The class of robot, the start and the end are required.');
    END IF;

    IF p_refrigerated NOT IN (0, 1) THEN
        RAISE_APPLICATION_ERROR(-20004, 'The class of robot must be 0 (regular) or 1 (refrigerated).');
    END IF;

    IF p_start > p_end THEN
        RAISE_APPLICATION_ERROR(-20004, 'The start of the window cannot be after its end.');
    END IF;

    SELECT COUNT(*) INTO v_free
    FROM ROBOT r
    WHERE (r.robot_state = 'READY' OR (r.robot_state = 'CHARGING' AND r.battery_level >= 20))
      AND r.station_id IS NOT NULL
      AND r.max_weight <= 30
      AND r.max_volume <= 80
      AND r.refrigerated = p_refrigerated
      -- Busy if a sub-order of an ASSIGNED or IN_DELIVERY order overlaps the window
      AND NOT EXISTS (SELECT 1
                      FROM SUB_ORDER so
                               JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
                      WHERE so.robot_id = r.robot_id
                        AND o.order_status IN ('ASSIGNED', 'IN_DELIVERY')
                        AND so.start_time < p_end
                        AND so.return_time > p_start);

    RETURN v_free;
END fn_count_free_robots;
/
