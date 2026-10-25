package com.example.planning;

import com.example.domain.Order;
import com.example.domain.Robot;
import com.example.domain.SubOrder;
import com.example.domain.SystemData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Splits an order into sub-orders and assigns each sub-order to a different robot (USEI05, phase 2).
 * <p>
 * The sub-orders choose their robot one at a time: the ones with cooling items first (only robots with
 * cooling can take them, forum rule R1), then the larger ones first. Each takes, among the available
 * robots that are not used yet and can carry it ({@link SingleRobotAssigner#canCarryAlone}), the best one
 * by the USEI04 rule: the highest battery, a tie going to the lowest id; for a sub-order without cooling
 * items, robots without cooling come first (forum rule R3).
 * </p>
 * <p>
 * All or nothing: only when every sub-order has a robot do those robots change from READY to BUSY,
 * which frees their station spots (occupancy is derived). Otherwise no robot and no station changes.
 * No heap-based structure is used (Sprint 1 rule). Time complexity of {@link #assign(Order, int)}:
 * O(Io log Io + Io·K + K·R), K = number of sub-orders.
 * </p>
 */
public class MultiRobotAssigner {

    private final SystemData systemData;
    private final OrderSplitter splitter;

    /**
     * Creates an assigner that works on the robots of the given system data.
     *
     * @param systemData the in-memory data with the robots and stations
     * @throws IllegalArgumentException if the system data is null
     */
    public MultiRobotAssigner(SystemData systemData) {
        if (systemData == null) {
            throw new IllegalArgumentException("System data must not be null.");
        }
        this.systemData = systemData;
        this.splitter = new OrderSplitter(systemData);
    }

    /**
     * Splits and assigns the order using the default minimum battery
     * ({@value SingleRobotAssigner#DEFAULT_MIN_BATTERY_PCT}%).
     *
     * @param order the order to assign
     * @return the plan, with the sub-orders and the robot of each one, or the reason why it was not assigned
     * @throws IllegalArgumentException if the order is null or has no items
     */
    public MultiRobotPlan assign(Order order) {
        return assign(order, SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT);
    }

    /**
     * Splits the order into sub-orders and assigns each one to a different available robot.
     * If the order cannot be split, or some sub-order gets no robot, nothing changes and the plan
     * says why (how many robots are missing).
     * <p>Time complexity: O(Io log Io + Io·K + K·R): the split, two passes over the robots for the
     * reference robots, sorting the K sub-orders, then one pass over the robots per sub-order and
     * K status changes.</p>
     *
     * @param order         the order to assign
     * @param minBatteryPct the minimum battery (%) a robot needs, between 0 and 100
     * @return the plan, with the sub-orders and the robot of each one, or the reason why it was not assigned
     * @throws IllegalArgumentException if the order is null or has no items, or the minimum is not between 0 and 100
     */
    public MultiRobotPlan assign(Order order, int minBatteryPct) {
        SplitResult split = splitter.split(order, minBatteryPct);
        if (!split.isSplittable()) {
            return MultiRobotPlan.notSplittable(split);
        }

        List<SubOrder> choosingOrder = new ArrayList<>(split.getSubOrders());
        choosingOrder.sort(largestSubOrderFirst(splitter.largestAvailableRobot(true, minBatteryPct),
                splitter.largestAvailableRobot(false, minBatteryPct)));

        Map<String, Robot> robotBySubOrderId = new HashMap<>();
        Set<String> usedRobotIds = new HashSet<>();
        int missingRobots = 0;
        for (SubOrder subOrder : choosingOrder) {
            Robot best = findBestRobot(OrderLoad.ofSubOrder(subOrder), minBatteryPct, usedRobotIds);
            if (best == null) {
                missingRobots++;
            } else {
                usedRobotIds.add(best.getId());
                robotBySubOrderId.put(subOrder.getId(), best);
            }
        }

        if (missingRobots > 0) {
            return MultiRobotPlan.notAssigned(split, missingRobots);
        }
        for (Robot robot : robotBySubOrderId.values()) {
            robot.setStatus(Robot.BUSY);
        }
        return MultiRobotPlan.assigned(split, robotBySubOrderId);
    }

    /**
     * Finds, in one pass, the best available robot that is not used yet and can carry the load.
     * The order of preference is the one of USEI04: {@code BEST_ROBOT_FIRST} when the load needs cooling
     * (only robots with cooling can carry it, R1), {@code WITHOUT_COOLING_FIRST} otherwise (R3).
     * Changes nothing. O(R).
     *
     * @return the best robot, or null if there is none
     */
    private Robot findBestRobot(OrderLoad load, int minBatteryPct, Set<String> usedRobotIds) {
        Comparator<Robot> preference = load.needsCooling()
                ? SingleRobotAssigner.BEST_ROBOT_FIRST : SingleRobotAssigner.WITHOUT_COOLING_FIRST;
        Robot best = null;
        for (Robot robot : systemData.getRobots().values()) {
            if (SingleRobotAssigner.isAvailable(robot, minBatteryPct)
                    && !usedRobotIds.contains(robot.getId())
                    && SingleRobotAssigner.canCarryAlone(robot, load)
                    && (best == null || preference.compare(robot, best) < 0)) {
                best = robot;
            }
        }
        return best;
    }

    /**
     * Choosing order: refrigerated first (at least one cooling item), then larger dominant size (for the
     * largest robot it can use, as in the split), then higher weight, then id.
     */
    private static Comparator<SubOrder> largestSubOrderFirst(Robot largestCooling, Robot largest) {
        Comparator<SubOrder> bySize = Comparator.comparingDouble(subOrder -> OrderSplitter.dominantSize(
                subOrder.getTotalWeight(), subOrder.getTotalVolume(), subOrder.isRefrigerated() ? largestCooling : largest));
        return Comparator.comparing((SubOrder subOrder) -> !subOrder.isRefrigerated())
                .thenComparing(bySize.reversed())
                .thenComparing(Comparator.comparingDouble(SubOrder::getTotalWeight).reversed())
                .thenComparing(SubOrder::getId);
    }
}
