package com.example.navigation.cleaning;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Writes the full night cleaning route of USEI16 to a CSV file (D9).
 */
public final class CleaningRouteCsvWriter {

    public static final String HEADER = "part;order;from;to;distance_m;space_ids;repeated";

    private CleaningRouteCsvWriter() {
    }

    /**
     * Writes one line per step (way out, cleaning, way back), numbered in the order the robot walks them,
     * replacing the file and creating its folder if needed. Complexity: O(n) steps.
     */
    public static void write(CleaningRoute route, Path file) throws IOException {
        Path folder = file.toAbsolutePath().getParent();
        if (folder != null) {
            Files.createDirectories(folder);
        }
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        addPart(lines, "out", route.wayOut());
        addPart(lines, "cleaning", route.tour());
        addPart(lines, "back", route.wayBack());
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    /** Adds the lines of one part, going on with the order of the lines before. Complexity: O(n) steps. */
    private static void addPart(List<String> lines, String part, List<RouteStep> steps) {
        for (RouteStep step : steps) {
            lines.add(part + ";" + lines.size() + ";" + step.fromVertex() + ";" + step.toVertex() + ";"
                    + step.lengthM() + ";" + String.join(",", step.edge().spaceIds()) + ";" + step.repeated());
        }
    }
}
