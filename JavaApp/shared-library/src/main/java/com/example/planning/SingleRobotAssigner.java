package com.example.planning;

import com.example.domain.Order;
import com.example.domain.Robot;
import com.example.domain.SystemData;

import java.util.Comparator;
import java.util.Locale;

/**
 * Feasibility check and single-robot assignment of orders (USEI04).
 * <p>
 * A robot is a candidate for an order when it is READY, its battery is at least the minimum and it
 * can carry the whole order alone ({@link #canCarryAlone(Robot, OrderLoad)}). For an order with
 * refrigerated items only robots with cooling are candidates, and the best one has the highest battery.
 * For an order without refrigerated items, robots without cooling come first (forum rule R3), then
 * the highest battery. A tie is always broken by the lowest robot id.
 * </p>
 * <p>
 * No heap-based structure is used (Sprint 1 rule): the best robot is found in one pass over the
 * robots, keeping the best one seen so far. Time complexity of {@link #isFeasible(Order, int)} and
 * {@link #assign(Order, int)}: O(Io + R).
 * </p>
 */
public class SingleRobotAssigner {

    /**
     * Default minimum battery (%) a robot needs to take an order.
     * <p>TEAM ASSUMPTION: the project statement gives no value, so the team chose 20%.</p>
     */
    public static final int DEFAULT_MIN_BATTERY_PCT = 20;

    /**
     * Best robot first: highest battery, then lowest id (so the result never depends on map order).
     * Package-private so that USEI05 ({@code MultiRobotAssigner}) uses the same rule.
     */
    static final Comparator<Robot> BEST_ROBOT_FIRST =
            Comparator.comparingInt(Robot::getBatteryPct).reversed().thenComparing(Robot::getId);

    /**
     * Best robot first for an order without refrigerated items (forum rule R3): robots without cooling
     * first ({@code false} comes before {@code true}), then {@link #BEST_ROBOT_FIRST}. This keeps the
     * robots with cooling for refrigerated orders.
     */
    static final Comparator<Robot> WITHOUT_COOLING_FIRST =
            Comparator.comparing(Robot::hasCooling).thenComparing(BEST_ROBOT_FIRST);

    private final SystemData systemData;

    /**
     * Creates an assigner that works on the robots of the given system data.
     *
     * @param systemData the in-memory data with the robots and stations
     * @throws IllegalArgumentException if the system data is null
     */
    public SingleRobotAssigner(SystemData systemData) {
        if (systemData == null) {
            throw new IllegalArgumentException("System data must not be null.");
        }
        this.systemData = systemData;
    }

    /**
     * Checks, without changing anything, if one READY robot can deliver the order alone,
     * using the default minimum battery ({@value #DEFAULT_MIN_BATTERY_PCT}%).
     *
     * @param order the order to check
     * @return true if at least one robot can deliver the order alone
     * @throws IllegalArgumentException if the order is null or has no items
     */
    public boolean isFeasible(Order order) {
        return isFeasible(order, DEFAULT_MIN_BATTERY_PCT);
    }

    /**
     * Checks, without changing anything, if one READY robot with at least the given battery can
     * deliver the order alone (weight, volume and cooling rule).
     * <p>Time complexity: O(Io + R).</p>
     *
     * @param order         the order to check
     * @param minBatteryPct the minimum battery (%) a robot needs, between 0 and 100
     * @return true if at least one robot can deliver the order alone
     * @throws IllegalArgumentException if the order is null or has no items, or the minimum is not between 0 and 100
     */
    public boolean isFeasible(Order order, int minBatteryPct) {
        validateMinBattery(minBatteryPct);
        return findBestRobot(OrderLoad.of(order), minBatteryPct) != null;
    }

    /**
     * Assigns the order to the best robot, using the default minimum battery
     * ({@value #DEFAULT_MIN_BATTERY_PCT}%).
     *
     * @param order the order to assign
     * @return the result, with the robot or the reason why the order is not feasible
     * @throws IllegalArgumentException if the order is null or has no items
     */
    public AssignmentResult assign(Order order) {
        return assign(order, DEFAULT_MIN_BATTERY_PCT);
    }

