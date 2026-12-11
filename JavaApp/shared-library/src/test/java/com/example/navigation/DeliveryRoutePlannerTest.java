package com.example.navigation;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.reduced.NavigationReducer;
import com.example.navigation.reduced.ReducedNavigationGraph;
import com.example.navigation.route.DeliveryRoute;
import com.example.navigation.route.DeliveryRoutePlanner;
import com.example.navigation.route.RouteResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI13: the delivery route of a sub-order on a small mall written as the five files (this test is in this
 * package because {@link NavFixture} is package-private). Lengths in metres.
 *
 * <pre>
 *                 S2 (V6)          S3 (V7)    S4 (V8)
 *                   |1               |1         |1
 * STATION V1 -2- V2 -2- V3 -2- V4 -3- V5 DELIVERY       V9 (S5, alone)
 *                         |1
 *                        V10 (S6, no main entrance)
 * </pre>
 *
 * <p>The corridor S1 has V1 to V5. The main entrances of the stores S2, S3 and S4 are V6, V7 and V8. The store S5 is
 * in a part removed by USEI11 (V9 alone), and the store S6 has no main entrance.</p>
 *
 * <p>The shortest route for S2, S3 and S4 sweeps the corridor: 3 + 6 + 5 + 1 = 15 m, vertices 1, 2, 6, 2, 3, 4, 7,
 * 4, 5, 8, 5. Every other order is at least 21 m.</p>
 *
 * <p>Written first (TDD) in #372; enabled in #375.</p>
 */
class DeliveryRoutePlannerTest {

    private static final double DELTA = 1e-9;

    private NavigationGraph nav;
    private ReducedNavigationGraph reduced;

    /** The mall of the class comment. */
    private static NavFixture mall() {
        NavFixture f = NavFixture.empty();
        f.spaces.addAll(List.of(
                "S1,relation/1,Main street,corridor,0.0,100.0,15",
                "S2,relation/2,Shoes,store,0.0,50.0,5",
                "S3,relation/3,Books,store,0.0,50.0,5",
                "S4,relation/4,Toys,store,0.0,50.0,5",
                "S5,relation/5,Far store,store,0.0,30.0,5",
                "S6,relation/6,No door,store,0.0,20.0,5"));
        for (int id = 1; id <= 10; id++) {
            f.vertices.add(id + ",-8.6,41.1," + id + ".0,0.0,0.0,0.0");
        }
        f.edges.addAll(List.of(
                "1,1,2,2.0,S1,,horizontal",
                "2,2,3,2.0,S1,,horizontal",
                "3,3,4,2.0,S1,,horizontal",
                "4,4,5,3.0,S1,,horizontal",
                "5,2,6,1.0,S1,S2,horizontal",
                "6,4,7,1.0,S1,S3,horizontal",
                "7,5,8,1.0,S1,S4,horizontal",
                "8,3,10,1.0,S1,S6,horizontal"));
        f.vertexSpaces.addAll(List.of(
                "1,S1", "2,S1", "3,S1", "4,S1", "5,S1", "6,S2", "7,S3", "8,S4", "9,S5", "10,S6"));
        f.locations.addAll(List.of(
                "STATION_A,robot_station,1,S1",
                "DELIVERY_A,delivery_spot,5,S1",
                "MAIN_S2,main_entrance,6,S2",
                "MAIN_S3,main_entrance,7,S3",
                "MAIN_S4,main_entrance,8,S4",
                "MAIN_S5,main_entrance,9,S5"));
        return f;
    }

    /** Ids of the vertices. */
    private static List<Integer> ids(List<NavVertex> vertices) {
        return vertices.stream().map(NavVertex::id).toList();
    }

    @BeforeEach
    void load() throws NavigationReadException {
        nav = mall().graph();
        reduced = NavigationReducer.reduce(nav);
    }

    /** Plans with the given K and returns the route, which must exist. */
    private DeliveryRoute route(int k, List<String> stores) {
        RouteResult result = new DeliveryRoutePlanner(nav, reduced, k).plan("STATION_A", stores, "DELIVERY_A");
        assertTrue(result.optionalRoute().isPresent(), "a route exists: " + result.noRouteReason());
        return result.route();
    }

    // ---------------------------------------------------------------- order of the stores

    @Test
        @DisplayName("AC2 AC7 Given 3 stores and K = 3, when planned, then the shortest order S2, S3, S4 with 15 m, optimal")
    void givenKStores_whenPlanned_thenShortestOrder() {
        DeliveryRoute route = route(3, List.of("S4", "S2", "S3"));

        assertEquals(List.of("S2", "S3", "S4"), route.storeOrder());
        assertEquals(15.0, route.distanceM(), DELTA);
        assertTrue(route.optimal());
        assertTrue(route.seconds() >= 0, "computation time in seconds");
    }

