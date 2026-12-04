package com.example.appthree.ui;

import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;
import com.example.navigation.cable.CablePart;
import com.example.navigation.cable.CablePlan;
import com.example.navigation.cable.CablePlanCsvWriter;
import com.example.navigation.cable.CablePlanner;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Option of the Planning application for USEI14: the cable infrastructure with the least total length.
 *
 * <p>Asks which graph to use (A1), prints the summary (AC3, AC4), saves the full plan in a CSV file and, if the
 * System Planner answers {@code y}, prints every chosen segment (D7). Input and output are injected so that it
 * can be tested without a keyboard.</p>
 */
public class CablePlanUI {

    static final String INVALID_GRAPH = "Invalid option! Choose 1 or 2.";

    private final BufferedReader in;
    private final PrintStream out;
    private final Path csvFile;

    public CablePlanUI(BufferedReader in, PrintStream out, Path csvFile) {
        this.in = in;
        this.out = out;
        this.csvFile = csvFile;
    }

    /**
     * Runs the option on the loaded navigation graph (AC1).
     *
     * @param nav the graph loaded by option 1, or null if none was loaded yet (D10)
     */
    public void run(NavigationGraph nav) {
        if (nav == null) {
            out.println(CablePlanner.NOT_LOADED);
            return;
        }
        out.print("Graph: 1 Reference graph (largest part), 2 Original graph (all parts) [1]: ");
        String answer = readLine();
        if (answer == null) {
            return;
        }
        boolean original;
        switch (answer.trim()) {
            case "", "1" -> original = false;
            case "2" -> original = true;
            default -> {
                out.println(INVALID_GRAPH);
                return;
            }
        }

        Graph<NavVertex, NavEdge> graph = original ? nav.originalGraph() : nav.referenceGraph();
        CablePlan plan = CablePlanner.plan(graph);
        printSummary(plan, original ? "original graph" : "reference graph", nav.connections(graph));
        save(plan);

        out.print("Show every chosen segment? (y/n): ");
        String show = readLine();
        if (show != null && show.trim().equalsIgnoreCase("y")) {
            printSegments(plan);
        }
    }

    /** Summary of the plan: segments chosen, parts, total length and the length of each part (AC3, AC4). */
    private void printSummary(CablePlan plan, String graphName, int segmentsInGraph) {
        out.println("Cable plan (" + graphName + ")");
        out.println("Segments chosen: " + plan.segments().size() + " of " + segmentsInGraph);
        out.println("Parts: " + plan.numberOfParts());
        out.println(String.format(Locale.ROOT, "Total length: %.2f m", plan.totalLengthM()));
        for (int i = 0; i < plan.parts().size(); i++) {
            CablePart part = plan.parts().get(i);
            out.println(String.format(Locale.ROOT, "  Part %d: %d vertices, %d segments, %.2f m", i + 1,
                    part.vertices().size(), part.segments().size(), part.lengthM()));
        }
    }

    /** Saves the full plan in the CSV file (D7); a failure is reported and the option goes on. */
    private void save(CablePlan plan) {
        try {
            CablePlanCsvWriter.write(plan, csvFile);
            out.println("The full plan was saved in " + csvFile + ".");
        } catch (IOException e) {
            out.println("Error: the plan could not be saved in " + csvFile + " (" + e.getMessage() + ").");
        }
    }

    /** Every chosen segment with its part, its two vertices, its length and its spaces (AC4). */
    private void printSegments(CablePlan plan) {
        for (int i = 0; i < plan.parts().size(); i++) {
            for (NavEdge segment : plan.parts().get(i).segments()) {
                out.println(String.format(Locale.ROOT, "  Part %d  E%d  V%d - V%d  %.2f m  (%s)", i + 1,
                        segment.edgeId(), segment.vertexA(), segment.vertexB(), segment.distanceM(),
                        String.join(", ", segment.spaceIds())));
            }
        }
    }

    /** Next line of the input, or null when the input ends. */
    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
