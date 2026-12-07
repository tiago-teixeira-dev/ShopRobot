package com.example.appthree.ui;

import com.example.navigation.NavLocation;
import com.example.navigation.NavigationGraph;
import com.example.navigation.reduced.ReducedNavigationGraph;
import com.example.navigation.reduced.ReductionReport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Locale;
import java.util.Optional;

/**
 * Option 3 of the Planning application (USEI12): the sizes of the detailed and of the reduced graph (AC8), and
 * the shortest distance between two locations read from the distance matrix (AC6). It only reads and prints: the
 * reduced graph is built when the network is loaded (AC7).
 */
public class ReducedGraphUI {

    static final String LOAD_FIRST = "Load the navigation graph first.";

    private final BufferedReader in;
    private final PrintStream out;

    /**
     * Creates the option.
     *
     * @param in  the input of the menu
     * @param out the output of the menu
     */
    public ReducedGraphUI(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /**
     * Prints the sizes and the reduction, then asks pairs of location IDs until Enter. O(1) per distance.
     *
     * @param nav     the loaded navigation graph, or null if none was loaded
     * @param reduced its reduced graph, or null if none was built
     */
    public void run(NavigationGraph nav, ReducedNavigationGraph reduced) {
        if (nav == null || reduced == null) {
            out.println(LOAD_FIRST);
            return;
        }
        ReductionReport report = reduced.report();
        out.println("Detailed graph: " + report.detailedVertices() + " vertices, " + report.detailedEdges() + " edges");
        out.println("Reduced graph: " + report.reducedVertices() + " vertices, " + report.reducedEdges() + " edges");
        out.println(String.format(Locale.ROOT, "Vertex reduction: %.2f%%", report.vertexReductionPercent()));

        while (true) {
            out.print("Distance from location (ID, Enter to go back): ");
            Optional<NavLocation> from = readLocation(nav);
            if (from == null) {
                return;
            }
            if (from.isEmpty()) {
                continue;
            }
            out.print("To location: ");
            Optional<NavLocation> to = readLocation(nav);
            if (to == null) {
                return;
            }
            if (to.isEmpty()) {
                continue;
            }
            double distance = reduced.distance(nav.vertex(from.get().vertexId()), nav.vertex(to.get().vertexId()));
            String id = from.get().id() + " to " + to.get().id();
            out.println(Double.isInfinite(distance)
                    ? "No path from " + id + "."
                    : String.format(Locale.ROOT, "Shortest distance from %s: %.2f m", id, distance));
        }
    }

    /**
     * Reads a location ID of the reference graph.
     *
     * @param nav the navigation graph
     * @return null on Enter or at the end of the input; empty (after a message) for an unknown ID
     */
    private Optional<NavLocation> readLocation(NavigationGraph nav) {
        String id = readLine();
        if (id == null || id.isBlank()) {
            return null;
        }
        for (NavLocation location : nav.locations()) {
            if (location.id().equals(id.trim())) {
                return Optional.of(location);
            }
        }
        out.println("Unknown location: " + id.trim());
        return Optional.empty();
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
