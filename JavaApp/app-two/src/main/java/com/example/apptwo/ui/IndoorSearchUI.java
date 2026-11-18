package com.example.apptwo.ui;

import com.example.indoor.IndoorFeature;
import com.example.indoor.IndoorFeatureSearch;
import com.example.indoor.IndoorFeatureTree;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Back-office option that selects the places of an id range from the USEI06 tree and searches
 * them by name, start of name, or type with an optional level (USEI07).
 *
 * <p>It only reads the input and prints: the selection and the searches are done by
 * {@link IndoorFeatureSearch}.</p>
 */
public class IndoorSearchUI {

    static final String MAP_NOT_LOADED = "Load the map first (option 8).";
    static final String NO_PLACES = "No places found.";
    static final String INVALID_LEVEL = "Invalid level.";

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
    public IndoorSearchUI(Scanner in, PrintStream out, IndoorFeatureTree places) {
        this.in = in;
        this.out = out;
        this.places = places;
    }

    /** Asks for the id range, selects the places and searches them until the user goes back. */
    public void run() {
        if (places == null) {
            out.println(MAP_NOT_LOADED);
            return;
        }
        out.print("First id, for example way/1368109278: ");
        String fromId = readLine();
        out.print("Last id, for example way/1368168060: ");
        String toId = readLine();

        IndoorFeatureSearch search;
        try {
            search = IndoorFeatureSearch.select(places, fromId, toId);
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            return;
        }
        out.println(search.getSelected().size() + " place(s) selected.");
        searchLoop(search);
    }

    /** Shows the search menu until the user chooses 0 or the input ends. */
    private void searchLoop(IndoorFeatureSearch search) {
        while (true) {
            out.println();
            out.println("1 - Search by name");
            out.println("2 - Search by start of name");
            out.println("3 - Search by type (amenity or shop)");
            out.println("0 - Back");
            out.print("Option: ");
            String option = readLine();
            if (option == null || option.trim().equals("0")) {
                return;
            }
            try {
                switch (option.trim()) {
                    case "1" -> {
                        out.print("Name: ");
                        print(search.findByName(readLine()));
                    }
                    case "2" -> {
                        out.print("Start of name: ");
                        print(search.findByPrefix(readLine()));
                    }
                    case "3" -> searchByType(search);
                    default -> out.println("Invalid option! Please try again.");
                }
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }

    /** Asks for the type and the level (Enter for any level) and shows the places found. */
    private void searchByType(IndoorFeatureSearch search) {
        out.print("Type: ");
        String type = readLine();
        out.print("Level (Enter for any level): ");
        String levelText = readLine();

        if (levelText == null || levelText.isBlank()) {
            print(search.findByType(type));
            return;
        }
        double level;
        try {
            level = Double.parseDouble(levelText.trim());
        } catch (NumberFormatException e) {
            out.println(INVALID_LEVEL);
            return;
        }
        print(search.findByType(type, level));
    }

    /** Shows the number of places found and one line per place. */
    private void print(List<IndoorFeature> found) {
        if (found.isEmpty()) {
            out.println(NO_PLACES);
            return;
        }
        out.println(found.size() + " place(s) found.");
        for (IndoorFeature place : found) {
            out.println("  " + place);
        }
    }

    /** @return the next line, without trimming (the start of a name can end with a space), or null if the input ended */
    private String readLine() {
        return in.hasNextLine() ? in.nextLine() : null;
    }
}