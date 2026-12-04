package com.example.apptwo.ui;

import com.example.apptwo.importer.ImportResult;
import com.example.apptwo.importer.ImportedShop;
import com.example.apptwo.importer.JsonReadException;
import com.example.apptwo.importer.RobotCsvReader;
import com.example.apptwo.importer.ShoppingImporter;
import com.example.dao.DaoException;
import com.example.dao.DatabaseConfig;
import com.example.dao.JdbcDeliverySpotDao;
import com.example.dao.JdbcMallPlaceDao;
import com.example.dao.JdbcRobotStationDao;
import com.example.dao.JdbcOrderExportDao;
import com.example.dao.JdbcOrderProcessingDao;
import com.example.dao.JdbcProductCatalogueDao;
import com.example.dao.JdbcRobotDao;
import com.example.dao.JdbcShoppingImportDao;
import com.example.delivery.OrderProcessingService;
import com.example.domain.Robot;
import com.example.domain.StationService;
import com.example.domain.StationStatus;
import com.example.domain.SystemData;
import com.example.export.CsvExportWriter;
import com.example.export.OrderExportService;
import com.example.importer.ProductCatalogueImporter;
import com.example.importer.ProductCatalogueReader;
import com.example.indoor.IndoorMapReader;
import com.example.mallmap.MallPlaceImporter;
import com.example.mallmap.MallPlaceReader;
import com.example.station.RobotStationService;
import com.example.notification.FileEmailSender;
import com.example.planning.PendingOrderQueue;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDateTime;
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

    /**
     * Feature flag of the import of stores and levels (USLP06). Enabled by default.
     */
    public static final String IMPORT_FLAG = "feature.importStores";

    /**
     * Feature flag of the import of a test product catalogue (USLP09). Enabled by default.
     */
    public static final String PRODUCTS_FLAG = "feature.importProducts";

    /**
     * Feature flag of the import of the robot fleet (USLP08). Enabled by default.
     */
    public static final String ROBOTS_FLAG = "feature.importRobots";

    /**
     * Feature flag of the map places in a balanced BST, searched by id (USEI06). Enabled by default.
     */
    public static final String PLACES_FLAG = "feature.indoorPlaces";

    /**
     * Feature flag of the search of amenities and shops in a 3D region (USEI09). Enabled by default.
     */
    public static final String REGION_SEARCH_FLAG = "feature.regionSearch";

    /**
     * Feature flag of the search of places by name or type in an id range (USEI07). Enabled by default.
     */
    public static final String SEARCH_FLAG = "feature.indoorSearch";

    /**
     * Feature flag of the amenity and shop statistics by floor (USEI08). Enabled by default.
     */
    public static final String FLOOR_STATS_FLAG = "feature.floorStats";

    /**
     * File proposed when the user presses Enter without typing a path.
     */
    static final String DEFAULT_FILE = "data/export-norteshopping.geojson";

    /**
     * Feature flag of the search of the nearest amenity or shop of a type (USEI10). Enabled by default.
     */
    public static final String NEAREST_FLAG = "feature.nearestPlace";

    /**
     * Feature flag of the import of every shop, craft, amenity and elevator (USLP07). Enabled by default.
     */
    public static final String PLACES_IMPORT_FLAG = "feature.importPlaces";

    /**
     * Feature flag of the verification and processing of the new orders (USLP17). Enabled by default.
     */
    public static final String PROCESS_FLAG = "feature.processOrders";

    /**
     * Feature flag of the export of the processed orders to CSV files (USLP18). Enabled by default.
     */
    public static final String EXPORT_FLAG = "feature.exportOrders";

    /**
     * Feature flag of the registration of a robot station (USLP14). Enabled by default.
     */
    public static final String REGISTER_STATION_FLAG = "feature.registerStation";

    /**
     * Folder where the export files of USLP18 are written (A4).
     */
    static final String EXPORT_FOLDER = "exports";

    /**
     * Shopping location of the imported levels (NorteShopping).
     */
    static final int LOCATION_ID = 1;

    static final String INVALID_OPTION = "Invalid option! Please try again.";
    static final String NOT_AVAILABLE = "This feature is not available yet.";
    static final String GOODBYE = "Goodbye!";

    private final Scanner in;
    private final PrintStream out;
    private final ShoppingImporter importer;
    private final StationService stationService;
    private final PendingOrdersUI pendingOrders;
    private final OrderAssignmentUI orderAssignment;
    /**
     * Importer of option 6 (USLP09); {@code null} when the option is not available.
     */
    private final ProductCatalogueImporter catalogueImporter;
    /**
     * Option 8 (USEI06): keeps the tree of places, also for the options of USEI07, USEI08, USEI09 and USEI10.
     */
    private final IndoorPlacesUI indoorPlaces;
    /**
     * Option 12 (USLP07); {@code null} when the option is not available.
     */
    private final MallPlacesImportUI placesImport;
    /**
     * Rules of option 16 (USLP14); {@code null} when the option is not available.
     */
    private final RobotStationService robotStations;

    /**
     * Creates the UI using the keyboard, the console, the application database
     * and the loaded stations, robots and orders.
     *
     * @param systemData the stations, robots and orders loaded in USEI01
     */
    public BackOfficeConsoleUI(SystemData systemData) {
        this(System.in, System.out,
                new ShoppingImporter(new JdbcShoppingImportDao(DatabaseConfig.getDataSource())),
                systemData, databaseCatalogueImporter(), databasePlaceImporter(), databaseStationService());
    }

    /**
     * Creates the UI using the keyboard and the console, with no stations loaded.
     */
    public BackOfficeConsoleUI() {
        this(System.in, System.out);
    }

    /**
     * Creates the UI with the given input and output, using the application database
     * and no stations, robots or orders loaded.
     *
     * @param in  where the user's choices are read from
     * @param out where the menu and messages are written to
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out) {
        this(in, out,
                new ShoppingImporter(new JdbcShoppingImportDao(DatabaseConfig.getDataSource())),
                new SystemData(), databaseCatalogueImporter(), databasePlaceImporter(), databaseStationService());
    }

    /**
     * The importer of option 6 (USLP09) on the application database. Only the constructors used by
     * {@code Main} call it: {@code DatabaseConfig.getDataSource()} fails when the {@code DB_} variables
     * are not set, as in the unit tests and the nightly build.
     *
     * @return the importer of the test product catalogue
     */
    private static ProductCatalogueImporter databaseCatalogueImporter() {
        return new ProductCatalogueImporter(new JdbcProductCatalogueDao(DatabaseConfig.getDataSource()),
                new ProductCatalogueReader());
    }

    /**
     * The importer of option 12 (USLP07) on the application database. Like
     * {@link #databaseCatalogueImporter()}, only the constructors used by {@code Main} call it.
     *
     * @return the importer of the shops, crafts, amenities and elevators of the map
     */
    private static MallPlaceImporter databasePlaceImporter() {
        return new MallPlaceImporter(new JdbcMallPlaceDao(DatabaseConfig.getDataSource()), new MallPlaceReader());
    }

    /**
     * The rules of option 16 (USLP14) on the application database: the stations and the places of
     * USLP13. Like {@link #databaseCatalogueImporter()}, only the constructors used by {@code Main} call it.
     *
     * @return the service of the robot stations
     */
    private static RobotStationService databaseStationService() {
        return new RobotStationService(new JdbcRobotStationDao(DatabaseConfig.getDataSource()),
                new JdbcDeliverySpotDao(DatabaseConfig.getDataSource()));
    }

    /**
     * Creates the UI with the given input, output, importer and loaded data.
     * Options 2 to 5 share the same data and one pending-order queue, so an order assigned
     * in option 4 or 5 leaves the queue of option 3 and frees its robot's spot in option 2.
     *
     * @param in         where the user's choices are read from
     * @param out        where the menu and messages are written to
     * @param importer   the importer used by option 1
     * @param systemData the stations, robots and orders used by options 2 to 5
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out,
                               ShoppingImporter importer, SystemData systemData) {
        this(in, out, importer, systemData, null);
    }

    /**
     * Creates the UI with the given input, output, importers and loaded data.
     *
     * @param in                where the user's choices are read from
     * @param out               where the menu and messages are written to
     * @param importer          the importer used by option 1
     * @param systemData        the stations, robots and orders used by options 2 to 5
     * @param catalogueImporter the importer used by option 6 (USLP09), or {@code null}
     *                          if the option is not available
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out, ShoppingImporter importer,
                               SystemData systemData, ProductCatalogueImporter catalogueImporter) {
        this(in, out, importer, systemData, catalogueImporter, null);
    }

    /**
     * Creates the UI with the given input, output, importers and loaded data.
     *
     * @param in                where the user's choices are read from
     * @param out               where the menu and messages are written to
     * @param importer          the importer used by option 1
     * @param systemData        the stations, robots and orders used by options 2 to 5
     * @param catalogueImporter the importer used by option 6 (USLP09), or {@code null}
     *                          if the option is not available
     * @param placeImporter     the importer used by option 12 (USLP07), or {@code null}
     *                          if the option is not available
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out, ShoppingImporter importer,
                               SystemData systemData, ProductCatalogueImporter catalogueImporter,
                               MallPlaceImporter placeImporter) {
        this(in, out, importer, systemData, catalogueImporter, placeImporter, null);
    }

    /**
     * Creates the UI with the given input, output, importers, loaded data and station service.
     *
     * @param in                where the user's choices are read from
     * @param out               where the menu and messages are written to
     * @param importer          the importer used by option 1
     * @param systemData        the stations, robots and orders used by options 2 to 5
     * @param catalogueImporter the importer used by option 6 (USLP09), or {@code null}
     *                          if the option is not available
     * @param placeImporter     the importer used by option 12 (USLP07), or {@code null}
     *                          if the option is not available
     * @param robotStations     the rules used by option 16 (USLP14), or {@code null}
     *                          if the option is not available
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out, ShoppingImporter importer,
                               SystemData systemData, ProductCatalogueImporter catalogueImporter,
                               MallPlaceImporter placeImporter, RobotStationService robotStations) {
        this.robotStations = robotStations;
        this.in = new Scanner(in);
        this.out = out;
        this.importer = importer;
        this.stationService = new StationService(systemData);
        PendingOrderQueue queue = PendingOrderQueue.from(systemData);
        this.pendingOrders = new PendingOrdersUI(this.in, out, queue);
        this.orderAssignment = new OrderAssignmentUI(this.in, out, systemData, queue);
        this.catalogueImporter = catalogueImporter;
        this.indoorPlaces = new IndoorPlacesUI(this.in, out, new IndoorMapReader());
        this.placesImport = placeImporter == null ? null
                : new MallPlacesImportUI(this.in, out, placeImporter, LOCATION_ID);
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
                case "3" -> pendingOrders.run();
                case "4" -> orderAssignment.assignToOneRobot();
                case "5" -> orderAssignment.splitAcrossRobots();
                case "6" -> importCatalogue();
                case "7" -> importRobots();
                case "8" -> searchPlaces();
                case "9" -> searchRegion();
                case "10" -> searchByNameOrType();
                case "11" -> showFloorStats();
                case "12" -> importPlaces();
                case "13" -> findNearest();
                case "14" -> processOrders();
                case "15" -> exportOrders();
                case "16" -> registerStation();
                case "0" -> {
                    out.println(GOODBYE);
                    running = false;
                }
                default -> out.println(INVALID_OPTION);
            }
        }
    }

    /**
     * Prints the main menu.
     */
    private void printMenu() {
        out.println();
        out.println("=== ShopRobot Back-Office ===");
        out.println("1 - Import stores and levels (GeoJSON)");
        out.println("2 - Parking stations status");
        out.println("3 - Pending orders queue");
        out.println("4 - Assign an order to one robot");
        out.println("5 - Split an order across robots");
        out.println("6 - Import a test product catalogue (orders.csv)");
        out.println("7 - Import the robot fleet (CSV)");
        out.println("8 - Load the map places and search by id (BST)");
        out.println("9 - Find amenities and shops in a 3D region (KD-Tree)");
        out.println("10 - Search places by name or type in an id range (BST)");
        out.println("11 - Amenity and shop statistics by floor (BST)");
        out.println("12 - Import all shops, crafts, amenities and elevators (GeoJSON)");
        out.println("13 - Find the nearest amenity or shop of a type (KD-Tree)");
        out.println("14 - Verify and process the new orders");
        out.println("15 - Export processed orders (CSV)");
        out.println("16 - Register a robot station");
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
     * Imports every shop, craft, amenity and elevator of the map (USLP07). Not available when the
     * flag is off or when the UI was created without a place importer (unit tests).
     */
    private void importPlaces() {
        if (placesImport == null
                || "false".equalsIgnoreCase(System.getProperty(PLACES_IMPORT_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        placesImport.run();
    }

    /**
     * Imports the test product catalogue of a shop from orders.csv (USLP09). Not available when the
     * flag is off or when the UI was created without a catalogue importer (unit tests).
     */
    private void importCatalogue() {
        if (catalogueImporter == null
                || "false".equalsIgnoreCase(System.getProperty(PRODUCTS_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new ProductCatalogueUI(in, out, catalogueImporter).run();
    }

    /**
     * Loads the rooms and areas of the map into the balanced BST and searches them by id (USEI06).
     * It needs no database.
     */
    private void searchPlaces() {
        if ("false".equalsIgnoreCase(System.getProperty(PLACES_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        indoorPlaces.run();
    }

    /**
     * Finds the amenities and shops of a type inside a 3D region of the map (USEI09, option 9).
     * It needs no database; the map must be loaded first with option 8.
     */
    private void searchRegion() {
        if ("false".equalsIgnoreCase(System.getProperty(REGION_SEARCH_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new RegionSearchUI(in, out, indoorPlaces.places().orElse(null)).run();
    }

    /**
     * Finds the nearest amenity or shop of a type to a position, on any level (USEI10, option 13).
     * It needs no database; the map must be loaded first with option 8.
     */
    private void findNearest() {
        if ("false".equalsIgnoreCase(System.getProperty(NEAREST_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new NearestPlaceUI(in, out, indoorPlaces.places().orElse(null)).run();
    }

    /**
     * Selects the places of an id range from the tree of option 8 and searches them by name
     * or type (USEI07). It needs no database; the map must be loaded first with option 8.
     */
    private void searchByNameOrType() {
        if ("false".equalsIgnoreCase(System.getProperty(SEARCH_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new IndoorSearchUI(in, out, indoorPlaces.places().orElse(null)).run();
    }

    /**
     * Counts each amenity and shop type on each floor from the tree of option 8 (USEI08).
     * It needs no database; the map must be loaded first with option 8.
     */
    private void showFloorStats() {
        if ("false".equalsIgnoreCase(System.getProperty(FLOOR_STATS_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new FloorCountUI(in, out, indoorPlaces.places().orElse(null)).run();
    }

    /**
     * Imports the robot fleet from robots.csv (USLP08). The DAO is created only here,
     * so the other options and their tests do not need the database.
     */
    private void importRobots() {
        if ("false".equalsIgnoreCase(System.getProperty(ROBOTS_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new RobotImportUI(in, out, new RobotCsvReader(),
                new JdbcRobotDao(DatabaseConfig.getDataSource()),
                new JdbcRobotStationDao(DatabaseConfig.getDataSource())).run();
    }

    /**
     * Verifies and processes the new orders (USLP17, option 14): splits each order into sub-orders,
     * chooses the robots, and reserves them or cancels the order, emailing the customer.
     * The flag is read when the option is chosen; the DAO is created only here,
     * so the other options and their tests do not need the database.
     */
    private void processOrders() {
        if ("false".equalsIgnoreCase(System.getProperty(PROCESS_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        try {
            OrderProcessingService service = new OrderProcessingService(
                    new JdbcOrderProcessingDao(DatabaseConfig.getDataSource()),
                    new FileEmailSender(FileEmailSender.DEFAULT_OUTBOX));
            new ProcessOrdersUI(service, in, out, LocalDateTime::now).run();
        } catch (DaoException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Registers a robot station of the mall (USLP14, option 16). Not available when the flag is off
     * or when the UI was created without the station service (unit tests).
     */
    private void registerStation() {
        if (robotStations == null
                || "false".equalsIgnoreCase(System.getProperty(REGISTER_STATION_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new RobotStationUI(in, out, robotStations).run();
    }

    /**
     * Exports the processed orders of a range of delivery dates to the four CSV files (USLP18,
     * option 15). The flag is read when the option is chosen; the DAO is created only here,
     * so the other options and their tests do not need the database.
     */
    private void exportOrders() {
        if ("false".equalsIgnoreCase(System.getProperty(EXPORT_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        try {
            OrderExportService service = new OrderExportService(
                    new JdbcOrderExportDao(DatabaseConfig.getDataSource()), new CsvExportWriter());
            new ExportOrdersUI(service, Path.of(EXPORT_FOLDER), in, out).run();
        } catch (DaoException e) {
            out.println("Error: " + e.getMessage());
        }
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

    /**
     * Shows every imported level with its stores (also the levels without stores), then the errors.
     */
    private void printResult(ImportResult result) {
        Map<Integer, SortedSet<String>> storesByLevel = new TreeMap<>();
        for (int level : result.levels()) {
            storesByLevel.put(level, new TreeSet<>());
        }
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