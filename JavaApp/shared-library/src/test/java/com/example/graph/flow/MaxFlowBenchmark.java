package com.example.graph.flow;

import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Empirical study of USEI15 (§7.2.3.1): time and memory of the maximum flow on the three datasets (see the readme).
 *
 * <p>Not a JUnit test, so the normal build does not run it. Run it from {@code JavaApp/} (see the readme).
 * Origin and destination are fixed per dataset: the first and the last space id of the network, in order.</p>
 *
 * <p>The three datasets have the same spaces (only the detail of the vertices changes), so the flow network
 * hardly grows. A second table uses square grids of spaces (k x k, capacities 1 to 20 with a fixed seed,
 * from one corner to the opposite one) to see how the time grows with n.</p>
 */
public final class MaxFlowBenchmark {

    private static final String[] DATASETS = {"small", "medium", "large"};
    private static final int WARM_UPS = 3;
    private static final int[] GRID_SIDES = {10, 20, 40, 80};

    private MaxFlowBenchmark() {
    }

    /** Loads each dataset once and prints one line per dataset. Complexity: O(runs x V x E²). */
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args.length > 0 ? args[0] : "data/esinf");
        int runs = args.length > 1 ? Integer.parseInt(args[1]) : 10;

        System.out.println("Java " + System.getProperty("java.version") + ", "
                + Runtime.getRuntime().availableProcessors() + " processors, max heap "
                + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB, mean of " + runs + " runs after "
                + WARM_UPS + " warm-ups");
        System.out.println();
        System.out.println("| Dataset | Graph vertices | n (spaces) | m (links) | V = 2n | E = n + 2m | Origin -> destination "
                + "| Max flow | Build (ms) | Flow (ms) | Memory kept (MB) | Flow / (V*E^2) (ns) |");
        System.out.println("| :--- | ---: | ---: | ---: | ---: | ---: | :--- | ---: | ---: | ---: | ---: | ---: |");

        for (String dataset : DATASETS) {
            NavigationGraph nav = NavigationGraph.from(NavigationReader.read(root.resolve(dataset)));
            print(dataset, nav, runs);
        }

        System.out.println();
        System.out.println("| Grid | n (spaces) | m (links) | V = 2n | E = n + 2m | Max flow | Flow (ms) | Flow / (V*E^2) (ns) |");
        System.out.println("| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |");
        for (int side : GRID_SIDES) {
            printGrid(side, runs);
        }
    }

    /** Times the flow on a k x k grid of spaces and prints one line. Complexity: O(runs x V x E²). */
    private static void printGrid(int side, int runs) {
        Random random = new Random(42);
        Map<String, Double> capacities = new LinkedHashMap<>();
        Map<String, Set<String>> links = new LinkedHashMap<>();
        for (int r = 0; r < side; r++) {
            for (int c = 0; c < side; c++) {
                String id = cell(r, c);
                capacities.put(id, 1.0 + random.nextInt(20));
                Set<String> linked = new HashSet<>();
                if (c + 1 < side) {
                    linked.add(cell(r, c + 1));
                }
                if (r + 1 < side) {
                    linked.add(cell(r + 1, c));
                }
                links.put(id, linked);
            }
        }
        TrafficNetwork network = TrafficNetwork.of(capacities, links);
        String origin = cell(0, 0);
        String destination = cell(side - 1, side - 1);

        FlowResult result = null;
        for (int i = 0; i < WARM_UPS; i++) {
            result = MaxFlow.compute(network, origin, destination);
        }
        long total = 0;
        for (int i = 0; i < runs; i++) {
            long start = System.nanoTime();
            result = MaxFlow.compute(network, origin, destination);
            total += System.nanoTime() - start;
        }
        int n = network.numSpaces();
        int m = network.numLinks();
        long v = 2L * n;
        long e = n + 2L * m;
        double ms = total / 1e6 / runs;
        System.out.println(String.format(Locale.ROOT, "| %dx%d | %d | %d | %d | %d | %.2f | %.3f | %.6f |",
                side, side, n, m, v, e, result.maxFlow(), ms, ms * 1e6 / (v * (double) e * e)));
    }

    /** Id of the grid space in row r and column c. */
    private static String cell(int r, int c) {
        return String.format(Locale.ROOT, "G%03d_%03d", r, c);
    }

    /** Times the build of the network and the flow (means after warm-ups) and prints one line. */
    private static void print(String dataset, NavigationGraph nav, int runs) throws InterruptedException {
        TrafficNetwork network = null;
        for (int i = 0; i < WARM_UPS; i++) {
            network = TrafficNetwork.of(nav);
        }
        long buildTotal = 0;
        for (int i = 0; i < runs; i++) {
            long start = System.nanoTime();
            network = TrafficNetwork.of(nav);
            buildTotal += System.nanoTime() - start;
        }

        List<String> ids = new ArrayList<>(network.spaces());
        Collections.sort(ids);
        String origin = ids.get(0);
        String destination = ids.get(ids.size() - 1);

        FlowResult result = null;
        for (int i = 0; i < WARM_UPS; i++) {
            result = MaxFlow.compute(network, origin, destination);
        }
        long flowTotal = 0;
        for (int i = 0; i < runs; i++) {
            long start = System.nanoTime();
            result = MaxFlow.compute(network, origin, destination);
            flowTotal += System.nanoTime() - start;
        }

        int n = network.numSpaces();
        int m = network.numLinks();
        long v = 2L * n;
        long e = n + 2L * m;
        double buildMs = buildTotal / 1e6 / runs;
        double flowMs = flowTotal / 1e6 / runs;

        System.out.println(String.format(Locale.ROOT,
                "| %s | %d | %d | %d | %d | %d | %s -> %s | %.2f | %.2f | %.3f | %.2f | %.6f |",
                dataset, nav.originalGraph().numVertices(), n, m, v, e, origin, destination, result.maxFlow(),
                buildMs, flowMs, heapKeptMb(nav, origin, destination), flowMs * 1e6 / (v * (double) e * e)));
    }

    /** Measures the heap kept alive by one network and its flow, in MB. Complexity: O(V x E²). */
    private static double heapKeptMb(NavigationGraph nav, String origin, String destination)
            throws InterruptedException {
        long before = usedAfterGc();
        TrafficNetwork network = TrafficNetwork.of(nav);
        FlowResult result = MaxFlow.compute(network, origin, destination);
        long after = usedAfterGc();
        if (result.maxFlow() < 0 || network.numSpaces() < 0) {
            throw new IllegalStateException();
        }
        return (after - before) / (1024.0 * 1024.0);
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