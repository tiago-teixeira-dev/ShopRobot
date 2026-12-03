package com.example.navigation;

import com.example.graph.Algorithms;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/**
 * Empirical study of USEI11 (§7.2.3.1): time and memory of loading each dataset.
 *
 * <p>It is not a JUnit test (it is not run by {@code mvn test}); it prints a Markdown table. Run it from
 * {@code JavaApp} after {@code mvn -q test-compile}:</p>
 * <pre>
 * java -cp shared-library/target/classes;shared-library/target/test-classes com.example.navigation.NavigationGraphStudy data/esinf 7
 * </pre>
 *
 * <p>Time: median of N runs after 2 warm-up runs, in milliseconds. Memory: heap kept alive by the loaded
 * graph, measured after forcing the garbage collector, in MB.</p>
 */
public final class NavigationGraphStudy {

    private static final String[] DATASETS = {"small", "medium", "large"};
    private static final int WARM_UPS = 2;

    private NavigationGraphStudy() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args.length > 0 ? args[0] : "data/esinf");
        int runs = args.length > 1 ? Integer.parseInt(args[1]) : 7;

        System.out.println("Java " + System.getProperty("java.version") + ", " + Runtime.getRuntime().availableProcessors()
                + " processors, max heap " + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB, " + runs
                + " runs (median) after " + WARM_UPS + " warm-ups");
        System.out.println();
        System.out.println("| Dataset | Vertices | Edge rows | Connections | Read (ms) | Build + parts + keep largest (ms) "
                + "| Parts only (ms) | Total (ms) | Heap kept (MB) |");
        System.out.println("|---|---:|---:|---:|---:|---:|---:|---:|---:|");

        for (String dataset : DATASETS) {
            Path folder = root.resolve(dataset);
            double[] read = new double[runs];
            double[] build = new double[runs];
            double[] parts = new double[runs];
            NavigationData data = null;
            NavigationGraph nav = null;

            for (int i = -WARM_UPS; i < runs; i++) {
                long t0 = System.nanoTime();
                data = NavigationReader.read(folder);
                long t1 = System.nanoTime();
                nav = NavigationGraph.from(data);
                long t2 = System.nanoTime();
                Algorithms.connectedComponents(nav.originalGraph());
                long t3 = System.nanoTime();
                if (i >= 0) {
                    read[i] = (t1 - t0) / 1e6;
                    build[i] = (t2 - t1) / 1e6;
                    parts[i] = (t3 - t2) / 1e6;
                }
            }

            double heapMb = heapKeptMb(folder);
            System.out.println(String.format(Locale.ROOT, "| %s | %d | %d | %d | %.0f | %.0f | %.0f | %.0f | %.1f |",
                    dataset, nav.originalGraph().numVertices(), data.edges().size(),
                    nav.connections(nav.originalGraph()), median(read), median(build), median(parts),
                    median(read) + median(build), heapMb));
        }
    }

    /** Heap used by the loaded graph and the rows read: used heap with it alive minus used heap without it. */
    private static double heapKeptMb(Path folder) throws Exception {
        long before = usedAfterGc();
        NavigationGraph nav = NavigationGraph.from(NavigationReader.read(folder));
        long after = usedAfterGc();
        if (nav.originalGraph().numVertices() < 0) { // keeps nav reachable until here
            throw new IllegalStateException();
        }
        return (after - before) / (1024.0 * 1024.0);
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
