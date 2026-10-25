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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the assignment of the sub-orders of an order to different robots and the summary of
 * {@link MultiRobotAssigner} and {@link MultiRobotPlan} (USEI05, AC2 to AC4).
 */
class MultiRobotAssignerTest {

    private SystemData data;
    private MultiRobotAssigner assigner;

    @BeforeEach
    void setUp() {
        data = new SystemData();
        data.getStations().put("S001", new Station("S001", "North", 5, 0.0, 0.0));
        data.getStations().put("S002", new Station("S002", "South", 5, 0.0, 0.0));
        assigner = new MultiRobotAssigner(data);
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

    private static OrderItem item(String name, double size, boolean needsCooling) {
        return new OrderItem(name, "Shop", size, size, needsCooling);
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

    private static String robotIdOf(MultiRobotPlan plan, int subOrderIndex) {
        return plan.getRobot(plan.getSubOrders().get(subOrderIndex)).getId();
    }

    /** Three robots of 10 kg / 10 l and an order with three items of 6: three sub-orders. */
    private Order threeSubOrders() {
        return order("O1", item("A", 6.0, false), item("B", 6.0, false), item("C", 6.0, false));
    }

    // ---------------------------------------------------------------- AC2: different robots

    /**
     * Tests that every sub-order is linked to a different robot that can carry it.
     */
    @Test
    @DisplayName("AC2 - each sub-order is linked to a different available robot that can carry it")
    void ac2EachSubOrderGetsADifferentRobot() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 80, Robot.READY, "S001");
        addRobot("R0003", 10.0, 10.0, false, 70, Robot.READY, "S002");

        MultiRobotPlan plan = assigner.assign(threeSubOrders());

        assertTrue(plan.isAssigned());
        assertEquals(3, plan.getSubOrders().size());
        Set<String> robotIds = new HashSet<>();
        for (SubOrder subOrder : plan.getSubOrders()) {
            Robot robot = plan.getRobot(subOrder);
            assertTrue(SingleRobotAssigner.canCarryAlone(robot, OrderLoad.ofSubOrder(subOrder)));
            robotIds.add(robot.getId());
        }
        assertEquals(3, robotIds.size());
    }

    /**
     * Tests that ten sub-orders keep the complete numeric id set and each gets a different robot.
     */
    @Test
    @DisplayName("AC2 - ten sub-orders have ids -1 through -10 and different robots")
    void ac2TenSubOrdersGetDistinctIdsAndRobots() {
        Set<String> expectedSubOrderIds = new HashSet<>();
        for (int index = 1; index <= 10; index++) {
            addRobot(String.format("R%04d", index), 10.0, 10.0, false, 100 - index,
                    Robot.READY, "S001");
            expectedSubOrderIds.add("O1-" + index);
        }
        Order order = order("O1", java.util.stream.IntStream.rangeClosed(1, 10)
                .mapToObj(index -> item("Item " + index, 6.0, false))
                .toArray(OrderItem[]::new));

        MultiRobotPlan plan = assigner.assign(order);

        assertTrue(plan.isAssigned());
        assertEquals(expectedSubOrderIds, plan.getSubOrders().stream()
                .map(SubOrder::getId).collect(java.util.stream.Collectors.toSet()));
        Set<String> robotIds = new HashSet<>();
        for (SubOrder subOrder : plan.getSubOrders()) {
            assertNotNull(plan.getRobot(subOrder));
            robotIds.add(plan.getRobot(subOrder).getId());
        }
        assertEquals(10, robotIds.size());
    }

    /**
     * Tests that refrigerated sub-orders choose first and get a robot with cooling even when the
     * non-refrigerated robot has a higher battery. The order (11 kg) does not fit one robot, so it is split.
     */
    @Test
    @DisplayName("AC2 - refrigerated sub-orders choose first and get a robot with cooling")
    void ac2RefrigeratedSubOrdersChooseFirst() {
        addRobot("R0001", 10.0, 10.0, true, 50, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 100, Robot.READY, "S002");

        MultiRobotPlan plan = assigner.assign(order("O1", item("Book", 6.0, false), item("Milk", 5.0, true)));

        assertTrue(plan.isAssigned());
        assertTrue(plan.getSubOrders().get(0).isRefrigerated());
        assertEquals("R0001", robotIdOf(plan, 0));
        assertEquals("R0002", robotIdOf(plan, 1));
    }

