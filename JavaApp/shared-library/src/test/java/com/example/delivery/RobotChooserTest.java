package com.example.delivery;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of {@link RobotChooser} (USLP17 AC6, D3, D6): one robot per sub-order, the shortest trip first,
 * only robots with enough battery, in time for the preparation and free for the whole trip.
 */
class RobotChooserTest {

    private static final LocalDateTime DELIVERY = LocalDateTime.of(2026, 12, 5, 15, 0);
    private static final LocalDateTime MORNING = LocalDateTime.of(2026, 12, 5, 10, 0);

    private static final MallPoint SPOT = new MallPoint(0, -8.6530, 41.1800);
    private static final MallPoint ZARA = new MallPoint(0, -8.6555, 41.1800);
    private static final MallPoint NEAR_STATION = new MallPoint(0, -8.6560, 41.1800);
    private static final MallPoint FAR_STATION = new MallPoint(0, -8.6400, 41.1900);

    private final RobotChooser chooser = new RobotChooser(new RoutePlanner(List.of()), new TripPlanner());

    private static AvailableRobot robot(String id, double battery, double maxWeight, boolean cold, MallPoint station) {
        return new AvailableRobot(id, battery, maxWeight, 80, cold, "S-" + id, station);
    }

    private static SubOrderLoad load(double weight, boolean cold) {
        OrderLine line = new OrderLine(1, "P1", "Product", 1, weight, 1, cold, 10, "Zara", ZARA);
        return new SubOrderLoad(cold, List.of(new SubOrderLoad.Item(line, 1)));
    }

    private List<RobotAssignment> choose(List<SubOrderLoad> loads, List<AvailableRobot> robots, LocalDateTime processedAt) {
        return chooser.choose(loads, robots, "FNAC", SPOT, DELIVERY, processedAt);
    }

    /**
     * Tests that the robot with the shortest trip (the closest station) is chosen (D6).
     */
    @Test
    void D6_closestStationIsChosen() {
        List<RobotAssignment> result = choose(List.of(load(5, false)),
                List.of(robot("R0001", 80, 25, false, FAR_STATION), robot("R0002", 80, 25, false, NEAR_STATION)),
                MORNING);

        assertEquals("R0002", result.get(0).robot().robotId());
    }

    /**
     * Tests that a robot below 20% is not used (AC6).
     */
    @Test
    void AC6_robotBelow20PercentIsNotUsed() {
        List<RobotAssignment> result = choose(List.of(load(5, false)),
                List.of(robot("R0002", 15, 25, false, NEAR_STATION), robot("R0001", 80, 25, false, FAR_STATION)),
                MORNING);

        assertEquals("R0001", result.get(0).robot().robotId());
    }

    /**
     * Tests the reason when no robot has enough battery (AC6, AC8).
     */
    @Test
    void AC6_noRobotWithEnoughBatteryIsRejected() {
        OrderRejectedException e = assertThrows(OrderRejectedException.class,
                () -> choose(List.of(load(5, false)), List.of(robot("R0002", 10, 25, false, NEAR_STATION)), MORNING));

        assertEquals("No robot is available with enough battery.", e.getMessage());
    }

    /**
     * Tests that a robot that cannot carry the load is not used.
     */
    @Test
    void robotTooSmallIsNotUsed() {
        List<RobotAssignment> result = choose(List.of(load(20, false)),
                List.of(robot("R0002", 80, 10, false, NEAR_STATION), robot("R0001", 80, 25, false, FAR_STATION)),
                MORNING);

        assertEquals("R0001", result.get(0).robot().robotId());
    }

    /**
     * Tests that each robot is used once in the same order.
     */
    @Test
    void eachRobotIsUsedOnce() {
        List<RobotAssignment> result = choose(List.of(load(5, false), load(5, false)),
                List.of(robot("R0002", 80, 25, false, NEAR_STATION), robot("R0001", 80, 25, false, FAR_STATION)),
                MORNING);

        assertEquals(2, result.size());
        assertNotEquals(result.get(0).robot().robotId(), result.get(1).robot().robotId());
    }

    /**
     * Tests that a refrigerated load gets a refrigerated robot (forum USLP12).
     */
    @Test
    void refrigeratedLoadGetsARefrigeratedRobot() {
        List<RobotAssignment> result = choose(List.of(load(5, true)),
                List.of(robot("R0002", 80, 25, false, NEAR_STATION), robot("R0005", 80, 25, true, FAR_STATION)),
                MORNING);

        assertEquals("R0005", result.get(0).robot().robotId());
    }

    /**
     * Tests the reason when the order cannot be prepared in time (A1, AC8).
     */
    @Test
    void A1_tooLateIsRejected() {
        OrderRejectedException e = assertThrows(OrderRejectedException.class,
                () -> choose(List.of(load(5, false)),
                        List.of(robot("R0002", 80, 25, false, NEAR_STATION)),
                        LocalDateTime.of(2026, 12, 5, 14, 30)));

        assertEquals("The order cannot be prepared and delivered by 15:00.", e.getMessage());
    }

    /**
     * Tests that the plan of the chosen robot comes with the assignment (AC9).
     */
    @Test
    void AC9_planComesWithTheRobot() {
        List<RobotAssignment> result = choose(List.of(load(5, false)),
                List.of(robot("R0002", 80, 25, false, NEAR_STATION)), MORNING);

        assertEquals(DELIVERY, result.get(0).plan().stops().get(2).time());
    }

    /**
     * Tests that a robot with a reserved trip in the window of its trip is not used, and that the next
     * robot is chosen (D3). The calendar also receives the exact window of the trip.
     */
    @Test
    void D3_robotReservedDuringTheTripIsNotUsed() {
        List<LocalDateTime> windows = new java.util.ArrayList<>();
        RobotCalendar calendar = (robotId, start, end) -> {
            windows.add(start);
            windows.add(end);
            return !robotId.equals("R0002");
        };
        RobotChooser withCalendar = new RobotChooser(new RoutePlanner(List.of()), new TripPlanner(), calendar);

        List<RobotAssignment> result = withCalendar.choose(List.of(load(5, false)),
                List.of(robot("R0002", 80, 25, false, NEAR_STATION), robot("R0001", 80, 25, false, FAR_STATION)),
                "FNAC", SPOT, DELIVERY, MORNING);

        assertEquals("R0001", result.get(0).robot().robotId());
        assertTrue(windows.contains(result.get(0).plan().start()));
        assertTrue(windows.contains(result.get(0).plan().returnTime()));
    }

    /**
     * Tests the reason when every robot is reserved during the trip (D3, AC8).
     */
    @Test
    void D3_noFreeRobotIsRejected() {
        RobotChooser withCalendar = new RobotChooser(new RoutePlanner(List.of()), new TripPlanner(),
                (robotId, start, end) -> false);

        OrderRejectedException e = assertThrows(OrderRejectedException.class,
                () -> withCalendar.choose(List.of(load(5, false)),
                        List.of(robot("R0002", 80, 25, false, NEAR_STATION)), "FNAC", SPOT, DELIVERY, MORNING));

        assertEquals("No robot is free for the whole trip.", e.getMessage());
    }
}
