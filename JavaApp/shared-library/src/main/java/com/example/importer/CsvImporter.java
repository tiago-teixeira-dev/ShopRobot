package com.example.importer;

import com.example.domain.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Utility class responsible for importing system data from CSV files.
 * Each import method validates the file extension and aborts the entire
 * operation if any data line is malformed, leaving no partial state.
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
     * is rejected and the <strong>entire import is cancelled</strong> (no robots are loaded).</p>
     *
     * <p>Stations must be loaded before calling this method so that capacity
     * can be validated. If a robot references an unknown station the import is also aborted.</p>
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
                                    + " references unknown station '" + stationId + "'.");
                            System.err.println("[ERROR] Import aborted. No robots were loaded.");
                            return;
                        }
                        int currentParked = parkedCountPerStation.getOrDefault(stationId, 0);
                        if (currentParked >= station.getMaxCapacity()) {
                            System.err.println("[ERROR] Robot '" + id + "' at line " + lineNumber
                                    + " exceeds capacity of station '" + stationId
                                    + "' (max=" + station.getMaxCapacity()
                                    + ", parked=" + currentParked + ").");
                            System.err.println("[ERROR] Import aborted. No robots were loaded.");
                            return;
                        }
                        parkedCountPerStation.put(stationId, currentParked + 1);
                    }
                    // -----------------------------------

                    temp.put(id, new Robot(id, maxWeight, maxVolume, hasCooling, battery, status, stationId));
                } catch (Exception e) {
                    System.err.println("[ERROR] Failed to parse Robot at line " + lineNumber + ": " + e.getMessage());
                    System.err.println("[ERROR] Import aborted. No robots were loaded.");
                    return;
                }
            }

            systemData.getRobots().putAll(temp);

        } catch (IOException e) {
            System.err.println("[ERROR] Could not read the robots file: " + filePath);
        }
    }

    /**
     * Loads station data from a specified CSV file and stores it in the system memory.
     * If the file does not have a .csv extension, or if any data line is malformed,
     * the operation is fully cancelled and no stations are added to the system.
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

                try {
                    String[] data = line.split(",");
                    String id = data[0].trim();
                    String name = data[1].trim();
                    int capacity = Integer.parseInt(data[2].trim());
                    double posX = Double.parseDouble(data[3].trim());
                    double posY = Double.parseDouble(data[4].trim());

                    temp.put(id, new Station(id, name, capacity, posX, posY));
                } catch (Exception e) {
                    System.err.println("[ERROR] Failed to parse Station at line " + lineNumber + ": " + e.getMessage());
                    System.err.println("[ERROR] Import aborted. No stations were loaded.");
                    return;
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
     * If the file does not have a .csv extension, or if any data line is malformed,
     * the operation is fully cancelled and no orders are added to the system.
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

            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) continue; // Skip header

                try {
                    String[] data = line.split(",");
                    String orderId = data[0].trim();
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
                    System.err.println("[ERROR] Import aborted. No orders were loaded.");
                    return;
                }
            }

            systemData.getOrders().putAll(temp);

        } catch (IOException e) {
            System.err.println("[ERROR] Could not read the orders file: " + filePath);
        }
    }
}