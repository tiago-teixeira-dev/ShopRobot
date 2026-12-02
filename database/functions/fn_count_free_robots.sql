-- Number of robots of one class that are free for a whole delivery (USLP16, AC7, D8), used by JdbcOrderDao.countFreeRobots.
-- A robot counts if it is READY, has a station, carries at most 30 kg and 80 l, is of the class asked
-- and has no reservation that overlaps the window: a sub-order of an ASSIGNED or IN_DELIVERY order whose
-- [start_time, return_time] starts before the window ends and ends after it starts.
-- Orders still PENDING do not reserve robots (A6).
-- -20002 value missing; -20004 class not 0/1 or start after end. No COMMIT.
CREATE OR REPLACE FUNCTION fn_count_free_robots(p_refrigerated IN NUMBER,
                                                p_start        IN TIMESTAMP,
                                                p_end          IN TIMESTAMP)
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
    WHERE r.robot_state = 'READY'
      AND r.station_id IS NOT NULL
      AND r.max_weight <= 30
      AND r.max_volume <= 80
      AND r.refrigerated = p_refrigerated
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
