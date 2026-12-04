package com.example.appthree.ui;

import com.example.navigation.ComponentInfo;
import com.example.navigation.DataIssue;
import com.example.navigation.NavLocation;
import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReadException;
import com.example.navigation.NavigationReader;
import com.example.navigation.RemovalReport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Text menu of the Planning application, used by the System Planner.
 *
 * <p>Option 1 loads the navigation graph of a dataset (USEI11). The graph stays loaded in this object, so
 * the options of the next user stories (USEI14 to USEI16) ask {@link #navigationGraph()} and all work on the
 * same reference map (AC9). Input and output are injected so that the menu can be tested without a keyboard.</p>
 */
public class PlanningConsoleUI {

    /** Feature flag of the loading of the navigation graph (USEI11). Enabled by default, like the other flags. */
    public static final String NAVIGATION_FLAG = "feature.navigationGraph";

    /** Feature flag of the cable plan (USEI14). Enabled by default, like the other flags. */
    public static final String CABLE_PLAN_FLAG = "feature.cablePlan";

    static final String INVALID_OPTION = "Invalid option! Please try again.";
    static final String NOT_AVAILABLE = "This feature is not available yet.";
    static final String GOODBYE = "Goodbye!";

    /** Folder of the three datasets: {@code small}, {@code medium} and {@code large}. */
    static final String DEFAULT_DATA_ROOT = "data/esinf";

    /** File with the full cable plan of USEI14 (D7). */
    static final String DEFAULT_CABLE_PLAN_FILE = "output/usei14-cable-plan.csv";

    private final BufferedReader in;
    private final PrintStream out;
    private final Path dataRoot;
    private final Path cablePlanFile;
    private NavigationGraph navigationGraph;

    public PlanningConsoleUI(InputStream in, PrintStream out) {
        this(in, out, Path.of(DEFAULT_DATA_ROOT));
    }

    public PlanningConsoleUI(InputStream in, PrintStream out, Path dataRoot) {
        this(in, out, dataRoot, Path.of(DEFAULT_CABLE_PLAN_FILE));
    }

    public PlanningConsoleUI(InputStream in, PrintStream out, Path dataRoot, Path cablePlanFile) {
        this.in = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
        this.dataRoot = dataRoot;
        this.cablePlanFile = cablePlanFile;
    }

    /**
     * The graph loaded by option 1, for the other planning features (AC9).
     *
     * @return the navigation graph, or empty if none was loaded yet ("Load the navigation graph first.")
     */
    public Optional<NavigationGraph> navigationGraph() {
        return Optional.ofNullable(navigationGraph);
    }

    /** Shows the menu until the user chooses 0 or the input ends. */
    public void start() {
        while (true) {
            out.println();
            out.println("=== Planning ===");
            out.println("1. Load the navigation graph");
            out.println("2. Plan the cable infrastructure");
            out.println("0. Exit");
            out.print("Option: ");
            String option = readLine();
            if (option == null || option.trim().equals("0")) {
                out.println(GOODBYE);
                return;
            }
            switch (option.trim()) {
                case "1" -> loadNavigationGraph();
                case "2" -> planCables();
                default -> out.println(INVALID_OPTION);
            }
        }
    }

    // ------------------------------------------------------------------ option 1

    private void loadNavigationGraph() {
        if ("false".equalsIgnoreCase(System.getProperty(NAVIGATION_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        out.print("Dataset: 1 Small, 2 Medium, 3 Large, or the path of a folder with the five files [1]: ");
        String answer = readLine();
        if (answer == null) {
            return;
        }
        Path folder = switch (answer.trim()) {
            case "", "1" -> dataRoot.resolve("small");
            case "2" -> dataRoot.resolve("medium");
            case "3" -> dataRoot.resolve("large");
            default -> {
                try {
                    yield Path.of(answer.trim());
                } catch (InvalidPathException e) {
                    out.println("Error: '" + answer.trim() + "' is not a valid folder name.");
                    yield null;
                }
            }
        };
        if (folder == null) {
            return;
        }

        NavigationGraph loaded;
        try {
            loaded = NavigationGraph.from(NavigationReader.read(folder));
        } catch (NavigationReadException e) {
            out.println("Error: " + e.getMessage());
            return;
        }
        navigationGraph = loaded;
        print(loaded, folder);
    }

    // ------------------------------------------------------------------ option 2

    /** USEI14: the cable plan on the loaded graph, behind its feature flag (D8). */
    private void planCables() {
        if ("false".equalsIgnoreCase(System.getProperty(CABLE_PLAN_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new CablePlanUI(in, out, cablePlanFile).run(navigationGraph);
    }

    private void print(NavigationGraph nav, Path folder) {
        out.println("Navigation graph loaded from " + folder);

        List<DataIssue> issues = nav.issues();
        out.println("Invalid records and references: " + issues.size());
        for (DataIssue issue : issues) { // AC5: each invalid record and reference
            out.println("  " + issue);
        }

        List<ComponentInfo> parts = nav.components();
        out.println("Original graph: " + nav.originalGraph().numVertices() + " vertices, "
                + nav.connections(nav.originalGraph()) + " edges, " + parts.size() + " connected parts");
        for (ComponentInfo part : parts) { // AC6: every connected part
            out.println("  Part " + part.number() + ": " + part.vertices() + " vertices, " + part.edges()
                    + " edges, " + part.stations() + " robot stations");
        }

        List<String> unreachable = nav.unreachableSpaces();
        out.println("Spaces no robot station can reach: " + unreachable.size()
                + (unreachable.isEmpty() ? "" : " (" + String.join(", ", unreachable) + ")"));

        RemovalReport removal = nav.removal();
        out.println("Largest part kept (reference graph): " + nav.referenceGraph().numVertices() + " vertices, "
                + nav.connections(nav.referenceGraph()) + " edges, " + nav.spaces().size() + " spaces");
        out.println("Removed from the original graph:");
        out.println("  vertices:  " + describe(removal.vertices()));
        out.println("  edges:     " + describe(removal.edges()));
        out.println("  spaces:    " + describe(removal.spaces()));
        out.println("  locations: " + describe(removal.locations()));

        List<NavLocation> stations = nav.robotStations();
        out.println("Reference graph: " + stations.size() + " robot stations, " + nav.deliverySpots().size()
                + " delivery spots");
    }

    private static String describe(RemovalReport.Count count) {
        return String.format(Locale.ROOT, "%d of %d (%.2f%%)", count.removed(), count.original(),
                count.percentRemoved());
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
