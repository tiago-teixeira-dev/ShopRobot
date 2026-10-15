package com.example.planning;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.Robot;
import com.example.domain.Station;
import com.example.domain.SystemData;
import com.example.importer.CsvImporter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Empirical study for USEI04: measures how long {@link SingleRobotAssigner#isFeasible(Order)} takes
 * when the number of robots (R) and the number of items per order (Io) grow.
 * <p>
 * It never runs in a normal build: the class name does not match the Surefire test pattern
 * ({@code *Test}) and the test only runs with {@code -Dbenchmark=true}. Run it from {@code JavaApp}:
 * {@code mvn -pl shared-library -am -Dtest=SingleRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test}
 * </p>
 * <p>
 * Method: synthetic data made with a fixed seed (42), {@value #WARMUP_RUNS} warm-up runs (so the JIT
 * compiles the code first), then {@value #MEASURED_RUNS} measured runs; the median run time is
 * reported. Only the feasibility checks are inside the timed section.
 * </p>
 */
class SingleRobotAssignerBenchmark {

    private static final long SEED = 42L;
    private static final int WARMUP_RUNS = 10;
    private static final int MEASURED_RUNS = 9;

    /** Series A: the number of robots grows, each order has 10 items. */
    private static final int[] SERIES_A_ROBOTS = {100, 500, 1_000, 5_000, 10_000, 50_000};
    private static final int SERIES_A_ITEMS = 10;
    private static final int SERIES_A_ORDERS = 1_000;

    /** Series B: the number of items per order grows, there are always 1,000 robots. */
    private static final int[] SERIES_B_ITEMS = {5, 10, 50, 100, 500, 1_000, 5_000, 20_000};
    private static final int SERIES_B_ROBOTS = 1_000;
    private static final int SERIES_B_ORDERS = 3_000;
    /** Item lines allowed per Series B case, so the biggest orders still fit in memory (fewer orders). */
    private static final int SERIES_B_MAX_ITEM_LINES = 1_500_000;

    /** The real data is small, so each measured run checks every order this many times. */
    private static final int REAL_DATA_REPETITIONS = 100;

    /** Sum of every feasibility answer, printed at the end so the JIT cannot skip the calls. */
    private static long feasibleSink;

    /**
     * Runs Series A, Series B and the real data in {@code JavaApp/data}, and prints Markdown tables.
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
            Dataset dataset = syntheticDataset(random, robots, SERIES_A_ORDERS, SERIES_A_ITEMS);
            previous = printSeriesRow(robots, SERIES_A_ITEMS, dataset, measure(dataset, 1), previous);
        }

        System.out.println();
        System.out.println("Series B - Io varies (R = " + SERIES_B_ROBOTS + ")");
        printSeriesHeader();
        previous = 0;
        for (int items : SERIES_B_ITEMS) {
            int orders = Math.min(SERIES_B_ORDERS, SERIES_B_MAX_ITEM_LINES / items);
            Dataset dataset = syntheticDataset(random, SERIES_B_ROBOTS, orders, items);
            previous = printSeriesRow(SERIES_B_ROBOTS, items, dataset, measure(dataset, 1), previous);
        }

        System.out.println();
        runRealData();
        System.out.println();
        System.out.println("Feasibility answers consumed: " + feasibleSink);
    }

    /** One case to measure: the robots and stations, plus the orders to check. */
    private record Dataset(SystemData data, List<Order> orders) { }

    /** Median time of one run (all orders checked) and how many orders were feasible. */
    private record Measurement(long medianNanos, long feasibleOrders) { }

    /**
     * Times one case: warm-up runs first, then measured runs; returns the median of the measured runs.
     * Each run checks every order {@code repetitions} times.
     */
    private static Measurement measure(Dataset dataset, int repetitions) {
        SingleRobotAssigner assigner = new SingleRobotAssigner(dataset.data());
        Map<Robot, String> statuses = new HashMap<>();
        for (Robot robot : dataset.data().getRobots().values()) {
            statuses.put(robot, robot.getStatus());
        }

        long[] runTimes = new long[MEASURED_RUNS];
        long feasible = 0;
        for (int run = 0; run < WARMUP_RUNS + MEASURED_RUNS; run++) {
            // Outside the timed section. isFeasible is read-only (D8), so this is only a safeguard
            // that every run starts from the same robot statuses.
            for (Map.Entry<Robot, String> entry : statuses.entrySet()) {
                entry.getKey().setStatus(entry.getValue());
            }

            long start = System.nanoTime();
            feasible = 0;
            for (int repetition = 0; repetition < repetitions; repetition++) {
                for (Order order : dataset.orders()) {
                    if (assigner.isFeasible(order)) {
                        feasible++;
                    }
                }
            }
            long elapsed = System.nanoTime() - start;

            feasibleSink += feasible;
            if (run >= WARMUP_RUNS) {
                runTimes[run - WARMUP_RUNS] = elapsed;
            }
        }
        Arrays.sort(runTimes);
        return new Measurement(runTimes[MEASURED_RUNS / 2], feasible / repetitions);
    }

    /**
     * Builds synthetic data with the given sizes. All robots are in one station. Robots: 3 in 6 are
     * READY, the others BUSY, CHARGING or MAINTENANCE; about 35% have cooling; battery 5 to 100%.
     * Orders: 20% mix cooling and non-cooling items, 20% are too large for any robot, 20% have very
     * small items and 40% have small items.
     */
    private static Dataset syntheticDataset(Random random, int robotCount, int orderCount, int itemCount) {
        SystemData data = new SystemData();
        data.getStations().put("S0001", new Station("S0001", "Synthetic station", robotCount + 1, 0, 0));
        double[] maxWeights = {15, 25, 40, 60, 80, 120};
        double[] maxVolumes = {60, 100, 160, 240, 400, 600};
        String[] statuses = {Robot.READY, Robot.READY, Robot.READY, Robot.BUSY, Robot.CHARGING, Robot.MAINTENANCE};
        for (int index = 0; index < robotCount; index++) {
            String id = String.format("R%06d", index);
            data.getRobots().put(id, new Robot(id,
                    maxWeights[random.nextInt(maxWeights.length)],
                    maxVolumes[random.nextInt(maxVolumes.length)],
                    random.nextInt(100) < 35,
                    5 + random.nextInt(96),
                    statuses[random.nextInt(statuses.length)],
                    "S0001"));
        }

        List<Order> orders = new ArrayList<>(orderCount);
        LocalDateTime deadline = LocalDateTime.of(2026, 10, 15, 12, 0);
        for (int index = 0; index < orderCount; index++) {
            Order order = new Order(String.format("O%07d", index), "C0001", deadline);
            int kind = random.nextInt(100);
            boolean mixed = kind < 20;
            boolean tooLarge = kind >= 20 && kind < 40;
            boolean verySmall = kind >= 40 && kind < 60;
            for (int itemIndex = 0; itemIndex < itemCount; itemIndex++) {
                // Mixed orders: item 0 needs cooling, item 1 does not, the others are random.
                boolean cooling = mixed && (itemIndex == 0 || (itemIndex > 1 && random.nextBoolean()));
                double weight;
                double volume;
                if (tooLarge) {
                    weight = 25.0;
                    volume = 80.0;
                } else if (verySmall) {
                    weight = 0.01;
                    volume = 0.02;
                } else {
                    weight = 0.05 + random.nextDouble() * 0.05;
                    volume = 0.05 + random.nextDouble() * 0.15;
                }
                order.addItem(new OrderItem("Synthetic item", "Synthetic shop", weight, volume, cooling));
            }
            orders.add(order);
        }
        return new Dataset(data, orders);
    }

    /** Measures the real data imported from {@code JavaApp/data} with the USEI01 importer. */
    private static void runRealData() {
        Path folder = Path.of("..", "data"); // Maven runs the tests from JavaApp/shared-library
        if (!Files.isRegularFile(folder.resolve("robots.csv"))) {
            throw new IllegalStateException("Data files not found in " + folder.toAbsolutePath().normalize());
        }
        SystemData data = new SystemData();
        CsvImporter.loadStations(folder.resolve("stations.csv").toString(), data);
        CsvImporter.loadRobots(folder.resolve("robots.csv").toString(), data);
        CsvImporter.loadOrders(folder.resolve("orders.csv").toString(), data);
        List<Order> orders = new ArrayList<>(data.getOrders().values());
        int itemLines = 0;
        for (Order order : orders) {
            itemLines += order.getItems().size();
        }

        Measurement measurement = measure(new Dataset(data, orders), REAL_DATA_REPETITIONS);
        int checksPerRun = orders.size() * REAL_DATA_REPETITIONS;
        System.out.println("Real data - JavaApp/data (each run checks every order " + REAL_DATA_REPETITIONS + " times)");
        System.out.println("| R | O | I (item lines) | Feasible | Checks per run | Median run (ms) | Time per check (us) |");
        System.out.println("|---:|---:|---:|---:|---:|---:|---:|");
        System.out.printf(Locale.ROOT, "| %d | %d | %d | %d/%d | %d | %.3f | %.3f |%n",
                data.getRobots().size(), orders.size(), itemLines, measurement.feasibleOrders(), orders.size(),
                checksPerRun, measurement.medianNanos() / 1_000_000.0,
                measurement.medianNanos() / 1_000.0 / checksPerRun);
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
        System.out.println("| R | Io | O | Feasible | Median run (ms) | Time per check (us) | Time ratio vs previous row |");
        System.out.println("|---:|---:|---:|---:|---:|---:|---:|");
    }

    /** Prints one row and returns its time per check (us), to compute the next row's ratio. */
    private static double printSeriesRow(int robots, int items, Dataset dataset, Measurement measurement,
                                         double previousMicros) {
        int orders = dataset.orders().size();
        double microsPerCheck = measurement.medianNanos() / 1_000.0 / orders;
        String ratio = previousMicros == 0 ? "-" : String.format(Locale.ROOT, "%.2f", microsPerCheck / previousMicros);
        System.out.printf(Locale.ROOT, "| %d | %d | %d | %d/%d | %.3f | %.3f | %s |%n",
                robots, items, orders, measurement.feasibleOrders(), orders,
                measurement.medianNanos() / 1_000_000.0, microsPerCheck, ratio);
        return microsPerCheck;
    }
}
