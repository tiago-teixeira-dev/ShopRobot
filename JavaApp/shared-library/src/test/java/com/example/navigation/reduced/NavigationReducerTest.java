package com.example.navigation.reduced;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.graph.map.MapGraph;
import com.example.navigation.EdgeKind;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI12: the reduced graph and its matrix on small detailed graphs built by hand (lengths in metres).
 *
 * <p>Written first (TDD) in #363; each test is enabled by the sub-issue that implements it.</p>
 *
 * <p>The main example (relevant vertices 1, 4 and 6):</p>
 * <pre>
 *  1 -2- 2 -2- 3 -2- 4
 *  |     |           |
 *  1     1           10
 *  |     |           |
 *  5 -1- 6 ----------+
 * </pre>
 * <p>Shortest distances: 1-6 = 2 (1-5-6), 1-4 = 6 (1-2-3-4), 6-4 = 5 (6-2-3-4).</p>
 */
class NavigationReducerTest {

    private static final double DELTA = 1e-9;

    // ---------------------------------------------------------------- helpers

    /** Vertex with the given id, on level 0. */
    private static NavVertex v(int id) {
        return NavVertex.of(id, 0);
    }

    /** Adds a segment inside space S1 to the undirected graph. */
    private static void link(Graph<NavVertex, NavEdge> g, int a, int b, double lengthM) {
        g.addEdge(v(a), v(b), new NavEdge(g.numEdges() + 1, a, b, lengthM, EdgeKind.INSIDE_SPACE, List.of("S1")));
    }

    /** The main example of the class comment. */
    private static Graph<NavVertex, NavEdge> example() {
        Graph<NavVertex, NavEdge> g = new MapGraph<>(false);
        link(g, 1, 2, 2);
        link(g, 2, 3, 2);
        link(g, 3, 4, 2);
        link(g, 1, 5, 1);
        link(g, 5, 6, 1);
        link(g, 2, 6, 1);
        link(g, 6, 4, 10);
        return g;
    }

    /** The line 1 -1- 2 -2- 3 -3- 4 -4- 5. */
    private static Graph<NavVertex, NavEdge> line() {
        Graph<NavVertex, NavEdge> g = new MapGraph<>(false);
        link(g, 1, 2, 1);
        link(g, 2, 3, 2);
        link(g, 3, 4, 3);
        link(g, 4, 5, 4);
        return g;
    }

    /**
     * Checks that a link is a real path of the detailed graph (AC4) with no relevant vertex inside (AC5).
     */
    private static void assertRealPath(Graph<NavVertex, NavEdge> detailed, Set<NavVertex> relevant,
                                       Edge<NavVertex, ReducedEdge> link) {
        List<NavVertex> path = link.getWeight().path();
        assertEquals(link.getVOrig(), path.get(0), "the path starts at one end of the link");
        assertEquals(link.getVDest(), path.get(path.size() - 1), "the path ends at the other end");
        double length = 0;
        for (int i = 0; i + 1 < path.size(); i++) {
            Edge<NavVertex, NavEdge> step = detailed.edge(path.get(i), path.get(i + 1));
            assertNotNull(step, "segment " + path.get(i) + "-" + path.get(i + 1) + " of " + link.getWeight());
            length += step.getWeight().distanceM();
        }
        assertEquals(length, link.getWeight().distanceM(), DELTA, "length of " + link.getWeight());
        for (NavVertex inside : path.subList(1, path.size() - 1)) {
            assertFalse(relevant.contains(inside), "relevant vertex " + inside + " inside " + link.getWeight());
        }
    }

    // ---------------------------------------------------------------- reduced graph (#365)

    @Test
    @Disabled("USEI12 in progress: enabled in #365")
    @DisplayName("AC1 Given no relevant vertex, when reduced, then the reduced graph is empty")
    void givenNoRelevantVertex_whenReduced_thenEmpty() {
        ReducedNavigationGraph reduced = NavigationReducer.reduce(line(), Set.of());

        assertEquals(0, reduced.graph().numVertices());
        assertEquals(0, reduced.graph().numEdges());
        assertTrue(reduced.relevantVertices().isEmpty());
    }

