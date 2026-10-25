package com.example.planning;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.Robot;
import com.example.domain.Station;
import com.example.domain.SubOrder;
import com.example.domain.SystemData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the split of an order into sub-orders by {@link OrderSplitter} (USEI05, AC1).
 */
class OrderSplitterTest {

    private SystemData data;
    private OrderSplitter splitter;

    @BeforeEach
    void setUp() {
        data = new SystemData();
        data.getStations().put("S001", new Station("S001", "North", 5, 0.0, 0.0));
        data.getStations().put("S002", new Station("S002", "South", 5, 0.0, 0.0));
        splitter = new OrderSplitter(data);
    }

    private Robot addRobot(String id, double maxWeight, double maxVolume, boolean cooling,
                           int battery, String status, String stationId) {
        Robot robot = new Robot(id, maxWeight, maxVolume, cooling, battery, status, stationId);
        data.getRobots().put(id, robot);
        return robot;
    }

    private static Order order(String id, OrderItem... items) {
        Order order = new Order(id, "C0001", LocalDateTime.of(2026, 10, 6, 18, 30));
        for (OrderItem item : items) {
            order.addItem(item);
        }
        return order;
    }

    private static OrderItem item(String name, double weight, double volume, boolean needsCooling) {
        return new OrderItem(name, "Shop", weight, volume, needsCooling);
    }

    private static List<String> names(SubOrder subOrder) {
        List<String> names = new ArrayList<>();
        for (OrderItem item : subOrder.getItems()) {
            names.add(item.getItemName());
        }
        return names;
    }

    private Map<String, String> robotStatuses() {
        Map<String, String> statuses = new HashMap<>();
        for (Robot robot : data.getRobots().values()) {
            statuses.put(robot.getId(), robot.getStatus());
        }
        return statuses;
    }

    private Map<String, Integer> stationFreeSpots() {
        Map<String, Integer> freeSpots = new HashMap<>();
        for (String stationId : data.getStations().keySet()) {
            freeSpots.put(stationId, data.freeSpots(stationId));
        }
        return freeSpots;
    }

    // ---------------------------------------------------------------- grouping and limits

    /**
     * Tests that an order that fits one robot gives exactly one sub-order.
     */
    @Test
    @DisplayName("AC1 - an order that fits one robot gives exactly one sub-order, <orderId>-1")
    void ac1OrderThatFitsOneRobotGivesOneSubOrder() {
        addRobot("R0001", 50.0, 100.0, false, 80, Robot.READY, "S001");

        SplitResult result = splitter.split(order("O1", item("Book", 12.0, 20.0, false), item("Lamp", 8.0, 10.0, false)));

        assertTrue(result.isSplittable());
        assertEquals(1, result.getSubOrders().size());
        SubOrder only = result.getSubOrders().get(0);
        assertEquals("O1-1", only.getId());
        assertEquals("O1", only.getOrderId());
        assertFalse(only.isRefrigerated());
        assertEquals(List.of("Book", "Lamp"), names(only));
        assertEquals(20.0, only.getTotalWeight(), 1e-9);
        assertEquals(30.0, only.getTotalVolume(), 1e-9);
    }

    /**
     * Tests that a mixed order that one robot with cooling can carry stays whole (forum rule R2), the same
     * answer as USEI04.
     */
    @Test
    @DisplayName("AC1 - a mixed order that fits one robot with cooling is not split (R2)")
    void ac1MixedOrderThatFitsOneCoolingRobotIsNotSplit() {
        addRobot("R0001", 50.0, 100.0, true, 80, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, false, 70, Robot.READY, "S002");

        SplitResult result = splitter.split(order("O1", item("Milk", 1.0, 1.0, true),
                item("Book", 2.0, 2.0, false), item("Cheese", 1.0, 1.0, true)));

        assertEquals(1, result.getSubOrders().size());
        SubOrder only = result.getSubOrders().get(0);
        assertEquals("O1-1", only.getId());
        assertTrue(only.isRefrigerated());
        assertEquals(List.of("Milk", "Book", "Cheese"), names(only));
    }