    @Test
        @DisplayName("AC2 Given 3 stores and K = 2 (K + 1 stores), when planned, then an approximate route that visits every store")
    void givenMoreThanKStores_whenPlanned_thenApproximate() {
        DeliveryRoute route = route(2, List.of("S4", "S2", "S3"));

        assertEquals(Set.of("S2", "S3", "S4"), Set.copyOf(route.storeOrder()));
        assertEquals(3, route.storeOrder().size());
        assertTrue(route.distanceM() >= 15.0 - DELTA, "never shorter than the optimum");
        assertFalse(route.optimal());
    }

    @Test
        @DisplayName("AC2 Given 2 stores and K = 2, when planned, then the shortest route")
    void givenExactlyKStores_whenPlanned_thenOptimal() {
        DeliveryRoute route = route(2, List.of("S3", "S2"));

        assertEquals(List.of("S2", "S3"), route.storeOrder());
        assertEquals(3.0 + 6.0 + 4.0, route.distanceM(), DELTA);
        assertTrue(route.optimal());
    }

    @Test
        @DisplayName("Given one store, when planned, then station, its main entrance, spot")
    void givenOneStore_whenPlanned_thenThroughItsMainEntrance() {
        DeliveryRoute route = route(3, List.of("S3"));

        assertEquals(List.of("S3"), route.storeOrder());
        assertEquals(7.0 + 4.0, route.distanceM(), DELTA);
        assertEquals(List.of(1, 2, 3, 4, 7, 4, 5), ids(route.vertices()));
    }

    @Test
        @DisplayName("Given a repeated store, when planned, then it is visited once")
    void givenRepeatedStore_whenPlanned_thenVisitedOnce() {
        DeliveryRoute route = route(3, List.of("S2", "S2"));

        assertEquals(List.of("S2"), route.storeOrder());
        assertEquals(3.0 + 8.0, route.distanceM(), DELTA);
    }

    // ---------------------------------------------------------------- route on the detailed graph

    @Test
        @DisplayName("AC1 AC5 Given 3 stores, when planned, then the route of the detailed graph goes through each main entrance")
    void givenStores_whenPlanned_thenFullRouteThroughTheMainEntrances() {
        DeliveryRoute route = route(3, List.of("S4", "S2", "S3"));

        assertEquals(List.of(1, 2, 6, 2, 3, 4, 7, 4, 5, 8, 5), ids(route.vertices()));
        Graph<NavVertex, NavEdge> detailed = nav.referenceGraph();
        double length = 0;
        for (int i = 0; i + 1 < route.vertices().size(); i++) {
            Edge<NavVertex, NavEdge> step = detailed.edge(route.vertices().get(i), route.vertices().get(i + 1));
            assertNotNull(step, "segment " + route.vertices().get(i) + "-" + route.vertices().get(i + 1));
            length += step.getWeight().distanceM();
        }
        assertEquals(route.distanceM(), length, DELTA, "the total is the sum of the segments");
    }

    @Test
        @DisplayName("AC7 Given 3 stores, when planned, then the spaces crossed in order")
    void givenStores_whenPlanned_thenSpacesInOrder() {
        DeliveryRoute route = route(3, List.of("S4", "S2", "S3"));

        assertEquals(List.of("S1", "S2", "S1", "S3", "S1", "S4", "S1"), route.spaces());
    }

    // ---------------------------------------------------------------- no route and invalid requests

    @Test
        @DisplayName("AC6 Given a store in a part removed from the graph, when planned, then no route")
    void givenStoreOutsideTheReferenceGraph_whenPlanned_thenNoRoute() {
        RouteResult result = new DeliveryRoutePlanner(nav, reduced, 3).plan("STATION_A", List.of("S2", "S5"),
                "DELIVERY_A");

        assertTrue(result.optionalRoute().isEmpty());
        assertTrue(result.noRouteReason().contains("S5"), result.noRouteReason());
    }

    @Test
        @DisplayName("AC6 Given a space id that is not in the reference graph, when planned, then no route")
    void givenUnknownStore_whenPlanned_thenNoRoute() {
        RouteResult result = new DeliveryRoutePlanner(nav, reduced, 3).plan("STATION_A", List.of("S99"),
                "DELIVERY_A");

        assertTrue(result.optionalRoute().isEmpty(), "USEI11 keeps only the spaces of the reference graph, so an"
                + " unknown id and a store of a removed part look the same");
        assertTrue(result.noRouteReason().contains("S99"), result.noRouteReason());
    }

