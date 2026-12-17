package com.example.appthree.ui;

import com.example.graph.flow.FlowResult;
import com.example.graph.flow.MaxFlow;
import com.example.graph.flow.TrafficNetwork;
import com.example.navigation.NavigationGraph;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Option 5 of the Planning application (USEI15): the maximum robot flow between two spaces, the flow
 * through each space and the bottleneck (minimum cut).
 */
public class MaxFlowUI {

    static final String NOT_LOADED = "Load the spaces first.";
    static final String SAME_SPACE = "Origin and destination must be different.";

    /** Below this the flow counts as 0 (no path, A4). */
    private static final double ZERO = 1e-9;

    private final BufferedReader in;
    private final PrintStream out;

    public MaxFlowUI(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /**
     * Builds the traffic network from the loaded graph, asks the origin and the destination (Enter goes back)
     * and prints the result (AC3, AC5). A wrong space is refused and asked again.
     * Complexity: O(n + m) to build the network plus O(V · E²) for the flow (see {@code MaxFlow}).
     *
     * @param nav graph loaded by option 1, or null if none was loaded
     */
    public void run(NavigationGraph nav) {
        if (nav == null) {
            out.println(NOT_LOADED);                                            // D10
            return;
        }
        TrafficNetwork network = TrafficNetwork.of(nav);
        out.println("Network built: " + network.numSpaces() + " spaces, " + network.numLinks() + " links");

        String origin = askSpace("Origin space (Enter to go back): ", network, null);
        if (origin == null) {
            return;
        }
        String destination = askSpace("Destination space (Enter to go back): ", network, origin);
        if (destination == null) {
            return;
        }
        print(MaxFlow.compute(network, origin, destination), origin, destination);
    }

    /**
     * Asks a space id until it is in the network and different from {@code other}.
     * Complexity: O(1) per answer.
     *
     * @return the space id, or null on Enter or at the end of the input
     */
    private String askSpace(String prompt, TrafficNetwork network, String other) {
        while (true) {
            out.print(prompt);
            String line = readLine();
            if (line == null || line.isBlank()) {
                return null;
            }
            String id = line.trim();
            if (!network.hasSpace(id)) {
                out.println("Unknown space: " + id + ".");
            } else if (id.equals(other)) {
                out.println(SAME_SPACE);
            } else {
                return id;
            }
        }
    }

    /** Prints the maximum flow, the flow per space and the cut, or the no-path message (A4). Complexity: O(n). */
    private void print(FlowResult result, String origin, String destination) {
        if (result.maxFlow() <= ZERO) {
            out.println("No flow from " + origin + " to " + destination + ": maximum flow 0 (no path, or a space on the way has capacity 0).");
            return;
        }
        out.println(String.format(Locale.ROOT, "Maximum flow from %s to %s: %.2f robots/min",
                origin, destination, result.maxFlow()));
        List<String> spaces = new ArrayList<>();
        for (Map.Entry<String, Double> entry : result.flowPerSpace().entrySet()) {
            spaces.add(String.format(Locale.ROOT, "%s %.2f", entry.getKey(), entry.getValue()));
        }
        out.println("Flow per space: " + String.join(", ", spaces));
        out.println("Bottleneck (minimum cut): " + String.join(", ", result.cutSpaces()));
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