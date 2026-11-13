package com.example.apptwo.ui;

import com.example.indoor.IndoorFeature;
import com.example.indoor.IndoorMapReader;
import com.example.indoor.IndoorPoint;
import com.example.indoor.IndoorRegionSearch;
import com.example.indoor.MapReadException;
import com.example.indoor.MapReadResult;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Back-office option that finds the amenities and shops of a type inside a 3D region (USEI09).
 *
 * <p>It loads the map, builds the search ({@link IndoorRegionSearch}) and then asks a type and two
 * opposite corners [longitude latitude altitude] until the user presses Enter. Each place found is
 * shown once, with its original longitude and latitude and the altitude of every level of it that
 * is inside the region (D12). This class only reads, calls the search and prints.</p>
 */
public class RegionSearchUI {

    /** Map file proposed when the user presses Enter without typing a path. */
    static final String DEFAULT_FILE = "data/export-norteshopping.geojson";

    private final Scanner in;
    private final PrintStream out;
    private final IndoorMapReader reader;

    /**
     * Creates the option.
     *
     * @param in     where the user's answers are read from (the menu's Scanner)
     * @param out    where the messages are written to
     * @param reader reads the map file
     */
    public RegionSearchUI(Scanner in, PrintStream out, IndoorMapReader reader) {
        this.in = in;
        this.out = out;
        this.reader = reader;
    }

    /** Asks for the map file, builds the search, then searches regions until the user presses Enter. */
    public void run() {
        String typed = readLine("Map file [" + DEFAULT_FILE + "]: ");
        Path file = Path.of(typed.isEmpty() ? DEFAULT_FILE : typed);

        MapReadResult result;
        try {
            result = reader.read(file);
        } catch (MapReadException e) {
            out.println("Error: " + e.getMessage());
            return;
        }
        IndoorRegionSearch search = new IndoorRegionSearch(result.features());

        out.println();
        out.println("Loaded " + search.getTree().size() + " establishment point(s) in "
                + search.getTree().nodeCount() + " node(s) of a balanced 3D tree of height "
                + search.getTree().height() + ".");
        if (!result.errors().isEmpty()) {
            out.println(result.errors().size() + " place(s) of the file could not be read (see option 8).");
        }
        out.println("Corners are: longitude latitude altitude, with the altitude in metres "
                + "(level 0 = 0 m, level 1 = 5 m, level -1 = -5 m).");
        searchRegions(search);
    }

    /** Asks a type and two corners and shows the places found, until the user presses Enter. */
    private void searchRegions(IndoorRegionSearch search) {
        while (true) {
            out.println();
            String type = readLine("Type (amenity or shop, for example restaurant; Enter to go back): ");
            if (type.isEmpty()) {
                return;
            }
            double[] cornerA = readCorner("Corner A (longitude latitude altitude): ");
            if (cornerA == null) {
                continue;
            }
            double[] cornerB = readCorner("Corner B (longitude latitude altitude): ");
            if (cornerB == null) {
                continue;
            }
            try {
                printPlaces(type, search.findPoints(type, cornerA, cornerB));
            } catch (IllegalArgumentException e) {
                out.println("Error: " + e.getMessage());
            }
        }
    }

    /** Shows one line per place, with the coordinates of its levels inside the region, then the total. */
    private void printPlaces(String type, List<IndoorPoint> points) {
        if (points.isEmpty()) {
            out.println("No places of type '" + type + "' found in the region.");
            return;
        }
        int places = 0;
        int i = 0;
        while (i < points.size()) {
            // the points come sorted by id and altitude: the points of one place are together
            IndoorFeature place = points.get(i).feature();
            StringBuilder coordinates = new StringBuilder();
            while (i < points.size() && points.get(i).feature() == place) {
                coordinates.append(coordinates.length() == 0 ? "" : " ").append(coordinate(place, points.get(i)));
                i++;
            }
            out.println("  " + place.getId() + " | " + (place.getName() == null ? "(no name)" : place.getName())
                    + " | amenity " + orDash(place.getAmenity()) + " | shop " + orDash(place.getShop())
                    + " | " + coordinates);
            places++;
        }
        out.println(places + " place(s) found.");
    }

    /** The original longitude and latitude of the place and the altitude of the point (D12). */
    private static String coordinate(IndoorFeature place, IndoorPoint point) {
        return String.format(Locale.ROOT, "[%.7f, %.7f, %s m]",
                place.getLocation().longitude(), place.getLocation().latitude(), number(point.z()));
    }

    /**
     * Reads a corner as 3 numbers separated by spaces or commas (brackets are allowed).
     *
     * @return the corner, or null after a clear message if it is not 3 numbers
     */
    private double[] readCorner(String prompt) {
        String typed = readLine(prompt);
        List<String> parts = new ArrayList<>();
        for (String part : typed.replace('[', ' ').replace(']', ' ').trim().split("[\\s,;]+")) {
            if (!part.isEmpty()) {
                parts.add(part);
            }
        }
        if (parts.size() == 3) {
            try {
                return new double[]{Double.parseDouble(parts.get(0)), Double.parseDouble(parts.get(1)),
                        Double.parseDouble(parts.get(2))};
            } catch (NumberFormatException e) {
                // falls through to the message below
            }
        }
        out.println("Invalid corner: '" + typed + "'. Type 3 numbers: longitude latitude altitude, "
                + "for example -8.6560 41.1800 0.");
        return null;
    }

    private String readLine(String prompt) {
        out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    private static String orDash(String text) {
        return text == null ? "-" : text;
    }

    /** A number without ".0" when it is whole: 0.0 → "0", 2.5 → "2.5", -10.0 → "-10". */
    private static String number(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
