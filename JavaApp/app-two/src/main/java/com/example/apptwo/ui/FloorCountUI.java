package com.example.apptwo.ui;

import com.example.indoor.FloorCount;
import com.example.indoor.FloorCountTree;
import com.example.indoor.IndoorFeatureTree;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/** Back-office option with the number of each amenity and shop type on each floor (USEI08). */
public class FloorCountUI {

    static final String MAP_NOT_LOADED = "Load the map first (option 8).";
    static final String INVALID_LEVEL = "Invalid level.";

    private final Scanner in;
    private final PrintStream out;
    private final IndoorFeatureTree places;

    public FloorCountUI(Scanner in, PrintStream out, IndoorFeatureTree places) {
        this.in = in;
        this.out = out;
        this.places = places;
    }

    /** Builds the tree of counts from the places of option 8 and answers until the user goes back. */
    public void run() {
        if (places == null) {
            out.println(MAP_NOT_LOADED);
            return;
        }
        FloorCountTree stats = FloorCountTree.from(places);
        out.println(stats.size() + " count(s) in a balanced BST of height " + stats.height() + ".");
        while (true) {
            out.println();
            out.println("1 - Count of one type on one floor");
            out.println("2 - Report of one floor");
            out.println("3 - Full summary");
            out.println("0 - Back");
            out.print("Option: ");
            String choice = readLine();
            if (choice == null || choice.trim().equals("0")) {
                return;
            }
            switch (choice.trim()) {
                case "1" -> showOneCount(stats);
                case "2" -> showFloor(stats);
                case "3" -> printCounts(stats.inOrder(), true);
                default -> out.println("Invalid option! Please try again.");
            }
        }
    }

    /** Asks for the floor, the category and the type and shows how many there are (AC3). */
    private void showOneCount(FloorCountTree stats) {
        Double floor = readLevel();
        if (floor == null) {
            return;
        }
        out.print("Category (amenity or shop): ");
        String category = trimmed(readLine());
        out.print("Type: ");
        String type = trimmed(readLine());
        out.println("Count: " + stats.countOf(floor, category, type));
    }

    /** Asks for the floor and shows its counts and the total of each category (AC4). */
    private void showFloor(FloorCountTree stats) {
        Double floor = readLevel();
        if (floor == null) {
            return;
        }
        List<FloorCount> report = stats.floorReport(floor);
        if (report.isEmpty()) {
            out.println("No establishments on floor " + floor + ".");
            return;
        }
        printCounts(report, false);
        out.println("Total amenity: " + stats.categoryTotal(floor, FloorCount.AMENITY));
        out.println("Total shop: " + stats.categoryTotal(floor, FloorCount.SHOP));
    }

    /** One line per count; the floor is shown only in the full summary (AC5). */
    private void printCounts(List<FloorCount> counts, boolean withFloor) {
        for (FloorCount entry : counts) {
            String prefix = withFloor ? entry.getLevel() + " | " : "";
            out.println(prefix + entry.getCategory() + " | " + entry.getType() + " | " + entry.getCount());
        }
    }

    /** Reads a floor such as 1, -2 or 0.5; null and a message when it is not a number. */
    private Double readLevel() {
        out.print("Level: ");
        String text = readLine();
        try {
            return Double.parseDouble(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            out.println(INVALID_LEVEL);
            return null;
        }
    }

    /** The text without spaces at the ends, or null. */
    private static String trimmed(String text) {
        return text == null ? null : text.trim();
    }

    /** The next line, or null when the input ends. */
    private String readLine() {
        return in.hasNextLine() ? in.nextLine() : null;
    }
}
