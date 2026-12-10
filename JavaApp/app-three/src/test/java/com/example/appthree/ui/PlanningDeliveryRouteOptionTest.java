package com.example.appthree.ui;

import com.example.navigation.NavSpace;
import com.example.navigation.NavigationGraph;
import com.example.navigation.route.DeliveryRoute;
import com.example.navigation.route.DeliveryRoutePlanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI13 (#377): option 4 of the Planning menu, the delivery route of a sub-order, with the Small dataset.
 * Maven runs these tests inside {@code JavaApp/app-three}.
 */
class PlanningDeliveryRouteOptionTest {

    private static final Path DATA = Path.of("..", "data", "esinf");

    private PlanningConsoleUI ui;

    @AfterEach
    void clearFlag() {
        System.clearProperty(PlanningConsoleUI.DELIVERY_ROUTE_FLAG);
    }

    /** Runs the menu with the given input and returns what was printed. */
    private String run(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ui = new PlanningConsoleUI(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), DATA);
        ui.start();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /** Loads Small (option 1, dataset 1), then option 4 with the given station, stores and spot. */
    private String route(String station, String stores, String spot) {
        return run("1\n1\n4\n" + station + "\n" + stores + "\n" + spot + "\n0\n");
    }

    /** The route the planner gives for the same sub-order, to compare with what the option prints. */
    private DeliveryRoute expected(String station, List<String> stores, String spot) {
        NavigationGraph nav = ui.navigationGraph().orElseThrow();
        return new DeliveryRoutePlanner(nav, ui.reducedGraph().orElseThrow(), DeliveryRoutePlanner.K)
                .plan(station, stores, spot).route();
    }

    @Test
    @DisplayName("Given no graph loaded, when option 4 is chosen, then 'Load the navigation graph first.'")
    void givenNoGraphLoaded_whenOption4_thenAskToLoadFirst() {
        String output = run("4\n0\n");

        assertTrue(output.contains("4. Delivery route of a sub-order"), output);
        assertTrue(output.contains("Load the navigation graph first."), output);
    }

    @Test
    @DisplayName("Given the feature flag off, when option 4 is chosen, then 'This feature is not available yet.'")
    void givenFlagOff_whenOption4_thenNotAvailable() {
        System.setProperty(PlanningConsoleUI.DELIVERY_ROUTE_FLAG, "false");

        String output = run("4\n0\n");

        assertTrue(output.contains(PlanningConsoleUI.NOT_AVAILABLE), output);
        assertFalse(output.contains("Robot station (location ID)"), output);
    }

    @Test
    @DisplayName("AC2 AC5 AC7 Given two stores, when option 4 is used, then the optimal route: order, distance, time, spaces and points")
    void givenTwoStores_whenOption4_thenOptimalRoute() {
        String output = route("STATION_L-4", "S0044, S0098", "DELIVERY_L-3");

        DeliveryRoute expected = expected("STATION_L-4", List.of("S0044", "S0098"), "DELIVERY_L-3");
        assertTrue(output.contains("Robot stations: STATION_L-4"), "the stations are listed\n" + output);
        assertTrue(output.contains("Optimal route"), output);
        assertTrue(output.contains("Store order: " + String.join(" -> ", expected.storeOrder())), output);
        assertTrue(output.contains(String.format(Locale.ROOT, "Total distance: %.2f m", expected.distanceM())),
                output);
        assertTrue(output.contains("Computation time: "), output);
        assertTrue(output.contains("Spaces crossed (" + expected.spaces().size() + "): "
                + String.join(" -> ", expected.spaces())), output);
        assertTrue(output.contains("Points crossed (" + expected.vertices().size() + "): "), output);
    }

    @Test
    @DisplayName("AC2 Given more than K stores, when option 4 is used, then an approximate route")
    void givenMoreThanKStores_whenOption4_thenApproximateRoute() {
        run("1\n1\n0\n");
        List<String> stores = new ArrayList<>();
        NavigationGraph nav = ui.navigationGraph().orElseThrow();
        for (NavSpace space : nav.spaces()) {
            if ("store".equals(space.type()) && nav.mainEntranceOf(space.id()).isPresent()
                    && stores.size() <= DeliveryRoutePlanner.K) {
                stores.add(space.id());
            }
        }

        String output = route("STATION_L-4", String.join(",", stores), "DELIVERY_L-3");

        assertTrue(output.contains("Approximate route"), output);
        assertTrue(output.contains("Store order: "), output);
    }

    @Test
    @DisplayName("AC6 Given a store that cannot be reached, when option 4 is used, then 'No route'")
    void givenUnreachableStore_whenOption4_thenNoRoute() {
        String output = route("STATION_L-4", "S0044, S9999", "DELIVERY_L-3");

        assertTrue(output.contains("No route: The store S9999"), output);
        assertFalse(output.contains("Store order:"), output);
    }

    @Test
    @DisplayName("Given an unknown station or no store, when option 4 is used, then an error and back to the menu")
    void givenInvalidInput_whenOption4_thenError() {
        assertTrue(route("NOPE", "S0044", "DELIVERY_L-3").contains("Error: Unknown robot station: NOPE"));
        assertTrue(route("STATION_L-4", "", "DELIVERY_L-3").contains("Error: A sub-order has at least one store."));
    }
}
