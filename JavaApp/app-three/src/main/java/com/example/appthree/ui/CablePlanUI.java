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
 * Option 2 of the Planning application (USEI14): the cable infrastructure with the least total length.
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
     * Asks the graph (reference or original), prints the summary, saves the CSV and, on y, prints every chosen
     * segment; with no graph loaded it asks to load it first. Complexity: O(E log E + V log V) (the plan).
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

    /**
     * Prints the segments chosen, the number of parts, the total length and the length of each part.
     * Complexity: O(V).
     */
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

    /** Saves the plan in the CSV file and reports an error without stopping if it cannot. Complexity: O(V). */
    private void save(CablePlan plan) {
        try {
            CablePlanCsvWriter.write(plan, csvFile);
            out.println("The full plan was saved in " + csvFile + ".");
        } catch (IOException e) {
            out.println("Error: the plan could not be saved in " + csvFile + " (" + e.getMessage() + ").");
        }
    }

    /** Prints every chosen segment with its part, vertices, length and spaces. Complexity: O(V). */
    private void printSegments(CablePlan plan) {
        for (int i = 0; i < plan.parts().size(); i++) {
            for (NavEdge segment : plan.parts().get(i).segments()) {
                out.println(String.format(Locale.ROOT, "  Part %d  E%d  V%d - V%d  %.2f m  (%s)", i + 1,
                        segment.edgeId(), segment.vertexA(), segment.vertexB(), segment.distanceM(),
                        String.join(", ", segment.spaceIds())));
            }
        }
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
