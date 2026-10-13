package com.example.apptwo.ui;

import com.example.apptwo.importer.ImportResult;
import com.example.apptwo.importer.ImportedShop;
import com.example.apptwo.importer.JsonReadException;
import com.example.apptwo.importer.ShoppingImporter;
import com.example.dao.DatabaseConfig;
import com.example.dao.JdbcShoppingImportDao;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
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

    /**
     * Creates the UI using the keyboard, the console and the application database.
     */
    public BackOfficeConsoleUI() {
        this(System.in, System.out);
    }

    /**
     * Creates the UI with the given input and output, using the application database.
     *
     * @param in  where the user's choices are read from
     * @param out where the menu and messages are written to
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out) {
        this(in, out, new ShoppingImporter(new JdbcShoppingImportDao(DatabaseConfig.getDataSource())));
    }

    /**
     * Creates the UI with the given input, output and importer.
     *
     * @param in       where the user's choices are read from
     * @param out      where the menu and messages are written to
     * @param importer the importer used by option 1
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out, ShoppingImporter importer) {
        this.in = new Scanner(in);
        this.out = out;
        this.importer = importer;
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

    /** Shows the imported stores grouped by level, then the errors. */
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