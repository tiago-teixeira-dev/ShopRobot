-- Saves a stop of the trip of a sub-order (USLP17, AC9, D2, D8): a shop, an elevator or the delivery spot,
-- with its level, the expected time and the battery. The stop is linked to the area of that place on its level.
-- An elevator is found by the name of the elevator: the area of that level, or, when the elevator has no area
-- on that level (A4: an elevator serves every level), its first area; the level of the stop is kept in level_number.
-- The other places are found by the name of the area on that level.
-- Returns the new stop id. -20002 value missing, -20003 sub-order or place not found,
-- -20004 invalid type or battery. No COMMIT.
CREATE OR REPLACE FUNCTION fn_add_stop(p_sub_order_id IN SUB_ORDER.sub_order_id%TYPE,
                                       p_sequence     IN STOP.sequence_number%TYPE,
                                       p_type         IN STOP.stop_type%TYPE,
                                       p_place        IN AREA.name%TYPE,
                                       p_level        IN STOP.level_number%TYPE,
                                       p_arrival      IN TIMESTAMP,
                                       p_battery      IN STOP.estimated_battery%TYPE)
RETURN STOP.stop_id%TYPE
IS
    v_sub_orders NUMBER;
    v_area_id    AREA.area_id%TYPE;
    v_new_id     STOP.stop_id%TYPE;
BEGIN
    IF p_sub_order_id IS NULL OR p_sequence IS NULL OR p_type IS NULL OR p_place IS NULL
        OR p_level IS NULL OR p_arrival IS NULL OR p_battery IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The sub-order, sequence, type, place, level, time and battery are required.');
    END IF;

    IF p_type NOT IN ('shop', 'elevator', 'delivery') THEN
        RAISE_APPLICATION_ERROR(-20004, 'Invalid stop type: ' || p_type);
    END IF;

    IF p_battery < 0 OR p_battery > 100 THEN
        RAISE_APPLICATION_ERROR(-20004, 'The battery must be between 0 and 100.');
    END IF;

    SELECT COUNT(*) INTO v_sub_orders
    FROM SUB_ORDER
    WHERE sub_order_id = p_sub_order_id;
    IF v_sub_orders = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Sub-order not found: ' || p_sub_order_id);
    END IF;

    IF p_type = 'elevator' THEN
        -- the area of the elevator on that level
        SELECT MIN(a.area_id) INTO v_area_id
        FROM AREA a
                 JOIN ELEVATOR e       ON e.elevator_id = a.elevator_id
                 JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
        WHERE e.name = p_place
          AND l.level_number = p_level;

        -- no area on that level: any area of the same elevator (A4)
        IF v_area_id IS NULL THEN
            SELECT MIN(a.area_id) INTO v_area_id
            FROM AREA a
                     JOIN ELEVATOR e ON e.elevator_id = a.elevator_id
            WHERE e.name = p_place;
        END IF;
    ELSE
        SELECT MIN(a.area_id) INTO v_area_id
        FROM AREA a
                 JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
        WHERE a.name = p_place
          AND l.level_number = p_level;
    END IF;

    IF v_area_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20003, 'Place not found on level ' || p_level || ': ' || p_place);
    END IF;

    LOCK TABLE STOP IN EXCLUSIVE MODE;
    SELECT NVL(MAX(stop_id), 0) + 1 INTO v_new_id FROM STOP;

    INSERT INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id,
                      stop_type, estimated_battery, level_number)
    VALUES (v_new_id, p_sequence, p_arrival, p_sub_order_id, v_area_id, p_type, p_battery, p_level);

    RETURN v_new_id;
END fn_add_stop;
/
