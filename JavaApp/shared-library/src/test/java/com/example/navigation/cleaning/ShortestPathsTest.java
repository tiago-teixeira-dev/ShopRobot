package com.example.navigation.cleaning;

import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.example.navigation.cleaning.MeshFixture.edge;
import static com.example.navigation.cleaning.MeshFixture.map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShortestPathsTest {

    /** Vertex ids visited by the steps, the first one included. */
    private static List<Integer> visited(List<RouteStep> steps) {
        List<Integer> ids = new ArrayList<>();
        ids.add(steps.get(0).fromVertex());
        for (RouteStep step : steps) {
            ids.add(step.toVertex());
        }
        return ids;
    }

    /** 1 -1- 2 -1- 3 and a long segment 1 -5- 3; 4 -1- 5 is apart. */
    private static Graph<NavVertex, NavEdge> graph() {
        return map(edge(1, 1, 2, 1), edge(2, 2, 3, 1), edge(3, 1, 3, 5), edge(4, 4, 5, 1));
    }

    /** D1: the shorter path by length wins over the one with fewer segments. */
    @Test
    void shortestByLengthNotBySegments() {
        ShortestPaths paths = ShortestPaths.from(graph(), NavVertex.of(1, 0));

        assertEquals(2.0, paths.distanceTo(NavVertex.of(3, 0)), 1e-9);
        assertEquals(List.of(1, 2, 3), visited(paths.stepsTo(NavVertex.of(3, 0), false)));
    }

    /** The steps keep the real segments and the repeated mark asked for. */
    @Test
    void stepsKeepTheSegmentsAndTheMark() {
        List<RouteStep> steps = ShortestPaths.from(graph(), NavVertex.of(1, 0)).stepsTo(NavVertex.of(3, 0), true);

        assertEquals(List.of(1, 2), steps.stream().map(s -> s.edge().edgeId()).toList());
        assertTrue(steps.stream().allMatch(RouteStep::repeated));
    }

    /** The source is at distance 0 and its path has no steps. */
    @Test
    void sourceHasNoSteps() {
        ShortestPaths paths = ShortestPaths.from(graph(), NavVertex.of(1, 0));

        assertEquals(0.0, paths.distanceTo(NavVertex.of(1, 0)), 1e-9);
        assertTrue(paths.stepsTo(NavVertex.of(1, 0), false).isEmpty());
    }

    /** A vertex in another part is not reached and has no path. */
    @Test
    void otherPartIsNotReached() {
        ShortestPaths paths = ShortestPaths.from(graph(), NavVertex.of(1, 0));

        assertFalse(paths.reaches(NavVertex.of(4, 0)));
        assertEquals(Double.POSITIVE_INFINITY, paths.distanceTo(NavVertex.of(4, 0)), 0);
        assertThrows(IllegalArgumentException.class, () -> paths.stepsTo(NavVertex.of(4, 0), false));
    }

    /** A source outside the graph (or null) reaches nothing. */
    @Test
    void sourceOutsideTheGraphReachesNothing() {
        assertFalse(ShortestPaths.from(graph(), NavVertex.of(9, 0)).reaches(NavVertex.of(1, 0)));
        assertFalse(ShortestPaths.from(graph(), null).reaches(NavVertex.of(1, 0)));
    }

    /** The graph is not changed. */
    @Test
    void graphIsNotChanged() {
        Graph<NavVertex, NavEdge> graph = graph();

        ShortestPaths.from(graph, NavVertex.of(1, 0));

        assertEquals(5, graph.numVertices());
        assertEquals(8, graph.numEdges());
    }
}