    /**
     * Tests the sharing of forum rule R4. Both robots carry 10 kg / 10 l and the order (2 + 8 + 8 = 18 kg)
     * does not fit one robot. Milk opens the sub-order with cooling, Box A (8) still fits there, and only
     * Box B needs a sub-order without cooling.
     */
    @Test
    @DisplayName("AC1 - in a split, dry items share the sub-order with cooling items when it has room (R4)")
    void ac1DryItemsShareTheCoolingSubOrderWhenItHasRoom() {
        addRobot("R0001", 10.0, 10.0, true, 80, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 70, Robot.READY, "S002");

        SplitResult result = splitter.split(order("O1", item("Box A", 8.0, 8.0, false),
                item("Milk", 2.0, 2.0, true), item("Box B", 8.0, 8.0, false)));

        assertEquals(2, result.getSubOrders().size());
        SubOrder withCooling = result.getSubOrders().get(0);
        assertEquals("O1-1", withCooling.getId());
        assertTrue(withCooling.isRefrigerated());
        assertEquals(List.of("Milk", "Box A"), names(withCooling));
        SubOrder dry = result.getSubOrders().get(1);
        assertEquals("O1-2", dry.getId());
        assertFalse(dry.isRefrigerated());
        assertEquals(List.of("Box B"), names(dry));
    }

    /**
     * Tests that dry items get a sub-order without cooling when the sub-order with cooling items has no
     * room left (R4: separate them only when needed). Ice (7 kg) leaves 3 kg, less than each Box (4 kg).
     */
    @Test
    @DisplayName("AC1 - dry items are separated only when no sub-order with cooling items has room (R4)")
    void ac1DryItemsAreSeparatedWhenTheCoolingSubOrderHasNoRoom() {
        addRobot("R0001", 10.0, 10.0, true, 80, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 70, Robot.READY, "S002");

        SplitResult result = splitter.split(order("O1", item("Ice", 7.0, 7.0, true),
                item("Box A", 4.0, 4.0, false), item("Box B", 4.0, 4.0, false)));

        assertEquals(2, result.getSubOrders().size());
        assertEquals(List.of("Ice"), names(result.getSubOrders().get(0)));
        assertTrue(result.getSubOrders().get(0).isRefrigerated());
        assertEquals(List.of("Box A", "Box B"), names(result.getSubOrders().get(1)));
        assertFalse(result.getSubOrders().get(1).isRefrigerated());
    }

