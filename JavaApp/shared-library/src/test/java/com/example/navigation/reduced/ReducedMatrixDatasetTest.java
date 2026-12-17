package com.example.navigation.reduced;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI12: the distance matrix checked on the real Small dataset (forum d=8598, 15/12: "correctness validation").
 *
 * <p>Two independent checks: the matrix is equal, pair by pair, to the one of Floyd-Warshall on the same reduced
 * graph (AC6), and the distances between relevant vertices are the same as a plain Dijkstra on the detailed
 * graph, which does not use the reduced graph at all (AC3).</p>
 */
class ReducedMatrixDatasetTest {

    private static final double DELTA = 1e-6;
    /** One relevant vertex in every SAMPLE_STEP is used as the origin of a Dijkstra on the detailed graph. */
    private static final int SAMPLE_STEP = 100;

    private static Graph<NavVertex, NavEdge> detailed;
    private static ReducedNavigationGraph reduced;

    @BeforeAll
    static void loadSmall() throws Exception {
        NavigationGraph nav = NavigationGraph.from(NavigationReader.read(Path.of("..", "data", "esinf", "small")));
        detailed = nav.referenceGraph();
        reduced = NavigationReducer.reduce(nav);
    }

    @Test
    @DisplayName("AC6 Given the Small dataset, when the matrix is ready, then it equals Floyd-Warshall in every pair")
    void givenSmall_whenMatrixReady_thenEqualsFloydWarshall() {
        List<NavVertex> vertices = reduced.graph().vertices();
        double[][] floyd = MatrixAlgorithmStudy.floydWarshall(reduced.graph(), vertices);

        int pairs = 0;
        for (int i = 0; i < vertices.size(); i++) {
            for (int j = i + 1; j < vertices.size(); j++) {
                double expected = floyd[i][j];
                double actual = reduced.distance(vertices.get(i), vertices.get(j));
                assertEquals(expected, actual, DELTA, vertices.get(i) + " -> " + vertices.get(j));
                pairs++;
            }
        }
        assertEquals(2653L * 2652 / 2, pairs, "every pair of the 2653 relevant vertices of Small");
    }

    @Test
    @DisplayName("AC3 Given the Small dataset, when compared with Dijkstra on the detailed graph, then the distances are the same")
    void givenSmall_whenComparedWithDetailedGraph_thenSameDistances() {
        List<NavVertex> relevant = new ArrayList<>(reduced.relevantVertices());
        relevant.sort((a, b) -> Integer.compare(a.id(), b.id()));

        int origins = 0;
        for (int i = 0; i < relevant.size(); i += SAMPLE_STEP) {
            NavVertex from = relevant.get(i);
            Map<NavVertex, Double> onDetailed = dijkstra(detailed, from);
            for (NavVertex to : relevant) {
                double expected = onDetailed.getOrDefault(to, Double.POSITIVE_INFINITY);
                assertEquals(expected, reduced.distance(from, to), DELTA, from + " -> " + to);
            }
            origins++;
        }
        assertTrue(origins >= 20, "at least 20 origins checked, got " + origins);
    }

    /** Plain Dijkstra on the detailed graph, with no relevant vertex and no reduced graph. */
    private static Map<NavVertex, Double> dijkstra(Graph<NavVertex, NavEdge> g, NavVertex from) {
        Map<NavVertex, Double> dist = new HashMap<>();
        PriorityQueue<Map.Entry<NavVertex, Double>> queue =
                new PriorityQueue<>(Map.Entry.comparingByValue());
        dist.put(from, 0.0);
        queue.add(Map.entry(from, 0.0));
        while (!queue.isEmpty()) {
            Map.Entry<NavVertex, Double> head = queue.poll();
            NavVertex v = head.getKey();
            if (head.getValue() > dist.get(v)) {
                continue;
            }
            for (Edge<NavVertex, NavEdge> e : g.outgoingEdges(v)) {
                double d = head.getValue() + e.getWeight().distanceM();
                if (d < dist.getOrDefault(e.getVDest(), Double.POSITIVE_INFINITY)) {
                    dist.put(e.getVDest(), d);
                    queue.add(Map.entry(e.getVDest(), d));
                }
            }
        }
        return dist;
    }
}
