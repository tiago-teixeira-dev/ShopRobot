package com.example.apptwo.ui;

import com.example.indoor.IndoorFeature;
import com.example.indoor.IndoorFeatureTree;
import com.example.indoor.IndoorMapReader;
import com.example.indoor.MapReadException;
import com.example.indoor.MapReadResult;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/**
 * Back-office option that loads the rooms and areas of the map into the balanced BST
 * and searches them by id (USEI06).
 *
 * <p>The loaded tree is kept, so the options of USEI07 and USEI08 can use it with
 * {@link #places()}.</p>
 */
public class IndoorPlacesUI {

    /** Map file proposed when the user presses Enter without typing a path. */
    static final String DEFAULT_FILE = "data/export-norteshopping.geojson";

    private final Scanner in;
    private final PrintStream out;
    private final IndoorMapReader reader;
    private IndoorFeatureTree places;

    /**
     * Creates the option.
     *
     * @param in     where the user's answers are read from (the menu's Scanner)
     * @param out    where the messages are written to
     * @param reader reads the map file
     */
    public IndoorPlacesUI(Scanner in, PrintStream out, IndoorMapReader reader) {
        this.in = in;
        this.out = out;
        this.reader = reader;
    }

    /** @return the tree of the last map loaded by this option, or empty if none was loaded yet */
    public Optional<IndoorFeatureTree> places() {
        return Optional.ofNullable(places);
    }

    /** Asks for the map file, loads it into the tree, then searches places by id until Enter. */
    public void run() {
        out.print("Map file [" + DEFAULT_FILE + "]: ");
        String typed = in.hasNextLine() ? in.nextLine().trim() : "";
        Path file = Path.of(typed.isEmpty() ? DEFAULT_FILE : typed);

        MapReadResult result;
        try {
            result = reader.read(file);
        } catch (MapReadException e) {
            out.println("Error: " + e.getMessage());
            return;
        }
        places = IndoorFeatureTree.build(result.features());

        out.println();
        out.println("Loaded " + places.size() + " place(s) (rooms and areas) into a balanced BST of height "
                + places.height() + ".");
        if (!result.errors().isEmpty()) {
            out.println(result.errors().size() + " problem(s) found:");
            for (String error : result.errors()) {
                out.println("  ! " + error);
            }
        }
        searchById();
    }

    /** Asks for ids and shows each place found, until the user presses Enter. */
    private void searchById() {
        while (true) {
            out.println();
            out.print("Place id to search, for example way/1368168053 (Enter to go back): ");
            String id = in.hasNextLine() ? in.nextLine().trim() : "";
            if (id.isEmpty()) {
                return;
            }
            Optional<IndoorFeature> found = places.findById(id);
            if (found.isPresent()) {
                printPlace(found.get());
            } else {
                out.println("Place not found: " + id);
            }
        }
    }

    /** Shows every piece of data kept for a place (AC2). */
    private void printPlace(IndoorFeature place) {
        out.println("Place " + place.getId());
        out.println("  Indoor:     " + place.getIndoor());
        out.println("  Name:       " + orDash(place.getName()));
        out.println("  Levels:     " + levels(place.getLevels()) + " (main level " + level(place.getMainLevel()) + ")");
        out.println("  Amenity:    " + orDash(place.getAmenity()));
        out.println("  Shop:       " + orDash(place.getShop()));
        out.println(String.format(Locale.ROOT, "  Location:   [%.7f, %.7f, %s m]",
                place.getLocation().longitude(), place.getLocation().latitude(), level(place.getAltitude())));
        out.println("  Properties (" + place.getProperties().size() + "):");
        for (Map.Entry<String, String> property : place.getProperties().entrySet()) {
            out.println("    " + property.getKey() + " = " + property.getValue());
        }
    }

    private static String orDash(String text) {
        return text == null ? "-" : text;
    }

    /** The levels without ".0" for whole levels, for example "-2, 0, 0.5, 1". */
    private static String levels(List<Double> levels) {
        StringBuilder text = new StringBuilder();
        for (Double level : levels) {
            text.append(text.length() == 0 ? "" : ", ").append(level(level));
        }
        return text.toString();
    }

    /** A number without ".0" when it is whole: 0.0 → "0", 0.5 → "0.5", -10.0 → "-10". */
    private static String level(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
