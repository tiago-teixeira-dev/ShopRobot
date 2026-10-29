package com.example.apptwo.ui;

import com.example.apptwo.importer.ImportResult;
import com.example.apptwo.importer.ImportedShop;
import com.example.apptwo.importer.JsonReadException;
import com.example.apptwo.importer.ShoppingImporter;
import com.example.dao.DatabaseConfig;
import com.example.dao.JdbcShoppingImportDao;
import com.example.domain.Robot;
import com.example.domain.StationService;
import com.example.domain.StationStatus;
import com.example.domain.SystemData;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Text-based menu of the Back-Office Application.
 *
 * <p>The user chooses an option by typing its number. Input and output are
 * injected so that the menu can be unit tested without a keyboard.</p>
 */
public class BackOfficeConsoleUI {

    /** Feature flag of the import of stores and levels (USLP06). Enabled by default. */
    public static final String IMPORT_FLAG = "feature.importStores";

    /** File proposed when the user presses Enter without typing a path. */
    static final String DEFAULT_FILE = "data/export-norteshopping.geojson";

    /** Shopping location of the imported levels (NorteShopping). */
    static final int LOCATION_ID = 1;

    static final String INVALID_OPTION = "Invalid option! Please try again.";
    static final String NOT_AVAILABLE = "This feature is not available yet.";
    static final String GOODBYE = "Goodbye!";

    private final Scanner in;
    private final PrintStream out;
    private final ShoppingImporter importer;
    private final StationService stationService;

    /**
     * Creates the UI using the keyboard, the console, the application database
     * and the loaded stations and robots.
     *
     * @param systemData the stations and robots loaded in USEI01
     */
    public BackOfficeConsoleUI(SystemData systemData) {
        this(System.in, System.out,
                new ShoppingImporter(new JdbcShoppingImportDao(DatabaseConfig.getDataSource())),
                new StationService(systemData));
    }

    /**
     * Creates the UI using the keyboard and the console, with no stations loaded.
     */
    public BackOfficeConsoleUI() {
        this(System.in, System.out);
    }

    /**
     * Creates the UI with the given input and output, using the application database
     * and no stations loaded.
     *
     * @param in  where the user's choices are read from
     * @param out where the menu and messages are written to
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out) {
        this(in, out,
                new ShoppingImporter(new JdbcShoppingImportDao(DatabaseConfig.getDataSource())),
                new StationService(new SystemData()));
    }

    /**
     * Creates the UI with the given input, output, importer and station service.
     *
     * @param in             where the user's choices are read from
     * @param out            where the menu and messages are written to
     * @param importer       the importer used by option 1
     * @param stationService the service used by option 2
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out,
                               ShoppingImporter importer, StationService stationService) {
        this.in = new Scanner(in);
        this.out = out;
        this.importer = importer;
        this.stationService = stationService;
    }

    /**
     * Shows the main menu until the user chooses to exit (option 0)
     * or the input ends.
     */
    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            if (!in.hasNextLine()) {
                break;
            }
            switch (in.nextLine().trim()) {
                case "1" -> importStores();
                case "2" -> showStations();
                case "0" -> {
                    out.println(GOODBYE);
                    running = false;
                }
                default -> out.println(INVALID_OPTION);
            }
        }
    }

    /** Prints the main menu. */
    private void printMenu() {
        out.println();
        out.println("=== ShopRobot Back-Office ===");
        out.println("1 - Import stores and levels (GeoJSON)");
        out.println("2 - Parking stations status");
        out.println("0 - Exit");
        out.print("Option: ");
    }

    /**
     * Asks for a GeoJSON file, imports it and shows the imported levels and
     * stores and every error found.
     */
    private void importStores() {
        if ("false".equalsIgnoreCase(System.getProperty(IMPORT_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        out.print("GeoJSON file [" + DEFAULT_FILE + "]: ");
        String typed = in.hasNextLine() ? in.nextLine().trim() : "";
        Path file = Path.of(typed.isEmpty() ? DEFAULT_FILE : typed);

        ImportResult result;
        try {
            result = importer.importFile(file, LOCATION_ID);
        } catch (JsonReadException e) {
            out.println("Error: " + e.getMessage());
            return;
        }
        printResult(result);
    }

    /**
     * Shows the status of every parking station (USEI02 - AC1) and, for the
     * station chosen by the user, its parked robots sorted by battery (AC2, AC3).
     */
    private void showStations() {
        List<StationStatus> statuses = stationService.getStationsStatus();
        if (statuses.isEmpty()) {
            out.println("No parking stations loaded.");
            return;
        }
        statuses.sort(Comparator.comparing(s -> s.getStation().getId()));

        out.println();
        out.println("Parking stations:");
        for (StationStatus s : statuses) {
            out.println("  " + s.getStation().getId() + " - " + s.getStation().getName()
                    + " | capacity " + s.getStation().getMaxCapacity()
                    + " | occupied " + s.getOccupied()
                    + " | free " + s.getFree());
        }
        //S001 - Entrada Norte | capacity 10 | occupied 4 | free 6

        out.print("Station id to see its robots (Enter to go back): ");
        String stationId = in.hasNextLine() ? in.nextLine().trim() : "";
        if (stationId.isEmpty()) {
            return;
        }
        boolean exists = statuses.stream().anyMatch(s -> s.getStation().getId().equals(stationId));
        if (!exists) {
            out.println("Station not found: " + stationId);
            return;
        }


        List<Robot> robots = stationService.getParkedRobots(stationId);
        if (robots.isEmpty()) {
            out.println("No robots parked in " + stationId + ".");
            return;
        }
        out.println("Robots parked in " + stationId + " (highest battery first):");
        for (Robot robot : robots) {
            out.println("  " + robot.getId() + " | " + robot.getStatus() + " | " + robot.getBatteryPct() + "%");
        }
        //R0001 | READY | 95%
    }

    /** Shows the imported stores grouped by level, then the  errors. */
    private void printResult(ImportResult result) {
        Map<Integer, SortedSet<String>> storesByLevel = new TreeMap<>();
        for (ImportedShop shop : result.shops()) {
            storesByLevel.computeIfAbsent(shop.levelNumber(), level -> new TreeSet<>()).add(shop.name());
        }

        out.println();
        out.println("Imported " + result.levels().size() + " level(s) and "
                + result.shops().size() + " store area(s).");
        for (Map.Entry<Integer, SortedSet<String>> level : storesByLevel.entrySet()) {
            out.println();
            out.println("Level " + level.getKey() + " (" + level.getValue().size() + " stores):");
            for (String name : level.getValue()) {
                out.println("  - " + name);
            }
        }

        if (!result.errors().isEmpty()) {
            out.println();
            out.println(result.errors().size() + " problem(s) found:");
            for (String error : result.errors()) {
                out.println("  ! " + error);
            }
        }
    }
}