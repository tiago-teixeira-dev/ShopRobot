package com.example.navigation.cable;

import com.example.navigation.NavEdge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Writes the full cable plan of USEI14 to a CSV file (D7): one line per chosen segment, part after part, so the
 * System Planner and the QA can see every segment even for the Large dataset (NFR03: integration through files).
 */
public final class CablePlanCsvWriter {

    /** First line of the file. */
    public static final String HEADER = "part;edge_id;vertex_a;vertex_b;distance_m;space_ids";

    private CablePlanCsvWriter() {
    }

    /**
     * Writes the plan, replacing the file if it exists and creating its folder if needed. The length is written
     * exactly as it was read ({@code distance_m}); the space ids of a segment are separated by commas.
     *
     * @param plan the cable plan
     * @param file the CSV file to write
     * @throws IOException if the file cannot be written
     */
    public static void write(CablePlan plan, Path file) throws IOException {
        Path folder = file.toAbsolutePath().getParent();
        if (folder != null) {
            Files.createDirectories(folder);
        }
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (int i = 0; i < plan.parts().size(); i++) {
            for (NavEdge segment : plan.parts().get(i).segments()) {
                lines.add((i + 1) + ";" + segment.edgeId() + ";" + segment.vertexA() + ";" + segment.vertexB()
                        + ";" + segment.distanceM() + ";" + String.join(",", segment.spaceIds()));
            }
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
