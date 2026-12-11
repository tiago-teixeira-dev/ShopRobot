package com.example.navigation.cleaning;

import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReadException;
import com.example.navigation.NavigationReader;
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

/**
 * Small mall used by the tests (lengths in metres):
 * <pre>
 * S1 corridor, square:  1 -1- 2 -1- 3 -1- 4 -1- 1        entrances at 1 and 3
 * S2 station room:      5 -4- 1,  5 -1- 6 -1- 3          STATION_A at 5
 * S3 store, path:       4 -1- 7 -2- 8 -3- 9              entrance at 4 (odd vertices 4 and 9)
 * S4 store, 2 pieces:   3 -1- 10 -1- 11   and   12 -1- 13   entrance at 10
 * S5 passage:           2 -1- 12,  4 -1- 14               no entrance
 * S6 store:             14 (no segments of its own)       entrance at 14
 * S7 store, apart:      15 -1- 16                         STATION_FAR at 15 (outside the reference graph)
 * </pre>
 */
@Disabled("USEI16: enabled with #397, #398 and #399")
class CleaningRoutePlannerTest {

    private NavigationGraph nav;

    /** Builds the graph of the small mall from the five files. */
    @BeforeEach
    void setUp() throws NavigationReadException {
        List<String> spaces = new ArrayList<>(List.of("space_id,osm_id,name,type,level,area_m2,capacity_robots_per_min",
                "S1,relation/1,Corridor,corridor,0.0,100.0,15", "S2,relation/2,Station room,service,0.0,20.0,5",
                "S3,relation/3,Path store,store,0.0,30.0,5", "S4,relation/4,Broken store,store,0.0,30.0,5",
                "S5,relation/5,Passage,corridor,0.0,10.0,5", "S6,relation/6,Empty store,store,0.0,10.0,5",
                "S7,relation/7,Far store,store,0.0,10.0,5"));
        List<String> vertices = new ArrayList<>(List.of("vertex_id,longitude,latitude,x_m,y_m,z_m,level"));
        for (int id = 1; id <= 16; id++) {
            vertices.add(id + ",-8.6,41.1," + id + ".0,0.0,0.0,0.0");
        }
        List<String> edges = List.of("edge_id,source_id,target_id,distance_m,space_id,other_space_id,type",
                "1,1,2,1.0,S1,,horizontal", "2,2,3,1.0,S1,,horizontal", "3,3,4,1.0,S1,,horizontal",
                "4,4,1,1.0,S1,,horizontal", "5,5,1,4.0,S2,,horizontal", "6,6,3,1.0,S2,,horizontal",
                "7,5,6,1.0,S2,,horizontal", "8,4,7,1.0,S3,,horizontal", "9,7,8,2.0,S3,,horizontal",
                "10,8,9,3.0,S3,,horizontal", "11,3,10,1.0,S4,,horizontal", "12,10,11,1.0,S4,,horizontal",
                "13,12,13,1.0,S4,,horizontal", "14,2,12,1.0,S5,,horizontal", "15,15,16,1.0,S7,,horizontal",
                "16,4,14,1.0,S5,,horizontal");
        List<String> vertexSpaces = List.of("vertex_id,space_id", "1,S1", "2,S1", "3,S1", "4,S1", "1,S2", "3,S2",
                "5,S2", "6,S2", "4,S3", "7,S3", "8,S3", "9,S3", "3,S4", "10,S4", "11,S4", "12,S4", "13,S4", "2,S5",
                "12,S5", "4,S5", "14,S5", "14,S6", "15,S7", "16,S7");
        List<String> locations = List.of("location_id,type,vertex_id,space_id", "ENT_S1_A,entrance,1,S1",
                "ENT_S1_B,entrance,3,S1", "ENT_S3,entrance,4,S3", "ENT_S4,entrance,10,S4", "ENT_S6,entrance,14,S6",
                "STATION_A,robot_station,5,S2", "STATION_MID,robot_station,2,S1", "STATION_IN,robot_station,1,S1",
                "STATION_FAR,robot_station,15,S7");
        nav = NavigationGraph.from(NavigationReader.read(spaces, vertices, edges, vertexSpaces, locations));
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
    @Test
    void ac2_nearestEntrance() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_A");

        assertEquals("ENT_S1_B", route.entrance().id());
        assertEquals(List.of(5, 6, 3), visited(route.wayOut()));
        assertEquals(2.0, route.wayOutLengthM(), 1e-9);
    }

    /** D1: with two entrances at the same length, the one on the vertex with the smaller id. */
    @Test
    void ac2_tieGoesToTheSmallerVertexId() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_MID");

        assertEquals("ENT_S1_A", route.entrance().id());
    }

    /** AC2: the way back is the way out reversed. */
    @Test
    void ac2_wayBackIsTheWayOutReversed() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_A");

        assertEquals(List.of(3, 6, 5), visited(route.wayBack()));
        assertEquals(route.wayOutLengthM(), route.wayBackLengthM(), 1e-9);
    }

    /** AC3, D3: an Eulerian space is walked once around, from the entrance back to it, with nothing repeated. */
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
    @Test
    void stationAtTheEntrance() {
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_IN");

        assertEquals("ENT_S1_A", route.entrance().id());
        assertTrue(route.wayOut().isEmpty());
        assertTrue(route.wayBack().isEmpty());
        assertEquals(4.0, route.totalLengthM(), 1e-9);
    }

    /** AC4, D7: a space in two pieces cannot be cleaned by one robot. */
    @Test
    void ac4_spaceNotConnected() {
        assertNoRoute("S4", "STATION_A", String.format(CleaningRoutePlanner.NOT_CONNECTED, "S4"));
    }

    /** AC4, D7: a space without entrances. */
    @Test
    void ac4_noEntrance() {
        assertNoRoute("S5", "STATION_A", String.format(CleaningRoutePlanner.NO_ENTRANCE, "S5"));
    }

    /** AC4, D7: a space without segments has nothing to clean. */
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
    @Test
    void graphIsNotChanged() {
        int vertices = nav.referenceGraph().numVertices();
        int edges = nav.referenceGraph().numEdges();

        CleaningRoutePlanner.plan(nav, "S3", "STATION_A");

        assertEquals(vertices, nav.referenceGraph().numVertices());
        assertEquals(edges, nav.referenceGraph().numEdges());
    }
}
