package com.example.navigation.cable;

import com.example.graph.Graph;
import com.example.graph.map.MapGraph;
import com.example.navigation.EdgeKind;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI14 (#381): AC2, AC3 and the edge cases, on small graphs built by hand.
 *
 * <p>The example of the readme (lengths in metres), with A..G as the vertices 1..7:</p>
 * <pre>
 * Part 1:  1 -1- 3,  2 -2- 3,  1 -4- 2,  2 -5- 4,  3 -8- 4
 * Part 2:  5 -3- 6
 * Part 3:  7 (alone)
 * </pre>
 * <p>Kruskal takes 1-3, 2-3, 5-6 and 2-4 and leaves out 1-2 and 3-4 (each would close a cycle):
 * 11 m in 3 parts (8 m, 3 m and 0 m).</p>
 */
class CablePlannerTest {

    private static final double DELTA = 1e-9;

    /** Returns the vertex with the given id, on level 0. Complexity: O(1). */
    private static NavVertex v(int id) {
        return NavVertex.of(id, 0);
    }

    /** Returns a segment with the smaller id first, as USEI11 gives it, inside space S1. Complexity: O(1). */
    private static NavEdge seg(int edgeId, int a, int b, double lengthM) {
        return new NavEdge(edgeId, Math.min(a, b), Math.max(a, b), lengthM, EdgeKind.INSIDE_SPACE, List.of("S1"));
    }

    /** Returns a segment with its ends exactly as given, even the larger id first. Complexity: O(1). */
    private static NavEdge segAsGiven(int edgeId, int a, int b, double lengthM) {
        return new NavEdge(edgeId, a, b, lengthM, EdgeKind.INSIDE_SPACE, List.of("S1"));
    }

    /** Builds an undirected lesson graph with the given vertices and segments. Complexity: O(V + E). */
    private static Graph<NavVertex, NavEdge> graph(List<Integer> vertices, List<NavEdge> segments) {
        Graph<NavVertex, NavEdge> g = new MapGraph<>(false);
        for (int id : vertices) {
            g.addVertex(v(id));
        }
        for (NavEdge s : segments) {
            g.addEdge(v(s.vertexA()), v(s.vertexB()), s);
        }
        return g;
    }

    /** Builds the example of the readme (class comment): 3 parts, 11 m. Complexity: O(1). */
    private static Graph<NavVertex, NavEdge> readmeExample() {
        return graph(List.of(1, 2, 3, 4, 5, 6, 7), List.of(
                seg(10, 1, 3, 1.0), seg(11, 2, 3, 2.0), seg(12, 1, 2, 4.0),
                seg(13, 2, 4, 5.0), seg(14, 3, 4, 8.0), seg(15, 5, 6, 3.0)));
    }

    /** Builds a connected 4 x 4 grid with segments of different lengths. Complexity: O(1). */
    private static Graph<NavVertex, NavEdge> grid() {
        List<Integer> vertices = new ArrayList<>();
        List<NavEdge> segments = new ArrayList<>();
        int id = 1;
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                int vertex = r * 4 + c + 1;
                vertices.add(vertex);
                if (c < 3) {
                    segments.add(seg(id++, vertex, vertex + 1, 1 + (r * 7 + c * 3) % 5));
                }
                if (r < 3) {
                    segments.add(seg(id++, vertex, vertex + 4, 1 + (r * 5 + c * 11) % 7));
                }
            }
        }
        return graph(vertices, segments);
    }

    /** Returns the edge ids of the segments, in their order. Complexity: O(n). */
    private static List<Integer> edgeIds(List<NavEdge> segments) {
        return segments.stream().map(NavEdge::edgeId).toList();
    }

    /** Returns the ids of the vertices, in their order. Complexity: O(n). */
    private static List<Integer> vertexIds(List<NavVertex> vertices) {
        return vertices.stream().map(NavVertex::id).toList();
    }

    /** Checks with a breadth-first search that the segments of a part reach all its vertices. Complexity: O(V + E). */
    private static boolean joinsEveryVertex(CablePart part) {
        if (part.vertices().isEmpty()) {
            return true;
        }
        Map<Integer, List<Integer>> adjacent = new HashMap<>();
        for (NavEdge s : part.segments()) {
            adjacent.computeIfAbsent(s.vertexA(), k -> new ArrayList<>()).add(s.vertexB());
            adjacent.computeIfAbsent(s.vertexB(), k -> new ArrayList<>()).add(s.vertexA());
        }
        int start = part.vertices().get(0).id();
        Set<Integer> seen = new HashSet<>(List.of(start));
        Deque<Integer> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            for (int next : adjacent.getOrDefault(queue.poll(), List.of())) {
                if (seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return seen.equals(new HashSet<>(vertexIds(part.vertices())));
    }

    /** Finds the true minimum total length by trying every subset of segments. Complexity: O(2^m x m). */
    private static double bruteForceMinimum(int n, List<NavEdge> segments) {
        int m = segments.size();
        int needed = n - parts(n, segments, (1 << m) - 1);
        double best = Double.POSITIVE_INFINITY;
        for (int mask = 0; mask < (1 << m); mask++) {
            if (Integer.bitCount(mask) == needed && parts(n, segments, mask) == n - needed) {
                double total = 0;
                for (int i = 0; i < m; i++) {
                    if ((mask & (1 << i)) != 0) {
                        total += segments.get(i).distanceM();
                    }
                }
                best = Math.min(best, total);
            }
        }
        return best;
    }

    /** Counts the parts of vertices 1..n joined only by the segments in mask. Complexity: O(n x m). */
    private static int parts(int n, List<NavEdge> segments, int mask) {
        int[] root = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            root[i] = i;
        }
        int parts = n;
        for (int i = 0; i < segments.size(); i++) {
            if ((mask & (1 << i)) != 0) {
                int ra = top(root, segments.get(i).vertexA());
                int rb = top(root, segments.get(i).vertexB());
                if (ra != rb) {
                    root[ra] = rb;
                    parts--;
                }
            }
        }
        return parts;
    }

    /** Returns the root of x in the array of parents. Complexity: O(n). */
    private static int top(int[] root, int x) {
        while (root[x] != x) {
            x = root[x];
        }
        return x;
    }

    @Test
    @DisplayName("AC2 Given one component, when planned, then the shortest segments that join it are chosen")
    void givenOneComponent_whenPlanned_thenMinimumLength() {
        Graph<NavVertex, NavEdge> g = graph(List.of(1, 2, 3, 4), List.of(
                seg(10, 1, 3, 1.0), seg(11, 2, 3, 2.0), seg(12, 1, 2, 4.0),
                seg(13, 2, 4, 5.0), seg(14, 3, 4, 8.0)));

        CablePlan plan = CablePlanner.plan(g);

        assertEquals(1, plan.numberOfParts());
        assertEquals(List.of(10, 11, 13), edgeIds(plan.segments()), "shortest first; 1-2 and 3-4 close cycles");
        assertEquals(8.0, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("AC2 Given a connected grid, when planned, then V - 1 segments with no cycle join every vertex")
    void givenConnectedGrid_whenPlanned_thenSpanningTree() {
        CablePlan plan = CablePlanner.plan(grid());

        assertEquals(1, plan.numberOfParts());
        CablePart part = plan.parts().get(0);
        assertEquals(16, part.vertices().size());
        assertEquals(15, part.segments().size(), "a tree has V - 1 edges");
        assertTrue(joinsEveryVertex(part), "V - 1 edges that join V vertices have no cycle");
    }

    @Test
    @DisplayName("AC2 Given small random graphs, when planned, then the total length is the smallest possible (brute force)")
    void givenSmallRandomGraphs_whenPlanned_thenTotalEqualsBruteForceMinimum() {
        Random random = new Random(14);
        List<Integer> vertices = List.of(1, 2, 3, 4, 5, 6);
        for (int round = 0; round < 40; round++) {
            List<NavEdge> segments = new ArrayList<>();
            int id = 1;
            for (int a = 1; a <= 6; a++) {
                for (int b = a + 1; b <= 6; b++) {
                    if (random.nextBoolean()) {
                        segments.add(seg(id++, a, b, 1 + random.nextInt(5)));
                    }
                }
            }

            CablePlan plan = CablePlanner.plan(graph(vertices, segments));

            assertEquals(bruteForceMinimum(6, segments), plan.totalLengthM(), DELTA, "round " + round);
            assertEquals(6 - plan.numberOfParts(), plan.segments().size(), "round " + round);
        }
    }

    @Test
    @DisplayName("AC3 Given several components, when planned, then one minimum tree per part, largest part first")
    void givenSeveralComponents_whenPlanned_thenOneTreePerPart() {
        CablePlan plan = CablePlanner.plan(readmeExample());

        assertEquals(3, plan.numberOfParts());
        CablePart first = plan.parts().get(0);
        CablePart second = plan.parts().get(1);
        CablePart third = plan.parts().get(2);

        assertEquals(List.of(1, 2, 3, 4), vertexIds(first.vertices()));
        assertEquals(List.of(10, 11, 13), edgeIds(first.segments()));
        assertEquals(8.0, first.lengthM(), DELTA);

        assertEquals(List.of(5, 6), vertexIds(second.vertices()));
        assertEquals(List.of(15), edgeIds(second.segments()));
        assertEquals(3.0, second.lengthM(), DELTA);

        assertEquals(List.of(7), vertexIds(third.vertices()));
        assertTrue(third.segments().isEmpty());
        assertEquals(0.0, third.lengthM(), DELTA);

        assertEquals(11.0, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("AC3 Given several components, when planned, then chosen segments = vertices - parts (D3)")
    void givenSeveralComponents_whenPlanned_thenSegmentsAreVerticesMinusParts() {
        CablePlan plan = CablePlanner.plan(readmeExample());

        assertEquals(7 - 3, plan.segments().size());
        for (CablePart part : plan.parts()) {
            assertTrue(joinsEveryVertex(part));
        }
    }

    @Test
    @DisplayName("AC3 Given two parts with the same vertices, when planned, then numbered like USEI11 (more connections first)")
    void givenPartsOfSameSize_whenPlanned_thenNumberedLikeUsei11() {
        Graph<NavVertex, NavEdge> g = graph(List.of(1, 2, 3, 4, 5, 6), List.of(
                seg(1, 1, 2, 1.0), seg(2, 2, 3, 1.0),
                seg(3, 4, 5, 2.0), seg(4, 5, 6, 2.0), seg(5, 4, 6, 2.0)));

        CablePlan plan = CablePlanner.plan(g);

        assertEquals(List.of(4, 5, 6), vertexIds(plan.parts().get(0).vertices()));
        assertEquals(List.of(1, 2, 3), vertexIds(plan.parts().get(1).vertices()));
    }

    @Test
    @DisplayName("Given a single vertex, when planned, then one part with no cable (A4)")
    void givenSingleVertex_whenPlanned_thenOnePartWithNoCable() {
        CablePlan plan = CablePlanner.plan(graph(List.of(9), List.of()));

        assertEquals(1, plan.numberOfParts());
        assertEquals(List.of(9), vertexIds(plan.parts().get(0).vertices()));
        assertTrue(plan.segments().isEmpty());
        assertEquals(0.0, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("Given an empty graph, when planned, then no part, no segment and 0 m")
    void givenEmptyGraph_whenPlanned_thenEmptyPlan() {
        CablePlan plan = CablePlanner.plan(new MapGraph<>(false));

        assertEquals(0, plan.numberOfParts());
        assertTrue(plan.segments().isEmpty());
        assertEquals(0.0, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("Given segments of equal length, when planned in any order, then always the same choice (D4)")
    void givenEqualLengths_whenPlanned_thenAlwaysSameChoice() {
        List<NavEdge> segments = List.of(
                seg(1, 1, 2, 1.0), seg(2, 2, 3, 1.0), seg(3, 3, 4, 1.0), seg(4, 1, 4, 1.0), seg(5, 1, 3, 1.0));
        List<NavEdge> reversed = new ArrayList<>(segments);
        Collections.reverse(reversed);

        CablePlan forward = CablePlanner.plan(graph(List.of(1, 2, 3, 4), segments));
        CablePlan backward = CablePlanner.plan(graph(List.of(4, 3, 2, 1), reversed));

        assertEquals(List.of(1, 5, 4), edgeIds(forward.segments()));
        assertEquals(edgeIds(forward.segments()), edgeIds(backward.segments()));
        assertEquals(3.0, forward.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("D4 Given a segment with its larger id first, when tied, then ordered by the smaller and larger id")
    void givenSegmentWithLargerIdFirst_whenTied_thenOrderedBySmallerAndLargerId() {
        Graph<NavVertex, NavEdge> g = graph(List.of(1, 2, 3), List.of(
                segAsGiven(1, 2, 1, 1.0), seg(2, 1, 3, 1.0), seg(3, 2, 3, 1.0)));

        CablePlan plan = CablePlanner.plan(g);

        assertEquals(List.of(1, 2), edgeIds(plan.segments()));
    }

    @Test
    @DisplayName("Given the lesson graph keeps each segment in both directions, when planned, then it is counted once")
    void givenSegmentStoredInBothDirections_whenPlanned_thenCountedOnce() {
        Graph<NavVertex, NavEdge> g = graph(List.of(1, 2), List.of(seg(1, 1, 2, 2.5)));
        assertEquals(2, g.numEdges(), "the undirected MapGraph keeps one edge in each direction");

        CablePlan plan = CablePlanner.plan(g);

        assertEquals(List.of(1), edgeIds(plan.segments()));
        assertEquals(2.5, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("Given no graph, when planned, then 'Load the navigation graph first.' (D10)")
    void givenNoGraph_whenPlanned_thenRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CablePlanner.plan(null));

        assertEquals(CablePlanner.NOT_LOADED, e.getMessage());
    }

    @Test
    @DisplayName("Given a directed graph, when planned, then refused (a spanning tree needs an undirected graph)")
    void givenDirectedGraph_whenPlanned_thenRefused() {
        Graph<NavVertex, NavEdge> g = new MapGraph<>(true);
        g.addVertex(v(1));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CablePlanner.plan(g));

        assertEquals(CablePlanner.DIRECTED, e.getMessage());
    }

    @Test
    @DisplayName("Given a graph, when planned, then the graph is not changed (D5)")
    void givenGraph_whenPlanned_thenGraphIsNotChanged() {
        Graph<NavVertex, NavEdge> g = readmeExample();
        Graph<NavVertex, NavEdge> before = g.clone();

        CablePlanner.plan(g);

        assertEquals(before, g);
        assertEquals(before.numEdges(), g.numEdges());
    }
}
