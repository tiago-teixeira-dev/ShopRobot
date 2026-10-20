package com.example.planning;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.Robot;
import com.example.domain.Station;
import com.example.domain.SubOrder;
import com.example.domain.SystemData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Empirical study for USEI05: measures {@link OrderSplitter#split(Order)} and
 * {@link MultiRobotAssigner#assign(Order)} when the number of robots (R), the number of items per
 * order (Io) and the number of sub-orders per order (K) grow.
 * <p>
 * It never runs in a normal build: the class name does not match the Surefire test pattern
 * ({@code *Test}) and the test only runs with {@code -Dbenchmark=true}. Run it from {@code JavaApp}:
 * {@code mvn -pl shared-library -am -Dtest=MultiRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test}
 * </p>
 * <p>
 * Method: synthetic data made with a fixed seed (42), {@value #WARMUP_RUNS} warm-up runs (so the JIT
 * compiles the code first), then {@value #MEASURED_RUNS} measured runs; the median run time is
 * reported. Each order is assigned on the same robots: after each {@code assign} call, the robots it
 * made BUSY are set back to READY outside the timed section.
 * </p>
 */
class MultiRobotAssignerBenchmark {

    private static final long SEED = 42L;
    private static final int WARMUP_RUNS = 10;
    private static final int MEASURED_RUNS = 9;

    /** Robot sizes as in the real data: weight and volume grow together. */
    private static final double[][] ROBOT_SIZES = {{25, 80}, {40, 140}, {60, 220}, {80, 320}};
    /** Share of the items that need cooling, in Series A and B. */
    private static final int COOLING_ITEMS_PCT = 30;

    /** Series A: R grows, Io = 20, about 3 to 4 sub-orders per order. */
    private static final int[] SERIES_A_ROBOTS = {100, 500, 1_000, 5_000, 10_000, 50_000};
    private static final int SERIES_A_ITEMS = 20;
    private static final int SERIES_A_ORDERS = 1_000;
    /** Robots visited per Series A case (R x O), so the largest cases do not take minutes (fewer orders). */
    private static final int SERIES_A_MAX_ROBOT_VISITS = 5_000_000;

    /** Series B: Io grows, R = 1,000, the total size of each order is fixed (K about constant). */
    private static final int[] SERIES_B_ITEMS = {5, 10, 50, 100, 500, 1_000, 5_000, 20_000};
    private static final int SERIES_B_ROBOTS = 1_000;
    private static final int SERIES_B_ORDERS = 1_000;
    private static final double SERIES_B_ORDER_WEIGHT = 240.0;
    /** Item lines allowed per Series B case, so the biggest orders still fit in memory (fewer orders). */
    private static final int SERIES_B_MAX_ITEM_LINES = 1_500_000;

    /** Series C: K grows (bigger items), Io = 1,000, R = 1,000, no cooling items. */
    private static final int[] SERIES_C_TARGET_SUB_ORDERS = {1, 5, 10, 50, 100, 250, 500};
    private static final int SERIES_C_ITEMS = 1_000;
    private static final int SERIES_C_ROBOTS = 1_000;
    private static final int SERIES_C_ORDERS = 100;

    /** The real data is small, so each measured run goes through every order this many times. */
    private static final int REAL_DATA_REPETITIONS = 100;

    /** Sum of the results, printed at the end so the JIT cannot skip the calls. */
    private static long sink;

    /**
     * Runs Series A, B and C and the real data in {@code JavaApp/data}, and prints Markdown tables.
     *
     * @throws IllegalStateException if the real data files are not found
     */
    @Test
    @EnabledIfSystemProperty(named = "benchmark", matches = "true")
    void runEmpiricalStudy() {
        printEnvironment();
        Random random = new Random(SEED);

        System.out.println("Series A - R varies (Io = " + SERIES_A_ITEMS + ")");
        printSeriesHeader();
        double previous = 0;
        for (int robots : SERIES_A_ROBOTS) {
            int orders = Math.min(SERIES_A_ORDERS, SERIES_A_MAX_ROBOT_VISITS / robots);
            SystemData data = syntheticRobots(random, robots);
            List<Order> list = new ArrayList<>(orders);
            for (int index = 0; index < orders; index++) {
                list.add(syntheticOrder(random, index, SERIES_A_ITEMS, 3.0, 13.0, COOLING_ITEMS_PCT));
            }
            previous = printSeriesRow(robots, SERIES_A_ITEMS, list, measure(data, list, 1), previous);
        }

        System.out.println();
        System.out.println("Series B - Io varies (R = " + SERIES_B_ROBOTS + ", total weight per order about "
                + SERIES_B_ORDER_WEIGHT + " kg)");
        printSeriesHeader();
        previous = 0;
        SystemData seriesBRobots = syntheticRobots(random, SERIES_B_ROBOTS);
        for (int items : SERIES_B_ITEMS) {
            int orders = Math.min(SERIES_B_ORDERS, SERIES_B_MAX_ITEM_LINES / items);
            double mean = SERIES_B_ORDER_WEIGHT / items;
            List<Order> list = new ArrayList<>(orders);
            for (int index = 0; index < orders; index++) {
                list.add(syntheticOrder(random, index, items, mean * 0.5, mean * 1.5, COOLING_ITEMS_PCT));
            }
            previous = printSeriesRow(SERIES_B_ROBOTS, items, list, measure(seriesBRobots, list, 1), previous);
        }

        System.out.println();
        System.out.println("Series C - K varies (Io = " + SERIES_C_ITEMS + ", R = " + SERIES_C_ROBOTS
                + ", no cooling items)");
        printSeriesHeader();
        previous = 0;
        SystemData seriesCRobots = syntheticRobots(random, SERIES_C_ROBOTS);
        for (int target : SERIES_C_TARGET_SUB_ORDERS) {
            // About 'target' loads of 72 kg (90% of the largest robot) spread over the items.
            double mean = target * 72.0 / SERIES_C_ITEMS;
            List<Order> list = new ArrayList<>(SERIES_C_ORDERS);
            for (int index = 0; index < SERIES_C_ORDERS; index++) {
                list.add(syntheticOrder(random, index, SERIES_C_ITEMS, mean * 0.5, mean * 1.5, 0));
            }
            previous = printSeriesRow(SERIES_C_ROBOTS, SERIES_C_ITEMS, list, measure(seriesCRobots, list, 1), previous);
        }

        System.out.println();
        runRealData();
        System.out.println();
        System.out.println("Results consumed: " + sink);
    }

    /** Median times of one run (every order once, or {@code repetitions} times) and the counts of the last run. */
    private record Measurement(long splitMedianNanos, long assignMedianNanos, long subOrders,
                               int splittable, int assigned, int maxSubOrders, Map<Integer, Integer> distribution) { }

    /**
     * Times {@code split} (whole loop, it is read-only) and {@code assign} (each call, because the robots
     * it made BUSY are set back to READY after it, outside the timed section).
     */
    private static Measurement measure(SystemData data, List<Order> orders, int repetitions) {
        OrderSplitter splitter = new OrderSplitter(data);
        MultiRobotAssigner assigner = new MultiRobotAssigner(data);
        long[] splitTimes = new long[MEASURED_RUNS];
        long[] assignTimes = new long[MEASURED_RUNS];
        long subOrders = 0;
        int splittable = 0;
        int assigned = 0;
        int maxSubOrders = 0;
        Map<Integer, Integer> distribution = new TreeMap<>();

        for (int run = 0; run < WARMUP_RUNS + MEASURED_RUNS; run++) {
            long start = System.nanoTime();
            for (int repetition = 0; repetition < repetitions; repetition++) {
                for (Order order : orders) {
                    sink += splitter.split(order).getSubOrders().size();
                }
            }
            long splitElapsed = System.nanoTime() - start;

            long assignElapsed = 0;
            subOrders = 0;
            splittable = 0;
            assigned = 0;
            maxSubOrders = 0;
            distribution.clear();
            for (int repetition = 0; repetition < repetitions; repetition++) {
                for (Order order : orders) {
                    long callStart = System.nanoTime();
                    MultiRobotPlan plan = assigner.assign(order);
                    assignElapsed += System.nanoTime() - callStart;

                    int count = plan.getSubOrders().size();
                    sink += count;
                    if (repetition == 0) {
                        subOrders += count;
                        maxSubOrders = Math.max(maxSubOrders, count);
                        if (plan.isSplittable()) {
                            splittable++;
                            distribution.merge(count, 1, Integer::sum);
                        }
                        if (plan.isAssigned()) {
                            assigned++;
                        }
                    }
                    if (plan.isAssigned()) {
                        for (SubOrder subOrder : plan.getSubOrders()) {
                            plan.getRobot(subOrder).setStatus(Robot.READY);
                        }
                    }
                }
            }

            if (run >= WARMUP_RUNS) {
                splitTimes[run - WARMUP_RUNS] = splitElapsed;
                assignTimes[run - WARMUP_RUNS] = assignElapsed;
            }
        }
        Arrays.sort(splitTimes);
        Arrays.sort(assignTimes);
        return new Measurement(splitTimes[MEASURED_RUNS / 2], assignTimes[MEASURED_RUNS / 2], subOrders,
                splittable, assigned, maxSubOrders, new TreeMap<>(distribution));
    }

    /**
     * Builds R robots in one station. Sizes as in the real data (25/80, 40/140, 60/220, 80/320);
     * 3 in 6 READY, the others BUSY, CHARGING or MAINTENANCE; about 35% with cooling; battery 5 to 100%.
     */
    private static SystemData syntheticRobots(Random random, int robotCount) {
        SystemData data = new SystemData();
        data.getStations().put("S0001", new Station("S0001", "Synthetic station", robotCount + 1, 0, 0));
        String[] statuses = {Robot.READY, Robot.READY, Robot.READY, Robot.BUSY, Robot.CHARGING, Robot.MAINTENANCE};
        for (int index = 0; index < robotCount; index++) {
            String id = String.format("R%06d", index);
            double[] size = ROBOT_SIZES[random.nextInt(ROBOT_SIZES.length)];
            data.getRobots().put(id, new Robot(id, size[0], size[1], random.nextInt(100) < 35,
                    5 + random.nextInt(96), statuses[random.nextInt(statuses.length)], "S0001"));
        }
        return data;
    }

    /**
     * Builds an order with {@code itemCount} items. Each weight is uniform in [minWeight, maxWeight] kg,
     * the volume is 2.5 to 4 liters per kg, and {@code coolingPct}% of the items need cooling.
     */
    private static Order syntheticOrder(Random random, int index, int itemCount, double minWeight,
                                        double maxWeight, int coolingPct) {
        Order order = new Order(String.format("O%07d", index), "C0001", LocalDateTime.of(2026, 10, 20, 12, 0));
        for (int itemIndex = 0; itemIndex < itemCount; itemIndex++) {
            double weight = minWeight + random.nextDouble() * (maxWeight - minWeight);
            double volume = weight * (2.5 + random.nextDouble() * 1.5);
            order.addItem(new OrderItem("Item" + itemIndex, "Synthetic shop", weight, volume,
                    random.nextInt(100) < coolingPct));
        }
        return order;
    }

    /** Measures the real data imported from {@code JavaApp/data} with the USEI01 importer. */
    private static void runRealData() {
        SystemData data = RealDataFixture.load();
        List<Order> orders = new ArrayList<>(data.getOrders().values());
        orders.sort((first, second) -> first.getOrderId().compareTo(second.getOrderId()));
        int itemLines = 0;
        for (Order order : orders) {
            itemLines += order.getItems().size();
        }

        Measurement measurement = measure(data, orders, REAL_DATA_REPETITIONS);
        int callsPerRun = orders.size() * REAL_DATA_REPETITIONS;
        System.out.println("Real data - JavaApp/data (each run goes through every order " + REAL_DATA_REPETITIONS + " times)");
        System.out.println("| R | O | I (item lines) | Splittable | Assigned | Max K | Calls per run | split (us/order) | assign (us/order) |");
        System.out.println("|---:|---:|---:|---:|---:|---:|---:|---:|---:|");
        System.out.printf(Locale.ROOT, "| %d | %d | %d | %d/%d | %d/%d | %d | %d | %.3f | %.3f |%n",
                data.getRobots().size(), orders.size(), itemLines, measurement.splittable(), orders.size(),
                measurement.assigned(), orders.size(), measurement.maxSubOrders(), callsPerRun,
                measurement.splitMedianNanos() / 1_000.0 / callsPerRun,
                measurement.assignMedianNanos() / 1_000.0 / callsPerRun);
        System.out.println("Sub-orders per splittable order (K: orders): " + measurement.distribution());
    }

    private static void printEnvironment() {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("JDK " + System.getProperty("java.version") + " (" + System.getProperty("java.vm.name") + ")");
        System.out.println(System.getProperty("os.name") + " " + System.getProperty("os.version") + ", "
                + runtime.availableProcessors() + " logical CPUs, max heap " + runtime.maxMemory() / (1024 * 1024) + " MiB");
        System.out.println("Seed " + SEED + ", " + WARMUP_RUNS + " warm-up runs, " + MEASURED_RUNS
                + " measured runs, median reported");
        System.out.println();
    }

    private static void printSeriesHeader() {
        System.out.println("| R | Io | O | Average K | Assigned | split (us/order) | assign (us/order) | assign ratio vs previous row |");
        System.out.println("|---:|---:|---:|---:|---:|---:|---:|---:|");
    }

    /** Prints one row and returns its assign time per order (us), to compute the next row's ratio. */
    private static double printSeriesRow(int robots, int items, List<Order> orders, Measurement measurement,
                                         double previousMicros) {
        int count = orders.size();
        double splitMicros = measurement.splitMedianNanos() / 1_000.0 / count;
        double assignMicros = measurement.assignMedianNanos() / 1_000.0 / count;
        String ratio = previousMicros == 0 ? "-" : String.format(Locale.ROOT, "%.2f", assignMicros / previousMicros);
        System.out.printf(Locale.ROOT, "| %d | %d | %d | %.2f | %d/%d | %.3f | %.3f | %s |%n",
                robots, items, count, (double) measurement.subOrders() / count, measurement.assigned(), count,
                splitMicros, assignMicros, ratio);
        return assignMicros;
    }
}
