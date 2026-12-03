package com.example.navigation;

import java.util.List;

/**
 * One connection of the navigation graph: the <b>weight</b> of an edge of {@code Graph<NavVertex, NavEdge>}.
 *
 * <p>Several rows of {@code edges.csv} can describe the same segment (for example a segment shared by two
 * spaces, or written in both directions). They become one {@code NavEdge} that keeps all their spaces.</p>
 *
 * @param edgeId    id of the first row of the file that describes the segment
 * @param vertexA   id of one end of the segment (always the smaller id)
 * @param vertexB   id of the other end of the segment (always the larger id)
 * @param distanceM length in metres
 * @param kind      what the segment joins
 * @param spaceIds  all the spaces of the segment (the {@code space_id} and the {@code other_space_id} of its rows)
 */
public record NavEdge(int edgeId, int vertexA, int vertexB, double distanceM, EdgeKind kind, List<String> spaceIds) {

    public NavEdge {
        spaceIds = List.copyOf(spaceIds);
    }

    @Override
    public String toString() {
        return "E" + edgeId + " (" + vertexA + "-" + vertexB + ", " + distanceM + " m)";
    }
}
