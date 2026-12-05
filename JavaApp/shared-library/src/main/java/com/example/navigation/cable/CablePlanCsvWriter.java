package com.example.navigation.cable;

import com.example.navigation.NavEdge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Writes the full cable plan of USEI14 to a CSV file (D7).
 */
public final class CablePlanCsvWriter {

    public static final String HEADER = "part;edge_id;vertex_a;vertex_b;distance_m;space_ids";

    private CablePlanCsvWriter() {
    }

    /**
     * Writes one line per chosen segment, part after part, replacing the file and creating its folder if needed.
     * Complexity: O(V) (one line per segment).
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
