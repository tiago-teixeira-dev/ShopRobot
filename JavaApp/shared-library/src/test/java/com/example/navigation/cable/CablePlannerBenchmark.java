package com.example.navigation.cable;

import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;

import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Empirical study of USEI14 (§7.2.3.1): time and memory of the cable plan on the three datasets (see the readme).
 */
public final class CablePlannerBenchmark {

    private static final String[] DATASETS = {"small", "medium", "large"};
    private static final int WARM_UPS = 3;

    private CablePlannerBenchmark() {
    }

    /** Loads each dataset once and prints one line per dataset and graph. Complexity: O(runs x E log E). */
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args.length > 0 ? args[0] : "data/esinf");
        int runs = args.length > 1 ? Integer.parseInt(args[1]) : 10;

        System.out.println("Java " + System.getProperty("java.version") + ", "
                + Runtime.getRuntime().availableProcessors() + " processors, max heap "
                + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB, mean of " + runs + " runs after "
                + WARM_UPS + " warm-ups");
        System.out.println();
        System.out.println("| Dataset | Graph | V (vertices) | E (segments) | Parts | Chosen | Total (m) | Time (ms) "
                + "| Memory kept (MB) | Memory allocated (MB) | Time / (E log2 E) (ns) |");
        System.out.println("| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |");

        for (String dataset : DATASETS) {
            NavigationGraph nav = NavigationGraph.from(NavigationReader.read(root.resolve(dataset)));
            print(dataset, "reference", nav.referenceGraph(), nav.connections(nav.referenceGraph()), runs);
            print(dataset, "original", nav.originalGraph(), nav.connections(nav.originalGraph()), runs);
        }
    }

    /** Times the plan of one graph (mean after warm-ups) and prints its line. Complexity: O(runs x E log E). */
    private static void print(String dataset, String graphName, Graph<NavVertex, NavEdge> graph, int segments,
                              int runs) throws InterruptedException {
        CablePlan plan = null;
        for (int i = 0; i < WARM_UPS; i++) {
            plan = CablePlanner.plan(graph);
        }
        long total = 0;
        for (int i = 0; i < runs; i++) {
            long start = System.nanoTime();
            plan = CablePlanner.plan(graph);
            total += System.nanoTime() - start;
        }
        double meanMs = total / 1e6 / runs;
        double eLogE = segments * (Math.log(segments) / Math.log(2));

        System.out.println(String.format(Locale.ROOT, "| %s | %s | %d | %d | %d | %d | %.2f | %.1f | %.1f | %.1f | %.1f |",
                dataset, graphName, graph.numVertices(), segments, plan.numberOfParts(), plan.segments().size(),
                plan.totalLengthM(), meanMs, heapKeptMb(graph), allocatedMb(graph), meanMs * 1e6 / eLogE));
    }

    /** Measures the heap kept alive by one plan, in MB. Complexity: O(E log E). */
    private static double heapKeptMb(Graph<NavVertex, NavEdge> graph) throws InterruptedException {
        long before = usedAfterGc();
        CablePlan plan = CablePlanner.plan(graph);
        long after = usedAfterGc();
        if (plan.numberOfParts() < 0) {
            throw new IllegalStateException();
        }
        return (after - before) / (1024.0 * 1024.0);
    }

    /** Measures the memory allocated while one plan runs, in MB. Complexity: O(E log E). */
    private static double allocatedMb(Graph<NavVertex, NavEdge> graph) {
        com.sun.management.ThreadMXBean threads =
                (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = threads.getThreadAllocatedBytes(id);
        CablePlanner.plan(graph);
        return (threads.getThreadAllocatedBytes(id) - before) / (1024.0 * 1024.0);
    }

    /** Returns the used heap after asking the garbage collector a few times. Complexity: O(1). */
    private static long usedAfterGc() throws InterruptedException {
        for (int i = 0; i < 4; i++) {
            System.gc();
            Thread.sleep(50);
        }
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }
}
