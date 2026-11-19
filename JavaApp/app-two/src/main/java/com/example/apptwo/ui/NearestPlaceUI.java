package com.example.apptwo.ui;

import com.example.indoor.IndoorFeatureTree;
import com.example.indoor.IndoorNearestSearch;
import com.example.indoor.NearestPlace;
import com.example.indoor.PlaceCategory;

import java.io.PrintStream;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

/**
 * Back-office option that finds the nearest amenity or shop of a type to a position, on any level (USEI10).
 *
 * <p>It uses the places loaded by option 8 (USEI06) and only reads the input and prints:
 * the search is done by {@link IndoorNearestSearch}.</p>
 */
public class NearestPlaceUI {

    static final String MAP_NOT_LOADED = "Load the map first (option 8).";
    static final String INVALID_CATEGORY = "Invalid category: choose 1, 2 or 3.";
    static final String INVALID_POSITION = "Invalid position: type longitude, latitude and altitude in metres, separated by spaces.";

    private final Scanner in;
    private final PrintStream out;
    private final IndoorFeatureTree places;

    /**
     * Creates the option.
     *
     * @param in     where the user's answers are read from (the menu's Scanner)
     * @param out    where the messages are written to
     * @param places the tree loaded by option 8 (USEI06), or null if the map was not loaded
     */
    public NearestPlaceUI(Scanner in, PrintStream out, IndoorFeatureTree places) {
        this.in = in;
        this.out = out;
        this.places = places;
    }

    /** Builds the search once, then asks for searches until the user presses Enter at the type. */
    public void run() {
        if (places == null) {
            out.println(MAP_NOT_LOADED);
            return;
        }
        IndoorNearestSearch search = IndoorNearestSearch.of(places.inOrder());
        out.println("Loaded " + search.getTree().size() + " establishment point(s) in a balanced 3D tree.");

        while (true) {
            out.println();
            out.print("Type, for example restaurant (Enter to go back): ");
            String type = readLine();
            if (type == null || type.isBlank()) {
                return;
            }
            out.print("Category (1 - amenity, 2 - shop, 3 - both): ");
            PlaceCategory category = category(readLine());
            if (category == null) {
                out.println(INVALID_CATEGORY);
                continue;
            }
            out.print("Your position [longitude latitude altitude in metres], for example -8.6555 41.1805 0: ");
            double[] position = position(readLine());
            if (position == null) {
                out.println(INVALID_POSITION);
                continue;
            }
            try {
                print(type.trim(), search.find(position, type, category));
            } catch (IllegalArgumentException e) {
                out.println("Error: " + e.getMessage());
            }
        }
    }

    /** Shows the nearest place, or a message when there is none. */
    private void print(String type, Optional<NearestPlace> found) {
        if (found.isEmpty()) {
            out.println("No place of type " + type + " found.");
            return;
        }
        NearestPlace nearest = found.get();
        out.println("Nearest: " + nearest.place());
        out.println(String.format(Locale.ROOT, "  at the level of altitude %s m, %.2f m away",
                number(nearest.altitude()), nearest.distance()));
    }

    /** @return the category of the option typed, or null if it is not 1, 2 or 3 */
    private static PlaceCategory category(String option) {
        if (option == null) {
            return null;
        }
        return switch (option.trim()) {
            case "1" -> PlaceCategory.AMENITY;
            case "2" -> PlaceCategory.SHOP;
            case "3" -> PlaceCategory.BOTH;
            default -> null;
        };
    }

    /** @return the 3 numbers of the position, or null if the text is not 3 numbers */
    private static double[] position(String text) {
        if (text == null) {
            return null;
        }
        String[] parts = text.trim().split("\\s+");
        if (parts.length != 3) {
            return null;
        }
        double[] values = new double[3];
        try {
            for (int i = 0; i < 3; i++) {
                values[i] = Double.parseDouble(parts[i]);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return values;
    }

    /** A number without ".0" when it is whole: 5.0 → "5", 2.5 → "2.5". */
    private static String number(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    /** @return the next line, or null if the input ended */
    private String readLine() {
        return in.hasNextLine() ? in.nextLine() : null;
    }
}