    /**
     * Assigns the order to the best robot: READY, battery at least the minimum, able to carry the
     * order alone, highest battery (ties broken by the lowest id). For an order without refrigerated
     * items, a robot without cooling is preferred over one with cooling (R3). The robot changes from
     * READY to BUSY, which frees its spot in the station. If the order is not feasible, nothing changes.
     * <p>Time complexity: O(Io + R).</p>
     *
     * @param order         the order to assign
     * @param minBatteryPct the minimum battery (%) a robot needs, between 0 and 100
     * @return the result, with the robot or the reason why the order is not feasible
     * @throws IllegalArgumentException if the order is null or has no items, or the minimum is not between 0 and 100
     */
    public AssignmentResult assign(Order order, int minBatteryPct) {
        if (!isFeasible(order, minBatteryPct)) {
            return AssignmentResult.notFeasible(order, notFeasibleReason(order, minBatteryPct));
        }
        Robot best = findBestRobot(OrderLoad.of(order), minBatteryPct);
        best.setStatus(Robot.BUSY);
        return AssignmentResult.assigned(order, best);
    }

    /**
     * Single-robot compatibility rule (forum rules R1 and R2, 19/10 and 22/10). This is the only place
     * where it is defined, so it can be changed easily.
     * <ul>
     *     <li>R1: a load with at least one item that needs cooling needs a robot with cooling.</li>
     *     <li>R2: a robot with cooling may also carry items without cooling, so a mixed order fits one
     *     robot with cooling when the robot can carry its total weight and volume.</li>
     *     <li>The total weight and volume must not exceed the robot limits.</li>
     * </ul>
     * <p>Time complexity: O(1).</p>
     *
     * @param robot the robot
     * @param load  the load of the order
     * @return true if the robot can carry the whole order alone
     */
    public static boolean canCarryAlone(Robot robot, OrderLoad load) {
        if (load.needsCooling() && !robot.hasCooling()) {
            return false;
        }
        return load.getTotalWeight() <= robot.getMaxWeight()
                && load.getTotalVolume() <= robot.getMaxVolume();
    }

    /**
     * Finds the best candidate in one pass over the robots. Changes nothing. O(R).
     * The order of preference depends on the load: {@link #BEST_ROBOT_FIRST} when the load needs
     * cooling (only robots with cooling are candidates), {@link #WITHOUT_COOLING_FIRST} otherwise (R3).
     *
     * @return the best robot, or null if there is no candidate
     */
    private Robot findBestRobot(OrderLoad load, int minBatteryPct) {
        Comparator<Robot> preference = load.needsCooling() ? BEST_ROBOT_FIRST : WITHOUT_COOLING_FIRST;
        Robot best = null;
        for (Robot robot : systemData.getRobots().values()) {
            if (isCandidate(robot, load, minBatteryPct)
                    && (best == null || preference.compare(robot, best) < 0)) {
                best = robot;
            }
        }
        return best;
    }

    private static boolean isCandidate(Robot robot, OrderLoad load, int minBatteryPct) {
        return isAvailable(robot, minBatteryPct) && canCarryAlone(robot, load);
    }

    /**
     * Available robot: READY and battery at least the minimum. Package-private so that USEI05 uses
     * the same rule. O(1).
     */
    static boolean isAvailable(Robot robot, int minBatteryPct) {
        return Robot.READY.equals(robot.getStatus()) && robot.getBatteryPct() >= minBatteryPct;
    }

    /** Package-private so that USEI05 validates the minimum battery in the same way. */
    static void validateMinBattery(int minBatteryPct) {
        if (minBatteryPct < 0 || minBatteryPct > 100) {
            throw new IllegalArgumentException(
                    "Minimum battery must be between 0 and 100 (was " + minBatteryPct + ").");
        }
    }

    private static String notFeasibleReason(Order order, int minBatteryPct) {
        OrderLoad load = OrderLoad.of(order);
        return String.format(Locale.ROOT,
                "Order %s is not feasible for a single robot: no READY robot with battery >= %d%% "
                        + "can carry %.2f kg and %.2f l (items needing cooling: %s).",
                order.getOrderId(), minBatteryPct, load.getTotalWeight(), load.getTotalVolume(),
                load.getCoolingDescription());
    }
}
