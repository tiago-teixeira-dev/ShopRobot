package com.example.navigation.cleaning;

import com.example.navigation.NavLocation;
import com.example.navigation.NavSpace;
import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;

import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Empirical study of USEI16 (§7.2.3.1): time and memory of the night cleaning route on the three datasets
 * (see the readme). Not a JUnit test.
 */
public final class CleaningRouteBenchmark {

    private static final String[] DATASETS = {"small", "medium", "large"};
    private static final int WARM_UPS = 3;

    private CleaningRouteBenchmark() {
    }

    /** Loads each dataset once and prints the two tables of the readme. Complexity: O(runs x plan + S x plan). */
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args.length > 0 ? args[0] : "data/esinf");
        int runs = args.length > 1 ? Integer.parseInt(args[1]) : 10;

        System.out.println("Java " + System.getProperty("java.version") + ", "
                + Runtime.getRuntime().availableProcessors() + " processors, max heap "
                + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB, mean of " + runs + " runs after "
                + WARM_UPS + " warm-ups");
        List<NavigationGraph> graphs = new ArrayList<>();
        for (String dataset : DATASETS) {
            graphs.add(NavigationGraph.from(NavigationReader.read(root.resolve(dataset))));
        }

        System.out.println();
        System.out.println("Largest space of each dataset, from the first robot station:");
        System.out.println("| Dataset | V | E | Space | Vs | Es | k (odd) | Tour steps | Repeated | Total (m) "
                + "| Entrance (ms) | Inside (ms) | Total (ms) | Memory allocated (MB) | Entrance / ((V + E) log2 V) (ns) "
                + "| Inside / (k (Vs + Es) log2 Vs) (ns) |");
        System.out.println("| :--- | ---: | ---: | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: "
                + "| ---: | ---: | ---: |");
        for (int i = 0; i < DATASETS.length; i++) {
            printLargestSpace(DATASETS[i], graphs.get(i), runs);
        }

        System.out.println();
        System.out.println("Every space with segments, from the first robot station (one run after one warm-up pass):");
        System.out.println("| Dataset | Spaces | Routes | No route | Total (s) | Mean per space (ms) | Slowest (ms) |");
        System.out.println("| :--- | ---: | ---: | ---: | ---: | ---: | ---: |");
        for (int i = 0; i < DATASETS.length; i++) {
            printAllSpaces(DATASETS[i], graphs.get(i));
        }
    }

    /** Times the route of the space with the most segments and prints its line. Complexity: O(runs x plan). */
    private static void printLargestSpace(String dataset, NavigationGraph nav, int runs) {
        NavLocation station = nav.robotStations().get(0);
        NavSpace largest = null;
        SpaceMesh largestMesh = null;
        for (NavSpace space : nav.spaces()) {
            SpaceMesh mesh = SpaceMesh.of(nav.internalMapOf(space.id()));
            if (largestMesh == null || mesh.edges().size() > largestMesh.edges().size()) {
                largest = space;
                largestMesh = mesh;
            }
        }
        String spaceId = largest.id();
        CleaningRoute route = null;
        for (int i = 0; i < WARM_UPS; i++) {
            route = CleaningRoutePlanner.plan(nav, spaceId, station.id());
            CleaningRoutePlanner.nearestEntrance(nav, station, nav.entrancesOf(spaceId));
        }
        long plan = 0;
        long entrance = 0;
        for (int i = 0; i < runs; i++) {
            long start = System.nanoTime();
            route = CleaningRoutePlanner.plan(nav, spaceId, station.id());
            plan += System.nanoTime() - start;
            start = System.nanoTime();
            CleaningRoutePlanner.nearestEntrance(nav, station, nav.entrancesOf(spaceId));
            entrance += System.nanoTime() - start;
        }
        double planMs = plan / 1e6 / runs;
        double entranceMs = entrance / 1e6 / runs;
        int v = nav.referenceGraph().numVertices();
        int e = nav.connections(nav.referenceGraph());
        int vs = largestMesh.graph().numVertices();
        int es = largestMesh.edges().size();
        int k = largestMesh.oddVertices().size();
        double entranceWork = (v + e) * log2(v);
        double insideWork = Math.max(k, 1) * (vs + es) * log2(vs);

        System.out.println(String.format(Locale.ROOT,
                "| %s | %d | %d | %s | %d | %d | %d | %d | %d | %.2f | %.1f | %.1f | %.1f | %.1f | %.1f | %.1f |",
                dataset, v, e, spaceId, vs, es, k, route.tour().size(), route.repeatedSteps(), route.totalLengthM(),
                entranceMs, planMs - entranceMs, planMs, allocatedMb(nav, spaceId, station.id()),
                entranceMs * 1e6 / entranceWork, (planMs - entranceMs) * 1e6 / insideWork));
    }

    /** Returns the logarithm in base 2. Complexity: O(1). */
    private static double log2(double x) {
        return Math.log(x) / Math.log(2);
    }

    /** Plans every space with segments once and prints the totals. Complexity: O(S x plan). */
    private static void printAllSpaces(String dataset, NavigationGraph nav) {
        String station = nav.robotStations().get(0).id();
        List<String> spaces = new ArrayList<>();
        for (NavSpace space : nav.spaces()) {
            if (!SpaceMesh.of(nav.internalMapOf(space.id())).edges().isEmpty()) {
                spaces.add(space.id());
            }
        }
        planAll(nav, spaces, station);
        int routes = 0;
        long slowest = 0;
        long total = 0;
        for (String space : spaces) {
            long start = System.nanoTime();
            if (planOrNull(nav, space, station) != null) {
                routes++;
            }
            long time = System.nanoTime() - start;
            total += time;
            slowest = Math.max(slowest, time);
        }
        System.out.println(String.format(Locale.ROOT, "| %s | %d | %d | %d | %.2f | %.1f | %.1f |", dataset,
                spaces.size(), routes, spaces.size() - routes, total / 1e9, total / 1e6 / spaces.size(),
                slowest / 1e6));
    }

    /** Plans every space once (warm-up). Complexity: O(S x plan). */
    private static void planAll(NavigationGraph nav, List<String> spaces, String station) {
        for (String space : spaces) {
            planOrNull(nav, space, station);
        }
    }

    /** Returns the route, or null when the space has none. Complexity: see {@link CleaningRoutePlanner#plan}. */
    private static CleaningRoute planOrNull(NavigationGraph nav, String space, String station) {
        try {
            return CleaningRoutePlanner.plan(nav, space, station);
        } catch (NoCleaningRouteException e) {
            return null;
        }
    }

    /** Measures the memory allocated while one route is planned, in MB. Complexity: see the plan. */
    private static double allocatedMb(NavigationGraph nav, String space, String station) {
        com.sun.management.ThreadMXBean threads =
                (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = threads.getThreadAllocatedBytes(id);
        CleaningRoutePlanner.plan(nav, space, station);
        return (threads.getThreadAllocatedBytes(id) - before) / (1024.0 * 1024.0);
    }
}
