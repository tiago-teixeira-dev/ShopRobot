package com.example.planning;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.Robot;
import com.example.domain.Station;
import com.example.domain.SystemData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the feasibility check and the single-robot assignment of {@link SingleRobotAssigner} (USEI04).
 */
class SingleRobotAssignerTest {

    private SystemData data;
    private SingleRobotAssigner assigner;

    @BeforeEach
    void setUp() {
        data = new SystemData();
        data.getStations().put("S001", new Station("S001", "North", 5, 0.0, 0.0));
        data.getStations().put("S002", new Station("S002", "South", 5, 0.0, 0.0));
        assigner = new SingleRobotAssigner(data);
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

    private static OrderItem item(double weight, double volume, boolean needsCooling) {
        return new OrderItem("Item", "Shop", weight, volume, needsCooling);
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

    // ---------------------------------------------------------------- AC1: isFeasible

    /**
     * Tests that an order that fits a READY robot with enough battery is feasible.
     */
    @Test
    @DisplayName("AC1 - feasible when a READY robot with enough battery can carry the weight and volume")
    void ac1FeasibleWhenOneRobotCanCarryIt() {
        addRobot("R0001", 50.0, 100.0, false, 80, Robot.READY, "S001");

        assertTrue(assigner.isFeasible(order("O1", item(12.0, 20.0, false), item(8.0, 10.0, false))));
    }

    /**
     * Tests that totals equal to the robot limits are still feasible.
     */
    @Test
    @DisplayName("AC1 - feasible when the order totals are exactly the robot limits")
    void ac1FeasibleAtTheExactLimits() {
        addRobot("R0001", 25.0, 40.0, false, 80, Robot.READY, "S001");

        assertTrue(assigner.isFeasible(order("O1", item(10.0, 15.0, false), item(15.0, 25.0, false))));
    }

    /**
     * Tests that an order heavier than every READY robot is not feasible.
     */
    @Test
    @DisplayName("AC1 - not feasible when the order is too heavy for every READY robot")
    void ac1NotFeasibleWhenTooHeavy() {
        addRobot("R0001", 25.0, 400.0, false, 80, Robot.READY, "S001");

        assertFalse(assigner.isFeasible(order("O1", item(20.0, 10.0, false), item(5.5, 10.0, false))));
    }

    /**
     * Tests that an order bulkier than every READY robot is not feasible.
     */
    @Test
    @DisplayName("AC1 - not feasible when the order is too bulky for every READY robot")
    void ac1NotFeasibleWhenTooBulky() {
        addRobot("R0001", 100.0, 40.0, false, 80, Robot.READY, "S001");

        assertFalse(assigner.isFeasible(order("O1", item(1.0, 30.0, false), item(1.0, 10.5, false))));
    }

    /**
     * Tests that robots with battery below the default minimum do not count.
     */
    @Test
    @DisplayName("AC1 - not feasible when the only robot that fits has battery below the minimum")
    void ac1NotFeasibleWhenBatteryBelowMinimum() {
        addRobot("R0001", 50.0, 100.0, false, SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT - 1, Robot.READY, "S001");

        assertFalse(assigner.isFeasible(order("O1", item(1.0, 1.0, false))));
    }

    /**
     * Tests that a robot with battery equal to the minimum counts.
     */
    @Test
    @DisplayName("AC1 - feasible when the robot battery is exactly the minimum")
    void ac1FeasibleWhenBatteryEqualsMinimum() {
        addRobot("R0001", 50.0, 100.0, false, SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT, Robot.READY, "S001");

        assertTrue(assigner.isFeasible(order("O1", item(1.0, 1.0, false))));
    }

    /**
     * Tests that the minimum battery can be given as a parameter.
     */
    @Test
    @DisplayName("AC1 - the minimum battery can be given as a parameter")
    void ac1MinimumBatteryAsParameter() {
        addRobot("R0001", 50.0, 100.0, false, 50, Robot.READY, "S001");
        Order order = order("O1", item(1.0, 1.0, false));

        assertFalse(assigner.isFeasible(order, 60));
        assertTrue(assigner.isFeasible(order, 50));
    }

    /**
     * Tests that only READY robots count, even with full battery and enough capacity.
     */
    @Test
    @DisplayName("AC1 - only READY robots count")
    void ac1OnlyReadyRobotsCount() {
        addRobot("R0001", 100.0, 400.0, true, 100, Robot.CHARGING, "S001");
        addRobot("R0002", 100.0, 400.0, true, 100, Robot.MAINTENANCE, "S001");
        addRobot("R0003", 100.0, 400.0, true, 100, Robot.BUSY, "S001");

        assertFalse(assigner.isFeasible(order("O1", item(1.0, 1.0, false))));
    }

    /**
     * Tests that an order where every item needs cooling needs a robot with cooling.
     */
    @Test
    @DisplayName("AC1 - a refrigerated order needs a robot with cooling")
    void ac1RefrigeratedOrderNeedsCoolingRobot() {
        addRobot("R0001", 100.0, 400.0, false, 100, Robot.READY, "S001");
        Order order = order("O1", item(1.0, 1.0, true), item(2.0, 2.0, true));

        assertFalse(assigner.isFeasible(order));

        addRobot("R0002", 10.0, 10.0, true, 50, Robot.READY, "S002");

        assertTrue(assigner.isFeasible(order));
    }

    /**
     * Tests that an order without refrigerated items can use a robot with cooling.
     */
    @Test
    @DisplayName("AC1 - a non-refrigerated order can use a robot with cooling")
    void ac1NonRefrigeratedOrderCanUseCoolingRobot() {
        addRobot("R0001", 50.0, 100.0, true, 80, Robot.READY, "S001");

        assertTrue(assigner.isFeasible(order("O1", item(1.0, 1.0, false))));
    }

    /**
     * Tests that a mixed order is feasible when a robot with cooling can carry its total weight and volume (R2).
     */
    @Test
    @DisplayName("AC1 - a mixed order is feasible when a robot with cooling can carry its total weight and volume (R2)")
    void ac1MixedOrderIsFeasibleWithCoolingRobot() {
        addRobot("R0001", 10.0, 20.0, true, 80, Robot.READY, "S001");

        assertTrue(assigner.isFeasible(order("O1", item(4.0, 8.0, true), item(6.0, 12.0, false))));
    }

    /**
     * Tests that a mixed order is not feasible with robots without cooling, however big they are (R1).
     */
    @Test
    @DisplayName("AC1 - a mixed order is not feasible when no READY robot has cooling (R1)")
    void ac1MixedOrderNeedsCoolingRobot() {
        addRobot("R0001", 1000.0, 1000.0, false, 100, Robot.READY, "S001");
        addRobot("R0002", 1000.0, 1000.0, true, 100, Robot.CHARGING, "S002");

        assertFalse(assigner.isFeasible(order("O1", item(1.0, 1.0, true), item(1.0, 1.0, false))));
    }

    /**
     * Tests that the robot with cooling must carry the total of a mixed order, not only its refrigerated items (R2).
     */
    @Test
    @DisplayName("AC1 - a mixed order is not feasible when the robot with cooling cannot carry its total (R2)")
    void ac1MixedOrderTooBigForCoolingRobot() {
        addRobot("R0001", 10.0, 100.0, true, 100, Robot.READY, "S001");
        addRobot("R0002", 1000.0, 1000.0, false, 100, Robot.READY, "S002");

        assertFalse(assigner.isFeasible(order("O1", item(6.0, 1.0, true), item(6.0, 1.0, false))));
    }

    /**
     * Tests the compatibility rule directly: a load with any refrigerated item needs a robot with cooling,
     * and a load without refrigerated items can use any robot (R1, R2).
     */
    @Test
    @DisplayName("AC1 - canCarryAlone: a load with any refrigerated item needs a robot with cooling (R1, R2)")
    void ac1CanCarryAloneNeedsCoolingForAnyRefrigeratedItem() {
        Robot cooling = new Robot("R0001", 50.0, 100.0, true, 80, Robot.READY, "S001");
        Robot regular = new Robot("R0002", 50.0, 100.0, false, 80, Robot.READY, "S001");
        OrderLoad mixed = OrderLoad.of(order("O1", item(1.0, 1.0, true), item(1.0, 1.0, false)));
        OrderLoad refrigerated = OrderLoad.of(order("O2", item(1.0, 1.0, true)));
        OrderLoad dry = OrderLoad.of(order("O3", item(1.0, 1.0, false)));

        assertTrue(SingleRobotAssigner.canCarryAlone(cooling, mixed));
        assertFalse(SingleRobotAssigner.canCarryAlone(regular, mixed));
        assertTrue(SingleRobotAssigner.canCarryAlone(cooling, refrigerated));
        assertFalse(SingleRobotAssigner.canCarryAlone(regular, refrigerated));
        assertTrue(SingleRobotAssigner.canCarryAlone(cooling, dry));
        assertTrue(SingleRobotAssigner.canCarryAlone(regular, dry));
    }

    /**
     * Tests that isFeasible changes no robot and no station, whether the answer is true or false.
     */
    @Test
    @DisplayName("AC1 - isFeasible changes no robot and no station")
    void ac1IsFeasibleChangesNothing() {
        addRobot("R0001", 50.0, 100.0, false, 80, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, true, 60, Robot.READY, "S002");
        addRobot("R0003", 50.0, 100.0, false, 90, Robot.CHARGING, "S001");
        Map<String, String> statusesBefore = robotStatuses();
        Map<String, Integer> freeSpotsBefore = stationFreeSpots();

        assertTrue(assigner.isFeasible(order("O1", item(1.0, 1.0, false))));
        assertFalse(assigner.isFeasible(order("O2", item(500.0, 1.0, false))));

        assertEquals(statusesBefore, robotStatuses());
        assertEquals(freeSpotsBefore, stationFreeSpots());
    }

    /**
     * Tests that invalid arguments are rejected with a meaningful exception.
     */
    @Test
    @DisplayName("AC1 - invalid arguments are rejected")
    void ac1InvalidArgumentsAreRejected() {
        Order order = order("O1", item(1.0, 1.0, false));

        assertThrows(IllegalArgumentException.class, () -> new SingleRobotAssigner(null));
        assertThrows(IllegalArgumentException.class, () -> assigner.isFeasible(null));
        assertThrows(IllegalArgumentException.class, () -> assigner.isFeasible(order("O2")));
        assertThrows(IllegalArgumentException.class, () -> assigner.isFeasible(order, -1));
        assertThrows(IllegalArgumentException.class, () -> assigner.isFeasible(order, 101));
        assertThrows(IllegalArgumentException.class, () -> assigner.assign(null));
        assertThrows(IllegalArgumentException.class, () -> assigner.assign(order, 101));
    }

    // ---------------------------------------------------------------- AC2: best robot

    /**
     * Tests that the READY robot with the highest battery is chosen.
     */
    @Test
    @DisplayName("AC2 - assigns the READY robot with the highest battery")
    void ac2HighestBatteryWins() {
        addRobot("R0001", 50.0, 100.0, false, 60, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, false, 90, Robot.READY, "S001");
        addRobot("R0003", 50.0, 100.0, false, 75, Robot.READY, "S002");

        AssignmentResult result = assigner.assign(order("O1", item(1.0, 1.0, false)));

        assertTrue(result.isFeasible());
        assertEquals("R0002", result.getRobot().getId());
    }

    /**
     * Tests that robots that are not READY are ignored even with a higher battery.
     */
    @Test
    @DisplayName("AC2 - robots that are not READY are ignored even with a higher battery")
    void ac2NotReadyRobotsAreIgnored() {
        addRobot("R0001", 50.0, 100.0, false, 100, Robot.CHARGING, "S001");
        addRobot("R0002", 50.0, 100.0, false, 99, Robot.MAINTENANCE, "S001");
        addRobot("R0003", 50.0, 100.0, false, 98, Robot.BUSY, "S001");
        addRobot("R0004", 50.0, 100.0, false, 50, Robot.READY, "S002");

        AssignmentResult result = assigner.assign(order("O1", item(1.0, 1.0, false)));

        assertEquals("R0004", result.getRobot().getId());
    }

    /**
     * Tests that robots without enough capacity are ignored even with a higher battery.
     */
    @Test
    @DisplayName("AC2 - robots without enough capacity are ignored even with a higher battery")
    void ac2RobotsWithoutCapacityAreIgnored() {
        addRobot("R0001", 5.0, 10.0, false, 95, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, false, 40, Robot.READY, "S002");

        AssignmentResult result = assigner.assign(order("O1", item(20.0, 30.0, false)));

        assertEquals("R0002", result.getRobot().getId());
    }

    /**
     * Tests that robots with the same battery are ordered by the lowest id.
     */
    @Test
    @DisplayName("AC2 - a tie in battery is broken by the lowest robot id")
    void ac2TieIsBrokenByLowestId() {
        addRobot("R0003", 50.0, 100.0, false, 80, Robot.READY, "S001");
        addRobot("R0001", 50.0, 100.0, false, 80, Robot.READY, "S002");
        addRobot("R0002", 50.0, 100.0, false, 80, Robot.READY, "S001");

        AssignmentResult result = assigner.assign(order("O1", item(1.0, 1.0, false)));

        assertEquals("R0001", result.getRobot().getId());
    }

    /**
     * Tests that a mixed order goes to a robot with cooling, even when a robot without cooling has more battery (R1, R2).
     */
    @Test
    @DisplayName("AC2 - a mixed order is assigned to the robot with cooling, even if a robot without cooling has more battery")
    void ac2MixedOrderGoesToCoolingRobot() {
        addRobot("R0001", 100.0, 400.0, false, 100, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, true, 40, Robot.READY, "S002");

        AssignmentResult result = assigner.assign(order("O1", item(1.0, 1.0, true), item(2.0, 2.0, false)));

        assertTrue(result.isFeasible());
        assertEquals("R0002", result.getRobot().getId());
    }

    /**
     * Tests that a refrigerated order goes to the robot with cooling that has the highest battery (R1).
     */
    @Test
    @DisplayName("AC2 - a refrigerated order is assigned to the robot with cooling that has the highest battery")
    void ac2RefrigeratedOrderGoesToCoolingRobotWithHighestBattery() {
        addRobot("R0001", 50.0, 100.0, false, 100, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, true, 50, Robot.READY, "S001");
        addRobot("R0003", 50.0, 100.0, true, 70, Robot.READY, "S002");

        AssignmentResult result = assigner.assign(order("O1", item(1.0, 1.0, true)));

        assertEquals("R0003", result.getRobot().getId());
    }

    /**
     * Tests that an order without refrigerated items prefers a robot without cooling, even with a lower battery (R3).
     */
    @Test
    @DisplayName("AC2 - an order without refrigerated items prefers a robot without cooling, even with a lower battery (R3)")
    void ac2DryOrderPrefersRobotWithoutCooling() {
        addRobot("R0001", 50.0, 100.0, true, 100, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, false, 30, Robot.READY, "S002");
        addRobot("R0003", 50.0, 100.0, false, 45, Robot.READY, "S001");

        AssignmentResult result = assigner.assign(order("O1", item(1.0, 1.0, false)));

        assertEquals("R0003", result.getRobot().getId());
    }

    /**
     * Tests that an order without refrigerated items uses a robot with cooling only when no robot without cooling
     * can take it: not READY, too small or battery below the minimum (R3).
     */
    @Test
    @DisplayName("AC2 - an order without refrigerated items uses a robot with cooling when no robot without cooling can take it (R3)")
    void ac2DryOrderUsesCoolingRobotWhenNoOtherCanTakeIt() {
        addRobot("R0001", 50.0, 100.0, false, 100, Robot.CHARGING, "S001");
        addRobot("R0002", 5.0, 100.0, false, 90, Robot.READY, "S001");
        addRobot("R0003", 50.0, 100.0, false, SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT - 1, Robot.READY, "S002");
        addRobot("R0004", 50.0, 100.0, true, 60, Robot.READY, "S002");

        AssignmentResult result = assigner.assign(order("O1", item(10.0, 1.0, false)));

        assertTrue(result.isFeasible());
        assertEquals("R0004", result.getRobot().getId());
    }

    /**
     * Tests that, for an order without refrigerated items, a tie between robots without cooling goes to the lowest
     * id, even when a robot with cooling has more battery (R3, D5).
     */
    @Test
    @DisplayName("AC2 - an order without refrigerated items breaks a tie between robots without cooling by the lowest id (R3)")
    void ac2DryOrderTieBetweenRobotsWithoutCooling() {
        addRobot("R0001", 50.0, 100.0, true, 100, Robot.READY, "S001");
        addRobot("R0003", 50.0, 100.0, false, 70, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, false, 70, Robot.READY, "S002");

        AssignmentResult result = assigner.assign(order("O1", item(1.0, 1.0, false)));

        assertEquals("R0002", result.getRobot().getId());
    }

    // ---------------------------------------------------------------- AC3: status and station

    /**
     * Tests that the assigned robot changes from READY to BUSY and the other robots keep their status.
     */
    @Test
    @DisplayName("AC3 - the assigned robot changes from READY to BUSY and the others keep their status")
    void ac3AssignedRobotBecomesBusy() {
        Robot best = addRobot("R0001", 50.0, 100.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, false, 70, Robot.READY, "S001");
        addRobot("R0003", 50.0, 100.0, false, 100, Robot.CHARGING, "S002");
        Map<String, String> expected = robotStatuses();
        expected.put("R0001", Robot.BUSY);

        AssignmentResult result = assigner.assign(order("O1", item(1.0, 1.0, false)));

        assertSame(best, result.getRobot());
        assertEquals(Robot.BUSY, best.getStatus());
        assertEquals(expected, robotStatuses());
    }

    /**
     * Tests that the station of the assigned robot gets one more free spot and the others do not change.
     */
    @Test
    @DisplayName("AC3 - the station of the assigned robot gets one more free spot")
    void ac3StationGetsOneMoreFreeSpot() {
        addRobot("R0001", 50.0, 100.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 50.0, 100.0, false, 70, Robot.READY, "S002");
        int freeS001Before = data.freeSpots("S001");
        int freeS002Before = data.freeSpots("S002");

        assigner.assign(order("O1", item(1.0, 1.0, false)));

        assertEquals(freeS001Before + 1, data.freeSpots("S001"));
        assertEquals(freeS002Before, data.freeSpots("S002"));
    }

    /**
     * Tests that assign uses the default minimum battery and accepts another minimum as a parameter.
     */
    @Test
    @DisplayName("AC3 - assign uses the default minimum battery unless another one is given")
    void ac3AssignUsesDefaultOrGivenMinimumBattery() {
        Robot robot = addRobot("R0001", 50.0, 100.0, false, 15, Robot.READY, "S001");
        Order order = order("O1", item(1.0, 1.0, false));

        assertFalse(assigner.assign(order).isFeasible());
        assertEquals(Robot.READY, robot.getStatus());

        assertTrue(assigner.assign(order, 10).isFeasible());
        assertEquals(Robot.BUSY, robot.getStatus());
    }

    // ---------------------------------------------------------------- AC4: nothing changes

    /**
     * Tests that a not feasible order changes no robot and no station and explains why.
     */
    @Test
    @DisplayName("AC4 - a not feasible order changes no robot and no station")
    void ac4NotFeasibleChangesNothing() {
        addRobot("R0001", 25.0, 100.0, false, 90, Robot.READY, "S001");
        addRobot("R0002", 30.0, 100.0, true, 70, Robot.READY, "S002");
        addRobot("R0003", 100.0, 400.0, false, 100, Robot.CHARGING, "S001");
        Map<String, String> statusesBefore = robotStatuses();
        Map<String, Integer> freeSpotsBefore = stationFreeSpots();

        AssignmentResult result = assigner.assign(order("O7", item(40.0, 10.0, false)));

        assertFalse(result.isFeasible());
        assertNull(result.getRobot());
        assertTrue(result.getMessage().contains("O7"));
        assertEquals(statusesBefore, robotStatuses());
        assertEquals(freeSpotsBefore, stationFreeSpots());
    }

    /**
     * Tests that a mixed order is not assigned when no READY robot has cooling, and changes nothing (R1).
     */
    @Test
    @DisplayName("AC4 - a mixed order without a READY robot with cooling is not assigned and changes no robot and no station")
    void ac4MixedOrderWithoutCoolingRobotChangesNothing() {
        addRobot("R0001", 1000.0, 1000.0, false, 100, Robot.READY, "S001");
        addRobot("R0002", 1000.0, 1000.0, true, 100, Robot.MAINTENANCE, "S002");
        Map<String, String> statusesBefore = robotStatuses();
        Map<String, Integer> freeSpotsBefore = stationFreeSpots();

        AssignmentResult result = assigner.assign(order("O8", item(1.0, 1.0, true), item(1.0, 1.0, false)));

        assertFalse(result.isFeasible());
        assertTrue(result.getMessage().contains("MIXED"));
        assertEquals(statusesBefore, robotStatuses());
        assertEquals(freeSpotsBefore, stationFreeSpots());
    }
}
