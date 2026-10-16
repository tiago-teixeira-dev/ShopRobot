package com.example.apptwo;

import com.example.apptwo.ui.BackOfficeConsoleUI;
import com.example.dao.DaoException;
import com.example.dao.DatabaseConfig;
import com.example.dao.SampleDataLoader;
import com.example.domain.Order;
import com.example.domain.Robot;
import com.example.domain.Station;
import com.example.domain.SystemData;
import com.example.importer.CsvImporter;

/**
 * Entry point of the Back-Office Application.
 * <p>Launches the text-based console UI used by the Retailer Administrator.</p>
 */
public class Main {

    /**
     * Starts the Back-Office Console UI and initializes the system data.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            DatabaseConfig.checkConnection();
            SampleDataLoader.load(DatabaseConfig.getDataSource(), "/uslp06-schema.sql");
        } catch (DaoException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        System.out.println("Initializing System Data...");
        SystemData systemData = new SystemData();

        // Define the folder where the CSV files are located
        String dataFolder = "data/";

        CsvImporter.loadRobots(dataFolder + "robots.csv", systemData);
        CsvImporter.loadStations(dataFolder + "stations.csv", systemData);
        CsvImporter.loadOrders(dataFolder + "orders.csv", systemData);

        System.out.println("System Data Initialization Complete.");
        System.out.println("Robots: " + systemData.getRobots().size() +
                " | Stations: " + systemData.getStations().size() +
                " | Orders: " + systemData.getOrders().size() + "\n");

        // --- BLOCO DE VERIFICAÇÃO DE DADOS ---
        System.out.println("--- Content Verification ---");

        // Show an example Robot
        if (!systemData.getRobots().isEmpty()) {
            Robot robotExample = systemData.getRobots().values().iterator().next();
            System.out.println("Saved Robot: " + robotExample);
        }

        // Show an example Station
        if (!systemData.getStations().isEmpty()) {
            Station stationExample = systemData.getStations().values().iterator().next();
            System.out.println("Saved Station: " + stationExample);
        }

        // Show an example Order and one of its items
        if (!systemData.getOrders().isEmpty()) {
            Order orderExample = systemData.getOrders().values().iterator().next();
            System.out.println("Saved Order: " + orderExample);
            if (!orderExample.getItems().isEmpty()) {
                System.out.println("  -> Example product in this order: " +
                        orderExample.getItems().get(0).getItemName() +
                        " (Store: " + orderExample.getItems().get(0).getStoreName() + ")");
            }
        }
        System.out.println("----------------------------\n");
        // -------------------------------------

        BackOfficeConsoleUI ui = new BackOfficeConsoleUI(systemData);
        ui.start();
    }
}