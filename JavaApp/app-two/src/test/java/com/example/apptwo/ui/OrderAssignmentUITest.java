package com.example.apptwo.ui;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.Robot;
import com.example.domain.Station;
import com.example.domain.SystemData;
import com.example.planning.PendingOrderQueue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link OrderAssignmentUI}, the back-office screens of the single-robot assignment (USEI04)
 * and of the split across robots (USEI05).
 */
class OrderAssignmentUITest {

    private SystemData data;
    private PendingOrderQueue queue;

    /**
     * Three READY robots and four orders:
     * O00001 fits one robot; O00002 (3 x 50 kg) needs three robots of 60 kg and there is one;
     * O00003 (2 x 35 kg) needs two robots and gets R0001 and R0003; O00004 (100 kg) fits no robot.
     */
    @BeforeEach
    void setUp() {
        data = new SystemData();
        data.getStations().put("S001", new Station("S001", "North", 5, 0.0, 0.0));
        data.getStations().put("S002", new Station("S002", "South", 5, 0.0, 0.0));
        addRobot("R0001", 60.0, 220.0, false, 95, "S001");
        addRobot("R0002", 25.0, 80.0, false, 72, "S002");
        addRobot("R0003", 40.0, 140.0, true, 80, "S002");
        addOrder("O00001", "2026-10-06T10:00", 5.0);
        addOrder("O00002", "2026-10-06T11:00", 50.0, 50.0, 50.0);
        addOrder("O00003", "2026-10-06T12:00", 35.0, 35.0);
        addOrder("O00004", "2026-10-06T13:00", 100.0);
        queue = PendingOrderQueue.from(data);
    }

    private void addRobot(String id, double maxWeight, double maxVolume, boolean cooling, int battery,
                          String stationId) {
        data.getRobots().put(id, new Robot(id, maxWeight, maxVolume, cooling, battery, Robot.READY, stationId));
    }

    private void addOrder(String id, String deadline, double... weights) {
        Order order = new Order(id, "C0001", LocalDateTime.parse(deadline));
        for (int i = 0; i < weights.length; i++) {
            order.addItem(new OrderItem("Item " + (i + 1), "Shop", weights[i], 10.0, false));
        }
        data.getOrders().put(id, order);
    }

