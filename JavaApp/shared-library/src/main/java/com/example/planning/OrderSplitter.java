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
 * An order that USEI04 can assign to one robot is not split: it gives one sub-order with every item
 * (forum rule R2). Otherwise:
 * </p>
 * <ol>
 *     <li>the items that need cooling are split first: in one sub-order if one available robot can carry
 *     them all, else sorted by dominant size, largest first, and each goes into the first sub-order where
 *     it still fits (first fit), within the limits of the largest available robot with cooling;</li>
 *     <li>the items without cooling, largest first, go into the first of those sub-orders where they still
 *     fit (forum rule R4: they may share a sub-order that goes to a robot with cooling);</li>
 *     <li>the items without cooling that are left are split as in step 1, within the limits of the largest
 *     available robot, into sub-orders without cooling.</li>
 * </ol>
 * <p>
 * An available robot is READY and has at least the minimum battery. Sub-orders are numbered
 * {@code <orderId>-1, -2, ...}, the ones with cooling items first. No heap-based structure is used
 * (Sprint 1 rule). Time complexity of {@link #split(Order, int)}: O(R + Io log Io + Io·K), K = number of
 * sub-orders.
 * </p>
 */
public class OrderSplitter {

    /** Largest robot first: highest max weight, then highest max volume, then lowest id. */
    private static final Comparator<Robot> LARGEST_ROBOT_FIRST =
            Comparator.comparingDouble(Robot::getMaxWeight).reversed()
                    .thenComparing(Comparator.comparingDouble(Robot::getMaxVolume).reversed())
                    .thenComparing(Robot::getId);

    private final SystemData systemData;
    private final SingleRobotAssigner singleRobot;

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
        this.singleRobot = new SingleRobotAssigner(systemData);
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
     * An order that USEI04 can assign to one robot ({@link SingleRobotAssigner#isFeasible(Order, int)})
     * gives one sub-order with every item (R2). Otherwise the order cannot be split when no robot is
     * available, when an item needs cooling and no available robot has cooling, or when an item is bigger
     * than the largest available robot it can use. Each case has its own message, which names the item
     * when there is one.
     * </p>
     * <p>Time complexity: O(R + Io log Io + Io·K): the USEI04 check (O(Io + R)), two passes over the robots
     * for the largest ones, one pass over the items to separate them, at most one pass over the robots per
     * group for the "fits one robot" check, the sorts, and the first fits (each item looks at up to K
     * sub-orders).</p>
     *
     * @param order         the order to split
     * @param minBatteryPct the minimum battery (%) of an available robot, between 0 and 100
     * @return the sub-orders, or the reason why the order cannot be split
     * @throws IllegalArgumentException if the order is null or has no items, or the minimum is not between 0 and 100
     */
    public SplitResult split(Order order, int minBatteryPct) {
        SingleRobotAssigner.validateMinBattery(minBatteryPct);
        validateOrder(order);

        if (singleRobot.isFeasible(order, minBatteryPct)) {
            return SplitResult.split(order, List.of(wholeOrder(order)));
        }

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
        OrderItem tooBig = splitClass(order.getOrderId(), coolingItems, largestCooling, minBatteryPct, subOrders);
        if (tooBig == null) {
            List<OrderItem> leftOver = shareCoolingSubOrders(otherItems, subOrders, largestCooling);
            tooBig = splitClass(order.getOrderId(), leftOver, largest, minBatteryPct, subOrders);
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

    /** One sub-order, {@code <orderId>-1}, with every item of the order (R2). O(Io). */
    private static SubOrder wholeOrder(Order order) {
        SubOrder whole = new SubOrder(nextId(order.getOrderId(), 0), order.getOrderId());
        for (OrderItem item : order.getItems()) {
            whole.addItem(item);
        }
        return whole;
    }

    /**
     * Splits one group of items (the items that need cooling, or the items without cooling that are left)
     * and adds the new sub-orders to {@code subOrders}.
     * O(Ic + R) when one robot carries them all, else O(Ic log Ic + Ic·Kc), Ic = items of the group.
     *
     * @return the first item that does not fit even an empty sub-order, or null if all items were placed
     */
    private OrderItem splitClass(String orderId, List<OrderItem> items, Robot reference, int minBatteryPct,
                                 List<SubOrder> subOrders) {
        if (items.isEmpty()) {
            return null;
        }
        SubOrder all = new SubOrder(nextId(orderId, subOrders.size()), orderId);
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
                target = new SubOrder(nextId(orderId, subOrders.size() + classSubOrders.size()), orderId);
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

    /**
     * Forum rule R4: puts the items without cooling, largest first, into the first sub-order with cooling
     * items where they still fit, within the limits of the largest available robot with cooling. Those
     * sub-orders go to a robot with cooling anyway, so no extra robot with cooling is used.
     * O(Id log Id + Id·Kc), Id = items without cooling, Kc = sub-orders with cooling items.
     *
     * @param items            the items without cooling
     * @param coolingSubOrders the sub-orders with cooling items (empty if the order has none)
     * @param largestCooling   the largest available robot with cooling (null if the order has no cooling items)
     * @return the items without cooling that did not fit, to be split into sub-orders without cooling
     */
    private static List<OrderItem> shareCoolingSubOrders(List<OrderItem> items, List<SubOrder> coolingSubOrders,
                                                         Robot largestCooling) {
        if (items.isEmpty() || coolingSubOrders.isEmpty()) {
            return items;
        }
        List<OrderItem> sorted = new ArrayList<>(items);
        sorted.sort(largestItemFirst(largestCooling));
        List<OrderItem> leftOver = new ArrayList<>();
        for (OrderItem item : sorted) {
            SubOrder target = null;
            for (SubOrder subOrder : coolingSubOrders) {
                if (subOrder.fits(item, largestCooling.getMaxWeight(), largestCooling.getMaxVolume())) {
                    target = subOrder;
                    break;
                }
            }
            if (target == null) {
                leftOver.add(item);
            } else {
                target.addItem(item);
            }
        }
        return leftOver;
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
