package com.example.domain;

import java.util.Random;

/**
 * Empirical study of USEI02: measures getStationsStatus() and
 * getParkedRobots() for growing numbers of robots.
 */
public class StationServiceBenchmark {

    private static final int STATIONS = 6;

    /**
     * Builds a SystemData with the given number of robots spread over the stations.
     *
     * @param robots number of robots to create
     * @return the generated data
     */
    static SystemData generate(int robots) {
        SystemData data = new SystemData();
        for (int s = 1; s <= STATIONS; s++) {
            String id = "S" + s;
            data.getStations().put(id, new Station(id, "Station " + s, robots, 0, 0));
        }
        String[] statuses = {"READY", "BUSY", "CHARGING", "MAINTENANCE"};
        Random random = new Random(42);
        for (int r = 1; r <= robots; r++) {
            String id = "R" + r;
            String station = "S" + (1 + random.nextInt(STATIONS));
            String status = statuses[random.nextInt(statuses.length)];
            int battery = random.nextInt(101);
            data.getRobots().put(id, new Robot(id, 50, 200, false, battery, status, station));
        }
        return data;
    }

    /**
     * Runs the task several times and returns the average time in milliseconds.
     * The first runs are a warm-up and are not counted.
     *
     * @param task the code to measure
     * @return the average execution time, in ms
     */
    static double measure(Runnable task) {
        int warmUp = 5;
        int runs = 10;
        for (int i = 0; i < warmUp; i++) {
            task.run();
        }
        long total = 0;
        for (int i = 0; i < runs; i++) {
            long start = System.nanoTime();
            task.run();
            total += System.nanoTime() - start;
        }
        return total / (double) runs / 1_000_000;
    }

    public static void main(String[] args) {
        int[] sizes = {1_000, 10_000, 100_000, 1_000_000};
        System.out.println("Robots | getStationsStatus (ms) | getParkedRobots (ms)");
        for (int robots : sizes) {
            StationService service = new StationService(generate(robots));
            double status = measure(service::getStationsStatus);
            double parked = measure(() -> service.getParkedRobots("S1"));
            System.out.printf("%d | %.3f | %.3f%n", robots, status, parked);
        }
    }
}