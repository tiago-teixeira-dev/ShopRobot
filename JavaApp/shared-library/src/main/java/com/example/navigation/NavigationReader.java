package com.example.navigation;

import java.nio.file.Path;
import java.util.List;

/** Reads and validates the five navigation files (AC1, AC5). */
public final class NavigationReader {

    static final String SPACES = "spaces.csv";
    static final String VERTICES = "vertices.csv";
    static final String EDGES = "edges.csv";
    static final String VERTEX_SPACES = "vertex_spaces.csv";
    static final String LOCATIONS = "locations.csv";

    private NavigationReader() {
    }

    public static NavigationData read(Path folder) throws NavigationReadException {
        throw new UnsupportedOperationException("USEI11 #355");
    }

    public static NavigationData read(List<String> spaces, List<String> vertices, List<String> edges,
                                      List<String> vertexSpaces, List<String> locations)
            throws NavigationReadException {
        throw new UnsupportedOperationException("USEI11 #355");
    }
}