    /**
     * Tests that each sub-order takes the unused robot with the highest battery, a tie going to the lowest id.
     */
    @Test
    @DisplayName("AC2 - each sub-order takes the unused robot with the highest battery, then the lowest id")
    void ac2HighestBatteryThenLowestId() {
        addRobot("R0003", 10.0, 10.0, false, 80, Robot.READY, "S001");
        addRobot("R0001", 10.0, 10.0, false, 80, Robot.READY, "S002");
        addRobot("R0002", 10.0, 10.0, false, 60, Robot.READY, "S001");
        addRobot("R0004", 10.0, 10.0, false, 95, Robot.CHARGING, "S001");

        MultiRobotPlan plan = assigner.assign(order("O1", item("A", 6.0, false), item("B", 6.0, false)));

        assertEquals("R0001", robotIdOf(plan, 0));
        assertEquals("R0003", robotIdOf(plan, 1));
        assertEquals(Robot.READY, data.getRobots().get("R0002").getStatus());
    }

    /**
     * Tests that larger sub-orders choose first. O1-2 (10 kg) only fits R0001; if O1-1 (6 kg) chose
     * first it would take R0001 (higher battery) and O1-2 would have no robot.
     */
    @Test
    @DisplayName("AC2 - larger sub-orders choose their robot first")
    void ac2LargerSubOrdersChooseFirst() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 6.0, 6.0, false, 50, Robot.READY, "S002");

        MultiRobotPlan plan = assigner.assign(order("O1", item("Big", 6.0, false),
                item("Mid A", 5.0, false), item("Mid B", 5.0, false)));

        assertTrue(plan.isAssigned());
        assertEquals("O1-1", plan.getSubOrders().get(0).getId());
        assertEquals(6.0, plan.getSubOrders().get(0).getTotalWeight(), 1e-9);
        assertEquals("R0002", robotIdOf(plan, 0));
        assertEquals("R0001", robotIdOf(plan, 1));
    }

    /**
     * Tests that the assigned robots change from READY to BUSY and the other robots keep their status.
     */
    @Test
    @DisplayName("AC2 - the assigned robots change from READY to BUSY and the others keep their status")
    void ac2AssignedRobotsBecomeBusy() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 80, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 70, Robot.READY, "S001");
        addRobot("R0004", 10.0, 10.0, false, 100, Robot.CHARGING, "S002");
        Map<String, String> expected = robotStatuses();
        expected.put("R0001", Robot.BUSY);
        expected.put("R0002", Robot.BUSY);

        MultiRobotPlan plan = assigner.assign(order("O1", item("A", 6.0, false), item("B", 6.0, false)));

        assertTrue(plan.isAssigned());
        assertEquals(expected, robotStatuses());
    }

    /**
     * Tests that each station gets one more free spot per robot that leaves it (derived occupancy).
     */
    @Test
    @DisplayName("AC2 - each station gets one more free spot per assigned robot that leaves it")
    void ac2StationFreeSpotsGrowByTheRobotsThatLeave() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 80, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 70, Robot.READY, "S001");
        addRobot("R0004", 10.0, 10.0, false, 60, Robot.READY, "S002");
        int freeS001Before = data.freeSpots("S001");
        int freeS002Before = data.freeSpots("S002");

        assertTrue(assigner.assign(threeSubOrders()).isAssigned());

        assertEquals(freeS001Before + 2, data.freeSpots("S001"));
        assertEquals(freeS002Before + 1, data.freeSpots("S002"));
    }

    /**
     * Tests that a second order cannot take the robots of the first one.
     */
    @Test
    @DisplayName("AC2 - a second order gets other robots, because the first ones are BUSY")
    void ac2SecondOrderGetsOtherRobots() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 80, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 70, Robot.READY, "S001");
        addRobot("R0004", 10.0, 10.0, false, 60, Robot.READY, "S002");

        MultiRobotPlan first = assigner.assign(order("O1", item("A", 6.0, false), item("B", 6.0, false)));
        MultiRobotPlan second = assigner.assign(order("O2", item("C", 6.0, false), item("D", 6.0, false)));

        assertEquals(Set.of("R0001", "R0002"), Set.of(robotIdOf(first, 0), robotIdOf(first, 1)));
        assertEquals(Set.of("R0003", "R0004"), Set.of(robotIdOf(second, 0), robotIdOf(second, 1)));
    }

    /**
     * Tests that an order that fits one robot gets the same robot as the USEI04 single-robot assignment.
     */
    @Test
    @DisplayName("AC2 - an order that fits one robot gets the same robot as USEI04")
    void ac2OrderThatFitsOneRobotGetsTheUsei04Robot() {
        addRobot("R0001", 50.0, 100.0, false, 60, Robot.READY, "S001");
        addRobot("R0002", 5.0, 5.0, false, 99, Robot.READY, "S002");
        addRobot("R0003", 50.0, 100.0, true, 85, Robot.READY, "S001");
        Order order = order("O1", item("A", 8.0, false), item("B", 4.0, false));
        AssignmentResult single = new SingleRobotAssigner(data).assign(order);
        single.getRobot().setStatus(Robot.READY);

        MultiRobotPlan plan = assigner.assign(order);

        assertEquals(1, plan.getSubOrders().size());
        assertEquals(single.getRobot().getId(), robotIdOf(plan, 0));
    }

    /**
     * Tests that a mixed order that one robot with cooling can carry is not split and gets the same robot
     * as USEI04 (forum rule R2): the robot with cooling with the highest battery, even if a robot without
     * cooling has more battery.
     */
    @Test
    @DisplayName("AC2 - a mixed order that fits one robot with cooling stays whole and gets the USEI04 robot (R2)")
    void ac2MixedOrderThatFitsOneCoolingRobotGetsTheUsei04Robot() {
        addRobot("R0001", 50.0, 100.0, false, 99, Robot.READY, "S001");
        addRobot("R0002", 20.0, 20.0, true, 60, Robot.READY, "S002");
        addRobot("R0003", 50.0, 100.0, true, 85, Robot.READY, "S001");
        Order order = order("O1", item("Milk", 2.0, true), item("Book", 10.0, false));
        AssignmentResult single = new SingleRobotAssigner(data).assign(order);
        single.getRobot().setStatus(Robot.READY);

        MultiRobotPlan plan = assigner.assign(order);

        assertTrue(plan.isAssigned());
        assertEquals(1, plan.getSubOrders().size());
        assertEquals(2, plan.getSubOrders().get(0).getItemCount());
        assertEquals("R0003", robotIdOf(plan, 0));
        assertEquals(single.getRobot().getId(), robotIdOf(plan, 0));
    }

    /**
     * Tests that a sub-order with a cooling item goes to a robot with cooling, even when a robot without
     * cooling has more battery (forum rule R1). The order (18 kg) is split into a mixed sub-order
     * (Milk + Box A, R4) and Box B.
     */
    @Test
    @DisplayName("AC2 - a sub-order with a cooling item never goes to a robot without cooling, even with more battery (R1)")
    void ac2SubOrderWithCoolingItemGetsARobotWithCooling() {
        addRobot("R0001", 10.0, 10.0, true, 40, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 100, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 90, Robot.READY, "S001");

        MultiRobotPlan plan = assigner.assign(order("O1", item("Box A", 8.0, false),
                item("Milk", 2.0, true), item("Box B", 8.0, false)));

        assertTrue(plan.isAssigned());
        assertEquals(2, plan.getSubOrders().size());
        SubOrder mixed = plan.getSubOrders().get(0);
        assertTrue(mixed.isRefrigerated());
        assertEquals(2, mixed.getItemCount());
        assertEquals("R0001", plan.getRobot(mixed).getId());
        assertEquals("R0002", robotIdOf(plan, 1));
    }

    /**
     * Tests that a sub-order without cooling items prefers a robot without cooling, even with less
     * battery, so robots with cooling stay free for refrigerated items (forum rule R3, as in USEI04).
     */
    @Test
    @DisplayName("AC2 - a sub-order without cooling items prefers a robot without cooling, even with less battery (R3)")
    void ac2DrySubOrderPrefersARobotWithoutCooling() {
        Robot cooling = addRobot("R0001", 10.0, 10.0, true, 100, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 50, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 40, Robot.READY, "S001");

        MultiRobotPlan plan = assigner.assign(order("O1", item("A", 6.0, false), item("B", 6.0, false)));

        assertTrue(plan.isAssigned());
        assertEquals(Set.of("R0002", "R0003"), Set.of(robotIdOf(plan, 0), robotIdOf(plan, 1)));
        assertEquals(Robot.READY, cooling.getStatus());
    }

    /**
     * Tests that assign uses the default minimum battery unless another one is given.
     */
    @Test
    @DisplayName("AC2 - assign uses the default minimum battery unless another one is given")
    void ac2DefaultOrGivenMinimumBattery() {
        Robot robot = addRobot("R0001", 10.0, 10.0, false, 15, Robot.READY, "S001");
        Order order = order("O1", item("A", 1.0, false));

        assertFalse(assigner.assign(order).isAssigned());
        assertEquals(Robot.READY, robot.getStatus());

        assertTrue(assigner.assign(order, 10).isAssigned());
        assertEquals(Robot.BUSY, robot.getStatus());
    }

    /**
     * Tests that robots at both inclusive battery thresholds are eligible.
     */
    @Test
    @DisplayName("AC2 - robots at minimum battery thresholds 0 and 100 are eligible")
    void ac2MinimumBatteryEndpointsAreInclusive() {
        Robot emptyBattery = addRobot("R0001", 10.0, 10.0, false, 0, Robot.READY, "S001");

        MultiRobotPlan atZero = assigner.assign(order("O1", item("A", 1.0, false)), 0);

        assertTrue(atZero.isAssigned());
        assertEquals(emptyBattery.getId(), robotIdOf(atZero, 0));

        Robot fullBattery = addRobot("R0002", 10.0, 10.0, false, 100, Robot.READY, "S002");
        MultiRobotPlan atOneHundred = assigner.assign(order("O2", item("B", 1.0, false)), 100);

        assertTrue(atOneHundred.isAssigned());
        assertEquals(fullBattery.getId(), robotIdOf(atOneHundred, 0));
    }

    // ---------------------------------------------------------------- AC3: summary

    /**
     * Tests that the summary shows the original order, the sub-orders, their cooling and the robot of
     * each one. The order (14 kg) is split into Milk + Book, a mixed sub-order (R4), and Lamp.
     */
    @Test
    @DisplayName("AC3 - the summary shows the original order, the sub-orders, their cooling and the robot of each one")
    void ac3SummaryShowsOrderSubOrdersAndRobots() {
        addRobot("R0001", 10.0, 10.0, true, 90, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 80, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 70, Robot.READY, "S001");

        MultiRobotPlan plan = assigner.assign(order("O1", item("Milk", 2.0, true),
                item("Book", 6.0, false), item("Lamp", 6.0, false)));
        String summary = plan.toString();

        assertTrue(plan.isAssigned());
        assertTrue(summary.contains("Order O1"));
        assertTrue(summary.contains("customer C0001"));
        assertTrue(summary.contains("3 item(s)"));
        assertTrue(summary.contains("2 sub-order(s), assigned"));
        String[] lines = summary.split("\\R");
        assertEquals(3, lines.length);
        for (int index = 0; index < 2; index++) {
            SubOrder subOrder = plan.getSubOrders().get(index);
            String line = lines[index + 1];
            assertTrue(line.contains(subOrder.getId()), line);
            assertTrue(line.contains("robot " + plan.getRobot(subOrder).getId()), line);
        }
        assertTrue(lines[1].contains("| mixed "), lines[1]);
        assertTrue(lines[2].contains("| non-refrigerated "), lines[2]);
    }

    /**
     * Tests the three cooling labels of the summary: refrigerated (every item), mixed and non-refrigerated.
     */
    @Test
    @DisplayName("AC3 - the summary labels each sub-order refrigerated, mixed or non-refrigerated")
    void ac3SummaryLabelsTheCoolingOfEachSubOrder() {
        addRobot("R0001", 10.0, 10.0, true, 90, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, true, 85, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 80, Robot.READY, "S001");

        MultiRobotPlan plan = assigner.assign(order("O1", item("Ice A", 7.0, true), item("Ice B", 7.0, true),
                item("Pen", 3.0, false), item("Box", 6.0, false)));
        String[] lines = plan.toString().split("\\R");

        assertTrue(plan.isAssigned());
        assertEquals(4, lines.length);
        assertTrue(lines[1].contains("| mixed "), lines[1]);
        assertTrue(lines[2].contains("| refrigerated "), lines[2]);
        assertTrue(lines[3].contains("| non-refrigerated "), lines[3]);
    }

    /**
     * Tests the summary of an order whose sub-orders could not be assigned.
     */
    @Test
    @DisplayName("AC3 - the summary of a not assigned order shows its sub-orders without robots")
    void ac3SummaryOfANotAssignedOrder() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");

        String summary = assigner.assign(order("O1", item("A", 6.0, false), item("B", 6.0, false))).toString();

        assertTrue(summary.contains("NOT assigned"));
        assertTrue(summary.contains("1 robot(s) missing"));
        assertTrue(summary.contains("O1-1"));
        assertTrue(summary.contains("O1-2"));
        assertTrue(summary.contains("robot -"));
    }

    /**
     * Tests the summary of an order that cannot be split.
     */
    @Test
    @DisplayName("AC3 - the summary of a not splittable order shows the reason")
    void ac3SummaryOfANotSplittableOrder() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");

        String summary = assigner.assign(order("O1", item("Wardrobe", 60.0, false))).toString();

        assertTrue(summary.contains("Order O1"));
        assertTrue(summary.contains("not splittable"));
        assertTrue(summary.contains("'Wardrobe'"));
    }

    // ---------------------------------------------------------------- AC4: not enough robots

    /**
     * Tests that with more sub-orders than available robots no sub-order is assigned and nothing changes.
     */
    @Test
    @DisplayName("AC4 - more sub-orders than available robots: no sub-order is assigned and nothing changes")
    void ac4MoreSubOrdersThanRobots() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 80, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 100, Robot.CHARGING, "S001");
        Map<String, String> statusesBefore = robotStatuses();
        Map<String, Integer> freeSpotsBefore = stationFreeSpots();

        MultiRobotPlan plan = assigner.assign(threeSubOrders());

        assertTrue(plan.isSplittable());
        assertFalse(plan.isAssigned());
        assertEquals(3, plan.getSubOrders().size());
        for (SubOrder subOrder : plan.getSubOrders()) {
            assertNull(plan.getRobot(subOrder));
        }
        assertEquals(1, plan.getMissingRobots());
        assertTrue(plan.getMessage().contains("O1"));
        assertTrue(plan.getMessage().contains("1 robot(s) missing"));
        assertEquals(statusesBefore, robotStatuses());
        assertEquals(freeSpotsBefore, stationFreeSpots());
    }

    /**
     * Tests that missing robots with cooling are counted, even when robots without cooling are free.
     */
    @Test
    @DisplayName("AC4 - too few robots with cooling: no sub-order is assigned and the missing robots are counted")
    void ac4NotEnoughRobotsWithCooling() {
        addRobot("R0001", 10.0, 10.0, true, 90, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 80, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 70, Robot.READY, "S001");
        addRobot("R0004", 10.0, 10.0, false, 60, Robot.READY, "S002");
        Map<String, String> statusesBefore = robotStatuses();

        MultiRobotPlan plan = assigner.assign(order("O1", item("Ice A", 6.0, true),
                item("Ice B", 6.0, true), item("Book", 6.0, false)));

        assertEquals(3, plan.getSubOrders().size());
        assertFalse(plan.isAssigned());
        assertEquals(1, plan.getMissingRobots());
        assertEquals(statusesBefore, robotStatuses());
    }

    /**
     * Tests the all-or-nothing rule with a mixed sub-order: the order is split into Ice A + Box (mixed, R4)
     * and Ice B, both need a robot with cooling, and there is only one. Nothing is assigned.
     */
    @Test
    @DisplayName("AC4 - a mixed sub-order without a free robot with cooling: no sub-order is assigned and nothing changes")
    void ac4MixedSubOrderWithoutAFreeCoolingRobot() {
        addRobot("R0001", 10.0, 10.0, true, 90, Robot.READY, "S001");
        addRobot("R0002", 10.0, 10.0, false, 80, Robot.READY, "S002");
        addRobot("R0003", 10.0, 10.0, false, 70, Robot.READY, "S001");
        Map<String, String> statusesBefore = robotStatuses();
        Map<String, Integer> freeSpotsBefore = stationFreeSpots();

        MultiRobotPlan plan = assigner.assign(order("O1", item("Ice A", 7.0, true),
                item("Ice B", 7.0, true), item("Box", 3.0, false)));

        assertEquals(2, plan.getSubOrders().size());
        SubOrder mixed = plan.getSubOrders().get(0);
        assertTrue(mixed.isRefrigerated());
        assertEquals(2, mixed.getItemCount());
        assertFalse(plan.isAssigned());
        assertEquals(1, plan.getMissingRobots());
        assertEquals(statusesBefore, robotStatuses());
        assertEquals(freeSpotsBefore, stationFreeSpots());
    }

    /**
     * Tests that an order that cannot be split assigns nothing and changes nothing.
     */
    @Test
    @DisplayName("AC4 - an order that cannot be split assigns nothing and changes nothing")
    void ac4NotSplittableChangesNothing() {
        addRobot("R0001", 10.0, 10.0, false, 90, Robot.READY, "S001");
        Map<String, String> statusesBefore = robotStatuses();
        Map<String, Integer> freeSpotsBefore = stationFreeSpots();

        MultiRobotPlan plan = assigner.assign(order("O1", item("Pen", 1.0, false), item("Wardrobe", 60.0, false)));

        assertFalse(plan.isSplittable());
        assertFalse(plan.isAssigned());
        assertTrue(plan.getSubOrders().isEmpty());
        assertTrue(plan.getMessage().contains("'Wardrobe'"));
        assertEquals(statusesBefore, robotStatuses());
        assertEquals(freeSpotsBefore, stationFreeSpots());
    }

    /**
     * Tests the real data in {@code JavaApp/data}, each order on the initial robots (the robots of an
     * assigned order are set back to READY before the next one): 191 orders are assigned and the
     * other 9 cannot be split.
     */
    @Test
    @DisplayName("AC2 - real data: 191 of the 200 orders can be assigned, the other 9 cannot be split")
    void ac2RealData() {
        SystemData realData = RealDataFixture.load();
        MultiRobotAssigner realAssigner = new MultiRobotAssigner(realData);
        int assigned = 0;
        int notSplittable = 0;

        for (Order order : realData.getOrders().values()) {
            MultiRobotPlan plan = realAssigner.assign(order);
            if (plan.isAssigned()) {
                assigned++;
                Set<String> robotIds = new HashSet<>();
                for (SubOrder subOrder : plan.getSubOrders()) {
                    robotIds.add(plan.getRobot(subOrder).getId());
                }
                assertEquals(plan.getSubOrders().size(), robotIds.size(), order.getOrderId());
                for (SubOrder subOrder : plan.getSubOrders()) {
                    plan.getRobot(subOrder).setStatus(Robot.READY);
                }
            } else if (!plan.isSplittable()) {
                notSplittable++;
            }
        }

        assertEquals(191, assigned);
        assertEquals(9, notSplittable);
    }

    /**
     * Tests that invalid arguments are rejected with a meaningful exception.
     */
    @Test
    @DisplayName("AC2 - invalid arguments are rejected")
    void ac2InvalidArgumentsAreRejected() {
        Order order = order("O1", item("A", 1.0, false));

        assertThrows(IllegalArgumentException.class, () -> new MultiRobotAssigner(null));
        assertThrows(IllegalArgumentException.class, () -> assigner.assign(null));
        assertThrows(IllegalArgumentException.class, () -> assigner.assign(order("O2")));
        assertThrows(IllegalArgumentException.class, () -> assigner.assign(order, -1));
        assertThrows(IllegalArgumentException.class, () -> assigner.assign(order, 101));
    }
}
