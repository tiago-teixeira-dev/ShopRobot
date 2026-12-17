package com.example.delivery;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of {@link TripPlan} and {@link TripPlan} (USLP17 AC4, AC5, AC6, A1, A3).
 *
 * <p>The routes are built by hand with round metres: 500 m take 10 minutes at 3 km/h.</p>
 */
class TripPlannerTest {

    private static final LocalDateTime DELIVERY = LocalDateTime.of(2026, 12, 5, 15, 0);
    private static final MallPoint P0 = new MallPoint(0, -8.655, 41.18);
    private static final MallPoint P1 = new MallPoint(1, -8.655, 41.18);

    private final TripPlanner planner = new TripPlanner();

    /** One level: 500 m to the shop, 1000 m to the spot, endMetres back to the station. */
    private static List<RouteStop> oneLevel(double endMetres) {
        return List.of(
                new RouteStop(RouteStop.Type.START, "S001", P0, 0),
                new RouteStop(RouteStop.Type.SHOP, "Zara", P0, 500),
                new RouteStop(RouteStop.Type.DELIVERY, "FNAC", P0, 1000),
                new RouteStop(RouteStop.Type.END, "S001", P0, endMetres));
    }

    /**
     * Tests that the start is worked back from the delivery time (AC5):
     * 10 min to the shop + 10 min at the shop + 20 min to the spot = 40 min, so 14:20.
     */
    @Test
    void AC5_startWorkedBackFromTheDeliveryTime() {
        TripPlan plan = planner.plan(oneLevel(1500), DELIVERY, 80);

        assertEquals(LocalDateTime.of(2026, 12, 5, 14, 20), plan.start());
    }

    /**
     * Tests the time at each stop: shop 14:30, spot at the delivery time, back after the 10 min wait
     * and 30 min of moving (AC4).
     */
    @Test
    void AC4_timeAtEachStop() {
        TripPlan plan = planner.plan(oneLevel(1500), DELIVERY, 80);

        assertEquals(LocalDateTime.of(2026, 12, 5, 14, 30), plan.stops().get(1).time());
        assertEquals(DELIVERY, plan.stops().get(2).time());
        assertEquals(LocalDateTime.of(2026, 12, 5, 15, 40), plan.returnTime());
    }

    /**
     * Tests that a level change adds 5 minutes (AC4):
     * 2 min to the elevator + 5 min level change + 1 min to the shop + 10 min at the shop + 3 min to the spot = 21 min.
     */
    @Test
    void AC4_levelChangeAddsFiveMinutes() {
        List<RouteStop> route = List.of(
                new RouteStop(RouteStop.Type.START, "S001", P0, 0),
                new RouteStop(RouteStop.Type.ELEVATOR_IN, "Elevator 1", P0, 100),
                new RouteStop(RouteStop.Type.ELEVATOR_OUT, "Elevator 1", P1, 0),
                new RouteStop(RouteStop.Type.SHOP, "Pingo Doce", P1, 50),
                new RouteStop(RouteStop.Type.DELIVERY, "Zara", P1, 150),
                new RouteStop(RouteStop.Type.END, "S001", P0, 300));

        TripPlan plan = planner.plan(route, DELIVERY, 80);

        assertEquals(LocalDateTime.of(2026, 12, 5, 14, 39), plan.start());
        assertEquals(LocalDateTime.of(2026, 12, 5, 14, 46), plan.stops().get(2).time());
        assertEquals(LocalDateTime.of(2026, 12, 5, 14, 47), plan.firstShopTime());
    }

    /**
     * Tests the battery at each stop (AC6, A3): moving uses metres / 30 km, stopping uses minutes / 8 h.
     */
    @Test
    void AC6_batteryAtEachStop() {
        TripPlan plan = planner.plan(oneLevel(1500), DELIVERY, 80);

        assertEquals(80.0, plan.batteryAtDeparture(), 1e-9);
        assertEquals(80 - 1.6667, plan.stops().get(1).battery(), 0.01);                    // 500 m
        assertEquals(80 - 1.6667 - 2.0833 - 3.3333, plan.stops().get(2).battery(), 0.01);  // + 10 min + 1000 m
        assertEquals(80 - 14.1667, plan.batteryAtReturn(), 0.01);                          // + 10 min + 1500 m
    }

    /**
     * Tests the battery rule (AC6): at least 20% at departure and enough for the whole trip, with at least 10% left
     * when the robot is back.
     */
    @Test
    void AC6_enoughBattery() {
        assertTrue(planner.plan(oneLevel(1500), DELIVERY, 80).enoughBattery());
        assertTrue(planner.plan(oneLevel(1500), DELIVERY, 30).enoughBattery());   // returns with about 15.8%
        assertFalse(planner.plan(oneLevel(1500), DELIVERY, 20).enoughBattery());  // returns with about 5.8%: below the 10% reserve
        assertFalse(planner.plan(oneLevel(1500), DELIVERY, 19.9).enoughBattery()); // below 20% at departure
        assertFalse(planner.plan(oneLevel(4000), DELIVERY, 20).enoughBattery());  // uses 22.5%: not enough
    }

    /**
     * Tests the preparation of the order (A1): the first shop is reached at least 60 minutes after the
     * processing, and the trip does not start before the processing.
     */
    @Test
    void A1_firstShopAfterThePreparation() {
        TripPlan plan = planner.plan(oneLevel(1500), DELIVERY, 80);   // first shop at 14:30, start 14:20

        assertTrue(plan.preparedInTime(LocalDateTime.of(2026, 12, 5, 13, 30)));
        assertFalse(plan.preparedInTime(LocalDateTime.of(2026, 12, 5, 13, 31)));
    }
}