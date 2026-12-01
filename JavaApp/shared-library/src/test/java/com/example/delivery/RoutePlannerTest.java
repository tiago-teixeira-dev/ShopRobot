package com.example.delivery;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of {@link RoutePlanner} (USLP17 AC4, D7, D8): station, shops by nearest neighbour,
 * elevators to change level, delivery spot and back to the station.
 */
class RoutePlannerTest {

    private static final MallPoint STATION = new MallPoint(0, -8.6560, 41.1800);
    private static final MallPoint SPOT = new MallPoint(0, -8.6530, 41.1800);

    private static final Elevator NEAR = new Elevator("Elevator 1", -8.6552, 41.1802);
    private static final Elevator FAR = new Elevator("Elevator 2", -8.6400, 41.1900);

    private final RoutePlanner planner = new RoutePlanner(List.of(FAR, NEAR));

    /** Types of the stops, to compare the order. */
    private static List<RouteStop.Type> types(List<RouteStop> route) {
        return route.stream().map(RouteStop::type).toList();
    }

    /** Names of the stops, to compare the order. */
    private static List<String> names(List<RouteStop> route) {
        return route.stream().map(RouteStop::name).toList();
    }

    /**
     * Tests a route on one level: no elevator, delivery before the return, station at both ends (AC4).
     */
    @Test
    void AC4_sameLevelHasNoElevator() {
        Map<String, MallPoint> shops = Map.of("Zara", new MallPoint(0, -8.6555, 41.1800));

        List<RouteStop> route = planner.plan("S001", STATION, shops, "FNAC", SPOT);

        assertEquals(List.of(RouteStop.Type.START, RouteStop.Type.SHOP, RouteStop.Type.DELIVERY,
                RouteStop.Type.END), types(route));
        assertEquals(List.of("S001", "Zara", "FNAC", "S001"), names(route));
    }

    /**
     * Tests the metres of each leg: 0 at the start, then the straight line from the previous stop (AC4).
     */
    @Test
    void AC4_metresOfEachLeg() {
        MallPoint zara = new MallPoint(0, -8.6555, 41.1800);

        List<RouteStop> route = planner.plan("S001", STATION, Map.of("Zara", zara), "FNAC", SPOT);

        assertEquals(0.0, route.get(0).metres(), 1e-9);
        assertEquals(STATION.distanceTo(zara), route.get(1).metres(), 1e-9);
        assertEquals(zara.distanceTo(SPOT), route.get(2).metres(), 1e-9);
        assertEquals(SPOT.distanceTo(STATION), route.get(3).metres(), 1e-9);
    }

    /**
     * Tests that the nearest shop is visited first (D7).
     */
    @Test
    void D7_nearestShopFirst() {
        Map<String, MallPoint> shops = new LinkedHashMap<>();
        shops.put("Far shop", new MallPoint(0, -8.6500, 41.1800));
        shops.put("Near shop", new MallPoint(0, -8.6555, 41.1800));

        List<RouteStop> route = planner.plan("S001", STATION, shops, "FNAC", SPOT);

        assertEquals(List.of("S001", "Near shop", "Far shop", "FNAC", "S001"), names(route));
    }

    /**
     * Tests a level change: the nearest elevator, two elevator stops (in and out), on the right levels (AC4, D8).
     */
    @Test
    void AC4_levelChangeUsesTheNearestElevator() {
        Map<String, MallPoint> shops = Map.of("Pingo Doce", new MallPoint(1, -8.6550, 41.1805));
        MallPoint spot = new MallPoint(0, -8.6558, 41.1801);

        List<RouteStop> route = planner.plan("S001", STATION, shops, "FNAC", spot);

        assertEquals(List.of(RouteStop.Type.START,
                RouteStop.Type.ELEVATOR_IN, RouteStop.Type.ELEVATOR_OUT, RouteStop.Type.SHOP,
                RouteStop.Type.ELEVATOR_IN, RouteStop.Type.ELEVATOR_OUT, RouteStop.Type.DELIVERY,
                RouteStop.Type.END), types(route));
        assertEquals("Elevator 1", route.get(1).name());
        assertEquals(0.0, route.get(1).point().level(), 1e-9);
        assertEquals(1.0, route.get(2).point().level(), 1e-9);
        assertEquals(0.0, route.get(2).metres(), 1e-9);
        assertEquals(1.0, route.get(4).point().level(), 1e-9);
        assertEquals(0.0, route.get(5).point().level(), 1e-9);
    }

    /**
     * Tests that a level change without elevators is refused.
     */
    @Test
    void levelChangeWithoutElevatorIsRefused() {
        RoutePlanner noElevators = new RoutePlanner(List.of());
        Map<String, MallPoint> shops = Map.of("Pingo Doce", new MallPoint(1, -8.6550, 41.1805));

        assertThrows(IllegalArgumentException.class,
                () -> noElevators.plan("S001", STATION, shops, "FNAC", SPOT));
    }

    /**
     * Tests that an order without shops is refused.
     */
    @Test
    void noShopsIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> planner.plan("S001", STATION, Map.of(), "FNAC", SPOT));
    }
}