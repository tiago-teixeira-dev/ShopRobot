package com.example.navigation.cleaning;

import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReadException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of the whole planner; the AC2 parts alone are in {@link NearestEntranceTest}. */
class CleaningRoutePlannerTest {

    private NavigationGraph nav;

    /** Builds the graph of the small mall. */
    @BeforeEach
    void setUp() throws NavigationReadException {
        nav = CleaningMall.graph();
    }

    /** Vertex ids visited by the steps, the first one included. */
    private static List<Integer> visited(List<RouteStep> steps) {
        List<Integer> ids = new ArrayList<>();
        if (!steps.isEmpty()) {
            ids.add(steps.get(0).fromVertex());
        }
        for (RouteStep step : steps) {
            ids.add(step.toVertex());
        }
        return ids;
    }

    /** Checks that planning fails with the given reason. */
    private void assertNoRoute(String spaceId, String stationId, String reason) {
        NoCleaningRouteException e = assertThrows(NoCleaningRouteException.class,
                () -> CleaningRoutePlanner.plan(nav, spaceId, stationId));
        assertEquals(reason, e.getMessage());
    }

    /** AC2: the nearest entrance by length (5-6-3, 2 m), not the one with fewer segments (5-1, 4 m). */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void ac2_nearestEntrance() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_A");

        assertEquals("ENT_S1_B", route.entrance().id());
        assertEquals(List.of(5, 6, 3), visited(route.wayOut()));
        assertEquals(2.0, route.wayOutLengthM(), 1e-9);
    }

    /** D1: with two entrances at the same length, the one on the vertex with the smaller id. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void ac2_tieGoesToTheSmallerVertexId() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_MID");

        assertEquals("ENT_S1_A", route.entrance().id());
    }

    /** AC2: the way back is the way out reversed. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void ac2_wayBackIsTheWayOutReversed() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_A");

        assertEquals(List.of(3, 6, 5), visited(route.wayBack()));
        assertEquals(route.wayOutLengthM(), route.wayBackLengthM(), 1e-9);
    }

    /** AC3, D3: an Eulerian space is walked once around, from the entrance back to it, with nothing repeated. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void ac3_alreadyEulerianSpace() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_A");

        assertEquals(4, route.tour().size());
        assertEquals(3, route.tour().get(0).fromVertex());
        assertEquals(3, route.tour().get(3).toVertex());
        assertEquals(4.0, route.tourLengthM(), 1e-9);
        assertEquals(0, route.repeatedSteps());
        assertEquals(8.0, route.totalLengthM(), 1e-9);
    }

    /** AC3, D5: a path with two odd ends is walked there and back, so every segment is repeated once. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void ac3_oddVerticesAreMadeEven() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S3", "STATION_A");

        assertEquals("ENT_S3", route.entrance().id());
        assertEquals(3.0, route.wayOutLengthM(), 1e-9);
        assertEquals(6, route.tour().size());
        assertEquals(12.0, route.tourLengthM(), 1e-9);
        assertEquals(3, route.repeatedSteps());
        assertEquals(6.0, route.repeatedLengthM(), 1e-9);
        assertEquals(18.0, route.totalLengthM(), 1e-9);
    }

    /** AC3: every segment of the map of the space is in the tour at least once. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void ac3_everySegmentAtLeastOnce() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S3", "STATION_A");

        Set<Integer> walked = new HashSet<>();
        for (RouteStep step : route.tour()) {
            walked.add(step.edge().edgeId());
        }
        assertEquals(Set.of(8, 9, 10), walked);
    }

    /** D1: a station on the entrance has an empty way out and way back. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void stationAtTheEntrance() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_IN");

        assertEquals("ENT_S1_A", route.entrance().id());
        assertTrue(route.wayOut().isEmpty());
        assertTrue(route.wayBack().isEmpty());
        assertEquals(4.0, route.totalLengthM(), 1e-9);
    }

    /** AC4, D7: a space in two pieces cannot be cleaned by one robot. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void ac4_spaceNotConnected() {
        assertNoRoute("S4", "STATION_A", String.format(CleaningRoutePlanner.NOT_CONNECTED, "S4"));
    }

    /** AC4, D7: a space without entrances. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void ac4_noEntrance() {
        assertNoRoute("S5", "STATION_A", String.format(CleaningRoutePlanner.NO_ENTRANCE, "S5"));
    }

    /** AC4, D7: a space without segments has nothing to clean. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void ac4_noSegments() {
        assertNoRoute("S6", "STATION_A", String.format(CleaningRoutePlanner.NO_SEGMENTS, "S6"));
    }

    /** AC4, D7: unknown space or station, a location that is not a station, and the ones outside the reference graph. */
    @Test
    void ac4_unknownSpaceOrStation() {
        assertNoRoute("SX", "STATION_A", String.format(CleaningRoutePlanner.UNKNOWN_SPACE, "SX"));
        assertNoRoute("S7", "STATION_A", String.format(CleaningRoutePlanner.UNKNOWN_SPACE, "S7"));
        assertNoRoute("S1", "STATION_FAR", String.format(CleaningRoutePlanner.UNKNOWN_STATION, "STATION_FAR"));
        assertNoRoute("S1", "NOPE", String.format(CleaningRoutePlanner.UNKNOWN_STATION, "NOPE"));
        assertNoRoute("S1", "ENT_S1_A", String.format(CleaningRoutePlanner.UNKNOWN_STATION, "ENT_S1_A"));
    }

    /** D7: the unknown space is reported before the unknown station. */
    @Test
    void ac4_reasonsAreCheckedInOrder() {
        assertNoRoute("SX", "NOPE", String.format(CleaningRoutePlanner.UNKNOWN_SPACE, "SX"));
    }

    /** The navigation graph is not changed by the planning. */
    @Disabled("USEI16: enabled with #398 and #399")
    @Test
    void graphIsNotChanged() {
        int vertices = nav.referenceGraph().numVertices();
        int edges = nav.referenceGraph().numEdges();

        CleaningRoutePlanner.plan(nav, "S3", "STATION_A");

        assertEquals(vertices, nav.referenceGraph().numVertices());
        assertEquals(edges, nav.referenceGraph().numEdges());
    }
}
