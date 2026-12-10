package com.example.navigation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The three supplied datasets (Small, Medium and Large). The numbers were counted on the files with a
 * separate script (union-find over the CSV rows), so they check the reader and the graph against an
 * independent result.
 *
 * <p>Maven runs the tests inside {@code JavaApp/shared-library}, so the data is one folder up.</p>
 */
class NavigationDatasetsTest {

    private static NavigationGraph load(String dataset) throws NavigationReadException {
        return NavigationGraph.from(NavigationReader.read(Path.of("..", "data", "esinf", dataset)));
    }

    private static void check(NavigationGraph nav, int vertices, int connections, int keptVertices,
                              int keptConnections) {
        assertTrue(nav.issues().isEmpty(), "the supplied files have no invalid row: " + nav.issues());
        assertEquals(vertices, nav.originalGraph().numVertices());
        assertEquals(connections, nav.connections(nav.originalGraph()));
        assertEquals(18, nav.components().size());
        assertEquals(keptVertices, nav.components().get(0).vertices());
        assertEquals(keptConnections, nav.components().get(0).edges());
        assertEquals(keptVertices, nav.referenceGraph().numVertices());
        assertEquals(keptConnections, nav.connections(nav.referenceGraph()));
        assertEquals(24, nav.connectionCount(EdgeKind.BETWEEN_LEVELS), "the elevator segments are in the largest part");
        assertTrue(nav.connectionCount(EdgeKind.BETWEEN_SPACES) > 0, "segments listed by two spaces are between spaces");
        assertEquals(353, nav.removal().spaces().original());
        assertEquals(334, nav.removal().spaces().kept());
        assertEquals(1015, nav.removal().locations().original());
        assertEquals(1006, nav.removal().locations().kept());
        assertEquals(15, nav.unreachableSpaces().size());
        assertEquals(8, nav.robotStations().size(), "10 stations in the files, 8 in the largest part");
        assertEquals(8, nav.deliverySpots().size());
        assertTrue(nav.brokenLinks().isEmpty(), nav.brokenLinks().toString());
    }

    @Test
    @DisplayName("Given the Small dataset, when loaded, then it has the known vertices, connections and parts")
    void givenSmallDataset_whenLoaded_thenKnownCounts() throws Exception {
        check(load("small"), 5854, 14501, 5360, 13453);
    }

    @Test
    @DisplayName("Given the Medium dataset, when loaded, then it has the known vertices, connections and parts")
    void givenMediumDataset_whenLoaded_thenKnownCounts() throws Exception {
        check(load("medium"), 11180, 29871, 10179, 27474);
    }

    @Test
    @DisplayName("Given the Large dataset, when loaded, then it has the known vertices, connections and parts")
    void givenLargeDataset_whenLoaded_thenKnownCounts() throws Exception {
        check(load("large"), 40238, 115353, 36377, 104897);
    }
}
