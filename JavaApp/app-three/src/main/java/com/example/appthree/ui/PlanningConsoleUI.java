package com.example.appthree.ui;

import com.example.navigation.ComponentInfo;
import com.example.navigation.DataIssue;
import com.example.navigation.NavLocation;
import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReadException;
import com.example.navigation.NavigationReader;
import com.example.navigation.RemovalReport;
import com.example.navigation.reduced.NavigationReducer;
import com.example.navigation.reduced.ReducedNavigationGraph;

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
 * same reference map (AC9). The reduced graph of USEI12 is built at the same time and kept with it
 * ({@link #reducedGraph()}). Input and output are injected so that the menu can be tested without a keyboard.</p>
 */
public class PlanningConsoleUI {

    /** Feature flag of the loading of the navigation graph (USEI11). Enabled by default, like the other flags. */
    public static final String NAVIGATION_FLAG = "feature.navigationGraph";

    public static final String CABLE_PLAN_FLAG = "feature.cablePlan";

    /** Feature flag of the reduced graph and its distance matrix (USEI12), built when the network is loaded. */
    public static final String REDUCED_GRAPH_FLAG = "feature.reducedGraph";

    /** Feature flag of the delivery route of a sub-order (USEI13). */
    public static final String DELIVERY_ROUTE_FLAG = "feature.deliveryRoute";

    /** Feature flag of the night cleaning route of a space (USEI16). */
    public static final String NIGHT_CLEANING_FLAG = "feature.nightCleaning";

    /** Feature flag of the maximum flow between two spaces (USEI15). */
    public static final String MAX_FLOW_FLAG = "feature.maxFlow";

    static final String INVALID_OPTION = "Invalid option! Please try again.";
    static final String NOT_AVAILABLE = "This feature is not available yet.";
    static final String GOODBYE = "Goodbye!";

    /** Folder of the three datasets: {@code small}, {@code medium} and {@code large}. */
    static final String DEFAULT_DATA_ROOT = "data/esinf";

    static final String DEFAULT_CABLE_PLAN_FILE = "output/usei14-cable-plan.csv";

    static final String DEFAULT_CLEANING_ROUTE_FILE = "output/usei16-cleaning-route.csv";

    private final BufferedReader in;
    private final PrintStream out;
    private final Path dataRoot;
    private final Path cablePlanFile;
    private final Path cleaningRouteFile;
    private NavigationGraph navigationGraph;
    private ReducedNavigationGraph reducedGraph;

    public PlanningConsoleUI(InputStream in, PrintStream out) {
        this(in, out, Path.of(DEFAULT_DATA_ROOT));
    }

    public PlanningConsoleUI(InputStream in, PrintStream out, Path dataRoot) {
        this(in, out, dataRoot, Path.of(DEFAULT_CABLE_PLAN_FILE));
    }

    public PlanningConsoleUI(InputStream in, PrintStream out, Path dataRoot, Path cablePlanFile) {
        this(in, out, dataRoot, cablePlanFile, Path.of(DEFAULT_CLEANING_ROUTE_FILE));
    }

    public PlanningConsoleUI(InputStream in, PrintStream out, Path dataRoot, Path cablePlanFile,
                             Path cleaningRouteFile) {
        this.in = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
        this.dataRoot = dataRoot;
        this.cablePlanFile = cablePlanFile;
        this.cleaningRouteFile = cleaningRouteFile;
    }

    /**
     * The graph loaded by option 1, for the other planning features (AC9).
     *
     * @return the navigation graph, or empty if none was loaded yet ("Load the navigation graph first.")
     */
    public Optional<NavigationGraph> navigationGraph() {
        return Optional.ofNullable(navigationGraph);
    }

    /**
     * The reduced graph and its distance matrix (USEI12), built when the network was loaded and kept while it does
     * not change (AC7), for the delivery routes of USEI13.
     *
     * @return the reduced graph, or empty if no network was loaded or the feature is off
     */
    public Optional<ReducedNavigationGraph> reducedGraph() {
        return Optional.ofNullable(reducedGraph);
    }

    /** Shows the menu until the user chooses 0 or the input ends. */
    public void start() {
        while (true) {
            out.println();
            out.println("=== Planning ===");
            out.println("1. Load the navigation graph");
            out.println("2. Plan the cable infrastructure");
            out.println("3. Reduced graph and distance matrix");
            out.println("4. Delivery route of a sub-order");
            out.println("5. Maximum flow between two spaces");
            out.println("6. Night cleaning route of a space");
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
                case "3" -> showReducedGraph();
                case "4" -> planDeliveryRoute();
                case "5" -> computeMaxFlow();
                case "6" -> planNightCleaning();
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
        reducedGraph = null;                           // a new network: the old reduced graph no longer applies
        print(loaded, folder);
        buildReducedGraph(loaded);
    }

    /**
     * Builds the reduced graph and its matrix of USEI12 right after the network is loaded (AC7), unless its feature
     * flag is off. Complexity: O(R x E_r log V) for the links plus O(R x (E_R + R) log R) for the matrix (see
     * {@link NavigationReducer}); about 2 s for Small and 1.5 minutes for Large (#368).
     *
     * @param nav the network just loaded
     */
    private void buildReducedGraph(NavigationGraph nav) {
        if ("false".equalsIgnoreCase(System.getProperty(REDUCED_GRAPH_FLAG, "true"))) {
            return;
        }
        out.println("Building the reduced graph and the distance matrix (about 1.5 minutes for the Large dataset)...");
        long start = System.nanoTime();
        reducedGraph = NavigationReducer.reduce(nav);
        out.println(String.format(Locale.ROOT, "Reduced graph ready in %.1f s.", (System.nanoTime() - start) / 1e9));
    }

    // ------------------------------------------------------------------ option 3

    /** Shows the reduced graph of USEI12, unless its feature flag is off. */
    private void showReducedGraph() {
        if ("false".equalsIgnoreCase(System.getProperty(REDUCED_GRAPH_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new ReducedGraphUI(in, out).run(navigationGraph, reducedGraph);
    }

    // ------------------------------------------------------------------ option 4

    /**
     * Plans the delivery route of a sub-order (USEI13) over the reduced graph of USEI12, unless its feature flag is
     * off. Complexity: O(2^m · m²) up to K stores (Held-Karp), O(m²) per 2-opt pass above K, plus one Dijkstra on the
     * detailed graph per leg of the route.
     */
    private void planDeliveryRoute() {
        if ("false".equalsIgnoreCase(System.getProperty(DELIVERY_ROUTE_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new DeliveryRouteUI(in, out).run(navigationGraph, reducedGraph);
    }

    // ------------------------------------------------------------------ option 5

    /**
     * Computes the maximum robot flow between two spaces (USEI15) on the loaded graph, unless its feature flag
     * is off (D9). Complexity: O(n + m) to build the network plus O(V · E²) for the flow (see {@code MaxFlow}).
     */
    private void computeMaxFlow() {
        if ("false".equalsIgnoreCase(System.getProperty(MAX_FLOW_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new MaxFlowUI(in, out).run(navigationGraph);
    }

    // ------------------------------------------------------------------ option 6

    /**
     * Plans the night cleaning route of a space (USEI16) on the loaded graph, unless its feature flag is off.
     * Complexity: O((V + E) log V + k (Vs + Es) log Vs) (see {@code CleaningRoutePlanner}).
     */
    private void planNightCleaning() {
        if ("false".equalsIgnoreCase(System.getProperty(NIGHT_CLEANING_FLAG, "true"))) {
            out.println(NOT_AVAILABLE);
            return;
        }
        new CleaningRouteUI(in, out, cleaningRouteFile).run(navigationGraph);
    }

    // ------------------------------------------------------------------ option 2

    /**
     * Runs the cable plan of USEI14 on the loaded graph, unless its feature flag is off.
     * Complexity: O(E log E + V log V).
     */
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