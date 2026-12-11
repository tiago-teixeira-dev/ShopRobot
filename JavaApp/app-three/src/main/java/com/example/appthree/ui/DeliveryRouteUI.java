package com.example.appthree.ui;

import com.example.navigation.NavLocation;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;
import com.example.navigation.reduced.ReducedNavigationGraph;
import com.example.navigation.route.DeliveryRoute;
import com.example.navigation.route.DeliveryRoutePlanner;
import com.example.navigation.route.RouteResult;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Option 4 of the Planning application (USEI13): the delivery route of one sub-order, from a robot station through
 * the main entrance of every store to a delivery spot. It only reads and prints; the route is planned by
 * {@link DeliveryRoutePlanner} with the K measured in #376.
 */
public class DeliveryRouteUI {

    static final String LOAD_FIRST = "Load the navigation graph first.";

    private final BufferedReader in;
    private final PrintStream out;

    /**
     * Creates the option.
     *
     * @param in  the input of the menu
     * @param out the output of the menu
     */
    public DeliveryRouteUI(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /**
     * Lists the stations and the spots, asks the sub-order and prints its route (AC7), or why there is none (AC6).
     *
     * @param nav     the loaded navigation graph, or null if none was loaded
     * @param reduced its reduced graph, or null if none was built
     */
    public void run(NavigationGraph nav, ReducedNavigationGraph reduced) {
        if (nav == null || reduced == null) {
            out.println(LOAD_FIRST);
            return;
        }
        out.println("Robot stations: " + ids(nav.robotStations()));
        out.println("Delivery spots: " + ids(nav.deliverySpots()));
        out.print("Robot station (location ID): ");
        String station = readLine();
        out.print("Stores of the sub-order (space IDs separated by commas, e.g. S0044, S0098): ");
        String stores = readLine();
        out.print("Delivery spot (location ID): ");
        String spot = readLine();
        if (station == null || stores == null || spot == null) {
            return;
        }

        RouteResult result;
        try {
            result = new DeliveryRoutePlanner(nav, reduced, DeliveryRoutePlanner.K)
                    .plan(station.trim(), storeIds(stores), spot.trim());
        } catch (IllegalArgumentException e) {
            out.println("Error: " + e.getMessage());
            return;
        }
        if (result.optionalRoute().isEmpty()) {
            out.println("No route: " + result.noRouteReason());
            return;
        }
        print(result.route());
    }

    /** Prints the route (AC7). */
    private void print(DeliveryRoute route) {
        if (route.optimal()) {
            out.println("Optimal route (" + DeliveryRoutePlanner.K + " stores or fewer: exact method)");
        } else if (route.storeOrder().size() > DeliveryRoutePlanner.K) {
            out.println("Approximate route (more than " + DeliveryRoutePlanner.K + " stores: heuristic)");
        } else {                                             // bug B1: the table of the exact method did not fit
            out.println("Approximate route (not enough memory for the exact method with " + route.storeOrder().size()
                    + " stores: heuristic; for the exact route start the application with more heap, e.g. -Xmx6g)");
        }
        out.println("Store order: " + String.join(" -> ", route.storeOrder()));
        out.println(String.format(Locale.ROOT, "Total distance: %.2f m", route.distanceM()));
        out.println(String.format(Locale.ROOT, "Computation time: %.3f s", route.seconds()));
        out.println("Spaces crossed (" + route.spaces().size() + "): " + String.join(" -> ", route.spaces()));
        out.println("Points crossed (" + route.vertices().size() + "): " + route.vertices().stream()
                .map(NavVertex::id).map(String::valueOf).collect(Collectors.joining(" -> ")));
    }

    /** The ids of the locations, separated by commas. */
    private static String ids(List<NavLocation> locations) {
        return locations.stream().map(NavLocation::id).collect(Collectors.joining(", "));
    }

    /** The store ids typed, separated by commas or spaces. */
    private static List<String> storeIds(String line) {
        return Arrays.stream(line.split("[,\\s]+")).filter(id -> !id.isBlank()).toList();
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
