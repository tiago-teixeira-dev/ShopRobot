package com.example.navigation.reduced;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Comparison of the two ways of computing the distance matrix of the reduced graph (USEI12, forum d=8598, 15/12):
 * one Dijkstra per vertex (what {@link NavigationReducer} does, D5) against Floyd-Warshall.
 *
 * <p>Floyd-Warshall is written here on a {@code double[n][n]} array: {@code Algorithms.minDistGraph} of the lessons
 * is not implemented, and a {@code MatrixGraph} would need one {@code Edge} object per pair of vertices (about 10^8
 * in Large). Both matrices are then compared cell by cell, which also checks that the matrix of USEI12 is right on
 * the real datasets.</p>
 *
 * <p>It is not a JUnit test. Run it from {@code JavaApp} after {@code mvn -q test-compile} (on Windows use
 * {@code ;} instead of {@code :}); the datasets are given after the folder (default small and medium, Large takes
 * hours with Floyd-Warshall):</p>
 * <pre>
 * java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.reduced.MatrixAlgorithmStudy data/esinf small medium
 * </pre>
 */
public final class MatrixAlgorithmStudy {

    private static final double TOLERANCE = 1e-6;

    private MatrixAlgorithmStudy() {
    }

    /**
     * Runs the comparison.
     *
     * @param args the folder of the datasets (default {@code data/esinf}), then the datasets (default small medium)
     * @throws Exception if a dataset cannot be read
     */
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args.length > 0 ? args[0] : "data/esinf");
        List<String> datasets = args.length > 1 ? List.of(args).subList(1, args.length) : List.of("small", "medium");

        System.out.println("Java " + System.getProperty("java.version") + ", " + System.getProperty("os.name") + ", "
                + Runtime.getRuntime().availableProcessors() + " processors, max heap "
                + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB");
        StringBuilder table = new StringBuilder()
                .append("| Dataset | n (reduced vertices) | Reduced edges | n Dijkstras (ms) | Floyd-Warshall (ms) ")
                .append("| Floyd-Warshall / Dijkstras | Pairs compared | Different pairs | Largest difference (m) |\n")
                .append("|---|---:|---:|---:|---:|---:|---:|---:|---:|\n");

        for (String dataset : datasets) {
            NavigationGraph nav = NavigationGraph.from(NavigationReader.read(root.resolve(dataset)));
            Graph<NavVertex, NavEdge> detailed = nav.referenceGraph();
            Graph<NavVertex, ReducedEdge> graph =
                    NavigationReducer.reducedGraph(detailed, NavigationReducer.relevantVertices(nav));

            long t0 = System.nanoTime();
            ReducedNavigationGraph reduced = NavigationReducer.withMatrix(detailed, graph);
            long t1 = System.nanoTime();
            List<NavVertex> vertices = graph.vertices();
            double[][] floyd = floydWarshall(graph, vertices);
            long t2 = System.nanoTime();

            long pairs = 0;
            long different = 0;
            double largest = 0;
            for (int i = 0; i < vertices.size(); i++) {
                for (int j = i + 1; j < vertices.size(); j++) {
                    double a = reduced.distance(vertices.get(i), vertices.get(j));
                    double b = floyd[i][j];
                    pairs++;
                    if (Double.isInfinite(a) || Double.isInfinite(b)) {
                        if (a != b) {
                            different++;
                        }
                    } else if (Math.abs(a - b) > TOLERANCE) {
                        different++;
                        largest = Math.max(largest, Math.abs(a - b));
                    }
                }
            }

            double dijkstraMs = (t1 - t0) / 1e6;
            double floydMs = (t2 - t1) / 1e6;
            table.append(String.format(Locale.ROOT, "| %s | %d | %d | %.0f | %.0f | %.1f | %d | %d | %.6f |%n",
                    dataset, vertices.size(), reduced.report().reducedEdges(), dijkstraMs, floydMs,
                    floydMs / dijkstraMs, pairs, different, largest));
            System.err.printf(Locale.ROOT, "%s: Dijkstras %.0f ms, Floyd-Warshall %.0f ms%n",
                    dataset, dijkstraMs, floydMs);
        }
        System.out.println();
        System.out.print(table);
    }

    /**
     * Floyd-Warshall on a full n x n array: O(n^3) time, O(n^2) memory.
     *
     * @param graph    the reduced graph (undirected)
     * @param vertices its vertices; row i of the result is vertices.get(i)
     * @return the shortest distances, {@code POSITIVE_INFINITY} when there is no path
     */
    static double[][] floydWarshall(Graph<NavVertex, ReducedEdge> graph, List<NavVertex> vertices) {
        int n = vertices.size();
        Map<NavVertex, Integer> index = new HashMap<>();
        for (int i = 0; i < n; i++) {
            index.put(vertices.get(i), i);
        }
        double[][] dist = new double[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], Double.POSITIVE_INFINITY);
            dist[i][i] = 0;
        }
        for (Edge<NavVertex, ReducedEdge> e : graph.edges()) {
            int a = index.get(e.getVOrig());
            int b = index.get(e.getVDest());
            dist[a][b] = Math.min(dist[a][b], e.getWeight().distanceM());
        }
        for (int k = 0; k < n; k++) {
            double[] rowK = dist[k];
            for (int i = 0; i < n; i++) {
                double ik = dist[i][k];
                if (ik == Double.POSITIVE_INFINITY) {
                    continue;
                }
                double[] rowI = dist[i];
                for (int j = 0; j < n; j++) {
                    double through = ik + rowK[j];
                    if (through < rowI[j]) {
                        rowI[j] = through;
                    }
                }
            }
        }
        return dist;
    }
}
