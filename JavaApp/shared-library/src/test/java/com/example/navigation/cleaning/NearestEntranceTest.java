package com.example.navigation.cleaning;

import com.example.navigation.LocationType;
import com.example.navigation.NavLocation;
import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReadException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** AC2 and D1 on the small mall of {@link CleaningMall}. */
class NearestEntranceTest {

    private NavigationGraph nav;

    /** Builds the graph of the small mall. */
    @BeforeEach
    void setUp() throws NavigationReadException {
        nav = CleaningMall.graph();
    }

    /** Returns the robot station with that id. */
    private NavLocation station(String id) {
        return nav.robotStations().stream().filter(l -> l.id().equals(id)).findFirst().orElseThrow();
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

    /** AC2: the nearest entrance by length (5-6-3, 2 m), not the one with fewer segments (5-1, 4 m). */
    @Test
    void ac2_nearestEntranceByLength() {
        EntranceAccess access = CleaningRoutePlanner.nearestEntrance(nav, station("STATION_A"), nav.entrancesOf("S1"));

        assertEquals("ENT_S1_B", access.entrance().id());
        assertEquals(List.of(5, 6, 3), visited(access.wayOut()));
        assertEquals(2.0, access.lengthM(), 1e-9);
    }

    /** AC2: the way back is the way out reversed, with the same segments. */
    @Test
    void ac2_wayBackIsTheWayOutReversed() {
        EntranceAccess access = CleaningRoutePlanner.nearestEntrance(nav, station("STATION_A"), nav.entrancesOf("S1"));

        assertEquals(List.of(3, 6, 5), visited(access.wayBack()));
        assertEquals(List.of(6, 7), access.wayBack().stream().map(s -> s.edge().edgeId()).toList());
    }

    /** A3: the way may cross other spaces (S2 and S1 to reach S3). */
    @Test
    void wayCrossesOtherSpaces() {
        EntranceAccess access = CleaningRoutePlanner.nearestEntrance(nav, station("STATION_A"), nav.entrancesOf("S3"));

        assertEquals("ENT_S3", access.entrance().id());
        assertEquals(List.of(5, 6, 3, 4), visited(access.wayOut()));
        assertEquals(3.0, access.lengthM(), 1e-9);
    }

    /** D1: two entrances at the same length → the one on the smaller vertex id. */
    @Test
    void tieGoesToTheSmallerVertexId() {
        EntranceAccess access = CleaningRoutePlanner.nearestEntrance(nav, station("STATION_MID"), nav.entrancesOf("S1"));

        assertEquals("ENT_S1_A", access.entrance().id());
        assertEquals(1.0, access.lengthM(), 1e-9);
    }

    /** D1: the order of the list does not change the tie. */
    @Test
    void tieDoesNotDependOnTheOrder() {
        List<NavLocation> entrances = new ArrayList<>(nav.entrancesOf("S1"));
        java.util.Collections.reverse(entrances);

        EntranceAccess access = CleaningRoutePlanner.nearestEntrance(nav, station("STATION_MID"), entrances);

        assertEquals("ENT_S1_A", access.entrance().id());
    }

    /** D1: two entrances on the same vertex → the smaller location id. */
    @Test
    void sameVertexGoesToTheSmallerLocationId() {
        List<NavLocation> entrances = List.of(new NavLocation("MAIN_S1", LocationType.MAIN_ENTRANCE, 1, "S1"),
                new NavLocation("ENT_S1_A", LocationType.ENTRANCE, 1, "S1"));

        EntranceAccess access = CleaningRoutePlanner.nearestEntrance(nav, station("STATION_MID"), entrances);

        assertEquals("ENT_S1_A", access.entrance().id());
    }

    /** A station on the entrance has no way out and no way back. */
    @Test
    void stationAtTheEntrance() {
        EntranceAccess access = CleaningRoutePlanner.nearestEntrance(nav, station("STATION_IN"), nav.entrancesOf("S1"));

        assertEquals("ENT_S1_A", access.entrance().id());
        assertTrue(access.wayOut().isEmpty());
        assertTrue(access.wayBack().isEmpty());
        assertEquals(0.0, access.lengthM(), 1e-9);
    }

    /** No entrance, or none reached, is refused. */
    @Test
    void noEntranceIsRefused() {
        NavLocation station = station("STATION_A");
        List<NavLocation> outside = List.of(new NavLocation("ENT_X", LocationType.ENTRANCE, 15, "S7"));

        assertThrows(IllegalArgumentException.class, () -> CleaningRoutePlanner.nearestEntrance(nav, station, List.of()));
        assertThrows(IllegalArgumentException.class, () -> CleaningRoutePlanner.nearestEntrance(nav, station, outside));
    }

    /** The reference graph is not changed. */
    @Test
    void graphIsNotChanged() {
        int vertices = nav.referenceGraph().numVertices();
        int edges = nav.referenceGraph().numEdges();

        CleaningRoutePlanner.nearestEntrance(nav, station("STATION_A"), nav.entrancesOf("S3"));

        assertEquals(vertices, nav.referenceGraph().numVertices());
        assertEquals(edges, nav.referenceGraph().numEdges());
    }
}
