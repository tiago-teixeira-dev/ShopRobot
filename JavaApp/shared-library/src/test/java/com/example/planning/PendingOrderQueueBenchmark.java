package com.example.planning;

import com.example.domain.Order;
import com.example.domain.SystemData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Empirical study for USEI03: measures how the operations of {@link PendingOrderQueue} grow with the
 * number of pending orders (O).
 * <p>
 * It never runs in a normal build: the class name does not match the Surefire test pattern
 * ({@code *Test}) and the test only runs with {@code -Dbenchmark=true}. Run it from {@code JavaApp}:
 * {@code mvn -pl shared-library -am -Dtest=PendingOrderQueueBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test}
 * </p>
 * <p>
 * Method: synthetic orders made with a fixed seed (42), {@value #WARMUP_RUNS} warm-up runs (so the
 * JIT compiles the code first), then {@value #MEASURED_RUNS} measured runs; the median of each
 * operation is reported. Only the measured operations are inside the timed sections; data
 * generation, shuffling, {@code System.gc()} before each run and printing are outside.
 * </p>
 */
class PendingOrderQueueBenchmark {

    private static final long SEED = 42L;
    private static final int WARMUP_RUNS = 5;
    private static final int MEASURED_RUNS = 9;

    /** Number of orders of each case: small, medium (10,000) and large (100,000 and 1,000,000). */
    private static final int[] SIZES = {1_000, 10_000, 100_000, 1_000_000};

    /** Deadlines are spread over 14 days in 15-minute slots, like the real data (5 to 18 October). */
    private static final LocalDateTime FIRST_DEADLINE = LocalDateTime.of(2026, 10, 5, 8, 0);
    private static final int SLOTS = 14 * 24 * 4;

    private static final int PEEK_CALLS = 100_000;
    private static final int WINDOW_QUERIES = 1_000;
    private static final int CUSTOMER_QUERIES = 10_000;
    private static final int SCAN_QUERIES = 20;

    /** The real data is small, so each measured run repeats every operation this many times. */
    private static final int REAL_DATA_REPETITIONS = 100;

    /** Sum of the results, printed at the end so the JIT cannot skip the calls. */
    private static long sink;

    /**
     * Runs the synthetic series and the real data in {@code JavaApp/data}, and prints Markdown tables.
     */
    @Test
    @EnabledIfSystemProperty(named = "benchmark", matches = "true")
    void runEmpiricalStudy() {
        printEnvironment();
        Random random = new Random(SEED);

        System.out.println("Series - O varies (customers = O / 2, deadlines over 14 days)");
        System.out.println();
        System.out.println("| O | Build: per add (us) | peekNext (ns) | dueWithin 1 h: k | dueWithin 1 h (us) | "
                + "Linear scan, same window (us) | byCustomer (ns) | removeProcessed (us) |");
        System.out.println("|---:|---:|---:|---:|---:|---:|---:|---:|");
        for (int size : SIZES) {
            List<Order> orders = syntheticOrders(random, size);
            printRow(size, measure(orders, random, 1));
        }

        System.out.println();
        System.out.println("Real data - JavaApp/data (each run repeats every operation " + REAL_DATA_REPETITIONS + " times)");
        System.out.println();
        SystemData real = RealDataFixture.load();
        List<Order> realOrders = new ArrayList<>(real.getOrders().values());
        System.out.println("| O | Build: per add (us) | peekNext (ns) | dueWithin 1 h: k | dueWithin 1 h (us) | "
                + "Linear scan, same window (us) | byCustomer (ns) | removeProcessed (us) |");
        System.out.println("|---:|---:|---:|---:|---:|---:|---:|---:|");
        printRow(realOrders.size(), measure(realOrders, new Random(SEED), REAL_DATA_REPETITIONS));

        System.out.println();
        System.out.println("(sink " + sink + ")");
    }

    /** Medians, in nanoseconds per operation, plus the average k of the window queries. */
    private record Result(double addNs, double peekNs, double averageK, double windowNs,
                          double scanNs, double customerNs, double removeNs) {
    }

    private static Result measure(List<Order> orders, Random random, int repetitions) {
        int size = orders.size();
        LocalDateTime[] windowStarts = new LocalDateTime[WINDOW_QUERIES];
        for (int i = 0; i < WINDOW_QUERIES; i++) {
            windowStarts[i] = FIRST_DEADLINE.plusMinutes(15L * random.nextInt(SLOTS));
        }
        String[] customers = new String[CUSTOMER_QUERIES];
        for (int i = 0; i < CUSTOMER_QUERIES; i++) {
            customers[i] = orders.get(random.nextInt(size)).getCustomerId();
        }
        List<String> removalOrder = new ArrayList<>();
        for (Order order : orders) {
            removalOrder.add(order.getOrderId());
        }
        Collections.shuffle(removalOrder, random);
        Duration oneHour = Duration.ofHours(1);

        int runs = WARMUP_RUNS + MEASURED_RUNS;
        double[] add = new double[MEASURED_RUNS];
        double[] peek = new double[MEASURED_RUNS];
        double[] window = new double[MEASURED_RUNS];
        double[] scan = new double[MEASURED_RUNS];
        double[] customer = new double[MEASURED_RUNS];
        double[] remove = new double[MEASURED_RUNS];
        long totalK = 0;

        for (int run = 0; run < runs; run++) {
            boolean measured = run >= WARMUP_RUNS;
            int slot = run - WARMUP_RUNS;
            PendingOrderQueue pending = null;
            System.gc(); // outside the timed sections: garbage of the previous run is not collected while timing

            long start = System.nanoTime();
            for (int r = 0; r < repetitions; r++) {
                pending = new PendingOrderQueue();
                pending.addAll(orders);
            }
            long addTime = System.nanoTime() - start;

            start = System.nanoTime();
            for (int r = 0; r < repetitions; r++) {
                for (int i = 0; i < PEEK_CALLS; i++) {
                    sink += pending.peekNext().orElseThrow().getDeliveryTime().getMinute();
                }
            }
            long peekTime = System.nanoTime() - start;

            long k = 0;
            start = System.nanoTime();
            for (int r = 0; r < repetitions; r++) {
                for (LocalDateTime from : windowStarts) {
                    k += pending.dueWithin(from, oneHour).size();
                }
            }
            long windowTime = System.nanoTime() - start;

            start = System.nanoTime();
            for (int r = 0; r < repetitions; r++) {
                for (int i = 0; i < SCAN_QUERIES; i++) {
                    LocalDateTime from = windowStarts[i];
                    LocalDateTime to = from.plus(oneHour);
                    sink += pending.filter(o -> !o.getDeliveryTime().isBefore(from)
                            && !o.getDeliveryTime().isAfter(to)).size();
                }
            }
            long scanTime = System.nanoTime() - start;

            start = System.nanoTime();
            for (int r = 0; r < repetitions; r++) {
                for (String customerId : customers) {
                    sink += pending.byCustomer(customerId).size();
                }
            }
            long customerTime = System.nanoTime() - start;

            // Removal empties the queue, so each repetition removes from a new copy (built outside the timer).
            long removeTime = 0;
            for (int r = 0; r < repetitions; r++) {
                PendingOrderQueue copy = r == 0 ? pending : new PendingOrderQueue();
                if (r > 0) {
                    copy.addAll(orders);
                }
                start = System.nanoTime();
                for (String orderId : removalOrder) {
                    if (copy.removeProcessed(orderId)) {
                        sink++;
                    }
                }
                removeTime += System.nanoTime() - start;
            }

            if (measured) {
                add[slot] = (double) addTime / ((long) repetitions * size);
                peek[slot] = (double) peekTime / ((long) repetitions * PEEK_CALLS);
                window[slot] = (double) windowTime / ((long) repetitions * WINDOW_QUERIES);
                scan[slot] = (double) scanTime / ((long) repetitions * SCAN_QUERIES);
                customer[slot] = (double) customerTime / ((long) repetitions * CUSTOMER_QUERIES);
                remove[slot] = (double) removeTime / ((long) repetitions * size);
                totalK += k;
            }
        }
        double averageK = (double) totalK / ((long) MEASURED_RUNS * repetitions * WINDOW_QUERIES);
        return new Result(median(add), median(peek), averageK, median(window), median(scan),
                median(customer), median(remove));
    }

    private static void printRow(int size, Result result) {
        System.out.println(String.format(Locale.ROOT, "| %d | %.3f | %.1f | %.1f | %.3f | %.3f | %.1f | %.3f |",
                size, result.addNs() / 1_000, result.peekNs(), result.averageK(), result.windowNs() / 1_000,
                result.scanNs() / 1_000, result.customerNs(), result.removeNs() / 1_000));
    }

    /**
     * Synthetic orders: ids {@code O0000001...}, customers {@code C...} (O / 2 customers), deadlines
     * in random 15-minute slots over 14 days, so many orders share a deadline (tie-break used).
     */
    private static List<Order> syntheticOrders(Random random, int size) {
        int customers = Math.max(1, size / 2);
        List<Order> orders = new ArrayList<>(size);
        for (int i = 1; i <= size; i++) {
            String id = String.format(Locale.ROOT, "O%07d", i);
            String customerId = String.format(Locale.ROOT, "C%07d", 1 + random.nextInt(customers));
            LocalDateTime deadline = FIRST_DEADLINE.plusMinutes(15L * random.nextInt(SLOTS));
            orders.add(new Order(id, customerId, deadline));
        }
        Collections.shuffle(orders, random);
        return orders;
    }

    private static double median(double[] values) {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }

    private static void printEnvironment() {
        Runtime runtime = Runtime.getRuntime();
        System.out.println(String.format(Locale.ROOT, "Java %s (%s), %s %s, %d logical CPUs, max heap %d MiB",
                System.getProperty("java.version"), System.getProperty("java.vm.name"),
                System.getProperty("os.name"), System.getProperty("os.version"),
                runtime.availableProcessors(), runtime.maxMemory() / (1024 * 1024)));
        System.out.println();
    }
}
