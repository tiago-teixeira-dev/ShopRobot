package com.example.planning;

import com.example.domain.Order;
import com.example.domain.Robot;

/**
 * Result of trying to assign an order to a single robot (USEI04).
 * <p>When the order is feasible it holds the assigned robot; otherwise the robot is null and the
 * message says why the order could not be assigned.</p>
 */
public final class AssignmentResult {

    private final Order order;
    private final Robot robot;
    private final String message;

    private AssignmentResult(Order order, Robot robot, String message) {
        this.order = order;
        this.robot = robot;
        this.message = message;
    }

    /**
     * Creates the result of an order assigned to a robot.
     *
     * @param order the assigned order
     * @param robot the robot that will deliver it
     * @return a feasible result
     */
    public static AssignmentResult assigned(Order order, Robot robot) {
        String message = "Order " + order.getOrderId() + " assigned to robot " + robot.getId()
                + " (battery " + robot.getBatteryPct() + "%, station " + robot.getStationId() + ").";
        return new AssignmentResult(order, robot, message);
    }

    /**
     * Creates the result of an order that no single robot can deliver.
     *
     * @param order  the order
     * @param reason why the order is not feasible
     * @return a not feasible result, without robot
     */
    public static AssignmentResult notFeasible(Order order, String reason) {
        return new AssignmentResult(order, null, reason);
    }

    /** @return true if the order was assigned to a robot */
    public boolean isFeasible() { return robot != null; }

    /** @return the order this result is about */
    public Order getOrder() { return order; }

    /** @return the assigned robot, or null if the order is not feasible */
    public Robot getRobot() { return robot; }

    /** @return a message for the System Planner describing the result */
    public String getMessage() { return message; }

    /** @return the result message */
    @Override
    public String toString() {
        return message;
    }
}