    /**
     * Tests the first fit of the items, largest first, with the limits of the largest robot.
     * Limits 10 kg / 10 l and items 6, 5, 4, 3, 2: 6 and 4 fill the first sub-order, 5, 3 and 2 the second.
     */
    @Test
    @DisplayName("AC1 - items go largest first into the first sub-order where they fit, within the robot limits")
    void ac1FirstFitWithinTheLimitsOfTheLargestRobot() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 8.0, 8.0, false, 95, Robot.READY, "S002");

        SplitResult result = splitter.split(order("O1", item("I3", 3.0, 3.0, false), item("I5", 5.0, 5.0, false),
                item("I2", 2.0, 2.0, false), item("I6", 6.0, 6.0, false), item("I4", 4.0, 4.0, false)));

        assertEquals(2, result.getSubOrders().size());
        assertEquals(List.of("I6", "I4"), names(result.getSubOrders().get(0)));
        assertEquals(List.of("I5", "I3", "I2"), names(result.getSubOrders().get(1)));
        for (SubOrder subOrder : result.getSubOrders()) {
            assertTrue(subOrder.getTotalWeight() <= 10.0 && subOrder.getTotalVolume() <= 10.0);
        }
    }

    /**
     * Tests that refrigerated items use the limits of the largest robot with cooling, not of the largest robot.
     */
    @Test
    @DisplayName("AC1 - refrigerated sub-orders use the limits of the largest available robot with cooling")
    void ac1RefrigeratedSubOrdersUseTheLargestCoolingRobot() {
        addRobot("R0001", 10.0, 10.0, true, 80, Robot.READY, "S001");
        addRobot("R0002", 100.0, 100.0, false, 70, Robot.READY, "S002");

        SplitResult result = splitter.split(order("O1", item("Ice A", 6.0, 6.0, true), item("Box A", 6.0, 6.0, false),
                item("Ice B", 6.0, 6.0, true), item("Box B", 6.0, 6.0, false)));

        assertEquals(3, result.getSubOrders().size());
        assertEquals("O1-1", result.getSubOrders().get(0).getId());
        assertEquals("O1-2", result.getSubOrders().get(1).getId());
        assertEquals("O1-3", result.getSubOrders().get(2).getId());
        assertTrue(result.getSubOrders().get(0).isRefrigerated());
        assertTrue(result.getSubOrders().get(1).isRefrigerated());
        assertEquals(List.of("Box A", "Box B"), names(result.getSubOrders().get(2)));
    }

    /**
     * Tests that items are sorted by dominant size = max(weight / maxWeight, volume / maxVolume).
     * Limits 10 kg / 100 l: Bulky 0.9 (volume), Heavy 0.8 (weight), Small 0.3.
     */
    @Test
    @DisplayName("AC1 - items are sorted by dominant size (the fuller of weight and volume)")
    void ac1ItemsAreSortedByDominantSize() {
        addRobot("R0001", 10.0, 100.0, false, 80, Robot.READY, "S001");

        SplitResult result = splitter.split(order("O1", item("Small", 3.0, 30.0, false),
                item("Heavy", 8.0, 10.0, false), item("Bulky", 2.0, 90.0, false)));

        assertEquals(2, result.getSubOrders().size());
        assertEquals(List.of("Bulky", "Heavy"), names(result.getSubOrders().get(0)));
        assertEquals(List.of("Small"), names(result.getSubOrders().get(1)));
    }

    /**
     * Tests that a tie on dominant size is broken by the higher weight, then by the item name.
     */
    @Test
    @DisplayName("AC1 - a tie on dominant size is broken by weight, then by item name")
    void ac1TieIsBrokenByWeightThenName() {
        addRobot("R0001", 10.0, 10.0, false, 80, Robot.READY, "S001");

        SplitResult result = splitter.split(order("O1", item("Zeta", 2.0, 5.0, false),
                item("Beta", 5.0, 1.0, false), item("Alpha", 5.0, 1.0, false)));

        assertEquals(2, result.getSubOrders().size());
        assertEquals(List.of("Alpha", "Beta"), names(result.getSubOrders().get(0)));
        assertEquals(List.of("Zeta"), names(result.getSubOrders().get(1)));
    }

    /**
     * Tests that only available robots (READY, battery at least the minimum) define the limits.
     */
    @Test
    @DisplayName("AC1 - only available robots (READY, battery >= minimum) define the limits")
    void ac1OnlyAvailableRobotsDefineTheLimits() {
        addRobot("R0001", 100.0, 100.0, false, 100, Robot.CHARGING, "S001");
        addRobot("R0002", 100.0, 100.0, false, SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT - 1, Robot.READY, "S001");
        addRobot("R0003", 10.0, 10.0, false, 50, Robot.READY, "S002");
        Order order = order("O1", item("A", 6.0, 6.0, false), item("B", 6.0, 6.0, false));

        assertEquals(2, splitter.split(order).getSubOrders().size());
        assertEquals(1, splitter.split(order, 10).getSubOrders().size());
    }

    /**
     * Tests the shortcut: when one robot can carry every item of a class, they stay in one sub-order,
     * even if that robot is not the largest one (here R0002 has less weight but more volume).
     */
    @Test
    @DisplayName("AC1 - items that fit one robot stay in one sub-order even if it is not the largest robot")
    void ac1ItemsThatFitOneRobotStayTogether() {
        addRobot("R0001", 80.0, 100.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 40.0, 320.0, false, 60, Robot.READY, "S002");

        SplitResult result = splitter.split(order("O1", item("Duvet", 10.0, 150.0, false), item("Pillow", 10.0, 150.0, false)));

        assertTrue(result.isSplittable());
        assertEquals(1, result.getSubOrders().size());
    }

    // ---------------------------------------------------------------- not splittable

    /**
     * Tests that an item bigger than the largest available robot makes the order not splittable.
     */
    @Test
    @DisplayName("AC1 - an item bigger than the largest available robot makes the order not splittable")
    void ac1ItemBiggerThanTheLargestRobot() {
        addRobot("R0001", 60.0, 220.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 80.0, 320.0, false, 70, Robot.READY, "S002");

        SplitResult result = splitter.split(order("O9", item("Pen", 1.0, 1.0, false), item("Wardrobe", 110.0, 390.0, false)));

        assertFalse(result.isSplittable());
        assertTrue(result.getSubOrders().isEmpty());
        assertTrue(result.getMessage().contains("O9"));
        assertTrue(result.getMessage().contains("'Wardrobe'"));
        assertTrue(result.getMessage().contains("bigger than the largest available robot"));
        assertTrue(result.getMessage().contains("R0002"));
    }

    /**
     * Tests that a refrigerated item bigger than the largest robot with cooling is not splittable,
     * even if a larger robot without cooling could carry it.
     */
    @Test
    @DisplayName("AC1 - a refrigerated item bigger than the largest robot with cooling makes the order not splittable")
    void ac1RefrigeratedItemBiggerThanTheLargestCoolingRobot() {
        addRobot("R0001", 60.0, 220.0, true, 90, Robot.READY, "S001");
        addRobot("R0002", 80.0, 320.0, false, 70, Robot.READY, "S002");

        SplitResult result = splitter.split(order("O9", item("Big cake", 70.0, 100.0, true)));

        assertFalse(result.isSplittable());
        assertTrue(result.getMessage().contains("'Big cake'"));
        assertTrue(result.getMessage().contains("bigger than the largest available robot with cooling"));
        assertTrue(result.getMessage().contains("R0001"));
    }

    /**
     * Tests that a refrigerated item with no available robot with cooling makes the order not splittable.
     */
    @Test
    @DisplayName("AC1 - a refrigerated item without any available robot with cooling makes the order not splittable")
    void ac1RefrigeratedItemWithoutCoolingRobot() {
        addRobot("R0001", 60.0, 220.0, true, 90, Robot.MAINTENANCE, "S001");
        addRobot("R0002", 80.0, 320.0, false, 70, Robot.READY, "S002");

        SplitResult result = splitter.split(order("O9", item("Book", 1.0, 1.0, false), item("Milk", 1.0, 1.0, true)));

        assertFalse(result.isSplittable());
        assertTrue(result.getMessage().contains("'Milk'"));
        assertTrue(result.getMessage().contains("needs cooling, but no available robot"));
    }

    /**
     * Tests that an order cannot be split when no robot is available at all.
     */
    @Test
    @DisplayName("AC1 - with no available robot the order is not splittable")
    void ac1NoAvailableRobot() {
        addRobot("R0001", 60.0, 220.0, false, 90, Robot.CHARGING, "S001");
        addRobot("R0002", 80.0, 320.0, false, 70, Robot.BUSY, "S002");

        SplitResult result = splitter.split(order("O9", item("Book", 1.0, 1.0, false)));

        assertFalse(result.isSplittable());
        assertTrue(result.getMessage().contains("no robot is available"));
        assertTrue(result.getMessage().contains("non-refrigerated items"));
    }

    /**
     * Tests that the three "not splittable" reasons have different messages.
     */
    @Test
    @DisplayName("AC1 - the three not splittable reasons have different messages")
    void ac1NotSplittableMessagesAreDistinct() {
        Robot cooling = addRobot("R0001", 10.0, 10.0, true, 90, Robot.READY, "S001");
        Robot other = addRobot("R0002", 10.0, 10.0, false, 90, Robot.READY, "S002");
        Order tooBig = order("O1", item("Wardrobe", 50.0, 1.0, false));
        Order refrigerated = order("O2", item("Milk", 1.0, 1.0, true));

        String tooBigMessage = splitter.split(tooBig).getMessage();
        cooling.setStatus(Robot.CHARGING);
        String noCoolingMessage = splitter.split(refrigerated).getMessage();
        other.setStatus(Robot.CHARGING);
        String noRobotMessage = splitter.split(refrigerated).getMessage();

        assertTrue(tooBigMessage.contains("bigger than"));
        assertTrue(noCoolingMessage.contains("needs cooling"));
        assertTrue(noRobotMessage.contains("no robot is available"));
        assertTrue(noRobotMessage.contains("for its refrigerated items"));
    }

    // ---------------------------------------------------------------- pure function and invariants

    /**
     * Tests that split changes no robot and no station, whether the order is splittable or not.
     */
    @Test
    @DisplayName("AC1 - split changes no robot and no station")
    void ac1SplitChangesNothing() {
        addRobot("R0001", 10.0, 10.0, true, 80, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 70, Robot.READY, "S002");
        addRobot("R0003", 50.0, 50.0, false, 90, Robot.CHARGING, "S001");
        Map<String, String> statusesBefore = robotStatuses();
        Map<String, Integer> freeSpotsBefore = stationFreeSpots();

        assertTrue(splitter.split(order("O1", item("A", 6.0, 6.0, true), item("B", 6.0, 6.0, false),
                item("C", 6.0, 6.0, false))).isSplittable());
        assertFalse(splitter.split(order("O2", item("Wardrobe", 99.0, 1.0, false))).isSplittable());

        assertEquals(statusesBefore, robotStatuses());
        assertEquals(freeSpotsBefore, stationFreeSpots());
    }

    /**
     * Tests, on 200 random orders (fixed seed), that every item is in exactly one sub-order, that every
     * sub-order can be carried by one available robot (a robot with cooling when it has a cooling item, R1),
     * that the ids are {@code <orderId>-1 .. <orderId>-K}, and that an order has one sub-order exactly when
     * USEI04 can assign it to a single robot (R2).
     */
    @Test
    @DisplayName("AC1 - random orders: every item in exactly one sub-order, each fits a robot, one sub-order exactly when USEI04 can assign it")
    void ac1InvariantsOnRandomOrders() {
        addRobot("R0001", 25.0, 80.0, false, 70, Robot.READY, "S001");
        addRobot("R0002", 80.0, 320.0, false, 60, Robot.READY, "S001");
        addRobot("R0003", 60.0, 220.0, true, 90, Robot.READY, "S002");
        addRobot("R0004", 40.0, 140.0, true, 50, Robot.READY, "S002");
        SingleRobotAssigner singleRobot = new SingleRobotAssigner(data);
        Random random = new Random(42);

        for (int index = 0; index < 200; index++) {
            Order order = order("O" + index);
            int itemCount = 1 + random.nextInt(30);
            for (int itemIndex = 0; itemIndex < itemCount; itemIndex++) {
                order.addItem(item("Item" + random.nextInt(10), 0.1 + random.nextDouble() * 50.0,
                        0.1 + random.nextDouble() * 200.0, random.nextInt(100) < 30));
            }

            SplitResult result = splitter.split(order);

            assertTrue(result.isSplittable(), order.getOrderId());
            assertEquals(singleRobot.isFeasible(order), result.getSubOrders().size() == 1, order.getOrderId());
            Map<OrderItem, Integer> seen = new IdentityHashMap<>();
            int number = 1;
            for (SubOrder subOrder : result.getSubOrders()) {
                assertEquals(order.getOrderId() + "-" + number++, subOrder.getId());
                OrderLoad load = OrderLoad.ofSubOrder(subOrder);
                assertTrue(data.getRobots().values().stream()
                        .anyMatch(robot -> SingleRobotAssigner.canCarryAlone(robot, load)
                                && (robot.hasCooling() || !subOrder.isRefrigerated())), subOrder.getId());
                int coolingItems = 0;
                for (OrderItem item : subOrder.getItems()) {
                    if (item.needsCooling()) {
                        coolingItems++;
                    }
                    seen.merge(item, 1, Integer::sum);
                }
                assertEquals(coolingItems > 0, subOrder.isRefrigerated(), subOrder.getId());
            }
            assertEquals(order.getItems().size(), seen.size(), order.getOrderId());
            for (OrderItem item : order.getItems()) {
                assertEquals(1, seen.get(item), order.getOrderId());
            }
        }
    }

    /**
     * Tests the real data in {@code JavaApp/data}: 9 orders have an item bigger than any robot, and the
     * 134 orders with one sub-order are exactly the 134 that USEI04 can assign to a single robot (R2).
     */
    @Test
    @DisplayName("AC1 - real data: 9 orders not splittable, 134 with one sub-order (the same 134 as USEI04)")
    void ac1RealData() {
        SystemData realData = RealDataFixture.load();
        OrderSplitter realSplitter = new OrderSplitter(realData);
        SingleRobotAssigner singleRobot = new SingleRobotAssigner(realData);
        int notSplittable = 0;
        int oneSubOrder = 0;

        for (Order order : realData.getOrders().values()) {
            SplitResult result = realSplitter.split(order);
            if (!result.isSplittable()) {
                notSplittable++;
                assertTrue(result.getMessage().contains("bigger than"), result.getMessage());
            } else if (result.getSubOrders().size() == 1) {
                oneSubOrder++;
                assertTrue(singleRobot.isFeasible(order), order.getOrderId());
            } else {
                assertFalse(singleRobot.isFeasible(order), order.getOrderId());
            }
        }

        assertEquals(200, realData.getOrders().size());
        assertEquals(9, notSplittable);
        assertEquals(134, oneSubOrder);
    }

    /**
     * Tests that invalid arguments are rejected with a meaningful exception.
     */
    @Test
    @DisplayName("AC1 - invalid arguments are rejected")
    void ac1InvalidArgumentsAreRejected() {
        Order order = order("O1", item("A", 1.0, 1.0, false));

        assertThrows(IllegalArgumentException.class, () -> new OrderSplitter(null));
        assertThrows(IllegalArgumentException.class, () -> splitter.split(null));
        assertThrows(IllegalArgumentException.class, () -> splitter.split(order("O2")));
        assertThrows(IllegalArgumentException.class, () -> splitter.split(order, -1));
        assertThrows(IllegalArgumentException.class, () -> splitter.split(order, 101));
    }
}
