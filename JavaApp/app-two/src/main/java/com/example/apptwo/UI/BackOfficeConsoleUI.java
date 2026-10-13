package com.example.apptwo.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Text-based menu of the Back-Office Application.
 *
 * <p>Input and output are passed in the constructor so the menu
 * can be unit tested without a keyboard.</p>
 */
public class BackOfficeConsoleUI {

    /** Feature flag for the import of stores and levels (USLP06). */
    public static final String IMPORT_FLAG = "feature.importStores";

    private final Scanner in;
    private final PrintStream out;

    /** Creates the UI using the keyboard and the console. */
    public BackOfficeConsoleUI() {
        this(System.in, System.out);
    }

    /**
     * Creates the UI with the given input and output.
     *
     * @param in  where the user's choices are read from
     * @param out where the menu and messages are written to
     */
    public BackOfficeConsoleUI(InputStream in, PrintStream out) {
        this.in = new Scanner(in);
        this.out = out;
    }

    /** Shows the menu until the user chooses 0 or the input ends. */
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
                    out.println("Goodbye!");
                    running = false;
                }
                default -> out.println("Invalid option! Please try again.");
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

    /** Import of stores and levels, delivered in USLP06. */
    private void importStores() {
        if (!Boolean.getBoolean(IMPORT_FLAG)) {
            out.println("This feature is not available yet.");
            return;
        }
        // USLP06: read the GeoJSON file and save the data
    }
}