    @Test
    @Disabled("USEI12 in progress: enabled in #365")
    @DisplayName("AC1 AC5 Given a line with relevant 1, 3 and 5, when reduced, then 1-3 and 3-5, and no 1-5")
    void givenLine_whenReduced_thenStopsAtTheRelevantVertices() {
        ReducedNavigationGraph reduced = NavigationReducer.reduce(line(), Set.of(v(1), v(3), v(5)));
        Graph<NavVertex, ReducedEdge> g = reduced.graph();

        assertEquals(3, g.numVertices());
        assertFalse(g.isDirected());
        assertEquals(List.of(v(1), v(2), v(3)), g.edge(v(1), v(3)).getWeight().path());
        assertEquals(3.0, g.edge(v(1), v(3)).getWeight().distanceM(), DELTA);
        assertEquals(7.0, g.edge(v(3), v(5)).getWeight().distanceM(), DELTA);
        assertNotNull(g.edge(v(5), v(3)), "both directions");
        assertNull(g.edge(v(1), v(5)), "the search from 1 stops at 3");
    }

    @Test
    @Disabled("USEI12 in progress: enabled in #365")
    @DisplayName("AC4 AC5 Given the example, when reduced, then each link is a real path with no relevant vertex inside")
    void givenExample_whenReduced_thenEachLinkIsARealPath() {
        Graph<NavVertex, NavEdge> detailed = example();
        Set<NavVertex> relevant = Set.of(v(1), v(4), v(6));

        Graph<NavVertex, ReducedEdge> g = NavigationReducer.reduce(detailed, relevant).graph();

        assertEquals(Set.copyOf(g.vertices()), relevant);
        assertFalse(g.edges().isEmpty());
        for (Edge<NavVertex, ReducedEdge> link : g.edges()) {
            assertRealPath(detailed, relevant, link);
        }
        assertEquals(2.0, g.edge(v(1), v(6)).getWeight().distanceM(), DELTA, "1-5-6");
        assertEquals(6.0, g.edge(v(1), v(4)).getWeight().distanceM(), DELTA, "1-2-3-4");
        assertEquals(5.0, g.edge(v(6), v(4)).getWeight().distanceM(), DELTA, "6-2-3-4, not the 10 m segment");
    }

    @Test
    @Disabled("USEI12 in progress: enabled in #365")
    @DisplayName("AC3 Given two separate parts and a lonely vertex, when reduced, then no link between them")
    void givenDisconnectedRelevantVertices_whenReduced_thenNoLinkBetweenThem() {
        Graph<NavVertex, NavEdge> detailed = new MapGraph<>(false);
        link(detailed, 1, 2, 1);
        link(detailed, 2, 3, 1);
        link(detailed, 4, 5, 3);
        detailed.addVertex(v(6));

        Graph<NavVertex, ReducedEdge> g =
                NavigationReducer.reduce(detailed, Set.of(v(1), v(3), v(4), v(5), v(6))).graph();

        assertEquals(5, g.numVertices(), "the lonely vertex 6 is kept");
        assertEquals(2.0, g.edge(v(1), v(3)).getWeight().distanceM(), DELTA);
        assertEquals(3.0, g.edge(v(4), v(5)).getWeight().distanceM(), DELTA);
        assertNull(g.edge(v(1), v(4)));
        assertNull(g.edge(v(3), v(5)));
        assertEquals(0, g.outDegree(v(6)));
    }

    @Test
    @Disabled("USEI12 in progress: enabled in #365")
    @DisplayName("AC3 AC4 Given two paths of the same length, when reduced, then one link with that length")
    void givenEqualPaths_whenReduced_thenOneLinkWithThatLength() {
        Graph<NavVertex, NavEdge> detailed = new MapGraph<>(false);
        link(detailed, 1, 2, 2);
        link(detailed, 2, 4, 2);
        link(detailed, 1, 3, 2);
        link(detailed, 3, 4, 2);
        Set<NavVertex> relevant = Set.of(v(1), v(4));

        Graph<NavVertex, ReducedEdge> g = NavigationReducer.reduce(detailed, relevant).graph();

        assertEquals(1, g.numEdges() / 2, "one link, counted once for each direction");
        assertEquals(4.0, g.edge(v(1), v(4)).getWeight().distanceM(), DELTA);
        assertRealPath(detailed, relevant, g.edge(v(1), v(4)));
    }

