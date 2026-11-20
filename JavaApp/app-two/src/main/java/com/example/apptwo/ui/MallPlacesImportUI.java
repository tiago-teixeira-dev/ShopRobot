package com.example.apptwo.ui;

import com.example.mallmap.MallPlaceImporter;

import java.io.PrintStream;
import java.util.Scanner;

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
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #126");
    }
}