    /** Runs one screen with the given typed lines and returns what was printed. */
    private String run(String typed, Consumer<OrderAssignmentUI> screen) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        screen.accept(new OrderAssignmentUI(
                new Scanner(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8))),
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                data, queue));
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private String assignToOneRobot(String typed) {
        return run(typed, OrderAssignmentUI::assignToOneRobot);
    }

    private String splitAcrossRobots(String typed) {
        return run(typed, OrderAssignmentUI::splitAcrossRobots);
    }

    private String status(String robotId) {
        return data.getRobots().get(robotId).getStatus();
    }

    private void assertAllRobotsReady() {
        for (Robot robot : data.getRobots().values()) {
            assertEquals(Robot.READY, robot.getStatus(), robot.getId());
        }
    }

    // ---------------------------------------------------------------- USEI04

    @Test
    @DisplayName("USEI04 AC1 - the feasibility check changes nothing when the operator does not assign")
    void usei04Ac1CheckOnly() {
        String output = assignToOneRobot("O00001\n\nn\n");
        assertTrue(output.contains("Order O00001 can be delivered by one robot"));
        assertTrue(output.contains("Nothing was changed."));
        assertAllRobotsReady();
        assertTrue(queue.contains("O00001"));
    }

    @Test
    @DisplayName("USEI04 AC2 - Enter picks the next pending order and it goes to the best robot")
    void usei04Ac2BestRobot() {
        String output = assignToOneRobot("\n\ny\n");
        assertTrue(output.contains("Order O00001 assigned to robot R0001"));
        assertEquals(Robot.BUSY, status("R0001"));
        assertEquals(Robot.READY, status("R0002"));
        assertEquals(Robot.READY, status("R0003"));
    }

    @Test
    @DisplayName("USEI04 AC3 - the robot becomes BUSY, its station gets a free spot and the order leaves the queue")
    void usei04Ac3StatusStationAndQueue() {
        assertEquals(4, data.freeSpots("S001"));
        String output = assignToOneRobot("O00001\n\ny\n");
        assertEquals(Robot.BUSY, status("R0001"));
        assertEquals(5, data.freeSpots("S001"));
        assertTrue(output.contains("Station S001 now has 5 free spot(s)."));
        assertTrue(output.contains("Order O00001 left the pending queue."));
        assertFalse(queue.contains("O00001"));
    }

    @Test
    @DisplayName("USEI04 AC4 - a not feasible order shows why, changes nothing and stays pending")
    void usei04Ac4NotFeasible() {
        String output = assignToOneRobot("O00002\n\n");
        assertTrue(output.contains("Order O00002 is not feasible for a single robot"));
        assertTrue(output.contains("option 5"));
        assertFalse(output.contains("Assign it now?"));
        assertAllRobotsReady();
        assertTrue(queue.contains("O00002"));
    }

    @Test
    @DisplayName("USEI04 AC1 - the minimum battery typed by the operator is used")
    void usei04MinimumBattery() {
        String output = assignToOneRobot("O00001\n96\n");
        assertTrue(output.contains("battery >= 96%"));
        assertAllRobotsReady();
    }

    @Test
    void usei04TextBatteryIsReported() {
        String output = assignToOneRobot("O00001\nabc\n");
        assertTrue(output.contains("Invalid number: 'abc'."));
        assertAllRobotsReady();
    }

    @Test
    void usei04BatteryOutOfRangeIsReported() {
        String output = assignToOneRobot("O00001\n150\n");
        assertTrue(output.contains("Error: Minimum battery must be between 0 and 100 (was 150)."));
        assertAllRobotsReady();
    }

    // ---------------------------------------------------------------- USEI05

    @Test
    @DisplayName("USEI05 AC1, AC2, AC3 - split, each sub-order on a different robot, summary, order leaves the queue")
    void usei05Ac1Ac2Ac3SplitAssignAndSummary() {
        String output = splitAcrossRobots("O00003\n\ny\n");
        assertTrue(output.contains("Order O00003 split into 2 sub-order(s)."));
        assertTrue(output.contains("2 sub-order(s), assigned."));
        assertTrue(output.contains("O00003-1"));
        assertTrue(output.contains("O00003-2"));
        assertTrue(output.contains("robot R0001"));
        assertTrue(output.contains("robot R0003"));
        assertEquals(Robot.BUSY, status("R0001"));
        assertEquals(Robot.BUSY, status("R0003"));
        assertEquals(Robot.READY, status("R0002"));
        assertTrue(output.contains("Order O00003 left the pending queue."));
        assertFalse(queue.contains("O00003"));
    }

    @Test
    @DisplayName("USEI05 AC1 - the split is shown first and changes nothing when the operator does not assign")
    void usei05Ac1SplitOnly() {
        String output = splitAcrossRobots("O00003\n\nn\n");
        assertTrue(output.contains("Order O00003 split into 2 sub-order(s)."));
        assertTrue(output.contains("Nothing was changed."));
        assertAllRobotsReady();
        assertTrue(queue.contains("O00003"));
    }

    @Test
    @DisplayName("USEI05 AC4 - not enough robots: no sub-order is assigned and the order stays pending")
    void usei05Ac4NotEnoughRobots() {
        String output = splitAcrossRobots("O00002\n\ny\n");
        assertTrue(output.contains("NOT assigned: 2 robot(s) missing."));
        assertAllRobotsReady();
        assertTrue(queue.contains("O00002"));
    }

    @Test
    void usei05NotSplittableShowsWhyWithoutAsking() {
        String output = splitAcrossRobots("O00004\n\n");
        assertTrue(output.contains("Order O00004 cannot be split"));
        assertFalse(output.contains("Assign it now?"));
        assertAllRobotsReady();
        assertTrue(queue.contains("O00004"));
    }

    @Test
    void usei05TextBatteryIsReported() {
        assertTrue(splitAcrossRobots("O00003\nabc\n").contains("Invalid number: 'abc'."));
        assertAllRobotsReady();
    }

    // ---------------------------------------------------------------- order choice (both options)

    @Test
    void unknownOrderIsReported() {
        assertTrue(assignToOneRobot("O99999\n").contains("Order not found: O99999"));
        assertTrue(splitAcrossRobots("O99999\n").contains("Order not found: O99999"));
    }

    @Test
    void orderAlreadyAssignedCannotBeAssignedAgain() {
        assignToOneRobot("O00001\n\ny\n");
        assertTrue(assignToOneRobot("O00001\n").contains("Order O00001 is no longer pending (already assigned)."));
        assertTrue(splitAcrossRobots("O00001\n").contains("Order O00001 is no longer pending (already assigned)."));
    }

    @Test
    void emptyQueueIsReported() {
        queue = new PendingOrderQueue();
        assertTrue(assignToOneRobot("").contains("No pending orders."));
        assertTrue(splitAcrossRobots("").contains("No pending orders."));
    }

    @Test
    void endOfInputAnswersNo() {
        // Must return instead of waiting forever, and must not assign without a "y".
        assignToOneRobot("O00001\n\n");
        splitAcrossRobots("O00003\n\n");
        assertAllRobotsReady();
    }
}
