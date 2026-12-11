package com.example.appthree.ui;

import com.example.navigation.NavLocation;
import com.example.navigation.NavSpace;
import com.example.navigation.NavigationGraph;
import com.example.navigation.cleaning.CleaningRoute;
import com.example.navigation.cleaning.CleaningRouteCsvWriter;
import com.example.navigation.cleaning.CleaningRoutePlanner;
import com.example.navigation.cleaning.NoCleaningRouteException;
import com.example.navigation.cleaning.RouteStep;
import com.example.navigation.cleaning.SpaceMesh;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Option 6 of the Planning application (USEI16): the night cleaning route of one space for one robot.
 */
public class CleaningRouteUI {

    static final String NOT_LOADED = "Load the navigation graph first.";
    static final String INVALID_NUMBER = "Invalid option! Choose a number from 1 to %d, or Enter to go back.";

    private final BufferedReader in;
    private final PrintStream out;
    private final Path csvFile;

    public CleaningRouteUI(BufferedReader in, PrintStream out, Path csvFile) {
        this.in = in;
        this.out = out;
        this.csvFile = csvFile;
    }

    /**
     * Lists the spaces with segments and the robot stations, asks one of each by number, prints the summary, saves
     * the CSV and, on y, prints every step (AC1, AC5); with no graph loaded it asks to load it first.
     * Complexity: O(S (Vs + Es)) for the list plus the plan (see {@link CleaningRoutePlanner#plan}).
     */
    public void run(NavigationGraph nav) {
        if (nav == null) {
            out.println(NOT_LOADED);
            return;
        }
        List<NavSpace> spaces = spacesWithSegments(nav);
        out.println("Spaces with segments to clean:");
        for (int i = 0; i < spaces.size(); i++) {
            out.println(String.format(Locale.ROOT, "  %d. %s", i + 1, describe(spaces.get(i))));
        }
        int space = choose("Space number (Enter to go back): ", spaces.size());
        if (space < 0) {
            return;
        }
        List<NavLocation> stations = nav.robotStations();
        out.println("Robot stations:");
        for (int i = 0; i < stations.size(); i++) {
            NavLocation station = stations.get(i);
            out.println(String.format(Locale.ROOT, "  %d. %s (V%d, space %s)", i + 1, station.id(),
                    station.vertexId(), station.spaceId()));
        }
        int station = choose("Station number (Enter to go back): ", stations.size());
        if (station < 0) {
            return;
        }

        NavSpace chosen = spaces.get(space);
        CleaningRoute route;
        try {
            route = CleaningRoutePlanner.plan(nav, chosen.id(), stations.get(station).id());
        } catch (NoCleaningRouteException e) {
            out.println(e.getMessage());
            return;
        }
        printSummary(route, chosen);
        save(route);
        out.print("Show the whole route? (y/n): ");
        String show = readLine();
        if (show != null && show.trim().equalsIgnoreCase("y")) {
            printSteps(route);
        }
    }

    /** Returns the spaces whose map has at least one segment, in the order of the file. Complexity: O(S (Vs + Es)). */
    private static List<NavSpace> spacesWithSegments(NavigationGraph nav) {
        List<NavSpace> spaces = new ArrayList<>();
        for (NavSpace space : nav.spaces()) {
            if (!SpaceMesh.of(nav.internalMapOf(space.id())).edges().isEmpty()) {
                spaces.add(space);
            }
        }
        return spaces;
    }

    /** Returns the id, the name (if any) and the type of a space. Complexity: O(1). */
    private static String describe(NavSpace space) {
        String name = space.name() == null || space.name().isBlank() ? "" : " " + space.name();
        return space.id() + name + " (" + space.type() + ")";
    }

    /**
     * Asks a number from 1 to max until it is valid; returns its index, or -1 for Enter or the end of the input.
     * Complexity: O(1) per answer.
     */
    private int choose(String prompt, int max) {
        while (true) {
            out.print(prompt);
            String answer = readLine();
            if (answer == null || answer.isBlank()) {
                return -1;
            }
            try {
                int number = Integer.parseInt(answer.trim());
                if (number >= 1 && number <= max) {
                    return number - 1;
                }
            } catch (NumberFormatException e) {
                // falls through to the message
            }
            out.println(String.format(Locale.ROOT, INVALID_NUMBER, max));
        }
    }

    /** Prints the entrance and the length of each part of the route (D9). Complexity: O(n) steps. */
    private void printSummary(CleaningRoute route, NavSpace space) {
        out.println("Night cleaning route of space " + describe(space) + " from station " + route.station().id());
        out.println(String.format(Locale.ROOT, "Nearest entrance: %s at V%d, %.2f m from the station",
                route.entrance().id(), route.entrance().vertexId(), route.wayOutLengthM()));
        out.println(String.format(Locale.ROOT, "To the entrance: %d segments, %.2f m",
                route.wayOut().size(), route.wayOutLengthM()));
        out.println(String.format(Locale.ROOT, "Cleaning:        %d segments, %.2f m (%d repeated, %.2f m repeated)",
                route.tour().size(), route.tourLengthM(), route.repeatedSteps(), route.repeatedLengthM()));
        out.println(String.format(Locale.ROOT, "Back to station: %d segments, %.2f m",
                route.wayBack().size(), route.wayBackLengthM()));
        int total = route.wayOut().size() + route.tour().size() + route.wayBack().size();
        out.println(String.format(Locale.ROOT, "Total:           %d segments, %.2f m", total, route.totalLengthM()));
    }

    /** Saves the route in the CSV file and reports an error without stopping if it cannot. Complexity: O(n) steps. */
    private void save(CleaningRoute route) {
        try {
            CleaningRouteCsvWriter.write(route, csvFile);
            out.println("The full route was saved in " + csvFile + ".");
        } catch (IOException e) {
            out.println("Error: the route could not be saved in " + csvFile + " (" + e.getMessage() + ").");
        }
    }

    /** Prints every step in three blocks, numbered in the order the robot walks them (AC5). Complexity: O(n) steps. */
    private void printSteps(CleaningRoute route) {
        int order = 1;
        order = printBlock("To the entrance:", route.wayOut(), order);
        order = printBlock("Cleaning:", route.tour(), order);
        printBlock("Back to the station:", route.wayBack(), order);
    }

    /** Prints one block and returns the next order number. Complexity: O(n) steps. */
    private int printBlock(String title, List<RouteStep> steps, int order) {
        out.println(title);
        for (RouteStep step : steps) {
            out.println(String.format(Locale.ROOT, "  %d  V%d -> V%d  %.2f m  %s%s", order++, step.fromVertex(),
                    step.toVertex(), step.lengthM(), String.join(", ", step.edge().spaceIds()),
                    step.repeated() ? " (repeated)" : ""));
        }
        return order;
    }

    /** Returns the next line of the input, or null when it ends. Complexity: O(1). */
    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