    @Test
    @Disabled("USEI12 in progress: enabled in #365")
    @DisplayName("Given a relevant vertex that is not in the detailed graph, when reduced, then it is refused")
    void givenRelevantVertexOutsideTheGraph_whenReduced_thenRefused() {
        assertThrows(IllegalArgumentException.class, () -> NavigationReducer.reduce(line(), Set.of(v(1), v(99))));
    }

    // ---------------------------------------------------------------- matrix and report (#366)

    @Test
    @Disabled("USEI12 in progress: enabled in #366")
    @DisplayName("AC3 AC6 Given the example, when reduced, then the matrix has the shortest distances of the detailed graph")
    void givenExample_whenReduced_thenMatrixHasTheShortestDistances() {
        ReducedNavigationGraph reduced = NavigationReducer.reduce(example(), Set.of(v(1), v(4), v(6)));

        assertEquals(2.0, reduced.distance(v(1), v(6)), DELTA);
        assertEquals(6.0, reduced.distance(v(1), v(4)), DELTA);
        assertEquals(5.0, reduced.distance(v(6), v(4)), DELTA);
        assertEquals(6.0, reduced.distance(v(4), v(1)), DELTA, "same distance both ways");
        assertEquals(0.0, reduced.distance(v(4), v(4)), DELTA);
    }

    @Test
    @Disabled("USEI12 in progress: enabled in #366")
    @DisplayName("AC6 Given a line where the shortest path goes through a relevant vertex, then the matrix adds the links")
    void givenLine_whenReduced_thenMatrixAddsTheLinks() {
        ReducedNavigationGraph reduced = NavigationReducer.reduce(line(), Set.of(v(1), v(3), v(5)));

        assertEquals(10.0, reduced.distance(v(1), v(5)), DELTA, "1-3 (3) + 3-5 (7), with no 1-5 link");
    }

    @Test
    @Disabled("USEI12 in progress: enabled in #366")
    @DisplayName("AC3 AC6 Given two separate parts, when reduced, then their distance is infinite")
    void givenDisconnectedRelevantVertices_whenReduced_thenInfiniteDistance() {
        Graph<NavVertex, NavEdge> detailed = new MapGraph<>(false);
        link(detailed, 1, 2, 1);
        link(detailed, 4, 5, 3);

        ReducedNavigationGraph reduced = NavigationReducer.reduce(detailed, Set.of(v(1), v(2), v(4)));

        assertEquals(1.0, reduced.distance(v(1), v(2)), DELTA);
        assertEquals(Double.POSITIVE_INFINITY, reduced.distance(v(1), v(4)));
        assertThrows(IllegalArgumentException.class, () -> reduced.distance(v(1), v(5)),
                "5 is not a vertex of the reduced graph");
    }

    @Test
    @Disabled("USEI12 in progress: enabled in #366")
    @DisplayName("AC8 Given the line with relevant 1, 3 and 5, when reduced, then 5 -> 3 vertices, 4 -> 2 edges, 40 %")
    void givenLine_whenReduced_thenSizesReported() {
        ReductionReport report = NavigationReducer.reduce(line(), Set.of(v(1), v(3), v(5))).report();

        assertEquals(new ReductionReport(5, 4, 3, 2), report);
        assertEquals(40.0, report.vertexReductionPercent(), DELTA);
    }

    @Test
    @Disabled("USEI12 in progress: enabled in #366")
    @DisplayName("AC8 Given no relevant vertex, when reduced, then 100 % reduction; an empty graph gives 0 %")
    void givenNoRelevantVertex_whenReduced_thenFullReduction() {
        assertEquals(100.0, NavigationReducer.reduce(line(), Set.of()).report().vertexReductionPercent(), DELTA);
        assertEquals(0.0, new ReductionReport(0, 0, 0, 0).vertexReductionPercent(), DELTA);
    }
}
