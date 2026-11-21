package com.example.apptwo.ui;

import com.example.indoor.MapReadException;
import com.example.mallmap.MallPlaceImportResult;
import com.example.mallmap.MallPlaceImporter;
import com.example.mallmap.MallPlaceReader;
import com.example.mallmap.PlaceSummary;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;
import java.util.SortedMap;

/**
 * Back-office option that imports every shop, craft, amenity and elevator of the map file into
 * the database and shows the errors and the summary by level, type and category (USLP07).
 */
public class MallPlacesImportUI {

    /** Map file proposed when the user presses Enter without typing a path. */
    static final String DEFAULT_FILE = "data/export-norteshopping.geojson";

    private final Scanner in;
    private final PrintStream out;
    private final MallPlaceImporter importer;
    private final int locationId;

    /**
     * Creates the option.
     *
     * @param in         where the user's answers are read from (the menu's Scanner)
     * @param out        where the messages are written to
     * @param importer   imports the places into the database
     * @param locationId the shopping location the places belong to
     */
    public MallPlacesImportUI(Scanner in, PrintStream out, MallPlaceImporter importer, int locationId) {
        this.in = in;
        this.out = out;
        this.importer = importer;
        this.locationId = locationId;
    }

    /** Asks for the map file, imports it and shows the errors and the summary by level. */
    public void run() {
        out.print("Map file [" + DEFAULT_FILE + "]: ");
        String typed = in.hasNextLine() ? in.nextLine().trim() : "";
        Path file = Path.of(typed.isEmpty() ? DEFAULT_FILE : typed);

        MallPlaceImportResult result;
        try {
            result = importer.importFile(file, locationId);
        } catch (MapReadException e) {
            out.println("Error: " + e.getMessage());
            return;
        }

        out.println();
        if (!result.errors().isEmpty()) {
            out.println(result.errors().size() + " problem(s) found:");
            for (String error : result.errors()) {
                out.println("  ! " + error);
            }
            out.println();
        }
        printSummary(result.summary());
    }

    /**
     * Shows the summary: the total, then each level with its totals per type and per category (AC5).
     *
     * @param summary the summary of the saved places
     */
    private void printSummary(PlaceSummary summary) {
        out.println("Imported " + summary.total() + " place(s) on " + summary.levels().size() + " level(s).");
        for (double level : summary.levels()) {
            out.println("Level " + MallPlaceReader.levelText(level) + ": " + summary.total(level) + " place(s)");
            out.println("  Types:      " + counts(summary.byType(level)));
            out.println("  Categories: " + counts(summary.byCategory(level)));
        }
    }

    /**
     * The counts in one line, for example "amenity 13, craft 3, shop 118".
     *
     * @param counts the count of each name, in order
     * @return the line
     */
    private static String counts(SortedMap<String, Integer> counts) {
        StringBuilder line = new StringBuilder();
        for (Map.Entry<String, Integer> count : counts.entrySet()) {
            if (!line.isEmpty()) {
                line.append(", ");
            }
            line.append(count.getKey()).append(' ').append(count.getValue());
        }
        return line.toString();
    }
}
