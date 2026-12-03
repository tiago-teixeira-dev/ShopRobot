package com.example.navigation;

import java.util.List;

/**
 * What was read from the five navigation files: only the valid rows, plus the list of problems found.
 *
 * @param spaces       rows of {@code spaces.csv}
 * @param vertices     rows of {@code vertices.csv}
 * @param edges        rows of {@code edges.csv} (one per row, repeated segments are not merged yet)
 * @param vertexSpaces rows of {@code vertex_spaces.csv}
 * @param locations    rows of {@code locations.csv}
 * @param issues       invalid records and invalid references, in the order they were found
 */
public record NavigationData(List<NavSpace> spaces, List<NavVertex> vertices, List<EdgeRecord> edges,
                             List<VertexSpace> vertexSpaces, List<NavLocation> locations, List<DataIssue> issues) {

    /**
     * One row of {@code edges.csv}.
     *
     * @param line        line of the file
     * @param edgeId      {@code edge_id}
     * @param source      {@code source_id}
     * @param target      {@code target_id}
     * @param distanceM   {@code distance_m}
     * @param spaceId     {@code space_id}
     * @param otherSpaceId {@code other_space_id}, empty when the segment is inside one space
     * @param vertical    true when {@code type} is {@code vertical}
     */
    public record EdgeRecord(int line, int edgeId, int source, int target, double distanceM, String spaceId,
                             String otherSpaceId, boolean vertical) {
    }

    /**
     * One row of {@code vertex_spaces.csv}: the vertex is in the space.
     *
     * @param vertexId vertex
     * @param spaceId  space
     */
    public record VertexSpace(int vertexId, String spaceId) {
    }
}