    @Test
        @DisplayName("AC6 Given a store with no main entrance, when planned, then no route")
    void givenStoreWithoutMainEntrance_whenPlanned_thenNoRoute() {
        RouteResult result = new DeliveryRoutePlanner(nav, reduced, 3).plan("STATION_A", List.of("S6"),
                "DELIVERY_A");

        assertTrue(result.optionalRoute().isEmpty());
        assertTrue(result.noRouteReason().contains("S6"), result.noRouteReason());
    }

    @Test
        @DisplayName("Given no store, an unknown station or spot, or an id of the wrong kind, when planned, then refused")
    void givenInvalidRequest_whenPlanned_thenRefused() {
        DeliveryRoutePlanner planner = new DeliveryRoutePlanner(nav, reduced, 3);

        assertThrows(IllegalArgumentException.class, () -> planner.plan("STATION_A", List.of(), "DELIVERY_A"),
                "a sub-order has at least one store");
        assertThrows(IllegalArgumentException.class, () -> planner.plan("STATION_A", List.of("S1"), "DELIVERY_A"),
                "a corridor is not a store");
        assertThrows(IllegalArgumentException.class, () -> planner.plan("NOPE", List.of("S2"), "DELIVERY_A"),
                "unknown station");
        assertThrows(IllegalArgumentException.class, () -> planner.plan("DELIVERY_A", List.of("S2"), "DELIVERY_A"),
                "a delivery spot is not a station");
        assertThrows(IllegalArgumentException.class, () -> planner.plan("STATION_A", List.of("S2"), "STATION_A"),
                "a station is not a delivery spot");
    }

    @Test
        @DisplayName("Given no graph or a negative K, when the planner is created, then refused")
    void givenInvalidPlanner_whenCreated_thenRefused() {
        assertThrows(IllegalArgumentException.class, () -> new DeliveryRoutePlanner(null, reduced, 3));
        assertThrows(IllegalArgumentException.class, () -> new DeliveryRoutePlanner(nav, null, 3));
        assertThrows(IllegalArgumentException.class, () -> new DeliveryRoutePlanner(nav, reduced, -1));
        assertThrows(IllegalArgumentException.class, () -> new DeliveryRoutePlanner(nav, reduced, 3, null));
    }

    // ---------------------------------------------------------------- memory (QA #379, bug B1)

    private static final long MB = 1024L * 1024;

    @Test
    @DisplayName("B1 Given K stores but no free memory for the table, when planned, then an approximate route and no crash")
    void givenKStoresButNoMemory_whenPlanned_thenApproximate() {
        RouteResult result = new DeliveryRoutePlanner(nav, reduced, 3, () -> 0L)
                .plan("STATION_A", List.of("S4", "S2", "S3"), "DELIVERY_A");

        DeliveryRoute route = result.route();
        assertEquals(Set.of("S2", "S3", "S4"), Set.copyOf(route.storeOrder()));
        assertTrue(route.distanceM() >= 15.0 - DELTA, "never shorter than the optimum");
        assertFalse(route.optimal());
    }

    @Test
    @DisplayName("B1 Given K stores and enough free memory, when planned, then the shortest route")
    void givenKStoresAndMemory_whenPlanned_thenOptimal() {
        RouteResult result = new DeliveryRoutePlanner(nav, reduced, 3, () -> Long.MAX_VALUE)
                .plan("STATION_A", List.of("S4", "S2", "S3"), "DELIVERY_A");

        assertEquals(List.of("S2", "S3", "S4"), result.route().storeOrder());
        assertTrue(result.route().optimal());
    }

    @Test
    @DisplayName("B1 With the 2964 MB heap of the QA machine the exact method goes up to 23 stores; with 6 GB up to 24 (K)")
    void givenTheHeapOfTheQaMachine_whenChecked_thenExactUpTo23Stores() {
        DeliveryRoutePlanner qaMachine = new DeliveryRoutePlanner(nav, reduced, DeliveryRoutePlanner.K, () -> 2964 * MB);
        DeliveryRoutePlanner sixGb = new DeliveryRoutePlanner(nav, reduced, DeliveryRoutePlanner.K, () -> 6144 * MB);

        assertTrue(qaMachine.usesExactMethod(1));
        assertTrue(qaMachine.usesExactMethod(23));
        assertFalse(qaMachine.usesExactMethod(24));
        assertTrue(sixGb.usesExactMethod(24));
        assertFalse(sixGb.usesExactMethod(25), "more than K stores: always the heuristic");
    }
}
