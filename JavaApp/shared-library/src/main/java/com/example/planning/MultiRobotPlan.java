package com.example.planning;

import com.example.domain.Order;
import com.example.domain.Robot;
import com.example.domain.SubOrder;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Result of assigning the sub-orders of an order to robots (USEI05, phase 2), and its summary.
 * <p>
 * It holds the original order, its sub-orders and the robot of each sub-order. The robots are only
 * present when every sub-order got one (all or nothing). {@link #toString()} is the summary for the
 * System Operator.
 * </p>
 */
public final class MultiRobotPlan {

    private final SplitResult split;
    private final Map<String, Robot> robotBySubOrderId;
    private final int missingRobots;
    private final String message;

    private MultiRobotPlan(SplitResult split, Map<String, Robot> robotBySubOrderId, int missingRobots, String message) {
        this.split = split;
        this.robotBySubOrderId = Map.copyOf(robotBySubOrderId);
        this.missingRobots = missingRobots;
        this.message = message;
    }

    /**
     * Creates the plan of an order whose sub-orders all got a different robot.
     *
     * @param split             the split of the order
     * @param robotBySubOrderId the robot of each sub-order, by sub-order id
     * @return an assigned plan
     */
    public static MultiRobotPlan assigned(SplitResult split, Map<String, Robot> robotBySubOrderId) {
        String message = "Order " + split.getOrder().getOrderId() + " split into " + split.getSubOrders().size()
                + " sub-order(s), each assigned to a different robot.";
        return new MultiRobotPlan(split, robotBySubOrderId, 0, message);
    }

    /**
     * Creates the plan of an order that was split but not assigned, because robots are missing.
     *
     * @param split         the split of the order
     * @param missingRobots how many sub-orders had no available robot able to carry them
     * @return a plan without robots
     */
    public static MultiRobotPlan notAssigned(SplitResult split, int missingRobots) {
        int subOrders = split.getSubOrders().size();
        String message = String.format(Locale.ROOT,
                "Order %s split into %d sub-order(s), but %d robot(s) missing: only %d sub-order(s) have an "
                        + "available robot that can carry them. No sub-order was assigned.",
                split.getOrder().getOrderId(), subOrders, missingRobots, subOrders - missingRobots);
        return new MultiRobotPlan(split, Map.of(), missingRobots, message);
    }

    /**
     * Creates the plan of an order that cannot be split.
     *
     * @param split the not splittable result
     * @return a plan without sub-orders and robots, with the reason of the split
     */
    public static MultiRobotPlan notSplittable(SplitResult split) {
        return new MultiRobotPlan(split, Map.of(), 0, split.getMessage());
    }

    /** @return true if the order was split into at least one sub-order */
    public boolean isSplittable() { return split.isSplittable(); }

    /** @return true if every sub-order was assigned to a different robot */
    public boolean isAssigned() { return !robotBySubOrderId.isEmpty(); }

    /** @return the original order */
    public Order getOrder() { return split.getOrder(); }

    /** @return the sub-orders in id order (read-only), empty if the order is not splittable */
    public List<SubOrder> getSubOrders() { return split.getSubOrders(); }

    /**
     * Returns the robot assigned to a sub-order. O(1).
     *
     * @param subOrder a sub-order of this plan
     * @return its robot, or null if the plan is not assigned
     */
    public Robot getRobot(SubOrder subOrder) { return robotBySubOrderId.get(subOrder.getId()); }

    /** @return how many robots were missing (0 when the plan is assigned or the order is not splittable) */
    public int getMissingRobots() { return missingRobots; }

    /** @return a one-line message describing the result */
    public String getMessage() { return message; }

    /**
     * Summary for the System Operator: one line with the original order and the result, then one line
     * per sub-order with its cooling, items, totals and robot. O(Io + K).
     *
     * @return the summary
     */
    @Override
    public String toString() {
        Order order = getOrder();
        OrderLoad load = OrderLoad.of(order);
        StringBuilder summary = new StringBuilder(String.format(Locale.ROOT,
                "Order %s (customer %s, %d item(s), %.2f kg, %.2f l): ", order.getOrderId(), order.getCustomerId(),
                load.getItemCount(), load.getTotalWeight(), load.getTotalVolume()));
        if (!isSplittable()) {
            return summary.append("not splittable.").append(System.lineSeparator()).append("  ").append(message).toString();
        }
        summary.append(getSubOrders().size()).append(" sub-order(s), ")
                .append(isAssigned() ? "assigned." : "NOT assigned: " + missingRobots + " robot(s) missing.");
        for (SubOrder subOrder : getSubOrders()) {
            Robot robot = getRobot(subOrder);
            String robotText = robot == null ? "robot -" : String.format(Locale.ROOT,
                    "robot %s (battery %d%%, station %s)", robot.getId(), robot.getBatteryPct(), robot.getStationId());
            summary.append(System.lineSeparator()).append(String.format(Locale.ROOT,
                    "  %-12s | %-16s | %3d item(s) | %8.2f kg | %8.2f l | %s", subOrder.getId(),
                    coolingLabel(subOrder), subOrder.getItemCount(),
                    subOrder.getTotalWeight(), subOrder.getTotalVolume(), robotText));
        }
        return summary.toString();
    }

    /**
     * Cooling of a sub-order for the summary: "refrigerated" when every item needs cooling, "mixed" when
     * only some do (forum rule R4), "non-refrigerated" when none does. O(1).
     */
    private static String coolingLabel(SubOrder subOrder) {
        if (subOrder.getCoolingItemCount() == 0) {
            return "non-refrigerated";
        }
        return subOrder.getCoolingItemCount() == subOrder.getItemCount() ? "refrigerated" : "mixed";
    }
}
