package com.example.navigation.route;

import com.example.navigation.NavLocation;
import com.example.navigation.NavSpace;
import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;
import com.example.navigation.reduced.NavigationReducer;
import com.example.navigation.reduced.ReducedNavigationGraph;

import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Empirical study of USEI13 (#376, §7.2.3.1): the value of K and the time and memory of the routes on the Small,
 * Medium and Large datasets.
 *
 * <p>It is not a JUnit test (it is not run by {@code mvn test}); it prints one Markdown table per dataset. Run it
 * from {@code JavaApp} after {@code mvn -q test-compile} (on Windows use {@code ;} instead of {@code :}):</p>
 * <pre>
 * java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.route.DeliveryRouteStudy data/esinf 10
 * </pre>
 *
 * <p>For each number of stores m = 1, 2, …, it plans the route of {@code sets} different sub-orders (AC3): m
 * different stores drawn at random among the stores with a main entrance, a random robot station and a random
 * delivery spot (fixed seed, so the same sets every run). Every route uses the exact method (Held-Karp). The time
 * of each route is measured with {@code System.nanoTime} around {@link DeliveryRoutePlanner#plan}, so it includes
 * the matrix of the stops, the order and the route on the detailed graph. The same sets are then planned with the
 * heuristic, to compare its length with the optimum.</p>
 *
 * <p>K (AC4) is the largest m for which <b>every</b> set gives the shortest route in at most 30 seconds. The study
 * stops at the first m where a set takes longer or runs out of memory.</p>
 */
public final class DeliveryRouteStudy {

    private static final String[] DATASETS = {"small", "medium", "large"};
    private static final double LIMIT_SECONDS = 30.0;
    private static final long SEED = 376;

    private DeliveryRouteStudy() {
    }

    /**
     * Runs the study.
     *
     * @param args the folder of the datasets (default {@code data/esinf}), the number of store sets for each number
     *             of stores (default 10) and, optionally, the datasets to study (default all three)
     * @throws Exception if a dataset cannot be read
     */
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args.length > 0 ? args[0] : "data/esinf");
        int sets = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        String[] datasets = args.length > 2 ? java.util.Arrays.copyOfRange(args, 2, args.length) : DATASETS;

        System.out.println("Java " + System.getProperty("java.version") + ", " + System.getProperty("os.name") + ", "
                + Runtime.getRuntime().availableProcessors() + " processors, max heap "
                + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB, " + sets + " store sets per size");

        for (String dataset : datasets) {
            study(root, dataset, sets);
        }
    }

    /** Studies one dataset and prints its table and its K. */
    private static void study(Path root, String dataset, int sets) throws Exception {
        NavigationGraph nav = NavigationGraph.from(NavigationReader.read(root.resolve(dataset)));
        ReducedNavigationGraph reduced = NavigationReducer.reduce(nav);
        List<String> stores = new ArrayList<>();
        for (NavSpace space : nav.spaces()) {
            if (DeliveryRoutePlanner.STORE.equals(space.type()) && nav.mainEntranceOf(space.id()).isPresent()) {
                stores.add(space.id());
            }
        }
        List<NavLocation> stations = nav.robotStations();
        List<NavLocation> spots = nav.deliverySpots();
        DeliveryRoutePlanner exact = new DeliveryRoutePlanner(nav, reduced, StoreOrderSolver.MAX_EXACT_STORES);
        DeliveryRoutePlanner heuristic = new DeliveryRoutePlanner(nav, reduced, 0);

        // warm-up: let the JIT compile the code before the measures
        Random warmUp = new Random(1);
        for (int i = 0; i < 20; i++) {
            exact.plan(stations.get(0).id(), draw(warmUp, stores, 8), spots.get(0).id());
        }

        System.out.printf(Locale.ROOT, "%n### %s: %d stores with a main entrance, %d robot stations, %d delivery spots%n%n",
                dataset, stores.size(), stations.size(), spots.size());
        System.out.println("| Stores (m) | Sets | Min (s) | Average (s) | Max (s) | Held-Karp table (MB) "
                + "| Allocated, max (MB) | Heuristic: average excess | Heuristic: max excess | Heuristic: max (s) "
                + "| All optimal in ≤ 30 s |");
        System.out.println("|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|:---:|");

        Random random = new Random(SEED);
        int k = 0;
        for (int m = 1; m <= Math.min(stores.size(), StoreOrderSolver.MAX_EXACT_STORES); m++) {
            double min = Double.MAX_VALUE;
            double max = 0;
            double sum = 0;
            double maxAllocatedMb = 0;
            double excessSum = 0;
            double excessMax = 0;
            double heuristicMax = 0;
            int done = 0;
            String failure = null;
            for (int s = 0; s < sets && failure == null; s++) {
                List<String> subOrder = draw(random, stores, m);
                String station = stations.get(random.nextInt(stations.size())).id();
                String spot = spots.get(random.nextInt(spots.size())).id();
                try {
                    long allocated = allocatedBytes();
                    long start = System.nanoTime();
                    DeliveryRoute optimal = exact.plan(station, subOrder, spot).route();
                    double seconds = (System.nanoTime() - start) / 1e9;
                    maxAllocatedMb = Math.max(maxAllocatedMb, (allocatedBytes() - allocated) / (1024.0 * 1024.0));
                    min = Math.min(min, seconds);
                    max = Math.max(max, seconds);
                    sum += seconds;
                    done++;
                    if (!optimal.optimal()) {
                        failure = "not optimal";
                    } else if (seconds > LIMIT_SECONDS) {
                        failure = String.format(Locale.ROOT, "set %d took %.1f s", s + 1, seconds);
                    }

                    long hStart = System.nanoTime();
                    DeliveryRoute approximate = heuristic.plan(station, subOrder, spot).route();
                    heuristicMax = Math.max(heuristicMax, (System.nanoTime() - hStart) / 1e9);
                    double excess = 100.0 * (approximate.distanceM() - optimal.distanceM()) / optimal.distanceM();
                    excessSum += excess;
                    excessMax = Math.max(excessMax, excess);
                } catch (OutOfMemoryError e) {
                    failure = "out of memory (set " + (s + 1) + ")";
                }
                System.err.printf(Locale.ROOT, "%s m=%d set %d%n", dataset, m, s + 1);
            }
            double tableMb = (double) (1L << m) * m * Double.BYTES / (1024 * 1024);
            if (done == 0) {
                System.out.printf(Locale.ROOT, "| %d | — | — | — | — | %.0f | — | — | — | — | no: %s |%n",
                        m, tableMb, failure);
                break;
            }
            System.out.printf(Locale.ROOT, "| %d | %d | %.3f | %.3f | %.3f | %.1f | %.0f | %.2f %% | %.2f %% | %.3f | %s |%n",
                    m, done, min, sum / done, max, tableMb, maxAllocatedMb, excessSum / done, excessMax,
                    heuristicMax, failure == null ? "yes" : "no: " + failure);
            if (failure != null) {
                break;
            }
            k = m;
        }
        System.out.printf(Locale.ROOT, "%nK (%s) = %d%n", dataset, k);
    }

    /** m different stores at random. */
    private static List<String> draw(Random random, List<String> stores, int m) {
        List<String> copy = new ArrayList<>(stores);
        Collections.shuffle(copy, random);
        return copy.subList(0, m);
    }

    /** Bytes allocated so far by this thread (HotSpot). */
    private static long allocatedBytes() {
        return ((com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean())
                .getThreadAllocatedBytes(Thread.currentThread().getId());
    }
}
