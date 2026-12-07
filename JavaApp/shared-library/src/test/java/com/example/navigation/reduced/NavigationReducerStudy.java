package com.example.navigation.reduced;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

/**
 * Empirical study of USEI12 (§7.2.3.1): time and memory of the reduced graph and of its distance matrix on the
 * Small, Medium and Large datasets.
 *
 * <p>It is not a JUnit test (it is not run by {@code mvn test}); it prints two Markdown tables. Run it from
 * {@code JavaApp} after {@code mvn -q test-compile} (on Windows use {@code ;} instead of {@code :}):</p>
 * <pre>
 * java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.reduced.NavigationReducerStudy data/esinf 3
 * </pre>
 *
 * <p>Time: median of N runs after 1 warm-up run, in milliseconds, for each step: choosing the relevant vertices
 * (#364), building the reduced graph with the bounded searches (#365) and computing the matrix (#366). Memory:
 * heap kept alive by the reduced graph (with the paths of its links) and by the matrix, measured after forcing
 * the garbage collector, in MB; the matrix alone is n x (n - 1) / 2 doubles.</p>
 */
public final class NavigationReducerStudy {

    private static final String[] DATASETS = {"small", "medium", "large"};
    private static final int WARM_UPS = 1;

    private NavigationReducerStudy() {
    }

    /**
     * Runs the study.
     *
     * @param args the folder of the datasets (default {@code data/esinf}) and the number of runs (default 3)
     * @throws Exception if a dataset cannot be read
     */
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args.length > 0 ? args[0] : "data/esinf");
        int runs = args.length > 1 ? Integer.parseInt(args[1]) : 3;

        System.out.println("Java " + System.getProperty("java.version") + ", " + System.getProperty("os.name") + ", "
                + Runtime.getRuntime().availableProcessors() + " processors, max heap "
                + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB, " + runs + " runs (median) after "
                + WARM_UPS + " warm-up");
        StringBuilder sizes = new StringBuilder()
                .append("| Dataset | Detailed vertices | Detailed edges | Relevant (reduced) vertices | Reduced edges ")
                .append("| Vertex reduction | Edges per reduced vertex | Detailed vertices per link (average) |\n")
                .append("|---|---:|---:|---:|---:|---:|---:|---:|\n");
        StringBuilder costs = new StringBuilder()
                .append("| Dataset | Relevant vertices (ms) | Reduced graph (ms) | Matrix (ms) | Total (ms) ")
                .append("| Reduced graph heap (MB) | Matrix (MB) | Total heap (MB) |\n")
                .append("|---|---:|---:|---:|---:|---:|---:|---:|\n");

        for (String dataset : DATASETS) {
            NavigationGraph nav = NavigationGraph.from(NavigationReader.read(root.resolve(dataset)));
            Graph<NavVertex, NavEdge> detailed = nav.referenceGraph();
            double[] relevantMs = new double[runs];
            double[] graphMs = new double[runs];
            double[] matrixMs = new double[runs];
            ReducedNavigationGraph reduced = null;

            for (int i = -WARM_UPS; i < runs; i++) {
                long t0 = System.nanoTime();
                Set<NavVertex> relevant = NavigationReducer.relevantVertices(nav);
                long t1 = System.nanoTime();
                Graph<NavVertex, ReducedEdge> graph = NavigationReducer.reducedGraph(detailed, relevant);
                long t2 = System.nanoTime();
                reduced = NavigationReducer.withMatrix(detailed, graph);
                long t3 = System.nanoTime();
                if (i >= 0) {
                    relevantMs[i] = (t1 - t0) / 1e6;
                    graphMs[i] = (t2 - t1) / 1e6;
                    matrixMs[i] = (t3 - t2) / 1e6;
                }
                System.err.printf(Locale.ROOT, "%s run %d: %.0f ms%n", dataset, i, (t3 - t0) / 1e6);
            }

            ReductionReport report = reduced.report();
            long pathVertices = 0;
            for (Edge<NavVertex, ReducedEdge> link : reduced.graph().edges()) {
                pathVertices += link.getWeight().path().size();
            }
            int links = report.reducedEdges();
            sizes.append(String.format(Locale.ROOT, "| %s | %d | %d | %d | %d | %.1f %% | %.1f | %.1f |%n",
                    dataset, report.detailedVertices(), report.detailedEdges(), report.reducedVertices(), links,
                    report.vertexReductionPercent(), 2.0 * links / report.reducedVertices(),
                    links == 0 ? 0.0 : pathVertices / 2.0 / links));

            reduced = null;
            double[] heap = heapKeptMb(nav, detailed);
            long n = report.reducedVertices();
            double matrixMb = n * (n - 1) / 2 * 8 / (1024.0 * 1024.0);
            costs.append(String.format(Locale.ROOT, "| %s | %.1f | %.0f | %.0f | %.0f | %.0f | %.0f | %.0f |%n",
                    dataset, median(relevantMs), median(graphMs), median(matrixMs),
                    median(relevantMs) + median(graphMs) + median(matrixMs), heap[0], matrixMb, heap[1]));
        }
        System.out.println();
        System.out.print(sizes);
        System.out.println();
        System.out.print(costs);
    }

    /**
     * Heap kept by the reduced graph alone, then by the reduced graph with its matrix.
     *
     * @return {graph MB, graph and matrix MB}
     */
    private static double[] heapKeptMb(NavigationGraph nav, Graph<NavVertex, NavEdge> detailed)
            throws InterruptedException {
        long before = usedAfterGc();
        Graph<NavVertex, ReducedEdge> graph =
                NavigationReducer.reducedGraph(detailed, NavigationReducer.relevantVertices(nav));
        long withGraph = usedAfterGc();
        ReducedNavigationGraph reduced = NavigationReducer.withMatrix(detailed, graph);
        long withMatrix = usedAfterGc();
        if (reduced.graph().numVertices() < 0) { // keeps the objects reachable until here
            throw new IllegalStateException();
        }
        double mb = 1024.0 * 1024.0;
        return new double[]{(withGraph - before) / mb, (withMatrix - before) / mb};
    }

    private static long usedAfterGc() throws InterruptedException {
        for (int i = 0; i < 4; i++) {
            System.gc();
            Thread.sleep(50);
        }
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }

    private static double median(double[] values) {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        int n = sorted.length;
        return n % 2 == 1 ? sorted[n / 2] : (sorted[n / 2 - 1] + sorted[n / 2]) / 2;
    }
}
