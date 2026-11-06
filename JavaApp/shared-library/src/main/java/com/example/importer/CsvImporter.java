package com.example.importer;

import com.example.domain.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Utility class responsible for importing system data from CSV files.
 * Each import method validates the file extension. A bad line is reported with an
 * {@code [ERROR]} message and does not stop the import: a bad station or robot line is
 * skipped, and an order with a bad line is cancelled (none of its items are loaded).
 *
 * <p><strong>Import order requirement:</strong> {@link #loadStations} must be called
 * before {@link #loadRobots} so that station capacity can be validated during robot import.</p>
 */
public class CsvImporter {

    /**
     * Robot statuses that physically occupy a parking slot in a station.
     * BUSY robots are out on delivery and do not consume a slot.
     */
    private static final Set<String> PARKED_STATUSES = Set.of(
            Robot.READY, Robot.CHARGING, Robot.MAINTENANCE
    );

    /**
     * Validates that the given file path ends with the ".csv" extension.
     *
     * @param filePath The file path to validate.
     * @throws IllegalArgumentException if the file does not have a .csv extension.
     */
    private static void validateCsvExtension(String filePath) {
        if (filePath == null || !filePath.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("[ERROR] Invalid file extension. Only .csv files are accepted: " + filePath);
        }
    }

    /**
     * Loads robot data from a specified CSV file and stores it in the system memory.
     *
     * <p>Capacity rule: only robots with status READY, CHARGING or MAINTENANCE
     * (i.e. physically parked) count towards the station's {@code maxCapacity}.
     * BUSY robots are out on delivery and do not occupy a slot.
     * If adding a parked robot would exceed the station's capacity, that robot's line
     * is <strong>skipped</strong> and the other robots are still loaded.</p>
     *
     * <p>Stations must be loaded before calling this method so that capacity
     * can be validated. A parked robot that references an unknown station is also skipped,
     * and so is a malformed line.</p>
     *
     * @param filePath   The path to the robots CSV file.
     * @param systemData The in-memory data repository to store the parsed robots.
     *                   Must already contain the stations (call {@link #loadStations} first).
     */
    public static void loadRobots(String filePath, SystemData systemData) {
        try {
            validateCsvExtension(filePath);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            Map<String, Robot> temp = new HashMap<>();
            // Track how many parked robots have been accepted per station so far
            Map<String, Integer> parkedCountPerStation = new HashMap<>();

            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) continue; // Skip header
                if (line.isBlank()) continue;  // Skip empty lines

                try {
                    String[] data = line.split(",");
                    String id = data[0].trim();
                    double maxWeight = Double.parseDouble(data[1].trim());
                    double maxVolume = Double.parseDouble(data[2].trim());
                    boolean hasCooling = Boolean.parseBoolean(data[3].trim());
                    int battery = Integer.parseInt(data[4].trim());
                    String status = data[5].trim();
                    String stationId = data[6].trim();

                    // --- Station capacity validation ---
                    if (PARKED_STATUSES.contains(status)) {
                        Station station = systemData.getStations().get(stationId);
                        if (station == null) {
                            System.err.println("[ERROR] Robot '" + id + "' at line " + lineNumber
                                    + " references unknown station '" + stationId + "'. Line skipped.");
                            continue;
                        }
                        int currentParked = parkedCountPerStation.getOrDefault(stationId, 0);
                        if (currentParked >= station.getMaxCapacity()) {
                            System.err.println("[ERROR] Robot '" + id + "' at line " + lineNumber
                                    + " exceeds capacity of station '" + stationId
                                    + "' (max=" + station.getMaxCapacity()
                                    + ", parked=" + currentParked + "). Line skipped.");
                            continue;
                        }
                        parkedCountPerStation.put(stationId, currentParked + 1);
                    }
                    // -----------------------------------

                    temp.put(id, new Robot(id, maxWeight, maxVolume, hasCooling, battery, status, stationId));
                } catch (Exception e) {
                    System.err.println("[ERROR] Failed to parse Robot at line " + lineNumber + ": "
                            + e.getMessage() + ". Line skipped.");
                }
            }

            systemData.getRobots().putAll(temp);

        } catch (IOException e) {
            System.err.println("[ERROR] Could not read the robots file: " + filePath);
        }
    }

    /**
     * Loads station data from a specified CSV file and stores it in the system memory.
     * If the file does not have a .csv extension, nothing is loaded.
     * A malformed line is reported and skipped; the other stations are loaded.
     *
     * @param filePath   The path to the stations CSV file.
     * @param systemData The in-memory data repository to store the parsed stations.
     */
    public static void loadStations(String filePath, SystemData systemData) {
        try {
            validateCsvExtension(filePath);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            java.util.Map<String, Station> temp = new java.util.HashMap<>();

            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) continue; // Skip header
                if (line.isBlank()) continue;  // Skip empty lines

                try {
                    String[] data = line.split(",");
                    String id = data[0].trim();
                    String name = data[1].trim();
                    int capacity = Integer.parseInt(data[2].trim());
                    double posX = Double.parseDouble(data[3].trim());
                    double posY = Double.parseDouble(data[4].trim());

                    temp.put(id, new Station(id, name, capacity, posX, posY));
                } catch (Exception e) {
                    System.err.println("[ERROR] Failed to parse Station at line " + lineNumber + ": "
                            + e.getMessage() + ". Line skipped.");
                }
            }

            systemData.getStations().putAll(temp);

        } catch (IOException e) {
            System.err.println("[ERROR] Could not read the stations file: " + filePath);
        }
    }

    /**
     * Loads order data from a specified CSV file.
     * Groups multiple lines referring to the same order ID into a single Order object.
     * If the file does not have a .csv extension, nothing is loaded.
     * If a line of an order is malformed, the <strong>whole order is cancelled</strong>:
     * none of its items are loaded, not even the good lines before or after the bad one.
     * The other orders are loaded. A malformed line without an order id is just skipped.
     *
     * @param filePath   The path to the orders CSV file.
     * @param systemData The in-memory data repository to store the parsed orders.
     */
    public static void loadOrders(String filePath, SystemData systemData) {
        try {
            validateCsvExtension(filePath);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            java.util.Map<String, Order> temp = new java.util.HashMap<>();
            // Orders with at least one bad line: none of their items are loaded
            Set<String> cancelled = new HashSet<>();

            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) continue; // Skip header
                if (line.isBlank()) continue;  // Skip empty lines

                String[] data = line.split(",");
                String orderId = data[0].trim();
                if (cancelled.contains(orderId)) {
                    System.err.println("[ERROR] Line " + lineNumber + " skipped: order '" + orderId
                            + "' was cancelled.");
                    continue;
                }

                try {
                    if (orderId.isEmpty()) {
                        throw new IllegalArgumentException("missing order id");
                    }
                    String customerId = data[1].trim();
                    String itemName = data[2].trim();
                    String storeName = data[3].trim();
                    double weight = Double.parseDouble(data[4].trim());
                    double volume = Double.parseDouble(data[5].trim());
                    boolean needsCooling = Boolean.parseBoolean(data[6].trim());
                    LocalDateTime deliveryTime = LocalDateTime.parse(data[7].trim(), formatter);

                    Order order = temp.get(orderId);
                    if (order == null) {
                        order = new Order(orderId, customerId, deliveryTime);
                        temp.put(orderId, order);
                    }

                    order.addItem(new OrderItem(itemName, storeName, weight, volume, needsCooling));

                } catch (Exception e) {
                    System.err.println("[ERROR] Failed to parse Order at line " + lineNumber + ": " + e.getMessage());
                    if (orderId.isEmpty()) {
                        System.err.println("[ERROR] Line " + lineNumber + " has no order id. Line skipped.");
                    } else {
                        cancelled.add(orderId);
                        temp.remove(orderId);
                        System.err.println("[ERROR] Order '" + orderId + "' cancelled: none of its items were loaded.");
                    }
                }
            }

            systemData.getOrders().putAll(temp);

        } catch (IOException e) {
            System.err.println("[ERROR] Could not read the orders file: " + filePath);
        }
    }
}