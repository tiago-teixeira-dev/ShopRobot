package com.example.importer;

import com.example.domain.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class responsible for importing system data from CSV files.
 * Each import method validates the file extension and aborts the entire
 * operation if any data line is malformed, leaving no partial state.
 */
public class CsvImporter {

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
     * If the file does not have a .csv extension, or if any data line is malformed,
     * the operation is fully cancelled and no robots are added to the system.
     *
     * @param filePath   The path to the robots CSV file.
     * @param systemData The in-memory data repository to store the parsed robots.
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
            java.util.Map<String, Robot> temp = new java.util.HashMap<>();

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