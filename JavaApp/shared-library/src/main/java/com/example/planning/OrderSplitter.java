package com.example.planning;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.Robot;
import com.example.domain.SubOrder;
import com.example.domain.SystemData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Splits an order into sub-orders (USEI05, phase 1). It only reads the robots: no robot and no
 * station changes.
 * <p>
 * Items are grouped by class: refrigerated items never share a sub-order with non-refrigerated ones.
 * For each class:
 * </p>
 * <ol>
 *     <li>if one available robot can carry every item of the class, they all go in one sub-order;</li>
 *     <li>otherwise the items are sorted by dominant size, largest first, and each item goes into the
 *     first sub-order where it still fits (first fit). The limits are those of the largest available
 *     robot of the class: robots with cooling for refrigerated items, every robot for the others.</li>
 * </ol>
 * <p>
 * An available robot is READY and has at least the minimum battery. Sub-orders are numbered
 * {@code <orderId>-1, -2, ...}, refrigerated ones first. No heap-based structure is used (Sprint 1 rule).
 * Time complexity of {@link #split(Order, int)}: O(R + Io log Io + Io·K), K = number of sub-orders.
 * </p>
 */
public class OrderSplitter {

    /** Largest robot first: highest max weight, then highest max volume, then lowest id. */
    private static final Comparator<Robot> LARGEST_ROBOT_FIRST =
            Comparator.comparingDouble(Robot::getMaxWeight).reversed()
                    .thenComparing(Comparator.comparingDouble(Robot::getMaxVolume).reversed())
                    .thenComparing(Robot::getId);

    private final SystemData systemData;

    /**
     * Creates a splitter that works on the robots of the given system data.
     *
     * @param systemData the in-memory data with the robots
     * @throws IllegalArgumentException if the system data is null
     */
    public OrderSplitter(SystemData systemData) {
        if (systemData == null) {
            throw new IllegalArgumentException("System data must not be null.");
        }
        this.systemData = systemData;
    }

    /**
     * Splits the order using the default minimum battery
     * ({@value SingleRobotAssigner#DEFAULT_MIN_BATTERY_PCT}%).
     *
     * @param order the order to split
     * @return the sub-orders, or the reason why the order cannot be split
     * @throws IllegalArgumentException if the order is null or has no items
     */
    public SplitResult split(Order order) {
        return split(order, SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT);
    }

    /**
     * Splits the order into sub-orders. Changes nothing.
     * <p>
     * The order cannot be split when no robot is available, when an item needs cooling and no
     * available robot has cooling, or when an item is bigger than the largest available robot of its
     * class. Each case has its own message, which names the item when there is one.
     * </p>
     * <p>Time complexity: O(R + Io log Io + Io·K): two passes over the robots for the largest ones,
     * one pass over the items to separate the classes, at most one pass over the robots per class for
     * the "fits one robot" check, the sort, and the first fit (each item looks at up to K sub-orders).</p>
     *
     * @param order         the order to split
     * @param minBatteryPct the minimum battery (%) of an available robot, between 0 and 100
     * @return the sub-orders, or the reason why the order cannot be split
     * @throws IllegalArgumentException if the order is null or has no items, or the minimum is not between 0 and 100
     */
    public SplitResult split(Order order, int minBatteryPct) {
        SingleRobotAssigner.validateMinBattery(minBatteryPct);
        validateOrder(order);

        List<OrderItem> coolingItems = new ArrayList<>();
        List<OrderItem> otherItems = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            (item.needsCooling() ? coolingItems : otherItems).add(item);
        }

        Robot largest = largestAvailableRobot(false, minBatteryPct);
        if (largest == null) {
            String itemClass = coolingItems.isEmpty() ? "non-refrigerated" : "refrigerated";
            return SplitResult.notSplittable(order, String.format(Locale.ROOT,
                    "Order %s cannot be split: no robot is available (READY with battery >= %d%%) for its %s items.",
                    order.getOrderId(), minBatteryPct, itemClass));
        }
        Robot largestCooling = largestAvailableRobot(true, minBatteryPct);
        if (!coolingItems.isEmpty() && largestCooling == null) {
            return SplitResult.notSplittable(order, String.format(Locale.ROOT,
                    "Order %s cannot be split: item '%s' needs cooling, but no available robot "
                            + "(READY with battery >= %d%%) has cooling.",
                    order.getOrderId(), coolingItems.get(0).getItemName(), minBatteryPct));
        }

        List<SubOrder> subOrders = new ArrayList<>();
        OrderItem tooBig = splitClass(order.getOrderId(), coolingItems, true, largestCooling, minBatteryPct, subOrders);
        if (tooBig == null) {
            tooBig = splitClass(order.getOrderId(), otherItems, false, largest, minBatteryPct, subOrders);
        }
        if (tooBig != null) {
            Robot reference = tooBig.needsCooling() ? largestCooling : largest;
            return SplitResult.notSplittable(order, String.format(Locale.ROOT,
                    "Order %s cannot be split: item '%s' (%.2f kg, %.2f l) is bigger than the largest "
                            + "available robot%s, %s (%.2f kg, %.2f l).",
                    order.getOrderId(), tooBig.getItemName(), tooBig.getWeight(), tooBig.getVolume(),
                    tooBig.needsCooling() ? " with cooling" : "", reference.getId(),
                    reference.getMaxWeight(), reference.getMaxVolume()));
        }
        return SplitResult.split(order, subOrders);
    }

    /**
     * Finds the largest available robot (READY, battery at least the minimum) in one pass. O(R).
     *
     * @param cooling true to look only at robots with cooling
     * @return the largest robot, or null if there is none
     */
    Robot largestAvailableRobot(boolean cooling, int minBatteryPct) {
        Robot largest = null;
        for (Robot robot : systemData.getRobots().values()) {
            if (SingleRobotAssigner.isAvailable(robot, minBatteryPct) && (!cooling || robot.hasCooling())
                    && (largest == null || LARGEST_ROBOT_FIRST.compare(robot, largest) < 0)) {
                largest = robot;
            }
        }
        return largest;
    }

    /**
     * Dominant size of a load for a robot: the fuller of its weight and its volume,
     * max(weight / maxWeight, volume / maxVolume). 1.0 means the load fills the robot. O(1).
     */
    static double dominantSize(double weight, double volume, Robot reference) {
        return Math.max(weight / reference.getMaxWeight(), volume / reference.getMaxVolume());
    }

    /**
     * Splits the items of one class and adds the new sub-orders to {@code subOrders}.
     * O(Ic + R) when one robot carries them all, else O(Ic log Ic + Ic·Kc), Ic = items of the class.
     *
     * @return the first item that does not fit even an empty sub-order, or null if all items were placed
     */
    private OrderItem splitClass(String orderId, List<OrderItem> items, boolean refrigerated, Robot reference,
                                 int minBatteryPct, List<SubOrder> subOrders) {
        if (items.isEmpty()) {
            return null;
        }
        SubOrder all = new SubOrder(nextId(orderId, subOrders.size()), orderId, refrigerated);
        for (OrderItem item : items) {
            all.addItem(item);
        }
        if (oneRobotCanCarry(all, minBatteryPct)) {
            subOrders.add(all);
            return null;
        }

        List<OrderItem> sorted = new ArrayList<>(items);
        sorted.sort(largestItemFirst(reference));
        double maxWeight = reference.getMaxWeight();
        double maxVolume = reference.getMaxVolume();
        List<SubOrder> classSubOrders = new ArrayList<>();
        for (OrderItem item : sorted) {
            SubOrder target = null;
            for (SubOrder subOrder : classSubOrders) {
                if (subOrder.fits(item, maxWeight, maxVolume)) {
                    target = subOrder;
                    break;
                }
            }
            if (target == null) {
                target = new SubOrder(nextId(orderId, subOrders.size() + classSubOrders.size()), orderId, refrigerated);
                if (!target.fits(item, maxWeight, maxVolume)) {
                    return item;
                }
                classSubOrders.add(target);
            }
            target.addItem(item);
        }
        subOrders.addAll(classSubOrders);
        return null;
    }

    /** True if at least one available robot can carry the whole sub-order (reuses canCarryAlone). O(R). */
    private boolean oneRobotCanCarry(SubOrder subOrder, int minBatteryPct) {
        OrderLoad load = OrderLoad.ofSubOrder(subOrder);
        for (Robot robot : systemData.getRobots().values()) {
            if (SingleRobotAssigner.isAvailable(robot, minBatteryPct) && SingleRobotAssigner.canCarryAlone(robot, load)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Largest item first: dominant size for the reference robot, then weight, then item name.
     * {@code List.sort} is stable, so items that are equal in all three keep their order and none is lost.
     */
    private static Comparator<OrderItem> largestItemFirst(Robot reference) {
        Comparator<OrderItem> bySize =
                Comparator.comparingDouble(item -> dominantSize(item.getWeight(), item.getVolume(), reference));
        return bySize.reversed()
                .thenComparing(Comparator.comparingDouble(OrderItem::getWeight).reversed())
                .thenComparing(OrderItem::getItemName);
    }

    private static String nextId(String orderId, int subOrdersSoFar) {
        return orderId + "-" + (subOrdersSoFar + 1);
    }

    private static void validateOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order must not be null.");
        }
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order " + order.getOrderId() + " has no items.");
        }
    }
}
