-- Creates a sub-order of an order with its robot and trip (USLP17, AC7, D3): the robot is
-- reserved from p_start (it leaves its station) to p_return (it is back).
-- Returns the new sub-order id. -20002 value missing, -20003 order or robot not found,
-- -20004 return before the start. No COMMIT.
CREATE OR REPLACE FUNCTION fn_create_sub_order(p_order_id     IN CUSTOMER_ORDER.order_id%TYPE,
                                               p_robot_id     IN ROBOT.robot_id%TYPE,
                                               p_refrigerated IN SUB_ORDER.refrigerated%TYPE,
                                               p_start        IN TIMESTAMP,
                                               p_return       IN TIMESTAMP)
RETURN SUB_ORDER.sub_order_id%TYPE
IS
    v_orders NUMBER;
    v_robots NUMBER;
    v_new_id SUB_ORDER.sub_order_id%TYPE;
BEGIN
    IF p_order_id IS NULL OR p_robot_id IS NULL OR p_refrigerated IS NULL
        OR p_start IS NULL OR p_return IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The order, robot, cooling and trip times are required.');
    END IF;

    IF p_return < p_start THEN
        RAISE_APPLICATION_ERROR(-20004, 'The robot cannot be back before it leaves.');
    END IF;

    SELECT COUNT(*) INTO v_orders
    FROM CUSTOMER_ORDER
    WHERE order_id = p_order_id;
    IF v_orders = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Order not found: ' || p_order_id);
    END IF;

    SELECT COUNT(*) INTO v_robots
    FROM ROBOT
    WHERE robot_id = p_robot_id;
    IF v_robots = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Robot not found: ' || p_robot_id);
    END IF;

    LOCK TABLE SUB_ORDER IN EXCLUSIVE MODE;
    SELECT NVL(MAX(sub_order_id), 0) + 1 INTO v_new_id FROM SUB_ORDER;

    INSERT INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id, start_time, return_time)
    VALUES (v_new_id, p_refrigerated, p_order_id, p_robot_id, p_start, p_return);

    RETURN v_new_id;
END fn_create_sub_order;
/
